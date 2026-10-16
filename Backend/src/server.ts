import * as http from 'http';
import * as net from 'net';
import * as fs from 'fs';
import * as path from 'path';
import { URL } from 'url';
import { CONFIG } from './config';
import { NextAiDatabase } from './db';
import { renderCmsHtml } from './cms';

const db = new NextAiDatabase();

function checkPortAvailable(port: number): Promise<boolean> {
  return new Promise((resolve) => {
    const tester = net
      .createServer()
      .once('error', () => resolve(false))
      .once('listening', () => {
        tester.close(() => resolve(true));
      })
      .listen(port, '0.0.0.0');
  });
}

export async function findUnusedPortInRange(
  preferred: number,
  minPort: number,
  maxPort: number
): Promise<number> {
  if (preferred >= minPort && preferred <= maxPort) {
    if (await checkPortAvailable(preferred)) return preferred;
  }
  for (let p = preferred + 1; p <= maxPort; p++) {
    if (await checkPortAvailable(p)) return p;
  }
  for (let p = minPort; p < preferred; p++) {
    if (await checkPortAvailable(p)) return p;
  }
  throw new Error(`No free port available in range ${minPort}..${maxPort}`);
}

function readJsonBody(req: http.IncomingMessage): Promise<any> {
  return new Promise((resolve) => {
    let raw = '';
    req.on('data', (chunk) => {
      raw += chunk;
    });
    req.on('end', () => {
      if (!raw) return resolve({});
      try {
        resolve(JSON.parse(raw));
      } catch {
        resolve({});
      }
    });
  });
}

function sendJson(res: http.ServerResponse, status: number, payload: any): void {
  const body = JSON.stringify(payload, null, 2);
  res.writeHead(status, {
    'Content-Type': 'application/json; charset=utf-8',
    'Access-Control-Allow-Origin': '*',
    'Access-Control-Allow-Methods': 'GET, POST, PUT, DELETE, OPTIONS',
    'Access-Control-Allow-Headers': 'Content-Type, X-API-KEY, NextAI-Signature'
  });
  res.end(body);
}

