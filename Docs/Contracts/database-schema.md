# Docs/Contracts/database-schema.md — ĐẶC TẢ HỢP ĐỒNG CƠ SỞ DỮ LIỆU RELATIONAL (OLTP) & OLAP
**Dự án**: NextAI Calm & Relax: Mini Games & ASMR Toys (`com.nextai.technology.calmrelax`)  
**Engine**: SQLite 3 (`Backend/data/nextai_calm_relax.db`)  
**File DDL Gốc**: `Backend/schema/relational_and_olap_schema.sql`

---

## 1. Phân loại Evidence (OBSERVED / INFERRED / NEW_DESIGN)

| Tên Bảng / View | Loại | Phân loại Evidence | Mô tả Nghiệp vụ |
| :--- | :---: | :---: | :--- |
| `toy_categories` | Table (OLTP) | `OBSERVED` | Lưu 5 nhóm cảm giác ASMR (`FIDGET`, `SLICING`, `SLIME`, `ZEN`, `MINI_2P`). |
| `relaxing_toys` | Table (OLTP) | `OBSERVED` | Lưu danh mục đầy đủ 20 đồ chơi & mini-games trong gói `nextai_pack_v1`, cơ chế vật lý, ngân hàng âm thanh ASMR và điều kiện mở khóa. |
| `ad_format_rules` | Table (OLTP) | `OBSERVED` | Lưu cấu hình luật tần suất trượt đa cửa sổ (`first_show_delay_sec`, `limit_unit`, `limit_amount`, `max_impressions`, `fallback_enabled`). |
| `nextai_ad_units` | Table (OLTP) | `OBSERVED` | Lưu danh sách thác nước giá sàn eCPM (`$18.50`, `$11.20`, `$6.80`, `$2.40`) ánh xạ với Google AdMob Official Test IDs. |
| `nextai_telemetry_events` | Table (OLTP) | `OBSERVED` | Lưu luồng sự kiện khởi tạo, đấu giá giá sàn, doanh thu quảng cáo ước tính (`USD`) và phiên chơi đồ chơi. |
| `iap_orders` | Table (OLTP) | `INFERRED` | Lưu lịch sử mua gói `nextai.calm.remove_ads` (`$2.99`) và `nextai.calm.vip_all_toys` (`$4.99`). |
| `asset_packs` | Table (OLTP) | `NEW_DESIGN` | Quản lý phiên bản và trạng thái đồng bộ của gói tài nguyên động `nextai_pack_v1`. |
| `vw_nextai_ad_revenue_olap` | View (OLAP) | `NEW_DESIGN` | Phân tích doanh thu, tỷ lệ lấp đầy (Fill Rate %) và độ trễ trung bình theo từng tầng giá sàn eCPM. |
| `vw_category_engagement_olap` | View (OLAP) | `NEW_DESIGN` | Phân tích số lượng đồ chơi và thời lượng thư giãn trung bình theo từng danh mục cảm giác. |
| `vw_hourly_telemetry_cube` | View (OLAP) | `NEW_DESIGN` | Khối dữ liệu OLAP tổng hợp sự kiện và doanh thu theo khung giờ. |
| `vw_funnel_conversion_olap` | View (OLAP) | `NEW_DESIGN` | Phân tích phễu chuyển đổi từ khởi động -> đấu giá -> hiển thị quảng cáo -> doanh thu. |

---

## 2. Cấu trúc Chi tiết 7 Bảng Relational (DDL Contract)

### 2.1. Bảng `toy_categories`
- `category_id INTEGER PRIMARY KEY`
- `category_code TEXT NOT NULL UNIQUE` (`FIDGET`, `SLICING`, `SLIME`, `ZEN`, `MINI_2P`)
- `display_name_vi TEXT NOT NULL`
- `display_name_en TEXT NOT NULL`
- `icon_name TEXT NOT NULL`
- `sort_order INTEGER NOT NULL`

### 2.2. Bảng `relaxing_toys` (20 Đồ chơi & Mini-Games)
- `toy_id INTEGER PRIMARY KEY` (`1..20`)
- `toy_code TEXT NOT NULL UNIQUE` (`popit_rainbow_3d` .. `claw_machine_plush`)
- `title_vi TEXT NOT NULL`
- `title_en TEXT NOT NULL`
- `category_id INTEGER NOT NULL REFERENCES toy_categories(category_id)`
- `asset_pack_name TEXT NOT NULL DEFAULT 'nextai_pack_v1'`
- `physics_mode TEXT NOT NULL`
- `asmr_sound_bank TEXT NOT NULL`
- `haptic_supported INTEGER NOT NULL DEFAULT 1`
- `unlock_type TEXT NOT NULL` (`FREE`, `REWARDED_AD`, `VIP_OR_AD`)
- `reward_ads_required INTEGER NOT NULL DEFAULT 0`
- `is_featured INTEGER NOT NULL DEFAULT 0`
- `avg_session_sec REAL NOT NULL`

### 2.3. Bảng `ad_format_rules`
- `ad_format TEXT PRIMARY KEY` (`INTERSTITIAL`, `REWARDED`, `BANNER`, `APP_OPEN`, `MREC`, `IN_GAME_BILLBOARD`)
- `enabled INTEGER NOT NULL DEFAULT 1`
- `first_show_delay_sec INTEGER NOT NULL DEFAULT 0`
- `limit_unit TEXT` (`SECOND`, `MINUTE`, `HOUR`)
- `limit_amount INTEGER`
- `max_impressions INTEGER`
- `fallback_enabled INTEGER NOT NULL DEFAULT 0`

### 2.4. Bảng `nextai_ad_units`
- `ad_unit_id TEXT PRIMARY KEY`
- `google_test_ad_unit_id TEXT NOT NULL` (Google AdMob Official Test IDs)
- `ad_format TEXT NOT NULL REFERENCES ad_format_rules(ad_format)`
- `tier_type TEXT NOT NULL`
- `timeout_secs INTEGER NOT NULL`
- `target_ecpm_usd REAL NOT NULL`
- `in_holdout INTEGER NOT NULL DEFAULT 0`

### 2.5. Bảng `nextai_telemetry_events`
- `event_id TEXT PRIMARY KEY`
- `event_type TEXT NOT NULL`
- `app_id TEXT NOT NULL`
- `user_id TEXT NOT NULL`
- `session_id TEXT NOT NULL`
- `placement_tag TEXT`
- `ad_format TEXT`
- `cpm_floor_ad_unit_id TEXT REFERENCES nextai_ad_units(ad_unit_id)`
- `ad_source TEXT`
- `is_filled INTEGER`
- `unfilled_reason TEXT`
- `winning_bid_value REAL`
- `total_amount_usd REAL`
- `currency_code TEXT DEFAULT 'USD'`
- `latency_millis INTEGER`
- `event_time_epoch INTEGER NOT NULL`

### 2.6. Bảng `iap_orders` & `asset_packs`
- Lưu trữ đơn hàng xác thực IAP (`nextai.calm.remove_ads` `$2.99`, `nextai.calm.vip_all_toys` `$4.99`) và trạng thái gói tài nguyên động `nextai_pack_v1`.
