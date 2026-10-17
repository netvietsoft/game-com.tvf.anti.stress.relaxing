import * as fs from 'fs';
import * as path from 'path';
import { execFileSync } from 'child_process';
import { CONFIG } from './config';

export interface ToyItem {
  toy_id: number;
  toy_code: string;
  title_vi: string;
  title_en: string;
  category_id: number;
  category_code?: string;
  asset_pack_name: string;
  physics_mode: string;
  asmr_sound_bank: string;
  haptic_supported: number;
  unlock_type: string;
  reward_ads_required: number;
  is_featured: number;
  avg_session_sec: number;
}

export class NextAiDatabase {
  private dbPath: string;
  private sqliteBin: string;

  constructor() {
    this.dbPath = CONFIG.dbFilePath;
    this.sqliteBin = CONFIG.sqliteBinaryPath;
    this.ensureInitialized();
  }

  public ensureInitialized(): void {
    const dataDir = path.dirname(this.dbPath);
    if (!fs.existsSync(dataDir)) {
      fs.mkdirSync(dataDir, { recursive: true });
    }
    let needsInit = !fs.existsSync(this.dbPath);
    if (!needsInit) {
      const rows = this.queryJson<{ cnt: number }>('SELECT COUNT(*) AS cnt FROM relaxing_toys;');
      if (!rows.length || Number(rows[0].cnt) < 45) {
        needsInit = true;
      }
    }
    if (needsInit && fs.existsSync(CONFIG.schemaFilePath)) {
      const schemaSql = fs.readFileSync(CONFIG.schemaFilePath, 'utf-8');
      execFileSync(this.sqliteBin, [this.dbPath], {
        input: schemaSql,
        encoding: 'utf-8'
      });
    }
  }

  public queryJson<T = any>(sql: string): T[] {
    try {
      const output = execFileSync(this.sqliteBin, ['-json', this.dbPath, sql], {
        encoding: 'utf-8',
        maxBuffer: 10 * 1024 * 1024
      }).trim();
      if (!output) return [];
      return JSON.parse(output) as T[];
    } catch (err) {
      console.error('[NextAiDatabase] Query error:', err);
      return [];
    }
  }

  public execute(sql: string): boolean {
    try {
      execFileSync(this.sqliteBin, [this.dbPath], {
        input: sql,
        encoding: 'utf-8'
      });
      return true;
    } catch (err) {
      console.error('[NextAiDatabase] Execute error:', err);
      return false;
    }
  }

  public getCategories() {
    return this.queryJson('SELECT * FROM toy_categories ORDER BY sort_order ASC;');
  }

  public getToys(categoryCode?: string): ToyItem[] {
    if (categoryCode && categoryCode !== 'ALL') {
      const safeCat = categoryCode.replace(/[^A-Z0-9_]/gi, '');
      return this.queryJson<ToyItem>(`
        SELECT t.*, c.category_code, c.display_name_vi AS category_name_vi
        FROM relaxing_toys t
        JOIN toy_categories c ON t.category_id = c.category_id
        WHERE c.category_code = '${safeCat}'
        ORDER BY t.toy_id ASC;
      `);
    }
    return this.queryJson<ToyItem>(`
      SELECT t.*, c.category_code, c.display_name_vi AS category_name_vi
      FROM relaxing_toys t
      JOIN toy_categories c ON t.category_id = c.category_id
      ORDER BY t.toy_id ASC;
    `);
  }

  public getAdUnits() {
    return this.queryJson('SELECT * FROM nextai_ad_units ORDER BY target_ecpm_usd DESC;');
  }

  public getAdFormatRules() {
    return this.queryJson('SELECT * FROM ad_format_rules;');
  }

  public getOlapSummary() {
    return {
      adRevenueWaterfall: this.queryJson('SELECT * FROM vw_olap_ad_revenue_waterfall;'),
      categoryEngagement: this.queryJson('SELECT * FROM vw_olap_category_engagement;'),
      dailyTelemetryFunnel: this.queryJson('SELECT * FROM vw_olap_daily_telemetry_funnel;'),
      iapRoasSummary: this.queryJson('SELECT * FROM vw_olap_iap_roas_summary;'),
      recentEvents: this.queryJson('SELECT * FROM nextai_telemetry_events ORDER BY event_time_epoch DESC LIMIT 25;')
    };
  }

  public insertTelemetryEvent(evt: {
    event_id?: string;
    event_type: string;
    app_id?: string;
    user_id?: string;
    session_id?: string;
    placement_tag?: string;
    ad_format?: string;
    cpm_floor_ad_unit_id?: string;
    ad_source?: string;
    is_filled?: number;
    unfilled_reason?: string | null;
    winning_bid_value?: number;
    total_amount_usd?: number;
    latency_millis?: number;
  }): boolean {
    const esc = (v: any) =>
      v === undefined || v === null ? 'NULL' : `'${String(v).replace(/'/g, "''")}'`;
    const id = evt.event_id || `evt-${Date.now()}-${Math.floor(Math.random() * 10000)}`;
    const epoch = Math.floor(Date.now() / 1000);
    const sql = `
      INSERT OR REPLACE INTO nextai_telemetry_events (
        event_id, event_type, app_id, user_id, session_id, placement_tag,
        ad_format, cpm_floor_ad_unit_id, ad_source, is_filled, unfilled_reason,
        winning_bid_value, total_amount_usd, currency_code, latency_millis, event_time_epoch
      ) VALUES (
        ${esc(id)},
        ${esc(evt.event_type || 'customEvent')},
        ${esc(evt.app_id || CONFIG.packageId)},
        ${esc(evt.user_id || 'usr-anonymous')},
        ${esc(evt.session_id || 'sess-default')},
        ${esc(evt.placement_tag || 'default')},
        ${esc(evt.ad_format || null)},
        ${esc(evt.cpm_floor_ad_unit_id || null)},
        ${esc(evt.ad_source || 'NextAiTestAdMob')},
        ${Number(evt.is_filled ?? 1)},
        ${esc(evt.unfilled_reason || null)},
        ${Number(evt.winning_bid_value ?? 0)},
        ${Number(evt.total_amount_usd ?? 0)},
        'USD',
        ${Number(evt.latency_millis ?? 45)},
        ${epoch}
      );
    `;
    return this.execute(sql);
  }
}
