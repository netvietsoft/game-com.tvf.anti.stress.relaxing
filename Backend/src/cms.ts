import { CONFIG } from './config';

export function renderCmsHtml(port: number): string {
  return `<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>NextAI Calm & Relax — CMS & OLAP Intelligence Portal</title>
  <style>
    :root {
      --bg: #0F142C;
      --card: #1A2142;
      --elevated: #242D57;
      --primary: #6952F5;
      --teal: #00D2B8;
      --amber: #FFCC00;
      --emerald: #24CA62;
      --coral: #FF4D6D;
      --text: #F8FAFC;
      --muted: #94A3B8;
    }
    * { box-sizing: border-box; margin: 0; padding: 0; }
    body {
      font-family: 'Segoe UI', system-ui, sans-serif;
      background: var(--bg);
      color: var(--text);
      padding: 24px;
      line-height: 1.5;
    }
    header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      background: var(--card);
      padding: 18px 24px;
      border-radius: 16px;
      border: 1px solid rgba(255,255,255,0.08);
      margin-bottom: 24px;
    }
    .badge {
      display: inline-block;
      padding: 4px 10px;
      border-radius: 999px;
      font-size: 12px;
      font-weight: 600;
      background: rgba(0, 210, 184, 0.15);
      color: var(--teal);
      margin-left: 8px;
    }
    .grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
      gap: 16px;
      margin-bottom: 24px;
    }
    .card {
      background: var(--card);
      border-radius: 14px;
      padding: 18px;
      border: 1px solid rgba(255,255,255,0.07);
    }
    .card h3 { font-size: 14px; color: var(--muted); margin-bottom: 6px; }
    .card .val { font-size: 26px; font-weight: 700; color: var(--teal); }
    table {
      width: 100%;
      border-collapse: collapse;
      margin-top: 12px;
      font-size: 13px;
    }
    th, td {
      text-align: left;
      padding: 10px 12px;
      border-bottom: 1px solid rgba(255,255,255,0.06);
    }
    th { color: var(--amber); font-weight: 600; }
    .btn {
      background: var(--primary);
      color: #fff;
      border: none;
      padding: 8px 16px;
      border-radius: 8px;
      cursor: pointer;
      font-weight: 600;
      text-decoration: none;
      display: inline-block;
    }
    .btn-teal { background: var(--teal); color: #0F142C; }
    .section-title {
      font-size: 18px;
      font-weight: 700;
      margin: 24px 0 12px;
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  </style>
</head>
<body>
  <header>
    <div>
      <h1>NextAI Calm & Relax — Internal CMS & OLAP Server <span class="badge">Port :${port}</span></h1>
      <p style="color:var(--muted);font-size:13px;">Package: ${CONFIG.packageId} | Asset Pack: nextai_pack_v1 | AdMob Test Mode: ACTIVE</p>
    </div>
    <div style="display:flex;gap:10px;">
      <a class="btn btn-teal" href="/web-games" target="_blank">Chơi Web Games HTML5 (20 Game)</a>
      <button class="btn" onclick="loadAll()">Làm mới OLAP</button>
    </div>
  </header>

  <div class="grid" id="kpi-grid">
    <div class="card"><h3>Tổng Đồ Chơi & Mini-Games</h3><div class="val" id="kpi-toys">20</div></div>
    <div class="card"><h3>Gói Tài Nguyên Động</h3><div class="val">nextai_pack_v1 (100%)</div></div>
    <div class="card"><h3>AdMob Test App ID</h3><div class="val" style="font-size:15px;">${CONFIG.admobTestKeys.appId}</div></div>
    <div class="card"><h3>Tổng Sự Kiện Telemetry</h3><div class="val" id="kpi-events">--</div></div>
  </div>

  <div class="section-title">
    <span>1. OLAP: Thác Nước Đấu Giá Động (NextAI Dynamic eCPM Waterfall)</span>
  </div>
  <div class="card">
    <table id="waterfall-table">
      <thead>
        <tr>
          <th>AdUnit ID Nội Bộ</th>
          <th>Google Test Unit ID</th>
          <th>Định Dạng</th>
          <th>Tầng Giá Sàn</th>
          <th>Target eCPM ($)</th>
          <th>Lượt Gọi</th>
          <th>Lấp Đầy</th>
          <th>Doanh Thu ($)</th>
        </tr>
      </thead>
      <tbody></tbody>
    </table>
  </div>

  <div class="section-title">
    <span>2. OLAP: Thống Kê Tương Tác Theo 5 Nhóm Cảm Giác ASMR</span>
  </div>
  <div class="card">
    <table id="category-table">
      <thead>
        <tr>
          <th>Mã Nhóm</th>
          <th>Tên Nhóm Cảm Giác (VI)</th>
          <th>Số Lượng Đồ Chơi</th>
          <th>Miễn Phí</th>
          <th>Mở Khóa Rewarded/VIP</th>
          <th>Thời Lượng TB (giây)</th>
        </tr>
      </thead>
      <tbody></tbody>
    </table>
  </div>

  <div class="section-title">
    <span>3. Danh Mục 20 Đồ Chơi & Mini-Games Xả Stress (nextai_pack_v1)</span>
  </div>
  <div class="card">
    <table id="toys-table">
      <thead>
        <tr>
          <th>ID</th>
          <th>Mã Game</th>
          <th>Tên Tiếng Việt</th>
          <th>Nhóm</th>
          <th>Cơ Chế Vật Lý / AI</th>
          <th>Ngân Hàng Âm Thanh ASMR</th>
          <th>Mở Khóa</th>
          <th>Chơi Thử Web</th>
        </tr>
      </thead>
      <tbody></tbody>
    </table>
  </div>

  <script>
    async function loadAll() {
      const [toysRes, olapRes] = await Promise.all([
        fetch('/api/v1/toys').then(r => r.json()),
        fetch('/api/v1/olap/summary').then(r => r.json())
      ]);
      document.getElementById('kpi-toys').textContent = toysRes.toys.length;
      const totalEvts = (olapRes.dailyTelemetryFunnel || []).reduce((s, r) => s + Number(r.event_count || 0), 0);
      document.getElementById('kpi-events').textContent = totalEvts;

      const wfBody = document.querySelector('#waterfall-table tbody');
      wfBody.innerHTML = (olapRes.adRevenueWaterfall || []).map(r => \`
        <tr>
          <td><code>\${r.ad_unit_id}</code></td>
          <td><code>\${r.test_admob_unit_id}</code></td>
          <td>\${r.ad_format}</td>
          <td>\${r.tier_type}</td>
          <td>$\${Number(r.target_ecpm_usd).toFixed(2)}</td>
          <td>\${r.total_events}</td>
          <td>\${r.filled_count}</td>
          <td>$\${Number(r.total_revenue_usd).toFixed(4)}</td>
        </tr>
      \`).join('');

      const catBody = document.querySelector('#category-table tbody');
      catBody.innerHTML = (olapRes.categoryEngagement || []).map(c => \`
        <tr>
          <td><strong>\${c.category_code}</strong></td>
          <td>\${c.display_name_vi}</td>
          <td>\${c.total_toys}</td>
          <td>\${c.free_toys}</td>
          <td>\${c.ad_gated_toys}</td>
          <td>\${c.avg_session_duration_sec}s</td>
        </tr>
      \`).join('');

      const toysBody = document.querySelector('#toys-table tbody');
      toysBody.innerHTML = (toysRes.toys || []).map(t => \`
        <tr>
          <td>#\${t.toy_id}</td>
          <td><code>\${t.toy_code}</code></td>
          <td><strong>\${t.title_vi}</strong><br/><small style="color:#94A3B8">\${t.title_en}</small></td>
          <td>\${t.category_code}</td>
          <td>\${t.physics_mode}</td>
          <td><code>\${t.asmr_sound_bank}</code></td>
          <td>\${t.unlock_type}</td>
          <td><a class="btn" style="padding:4px 10px;font-size:12px;" href="/web-games?game=\${t.toy_code}" target="_blank">Chơi Ngay</a></td>
        </tr>
      \`).join('');
    }
    loadAll();
  </script>
</body>
</html>`;
}
