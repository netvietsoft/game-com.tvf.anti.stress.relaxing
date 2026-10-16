# Docs/Architecture/database.md — KIẾN TRÚC CƠ SỞ DỮ LIỆU QUAN HỆ (OLTP) & PHÂN TÍCH ĐA CHIỀU (OLAP)
**Dự án**: NextAI Calm & Relax: Mini Games & ASMR Toys (`com.nextai.technology.calmrelax`)  
**Vị trí**: `CONVERT/Backend/schema/relational_and_olap_schema.sql` & `CONVERT/Backend/data/nextai_calm_relax.db`

---

## 1. Tổng quan Thiết kế Hybrid OLTP + OLAP trên SQLite 3
Để đáp ứng yêu cầu tại Mục 5 của `VAN-HANH/Task.txt` (*"Dựng Backend ở thư mục Backend gồm API, cms, server, Relational & OLAP Schema... dùng dữ liệu mẫu"*), cơ sở dữ liệu `nextai_calm_relax.db` được thiết kế kết hợp hai tầng:
1. **Tầng Giao dịch Quan hệ (Relational OLTP — 7 Bảng)**:
   - Đảm bảo toàn vẹn tham chiếu (`PRAGMA foreign_keys = ON;`) cho danh mục 5 nhóm cảm giác (`toy_categories`), 20 đồ chơi xả stress (`relaxing_toys`), luật tần suất quảng cáo (`ad_format_rules`), danh sách thác nước giá sàn dùng Google AdMob Test IDs (`nextai_ad_units`), gói tài nguyên động (`asset_packs`), đơn hàng IAP (`iap_orders`) và luồng sự kiện (`nextai_telemetry_events`).
2. **Tầng Phân tích Đa chiều (Analytical OLAP — 4 Views)**:
   - Tổng hợp trực tiếp các chỉ số kinh doanh và hành vi người chơi theo thời gian thực để hiển thị trên **NextAI Web CMS (`/cms`)** và API `/api/v1/olap/summary`.

---

## 2. Sơ đồ Quan hệ Thực thể (ERD)

```mermaid
erDiagram
    TOY_CATEGORIES ||--o{ RELAXING_TOYS : "phân nhóm cảm giác"
    ASSET_PACKS ||--o{ RELAXING_TOYS : "cung cấp tài nguyên"
    AD_FORMAT_RULES ||--o{ NEXTAI_AD_UNITS : "quy định tần suất"
    NEXTAI_AD_UNITS ||--o{ NEXTAI_TELEMETRY_EVENTS : "ghi nhận đấu giá"
    RELAXING_TOYS ||--o{ NEXTAI_TELEMETRY_EVENTS : "phát sinh lượt chơi"

    TOY_CATEGORIES {
        int category_id PK
        string category_code UK
        string display_name_vi
        string display_name_en
        string icon_name
        int sort_order
    }

    RELAXING_TOYS {
        int toy_id PK
        string toy_code UK
        string title_vi
        string title_en
        int category_id FK
        string asset_pack_name FK
        string physics_mode
        string asmr_sound_bank
        int haptic_supported
        string unlock_type
        int reward_ads_required
        int is_featured
        float avg_session_sec
    }

    AD_FORMAT_RULES {
        string ad_format PK
        int enabled
        int first_show_delay_sec
        string limit_unit
        int limit_amount
        int max_impressions
        int fallback_enabled
    }

    NEXTAI_AD_UNITS {
        string ad_unit_id PK
        string google_test_ad_unit_id
        string ad_format FK
        string tier_type
        int timeout_secs
        float target_ecpm_usd
        int in_holdout
    }

    NEXTAI_TELEMETRY_EVENTS {
        string event_id PK
        string event_type
        string app_id
        string user_id
        string session_id
        string placement_tag
        string ad_format
        string cpm_floor_ad_unit_id FK
        string ad_source
        int is_filled
        string unfilled_reason
        float winning_bid_value
        float total_amount_usd
        string currency_code
        int latency_millis
        int event_time_epoch
    }

    IAP_ORDERS {
        string order_id PK
        string user_id
        string product_sku
        float amount_usd
        string currency_code
        string status
        int created_at_epoch
    }

    ASSET_PACKS {
        string pack_name PK
        string version_tag
        int total_toys
        string status
        int updated_at_epoch
    }
```

---

## 3. Đặc tả 4 Views Phân tích OLAP

1. **`vw_nextai_ad_revenue_olap`**:
   - Phân tích hiệu quả của từng tầng giá sàn eCPM (`NEXTAI_DYNAMIC_HIGH` `$18.50`, `NEXTAI_DYNAMIC_MEDIUM` `$11.20`, `FALLBACK_PRIMARY` `$6.80`, `FALLBACK_BACKFILL` `$2.40`): tính tổng số lượt gọi đấu giá, số lượt lấp đầy (`filled_count`), tỷ lệ lấp đầy (`fill_rate_pct`), tổng doanh thu (`total_revenue_usd`) và độ trễ trung bình (`avg_latency_ms`).
2. **`vw_category_engagement_olap`**:
   - Phân tích mức độ gắn kết của người chơi theo 5 nhóm cảm giác (`FIDGET`, `SLICING`, `SLIME`, `ZEN`, `MINI_2P`): tổng số đồ chơi, số đồ chơi miễn phí vs mở khóa bằng quảng cáo, và thời lượng phiên thư giãn trung bình (`avg_session_duration_sec`).
3. **`vw_hourly_telemetry_cube`**:
   - Khối dữ liệu (Data Cube) nhóm sự kiện theo khung giờ (`hour_bucket`), loại sự kiện (`event_type`) và định dạng quảng cáo (`ad_format`) để giám sát lưu lượng thời gian thực.
4. **`vw_funnel_conversion_olap`**:
   - Phân tích phễu chuyển đổi từ khởi tạo phiên (`sdkInitializeAttempt`) -> đấu giá giá sàn (`nextaiBidFloor`) -> ghi nhận doanh thu quảng cáo (`estimatedAdRevenue`) và mua gói VIP (`iap_orders`).
