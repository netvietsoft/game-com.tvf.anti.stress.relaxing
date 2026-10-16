# Docs/Architecture/backend.md — KIẾN TRÚC BACKEND NỘI BỘ, REST API & WEB CMS
**Dự án**: NextAI Calm & Relax: Mini Games & ASMR Toys (`com.nextai.technology.calmrelax`)  
**Vị trí mã nguồn**: `CONVERT/Backend/`  
**Công nghệ**: TypeScript `5.x` + Node.js `>= 20.x` + SQLite 3 (`nextai_calm_relax.db`)

---

## 1. Cơ chế Tự động Dò Cổng Trống (`1000 -> 10000`)
Theo yêu cầu tại Mục 5 của `VAN-HANH/Task.txt` (*"Chạy trên cổng :1000->10000, check cổng nào chưa dùng thì sử dụng"*), máy chủ Backend được thiết kế với bộ dò cổng thông minh (`findAvailablePort`):
1. Kiểm tra cổng ưu tiên mặc định (`4580` hoặc biến môi trường `NEXTAI_PREFERRED_PORT`) nếu nằm trong khoảng `[1000, 10000]`.
2. Nếu cổng ưu tiên đang bận, máy chủ quét tuần tự từ `1000` đến `10000` bằng `net.createServer()` để tìm cổng đầu tiên chưa có tiến trình nào sử dụng.
3. Sau khi lắng nghe thành công, máy chủ ghi số cổng thực tế vào tệp `Backend/.runtime_port` để các công cụ kiểm thử, script DevOps và lệnh `adb reverse tcp:<PORT> tcp:<PORT>` của thiết bị Samsung A50 tự động đồng bộ.

---

## 2. Danh mục Endpoint REST API Nội bộ

| Phương thức & Đường dẫn | Chức năng Nghiệp vụ | Đối tượng Gọi |
| :--- | :--- | :--- |
| `GET /health` | Trả về trạng thái sức khỏe máy chủ, cổng đang chạy, phiên bản hệ thống và tổng số bản ghi trong SQLite DB. | Watchdog, DevOps, Android App |
| `POST /configs/v1/apps/:appId` | Thay thế hoàn toàn máy chủ cấu hình quảng cáo bên ngoài. Hỗ trợ truy vấn `?keys=adunits_nextai` (trả về danh sách thác nước giá sàn eCPM dùng Google AdMob Test IDs + cờ `inHoldout`) và `?keys=ads_configuration` (trả về luật tần suất trượt `SECOND`/`MINUTE`/`HOUR` + `rewardedInterstitialFallbackEnabled`). | `NextAiBackendClient` (Android), Web Games Hub |
| `POST /ingest/v1/events` | Tiếp nhận lô sự kiện Telemetry & Doanh thu ước tính (`sdkInitializeAttempt`, `nextaiBidFloor`, `estimatedAdRevenue`, `toySessionCompleted`), lưu vào bảng `nextai_telemetry_events` để phục vụ báo cáo OLAP. | `NextAiTelemetryQueue` (Android), Web Games Hub |
| `GET /api/v1/categories` | Trả về danh sách 5 nhóm cảm giác ASMR (`FIDGET`, `SLICING`, `SLIME`, `ZEN`, `MINI_2P`) sắp xếp theo `sort_order`. | Android App, Web CMS, Web Games Hub |
| `GET /api/v1/toys` | Trả về danh sách 20 đồ chơi & mini-games (hỗ trợ lọc theo `?category=FIDGET` hoặc `?search=...`) kèm trạng thái mở khóa, ngân hàng âm thanh ASMR và thời lượng chơi trung bình. | Android App, Web CMS, Web Games Hub |
| `POST /api/v1/toys/:toyCode/unlock` | Cập nhật trạng thái mở khóa đồ chơi (`FREE` / `UNLOCKED`) sau khi người chơi hoàn thành xem Rewarded Ad hoặc kích hoạt gói VIP. | Android App, Web CMS |
| `PUT /api/v1/ad-rules/:adFormat` | Cho phép quản trị viên trên Web CMS điều chỉnh trực tiếp `enabled`, `first_show_delay_sec`, `limit_unit`, `limit_amount`, `max_impressions` của từng định dạng quảng cáo. | NextAI Web CMS (`/cms`) |
| `GET /api/v1/asset-packs/:packName` | Phục vụ siêu dữ liệu và danh sách đầy đủ 20 gói tài nguyên đồ họa/âm thanh thuộc gói `nextai_pack_v1` (status `COMPLETED`, `100% Synced`). | Android AssetPack Bridge |
| `GET /api/v1/in-game-ads/billboard` | Trả về nội dung hiển thị cho khung quảng cáo nội cảnh không xâm lấn (*NextAI Ambient Billboard*) kèm chuỗi xác thực đồng thuận quyền riêng tư IAB TCF v2.2. | `NextAiAmbientBillboard` |
| `POST /api/v1/iap/verify` | Xác thực giao dịch mua gói `nextai.calm.remove_ads` (`$2.99`) và `nextai.calm.vip_all_toys` (`$4.99`), lưu vào bảng `iap_orders` và kích hoạt quyền lợi VIP. | `NextAiBillingManager` |
| `GET /api/v1/olap/summary` | Truy vấn trực tiếp 4 Views OLAP (`vw_nextai_ad_revenue_olap`, `vw_category_engagement_olap`, `vw_hourly_telemetry_cube`, `vw_funnel_conversion_olap`) phục vụ biểu đồ phân tích thời gian thực. | NextAI Web CMS (`/cms`), Tester |
| `GET /cms` | Giao diện quản trị **NextAI Web CMS** (Quản lý kho 20 đồ chơi, cấu hình AdRules, theo dõi thác nước eCPM và bảng điều khiển OLAP). | Trình duyệt Quản trị viên |
| `GET /web-games` | Phục vụ trực tiếp cổng **NextAI Web Games HTML5 Hub** (`WebGames_Hub/index.html`) chơi cả 20 game trên trình duyệt. | Người chơi Web / QA |

---

## 3. Luồng Xử lý & Đồng bộ Dữ liệu
1. Khi khởi động (`npm start`), máy chủ kiểm tra tệp `Backend/data/nextai_calm_relax.db`. Nếu chưa tồn tại, máy chủ tự động nạp kịch bản `Backend/schema/relational_and_olap_schema.sql` để tạo đủ 7 bảng, 4 Views OLAP và dữ liệu mẫu cho 20 đồ chơi.
2. Mọi truy vấn đọc/ghi đều thực thi qua lớp truy cập SQLite bất đồng bộ an toàn, đảm bảo không khóa luồng sự kiện Node.js.