export function createNextAiServer(activePort: number): http.Server {
  return http.createServer(async (req, res) => {
    if (req.method === 'OPTIONS') {
      res.writeHead(204, {
        'Access-Control-Allow-Origin': '*',
        'Access-Control-Allow-Methods': 'GET, POST, PUT, DELETE, OPTIONS',
        'Access-Control-Allow-Headers': 'Content-Type, X-API-KEY, NextAI-Signature'
      });
      res.end();
      return;
    }

    const parsedUrl = new URL(req.url || '/', `http://127.0.0.1:${activePort}`);
    const pathname = parsedUrl.pathname;

    // 1. Health check
    if (pathname === '/health' || pathname === '/api/v1/health') {
      sendJson(res, 200, {
        status: 'ok',
        service: CONFIG.appName,
        packageId: CONFIG.packageId,
        version: CONFIG.version,
        port: activePort,
        admobTestKeys: CONFIG.admobTestKeys,
        assetPack: 'nextai_pack_v1',
        timestamp: new Date().toISOString()
      });
      return;
    }

    // 2. Dynamic eCPM Bid Floor & Sliding-Window Ad Rules API
    // Replaces POST /configs/v1/apps/{appId}?keys=adunits_nextai|ads_configuration
    if (pathname.startsWith('/configs/v1/apps/')) {
      const keysParam = parsedUrl.searchParams.get('keys') || 'adunits_nextai,ads_configuration';
      const adUnitsRows = db.getAdUnits();
      const rulesRows = db.getAdFormatRules();

      const interRule = rulesRows.find((r: any) => r.ad_format === 'INTERSTITIAL') || {
        enabled: 1,
        first_show_delay_sec: 30,
        limit_amount: 45,
        max_impressions: 1,
        fallback_enabled: 1,
        calm_break_warning_sec: 3
      };

      const configsObj: Record<string, any> = {};
      if (keysParam.includes('adunits')) {
        const dynamicUnits = adUnitsRows.map((u: any) => ({
          adUnitId: u.ad_unit_id,
          testAdMobUnitId: u.test_admob_unit_id,
          timeoutSecs: u.timeout_secs,
          targetEcpmUsd: u.target_ecpm_usd,
          tierType: u.tier_type
        }));
        configsObj['adunits_nextai'] = {
          value: {
            adUnits: dynamicUnits,
            inHoldout: false
          }
        };
      }
      if (keysParam.includes('ads_configuration')) {
        configsObj['ads_configuration'] = {
          value: {
            adFormats: {
              interstitial: {
                enabled: Boolean(interRule.enabled),
                firstShowDelay: Number(interRule.first_show_delay_sec),
                calmBreakWarningSec: Number(interRule.calm_break_warning_sec ?? 3),
                limits: [
                  { unit: 'SECOND', amount: 45, limit: 1 },
                  { unit: 'HOUR', amount: 1, limit: 20 }
                ]
              },
              rewarded: { enabled: true, firstShowDelay: 0, limits: [] },
              banner: { enabled: true, firstShowDelay: 0, limits: [] },
              appOpen: {
                enabled: true,
                firstShowDelay: 10,
                limits: [{ unit: 'MINUTE', amount: 5, limit: 1 }]
              },
              mrec: { enabled: true, firstShowDelay: 0, limits: [] }
            },
            featureFlags: {
              rewardedInterstitialFallbackEnabled: true
            },
            admobTestKeys: CONFIG.admobTestKeys
          }
        };
      }

      sendJson(res, 200, { configs: configsObj });
      return;
    }

    // 3. Telemetry & Real-time Ad Revenue Event Ingestion (/ingest/v1/events)
    if (pathname === '/ingest/v1/events' && req.method === 'POST') {
      const body = await readJsonBody(req);
      const eventsList = Array.isArray(body.events)
        ? body.events
        : Array.isArray(body)
        ? body
        : [body];
      let inserted = 0;
      for (const evt of eventsList) {
        if (evt && (evt.eventType || evt.event_type)) {
          const ok = db.insertTelemetryEvent({
            event_id: evt.eventId || evt.event_id,
            event_type: evt.eventType || evt.event_type,
            app_id: evt.appId || evt.app_id || CONFIG.packageId,
            user_id: evt.userId || evt.user_id || 'usr-nextai-device',
            session_id: evt.sessionId || evt.session_id || 'sess-live',
            placement_tag: evt.placementTag || evt.placement_tag || 'gameplay',
            ad_format: evt.adFormat || evt.ad_format,
            cpm_floor_ad_unit_id: evt.cpmFloorAdUnitId || evt.cpm_floor_ad_unit_id,
            ad_source: evt.adSource || evt.ad_source || 'AdMob_Test_SDK',
            is_filled: evt.isFilled ?? evt.is_filled ?? 1,
            unfilled_reason: evt.unfilledReason || evt.unfilled_reason || null,
            winning_bid_value: evt.winningBidValue ?? evt.winning_bid_value ?? 0,
            total_amount_usd: evt.totalAmount ?? evt.total_amount_usd ?? 0,
            latency_millis: evt.latencyMillis ?? evt.latency_millis ?? 35
          });
          if (ok) inserted++;
        }
      }
      sendJson(res, 200, {
        status: 'accepted',
        ingestedCount: inserted,
        backoffPolicy: 'coerceIn((failCount^3)*1000, 100, 60000)'
      });
      return;
    }

    // 4. Toy Categories & Catalog APIs
    if (pathname === '/api/v1/categories' && req.method === 'GET') {
      sendJson(res, 200, { categories: db.getCategories() });
      return;
    }

    if (pathname === '/api/v1/toys' && req.method === 'GET') {
      const cat = parsedUrl.searchParams.get('category') || undefined;
      sendJson(res, 200, {
        assetPack: 'nextai_pack_v1',
        total: 20,
        toys: db.getToys(cat)
      });
      return;
    }

    // 5. Dynamic Asset Pack Delivery API (Replaces legacy split pack with nextai_pack_v1)
    if (pathname.startsWith('/api/v1/asset-packs/')) {
      const packName = pathname.split('/').pop() || 'nextai_pack_v1';
      sendJson(res, 200, {
        packName,
        status: 'SYNCED_100_PERCENT',
        versionCode: 100,
        toys: db.getToys()
      });
      return;
    }

    // 6. Safe In-Game 3D Billboard Ad Surface API
    if (pathname === '/api/v1/in-game-ads/billboard') {
      sendJson(res, 200, {
        placementId: 'nextai_3d_billboard_01',
        testAdMobUnitId: CONFIG.admobTestKeys.nativeAdvanced,
        headline: 'NextAI Calm & Relax — VIP Zen Pass',
        ctaText: 'Trải Nghiệm Không Quảng Cáo',
        nonIntrusiveFrame: true,
        tcfConsentVerified: true
      });
      return;
    }

    // 7. IAP Purchase Verification API
    if (pathname === '/api/v1/iap/verify' && req.method === 'POST') {
      const body = await readJsonBody(req);
      const sku = body.skuId || 'nextai.calm.remove_ads';
      const userId = body.userId || 'usr-nextai-device';
      const price = sku.includes('vip') ? 4.99 : 2.99;
      const orderId = `ORD-NEXTAI-${Date.now()}`;
      db.execute(`
        INSERT INTO iap_transactions (order_id, user_id, sku_id, price_usd, currency, status, purchased_at_epoch)
        VALUES ('${orderId}', '${String(userId).replace(/'/g, "''")}', '${String(sku).replace(/'/g, "''")}', ${price}, 'USD', 'VERIFIED', ${Math.floor(Date.now() / 1000)});
      `);
      sendJson(res, 200, {
        verified: true,
        orderId,
        skuId: sku,
        entitlements: {
          adsRemoved: true,
          vipAllToysUnlocked: sku.includes('vip')
        }
      });
      return;
    }

    // 8. OLAP Analytical Summary API
    if (pathname === '/api/v1/olap/summary' && req.method === 'GET') {
      sendJson(res, 200, db.getOlapSummary());
      return;
    }

    // 9. Web CMS Portal (/cms)
    if (pathname === '/cms' || pathname === '/cms/') {
      const html = renderCmsHtml(activePort);
      res.writeHead(200, { 'Content-Type': 'text/html; charset=utf-8' });
      res.end(html);
      return;
    }

    // 10. Serve Consolidated HTML5 Web Games Hub (/web-games and /engine/*)
    if (pathname === '/' || pathname === '/web-games' || pathname === '/web-games/') {
      const hubPath = path.resolve(__dirname, '../../WebGames_Hub/index.html');
      const fallbackPath = path.resolve(__dirname, '../../../SOURCE/Redesign/index.html');
      const targetFile = fs.existsSync(hubPath) ? hubPath : fallbackPath;
      if (fs.existsSync(targetFile)) {
        res.writeHead(200, { 'Content-Type': 'text/html; charset=utf-8' });
        res.end(fs.readFileSync(targetFile, 'utf-8'));
        return;
      }
    }

    if (pathname === '/engine/nextai-asmr-engine.js' || pathname === '/web-games/engine/nextai-asmr-engine.js') {
      const engPath = path.resolve(__dirname, '../../MiniGames_Collection/engine/nextai-asmr-engine.js');
      if (fs.existsSync(engPath)) {
        res.writeHead(200, { 'Content-Type': 'application/javascript; charset=utf-8' });
        res.end(fs.readFileSync(engPath, 'utf-8'));
        return;
      }
    }

    sendJson(res, 404, { error: 'Not Found', path: pathname });
  });
}

if (require.main === module) {
  (async () => {
    const port = await findUnusedPortInRange(
      CONFIG.preferredPort,
      CONFIG.portRangeMin,
      CONFIG.portRangeMax
    );
    const server = createNextAiServer(port);
    server.listen(port, '0.0.0.0', () => {
      const portInfoPath = path.resolve(__dirname, '../active_port.json');
      fs.writeFileSync(
        portInfoPath,
        JSON.stringify(
          {
            port,
            url: `http://127.0.0.1:${port}`,
            cmsUrl: `http://127.0.0.1:${port}/cms`,
            webGamesUrl: `http://127.0.0.1:${port}/web-games`,
            startedAt: new Date().toISOString()
          },
          null,
          2
        )
      );
      console.log(`[NextAI Backend] Listening on http://127.0.0.1:${port} (CMS: /cms, WebGames: /web-games)`);
    });
  })();
}
