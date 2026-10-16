# NextAI Calm & Relax: Mini Games & ASMR Toys (`com.nextai.technology.calmrelax`)

## 1. Giới thiệu Dự án (Project Overview)
**NextAI Calm & Relax: Mini Games & ASMR Toys** là hệ sinh thái giải trí xả stress, mô phỏng vật lý xúc giác (Tactile Physics) và tổng hợp âm thanh ASMR thời gian thực thế hệ mới thuộc **NextAI Global / NextAI Technology (`nextai.technology`, `nextai.solution`, `nextai.global`)**.

Dự án được xây dựng tuân thủ nghiêm ngặt **Development Workspace Standard V2.1.2** (kết hợp `RECONSTRUCTION` + `PRODUCT` Profile, Design-Gated UI/UX Pipeline và Project Knowledge Learning Loop), bao gồm:
- **Ứng dụng Android Native (`apps/android/`)**: Viết bằng **Kotlin 1.9.24 + Jetpack Compose (Material 3)**, tích hợp engine vật lý 2D/3D Canvas tùy chỉnh 60 FPS, bộ tổng hợp âm thanh PCM đa luồng độ trễ thấp (`NextAiAsmrAudioEngine`), phản hồi xúc giác Haptics (`NextAiHapticEngine`), bộ đo phần cứng có bộ nhớ đệm (`NextAiDeviceProfiler`), hệ thống điều phối quảng cáo giá sàn động (`NextAiDynamicAdEngine` với Google AdMob Official Test Keys) và thanh toán Google Play Billing (`NextAiBillingManager`).
- **Kho 20 Đồ chơi & Mini-Games Độc lập (`MiniGames_Collection/`)**: Tổ chức thành 20 module riêng biệt thuộc 5 nhóm cảm giác (`FIDGET`, `SLICING`, `SLIME`, `ZEN`, `MINI_2P`) kèm manifest `catalog.json`.
- **Cổng Web Game HTML5 Tổng hợp (`WebGames_Hub/` & `apps/web/`)**: Chơi trực tiếp toàn bộ 20 đồ chơi & mini-games ngay trên trình duyệt bằng HTML5 Canvas + Web Audio API Synthesizer + Minimax/2P AI.
- **Hệ thống Backend Nội bộ, Web CMS & Relational/OLAP Database (`Backend/`)**: Xây dựng bằng **TypeScript + Node.js + SQLite3**, tự động kiểm tra và khởi chạy trên cổng trống trong dải `1000..10000`, cung cấp REST API cấu hình giá sàn động, hàng đợi sự kiện Telemetry/Revenue, phân phối gói tài nguyên `nextai_pack_v1`, Web CMS quản trị và 4 Views phân tích OLAP thời gian thực.

---

## 2. Tech Stack Chuẩn

| Tầng Kiến trúc | Công nghệ & Phiên bản | Chi tiết Triển khai |
| :--- | :--- | :--- |
| **Android Client** | Kotlin `1.9.24`, Jetpack Compose BOM `2024.06.00`, Material 3, Coroutines `1.8.1` | `minSdk = 24`, `targetSdk = 36`, `compileSdk = 36`, AGP `8.5.2`, Gradle `8.9`. |
| **Audio & Physics** | Android `AudioTrack` (`MODE_STREAM`, PCM 16-bit 44.1kHz), Compose 2D/3D Canvas | Tổng hợp âm thanh ASMR theo thời gian thực không phụ thuộc thư viện C++ đóng gói ngoài. |
| **Monetization & IAP** | Google AdMob Test IDs, `NextAiDynamicAdEngine`, Play Billing `nextai.calm.*` | Luật tần suất trượt đa cửa sổ (`SECOND`, `MINUTE`, `HOUR`), hộp thoại báo trước 3s *Calm Break*. |
| **Internal Backend & CMS** | Node.js `>= 20.x`, TypeScript `5.x`, Native HTTP/REST Router, Web CMS SPA | Tự động dò cổng trống `1000..10000`, hỗ trợ CORS, nén phản hồi, phục vụ `/cms` và `/web-games`. |
| **Database (OLTP + OLAP)** | SQLite 3 (`nextai_calm_relax.db`) | 7 bảng Relational + 4 Views OLAP phân tích eCPM, Fill Rate, Retention và Engagement theo danh mục. |
| **Web Games Hub** | HTML5 Canvas, CSS3 Calm-First Tokens, Web Audio API Synthesizer | Chạy độc lập hoặc nhúng qua Backend `/web-games`, đầy đủ 20/20 mini-games. |

