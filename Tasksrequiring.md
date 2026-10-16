# Tasksrequiring.md — DANH MỤC CẤU HÌNH DEMO / TEST CẦN NGƯỜI DÙNG THAY THẾ KHI PHÁT HÀNH PRODUCTION
**Dự án**: NextAI Calm & Relax: Mini Games & ASMR Toys (`com.nextai.technology.calmrelax`)  
**Tiêu chuẩn**: Development Workspace Standard V2.1.2 (Mục 4 - Nhiệm vụ CEO/Orchestrator & Agent 12)

> [!IMPORTANT]
> Hiện tại toàn bộ hệ thống trong `CONVERT/` đã được điền sẵn **các mã khóa Quảng cáo Test chính thức của Google AdMob**, **khóa API nội bộ Demo của NextAI** và **cấu hình gói IAP mẫu** để đảm bảo biên dịch, chạy kiểm thử tự động và chạy trên thiết bị thật **Samsung Galaxy A50 (`SM_A507FN`)** an toàn 100% mà không vi phạm chính sách click ảo của mạng quảng cáo.  
> Khi đưa sản phẩm lên **Google Play Store Production**, Chủ tịch / Người vận hành chỉ cần thay thế các giá trị trong bảng dưới đây bằng thông tin tài khoản Production thực tế.

---

## 1. Bảng Tổng Hợp Các Khóa Quảng Cáo (Google AdMob Test IDs -> Production IDs)

| STT | Hạng mục Cấu hình | Giá trị Test/Demo Hiện tại (Đang cấu hình sẵn) | Vị trí File Cần Thay Thế Khi Lên Production | Giá trị Production Cần Điền |
| :---: | :--- | :--- | :--- | :--- |
| **1** | **AdMob Application ID** | `ca-app-pub-3940256099942544~3347511713` | - `apps/android/src/main/AndroidManifest.xml`<br>- `apps/android/src/main/res/values/strings.xml`<br>- `.env.example` (`ADMOB_APP_ID`) | Điền `ca-app-pub-XXXXXXXXXXXXXXXX~YYYYYYYYYY` từ tài khoản Google AdMob của NextAI. |
| **2** | **AdMob Banner AdUnit ID** | `ca-app-pub-3940256099942544/6300978111` | - `apps/android/src/main/res/values/strings.xml`<br>- `apps/android/src/main/java/com/nextai/technology/calmrelax/ads/NextAiDynamicAdEngine.kt`<br>- `Backend/schema/relational_and_olap_schema.sql` | Điền mã Banner AdUnit thật từ Google AdMob. |
| **3** | **AdMob Interstitial AdUnit IDs** *(High / Medium / Fallback Tiers)* | `ca-app-pub-3940256099942544/1033173712` | - `apps/android/src/main/res/values/strings.xml`<br>- `apps/android/src/main/java/com/nextai/technology/calmrelax/ads/NextAiDynamicAdEngine.kt`<br>- `Backend/schema/relational_and_olap_schema.sql` (`nextai_ad_units`) | Điền các mã Interstitial AdUnit tương ứng với từng mức giá sàn eCPM (`$18.50`, `$11.20`, `$6.80`, `$2.40`). |
| **4** | **AdMob Rewarded Video AdUnit IDs** *(Primary & Backfill)* | `ca-app-pub-3940256099942544/5224354917` | - `apps/android/src/main/res/values/strings.xml`<br>- `apps/android/src/main/java/com/nextai/technology/calmrelax/ads/NextAiDynamicAdEngine.kt`<br>- `Backend/schema/relational_and_olap_schema.sql` (`nextai_ad_units`) | Điền các mã Rewarded Video AdUnit thật để mở khóa các đồ chơi có nhãn `REWARDED_AD`. |
| **5** | **AdMob Native Advanced AdUnit ID** | `ca-app-pub-3940256099942544/2247696110` | - `apps/android/src/main/res/values/strings.xml`<br>- `.env.example` (`ADMOB_NATIVE_AD_UNIT_ID`) | Điền mã Native Advanced AdUnit thật. |
| **6** | **AdMob App Open AdUnit ID** | `ca-app-pub-3940256099942544/9257395921` | - `apps/android/src/main/res/values/strings.xml`<br>- `.env.example` (`ADMOB_APP_OPEN_AD_UNIT_ID`) | Điền mã App Open AdUnit thật. |

---

## 2. Cấu hình Máy chủ Backend Nội bộ & Khóa Xác thực API (NextAI Backend & Cloud Store)

