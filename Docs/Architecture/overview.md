# Docs/Architecture/overview.md — KIẾN TRÚC TỔNG THỂ HỆ SINH THÁI NEXTAI CALM & RELAX
**Dự án**: NextAI Calm & Relax: Mini Games & ASMR Toys (`com.nextai.technology.calmrelax`)  
**Người thiết kế**: Agent 1 — ARCHITECT  
**Phiên bản**: `1.0.0` (Workspace Standard V2.1.2)

---

## 1. Tầm nhìn Kiến trúc (Architectural Vision)
Hệ sinh thái **NextAI Calm & Relax** được tái cấu trúc toàn diện từ kiến trúc đóng gói phụ thuộc 26 SDK bên thứ ba sang kiến trúc **Full-Stack Tự chủ, Sạch 100% Thương hiệu & Hiệu năng Cao (60 FPS)** của **NextAI Technology (`com.nextai.technology.calmrelax`)**:
1. **Android Client (`apps/android/`)**: Viết hoàn toàn bằng **Kotlin 1.9.24 + Jetpack Compose (Material 3)**, khởi động nhanh `< 400ms`, tích hợp trực tiếp 20 đồ chơi & mini-games xả stress, bộ tổng hợp âm thanh PCM 16-bit thời gian thực (`NextAiAsmrAudioEngine`), bộ đo phần cứng có cache (`NextAiDeviceProfiler`) và bộ điều phối quảng cáo động dùng khóa Test chuẩn Google AdMob (`NextAiDynamicAdEngine`).
2. **Standalone Mini-Games Collection (`MiniGames_Collection/`)**: Tổ chức độc lập 20 module mini-game (`01_popit_rainbow_3d` .. `20_claw_machine_plush`) kèm manifest `catalog.json`.
3. **Consolidated HTML5 Web Games Hub (`WebGames_Hub/`)**: Cổng chơi trực tiếp cả 20 mini-games trên trình duyệt bằng HTML5 Canvas + Web Audio API Synthesizer.
4. **Internal Backend, CMS & Relational/OLAP Database (`Backend/`)**: Máy chủ **TypeScript + Node.js** tự động chọn cổng trống trong dải `1000..10000`, kết nối cơ sở dữ liệu **SQLite 3 (`nextai_calm_relax.db`)** gồm 7 bảng Relational và 4 Views phân tích OLAP, phục vụ đồng thời REST API, Web CMS (`/cms`) và Web Games (`/web-games`).

---

## 2. Sơ đồ Kiến trúc Hệ thống End-to-End

```mermaid
flowchart TD
    subgraph Client_Tier["Tầng Ứng dụng Người dùng (Android Kotlin & Web HTML5)"]
        AND["Android App (com.nextai.technology.calmrelax)\nKotlin 1.9.24 + Jetpack Compose 60 FPS"]
        WEB["Web Games Hub (WebGames_Hub/index.html)\nHTML5 Canvas + WebAudio Synthesizer"]
        COL["MiniGames_Collection/\n20 Standalone Game Modules + catalog.json"]
    end

    subgraph Android_Subsystems["Các Phân hệ Lõi Android (apps/android)"]
        PROF["NextAiDeviceProfiler\n(Cached EGL 1x1 GPU Probe + RAM/Storage)"]
        ASMR["NextAiAsmrAudioEngine + HapticEngine\n(20 Real-time PCM 44.1kHz Sound Banks)"]
        ADS["NextAiDynamicAdEngine\n(AdMob Test IDs + Sliding Window Rules + 3s Calm Break)"]
        BILL["NextAiBillingManager\n(nextai.calm.remove_ads & vip_all_toys)"]
        NET["NextAiBackendClient & TelemetryQueue\n(Cubic Backoff n^3 * 1000ms)"]
    end

    subgraph Backend_Tier["Tầng Máy chủ Nội bộ NextAI (Backend/ - Port 1000..10000)"]
        API["TypeScript + Node.js HTTP REST Server\n(/configs/v1, /ingest/v1, /api/v1/*)"]
        CMS["NextAI Web CMS (/cms)\n(Quản trị Đồ chơi, Luật AdRules, Báo cáo OLAP)"]
        PAD["Asset Pack Delivery Service\n(/api/v1/asset-packs/nextai_pack_v1)"]
    end

    subgraph Data_Tier["Tầng Lưu trữ Quan hệ & Phân tích (SQLite 3 OLTP + OLAP)"]
        OLTP["7 Bảng Relational\n(toy_categories, relaxing_toys, ad_format_rules,\nnextai_ad_units, nextai_telemetry_events, iap_orders, asset_packs)"]
        OLAP["4 Views Phân tích OLAP\n(vw_nextai_ad_revenue_olap, vw_category_engagement_olap,\nvw_hourly_telemetry_cube, vw_funnel_conversion_olap)"]
    end

    AND --> PROF
    AND --> ASMR
    AND --> ADS
    AND --> BILL
    AND --> NET
    COL -.->|"Đồng bộ 20 Game Specs"| AND
    COL -.->|"Đồng bộ 20 Game Specs"| WEB
    NET <-->|"HTTP JSON (adb reverse / LAN)"| API
    WEB <-->|"Fetch Config & Telemetry"| API
    CMS <-->|"Admin CRUD & OLAP Queries"| API
    API --> PAD
    API <--> OLTP
    OLTP --> OLAP
```