---

## 3. Hướng dẫn Cài đặt & Khởi chạy (Setup & Run)

### 3.1. Khởi chạy Backend Nội bộ + Khởi tạo SQLite OLTP/OLAP Database (Cổng 1000 -> 10000)
```powershell
cd Backend
npm install
npm run init-db
npm run build
npm start
```
- Hệ thống tự động quét cổng trống trong dải `1000..10000` (mặc định ưu tiên `4580` nếu trống), ghi cổng đang hoạt động vào `Backend/.runtime_port` và khởi chạy:
  - **REST API Health & Info**: `http://localhost:<PORT>/health`
  - **NextAI Web CMS**: `http://localhost:<PORT>/cms`
  - **NextAI Web Games Hub**: `http://localhost:<PORT>/web-games`

### 3.2. Biên dịch & Kiểm thử Ứng dụng Android (`apps/android/`)
```powershell
.\gradlew.bat :apps:android:testDebugUnitTest
.\gradlew.bat :apps:android:assembleDebug
```
File APK đầu ra nằm tại: `apps/android/build/outputs/apk/debug/android-debug.apk`.

### 3.3. Triển khai & Kiểm thử trên Thiết bị Thật (Samsung Galaxy A50 - `SM_A507FN`)
```powershell
adb -s adb-R58MA581ZZA-n4XnSK._adb-tls-connect._tcp reverse tcp:4580 tcp:4580
adb -s adb-R58MA581ZZA-n4XnSK._adb-tls-connect._tcp install -r apps/android/build/outputs/apk/debug/android-debug.apk
adb -s adb-R58MA581ZZA-n4XnSK._adb-tls-connect._tcp shell am start -n com.nextai.technology.calmrelax/.MainActivity
```

---

## 4. Liên kết Tài liệu Chuẩn (Canonical Governance Links)
- **Hiến pháp Agent**: [AGENTS.md](./AGENTS.md)
- **Luật Kỹ thuật & Coding**: [Docs/rules.md](./Docs/rules.md)
- **Bộ nhớ Lỗi Bền vững**: [PROJECT_ERROR.md](./PROJECT_ERROR.md)
- **Kiến thức Chưng cất**: [ACQUIREMENTS.md](./ACQUIREMENTS.md)
- **Cấu trúc Thư mục**: [Docs/CAU_TRUC_THU_MUC.md](./Docs/CAU_TRUC_THU_MUC.md)
- **Kiến trúc Hệ thống**: [Docs/Architecture/overview.md](./Docs/Architecture/overview.md)
- **Hợp đồng OpenAPI 3.0**: [Docs/Contracts/openapi.yaml](./Docs/Contracts/openapi.yaml)
- **Thiết kế Cơ sở Dữ liệu**: [Docs/Contracts/database-schema.md](./Docs/Contracts/database-schema.md)
- **Hệ thống Thiết kế Calm-First**: [Docs/Design/DESIGN_SYSTEM.md](./Docs/Design/DESIGN_SYSTEM.md)
- **Báo cáo Tái dựng & Parity**: [Docs/Reconstruction/parity.md](./Docs/Reconstruction/parity.md)
- **Các Khóa Cần Thay Thế Khi Lên Production**: [Tasksrequiring.md](./Tasksrequiring.md)
