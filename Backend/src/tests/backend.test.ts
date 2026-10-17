import * as assert from 'assert';
import * as http from 'http';
import { CONFIG } from '../config';
import { createNextAiServer, findUnusedPortInRange } from '../server';

function requestJson(port: number, method: string, path: string, body?: any): Promise<{ status: number; data: any }> {
  return new Promise((resolve, reject) => {
    const payload = body ? JSON.stringify(body) : undefined;
    const req = http.request(
      {
        hostname: '127.0.0.1',
        port,
        path,
        method,
        headers: {
          'Content-Type': 'application/json',
          ...(payload ? { 'Content-Length': Buffer.byteLength(payload) } : {})
        }
      },
      (res) => {
        let raw = '';
        res.on('data', (chunk) => (raw += chunk));
        res.on('end', () => {
          try {
            resolve({ status: res.statusCode || 500, data: JSON.parse(raw) });
          } catch {
            resolve({ status: res.statusCode || 500, data: raw });
          }
        });
      }
    );
    req.on('error', reject);
    if (payload) req.write(payload);
    req.end();
  });
}

async function runTests() {
  console.log('=== Running NextAI Backend & OLAP Integration Tests ===');
  const port = await findUnusedPortInRange(4680, CONFIG.portRangeMin, CONFIG.portRangeMax);
  const server = createNextAiServer(port);

  await new Promise<void>((resolve) => server.listen(port, '127.0.0.1', resolve));
  try {
    // Test 1: Health endpoint & AdMob Test Keys
    const health = await requestJson(port, 'GET', '/health');
    assert.strictEqual(health.status, 200);
    assert.strictEqual(health.data.packageId, 'com.nextai.technology.calmrelax');
    assert.strictEqual(health.data.admobTestKeys.appId, 'ca-app-pub-3940256099942544~3347511713');
    console.log('[PASS] Test 1: /health endpoint & Google AdMob Official Test Keys verified');

    // Test 2: Dynamic eCPM Bid Floor & AdRules Config endpoint
    const cfg = await requestJson(
      port,
      'POST',
      '/configs/v1/apps/com.nextai.technology.calmrelax?keys=adunits_nextai,ads_configuration',
      { userId: 'test-user-01' }
    );
    assert.strictEqual(cfg.status, 200);
    assert.ok(cfg.data.configs.adunits_nextai.value.adUnits.length >= 8);
    assert.strictEqual(cfg.data.configs.ads_configuration.value.adFormats.interstitial.firstShowDelay, 30);
    console.log('[PASS] Test 2: /configs/v1/apps/:appId Dynamic Waterfall & Sliding Window AdRules verified');

    // Test 3: 45 Relaxing Toys & 5 Categories
    const toys = await requestJson(port, 'GET', '/api/v1/toys');
    assert.strictEqual(toys.status, 200);
    assert.strictEqual(toys.data.toys.length, 45);
    console.log('[PASS] Test 3: /api/v1/toys returned all 45 ASMR toys in nextai_pack_v1');

    // Test 4: Telemetry Event Ingestion
    const ingest = await requestJson(port, 'POST', '/ingest/v1/events', {
      events: [
        {
          eventType: 'estimatedAdRevenue',
          userId: 'usr-test-a50',
          adFormat: 'INTERSTITIAL',
          cpmFloorAdUnitId: 'nextai_floor_inter_high',
          winningBidValue: 18.5,
          totalAmount: 0.0185,
          isFilled: 1
        }
      ]
    });
    assert.strictEqual(ingest.status, 200);
    assert.strictEqual(ingest.data.ingestedCount, 1);
    console.log('[PASS] Test 4: /ingest/v1/events telemetry & revenue ingestion verified');

    // Test 5: OLAP Summary Views
    const olap = await requestJson(port, 'GET', '/api/v1/olap/summary');
    assert.strictEqual(olap.status, 200);
    assert.ok(olap.data.adRevenueWaterfall.length >= 8);
    assert.strictEqual(olap.data.categoryEngagement.length, 5);
    console.log('[PASS] Test 5: /api/v1/olap/summary OLAP analytical views verified');

    // Test 6: CMS HTML Portal
    const cms = await requestJson(port, 'GET', '/cms');
    assert.strictEqual(cms.status, 200);
    assert.ok(typeof cms.data === 'string' && cms.data.includes('NextAI Calm & Relax'));
    console.log('[PASS] Test 6: /cms Web Admin Portal verified');

    console.log('=== ALL 6 BACKEND & OLAP TESTS PASSED 100% ===');
  } finally {
    server.close();
  }
}

runTests().catch((err) => {
  console.error('Backend test failed:', err);
  process.exit(1);
});