---

## 3. Phân bổ 20 Đồ chơi & Mini-Games theo 5 Nhóm Cảm giác (`nextai_pack_v1`)

| Nhóm Cảm giác | Mã Nhóm | Danh sách Đồ chơi & Mini-Games (20/20) |
| :--- | :---: | :--- |
| **1. Bấm Xúc Giác (Tactile & Fidget)** | `FIDGET` | `#01` Pop It Fidget 3D Cầu Vồng (`popit_rainbow_3d`)<br>`#05` Bóp Màng Xốp Nổ (`bubble_wrap_pop`)<br>`#07` Công Tắc Cơ Học Thư Giãn (`zen_mech_switch`)<br>`#09` Con Quay Fidget Neon (`fidget_spinner_neon`)<br>`#13` Móc Khóa Simple Dimple (`simple_dimple_keychain`)<br>`#18` Bóp Hạt Đậu Edamame (`bean_squeeze_toy`) |
| **2. Cắt, Gọt & Nghiền ASMR (Slicing & Crushing)** | `SLICING` | `#02` Cắt Xà Phòng ASMR (`soap_cutting_asmr`)<br>`#06` Cắt Cát Động Lực (`kinetic_sand_slice`)<br>`#08` Máy Ép Thủy Lực Nghiền Đồ (`hydraulic_press_3d`)<br>`#14` Máy Nghiền Tài Liệu & Đồ Vật (`shredder_machine_asmr`)<br>`#19` Đập Bóng Đèn Thủy Tinh (`glass_bulb_smash`) |
| **3. Slime & Mô Phỏng Chất Lỏng (Slime & Fluid)** | `SLIME` | `#03` Super Slime Ngân Hà (`super_slime_galaxy`)<br>`#10` Hồ Chất Lỏng Phản Quang (`magic_fluid_pond`) |
| **4. Nhạc Cụ Thiền & Âm Thanh Tự Nhiên (Musical & Sound Zen)** | `ZEN` | `#04` Đàn Kalimba & Chuông Xoay (`kalimba_zen_bowl`)<br>`#11` Đàn Gỗ & Ống Tre Nước (`bamboo_xylophone`)<br>`#17` Bàn Trộn Mưa & Sấm Thiền (`rain_thunder_soundboard`) |
| **5. Mini-Game Giải Trí Nhanh & 2 Người (Quick 2P)** | `MINI_2P` | `#12` Khám Răng Cá Sấu (`crocodile_dentist`)<br>`#15` Cờ Caro Gỗ 2 Người (`tic_tac_toe_wooden`)<br>`#16` Khúc Côn Cầu Trên Không (`air_hockey_glow`)<br>`#20` Máy Gắp Thú Bông 3D (`claw_machine_plush`) |