| STT | Hạng mục Cấu hình | Giá trị Demo Hiện tại | Vị trí File Cần Thay Thế | Hướng dẫn Cấu hình Production |
| :---: | :--- | :--- | :--- | :--- |
| **1** | **NextAI Backend Base URL** | `http://127.0.0.1:4580` *(kết nối qua `adb reverse` trên cổng động `1000..10000`)* | - `apps/android/src/main/res/values/strings.xml` (`nextai_backend_base_url`)<br>- `apps/android/src/main/java/com/nextai/technology/calmrelax/network/NextAiBackendClient.kt` | Đổi thành tên miền HTTPS Production chính thức của hệ thống (ví dụ: `https://api.nextai.technology` hoặc `https://calm-api.nextai.global`). |
| **2** | **NextAI API Key (`X-API-KEY`)** | `nextai-demo-api-key-2026-calm-relax` | - `.env` / `.env.example` (`NEXTAI_API_KEY`)<br>- `apps/android/src/main/res/values/strings.xml` (`nextai_api_key`)<br>- `Backend/src/server.ts` | Sinh khóa bí mật ngẫu nhiên tối thiểu 256-bit cho môi trường Production và lưu qua biến môi trường máy chủ. |
| **3** | **NextAI Application Identifier** | `nextai-calm-relax-mini-games` | - `.env.example` (`NEXTAI_APP_ID`)<br>- `apps/android/src/main/res/values/strings.xml` | Giữ nguyên hoặc đồng bộ theo mã định danh ứng dụng trên hệ thống quản trị tập trung của NextAI Global. |
| **4** | **CDN / Object Storage URL (R2 / S3)** | Phục vụ trực tiếp từ máy chủ nội bộ qua `/api/v1/asset-packs/nextai_pack_v1` | - `Backend/src/server.ts` | Nếu triển khai phân phối gói tài nguyên lớn qua Cloudflare R2 hoặc AWS S3, cập nhật trường `downloadUrl` trả về trong `/api/v1/asset-packs/nextai_pack_v1`. |

---

## 3. Cấu hình Thanh toán Trong Ứng dụng (Google Play Billing v8.3.0 SKUs & Giá bán)

| STT | Mã Sản phẩm (Product ID / SKU) | Giá bán Demo Hiện tại | Loại Gói | Vị trí File Cấu hình | Hành động Cần Thực hiện trên Google Play Console |
| :---: | :--- | :---: | :--- | :--- | :--- |
| **1** | `nextai.calm.remove_ads` | **`$2.99` USD** | In-App Product (One-time Non-Consumable) | - `apps/android/src/main/java/com/nextai/technology/calmrelax/billing/NextAiBillingManager.kt`<br>- `Backend/src/server.ts` (`/api/v1/iap/verify`) | Tạo sản phẩm `nextai.calm.remove_ads` trong mục **Monetize -> Products -> In-app products** trên Google Play Console và cấu hình khóa RSA Public Key xác thực hóa đơn tại Backend. |
| **2** | `nextai.calm.vip_all_toys` | **`$4.99` USD** | In-App Product / VIP Pass (Mở khóa toàn bộ 20+ đồ chơi & gỡ quảng cáo) | - `apps/android/src/main/java/com/nextai/technology/calmrelax/billing/NextAiBillingManager.kt`<br>- `Backend/src/server.ts` (`/api/v1/iap/verify`) | Tạo sản phẩm `nextai.calm.vip_all_toys` trên Google Play Console và điều chỉnh bảng giá theo từng quốc gia (Tier 1 / Tier 2 / VN). |

---

## 4. Chứng chỉ Ký số Phát hành Ứng dụng (Android Release Keystore Signing)

| STT | Tham số | Giá trị Hiện tại (Debug Build) | Hướng dẫn Khi Đóng gói Bản Release (`assembleRelease` / `bundleRelease`) |
| :---: | :--- | :--- | :--- |
| **1** | **Package Name** | `com.nextai.technology.calmrelax` | Đã chuẩn hóa theo thương hiệu NextAI Technology. |
| **2** | **Release Keystore (`.jks`)** | Đang ký bằng Android Debug Keystore mặc định để cài trực tiếp qua ADB lên Samsung A50. | Tạo tệp `nextai-calm-release.jks` và khai báo các biến môi trường `NEXTAI_KEYSTORE_PATH`, `NEXTAI_KEYSTORE_PASSWORD`, `NEXTAI_KEY_ALIAS`, `NEXTAI_KEY_PASSWORD` trước khi tải AAB/APK lên Google Play Console. |
