# Docs/Reconstruction/overview.md — TỔNG QUAN QUY TRÌNH TÁI DỰNG SANG HỆ SINH THÁI NEXTAI
**Phiên bản Chuẩn**: Development Workspace Standard V2.1.2 (Mục 36–46)  
**Dự án**: NextAI Calm & Relax: Mini Games & ASMR Toys (`com.nextai.technology.calmrelax`)

---

## 1. Mục tiêu & Phạm vi Tái dựng (Reconstruction Scope)
Dự án thực hiện tái dựng toàn diện từ cấu trúc ứng dụng giải trí xả stress sang kiến trúc **Full-Stack Tự chủ của NextAI (`com.nextai.technology.calmrelax`)**, hoàn thành trọn vẹn 10 hạng mục trong `VAN-HANH/Task.txt`:
1. **Chuyển đổi Kiến trúc Client**: Từ gói Split APK phụ thuộc 26 SDK bên thứ ba sang ứng dụng **Android Native Kotlin 1.9.24 + Jetpack Compose (Material 3)** đóng gói độc lập, khởi động tức thì và tích hợp đầy đủ 20 đồ chơi & mini-games.
2. **Làm sạch & Chuẩn hóa Thương hiệu NextAI**: Loại bỏ 100% dấu vết thương hiệu gốc và thay thế đồng bộ bằng hệ sinh thái tên gọi **`next`, `nextai`, `next.ai`, `nextai.solution`, `nextai.technology`, `nextai.global`, `nextaiglobal`, `nextaitechnology`, `nextaisolution`**, mã gói tài nguyên **`nextai_pack_v1`** và gói IAP **`nextai.calm.*`**.
3. **Chuẩn hóa Khóa Quảng cáo Test**: Thay thế toàn bộ khóa quảng cáo thật bằng **Google AdMob Official Test IDs** và lập bảng hướng dẫn thay thế khi lên Production tại `Tasksrequiring.md`.
4. **Xây dựng Backend Nội bộ, Web CMS & Relational/OLAP DB**: Máy chủ **TypeScript + Node.js** tại `CONVERT/Backend/` tự động tìm cổng trống trong dải `1000..10000`, cung cấp REST API nội bộ, giao diện quản trị `/cms` và cơ sở dữ liệu SQLite `nextai_calm_relax.db` (7 bảng Relational + 4 Views OLAP).
5. **Tách Thư mục Game Riêng & Dựng Cổng Web Game HTML5**: Tổ chức 20 module mini-game độc lập tại `CONVERT/MiniGames_Collection/` và cổng chơi trực tiếp trên trình duyệt tại `CONVERT/WebGames_Hub/index.html`.

---

## 2. Bảng Ánh xạ Thành phần Nguồn sang Kiến trúc Đích (`CODE MAPPING`)

| Thành phần Chức năng | Trách nhiệm Quan sát được (`OBSERVED`) | Thành phần Đích trong `CONVERT/` | Loại Ánh xạ | Trạng thái |
| :--- | :--- | :--- | :---: | :---: |
| **Main Game Activity & Toy Stage** | Hiển thị danh mục đồ chơi theo nhóm cảm giác và sân khấu tương tác đa điểm 60 FPS | `apps/android/.../MainActivity.kt` & `minigames/*` | `rewrite` | `verified` |
| **Hardware & GPU Profiler** | Đo RAM/Storage (GB), kiểm tra Vibrator/Emulator/Root, thăm dò tên GPU qua `EGL 1x1 Pbuffer` | `apps/android/.../core/NextAiDeviceProfiler.kt` (Bổ sung Cache 2 tầng `ACQ-20261016-001`) | `adapt` | `verified` |
| **ASMR Multi-Track Audio Engine** | Phát 20 ngân hàng âm thanh ASMR độ trễ thấp kèm biến thiên cao độ `0.94x - 1.08x` | `apps/android/.../audio/NextAiAsmrAudioEngine.kt` & WebAudio Synthesizer (`ACQ-20261016-003`) | `rewrite` | `verified` |
| **Dynamic eCPM Floor & Sliding-Window AdRules** | Truy vấn thác nước giá sàn động, kiểm tra `firstShowDelay (30s)` và cửa sổ trượt `SECOND`/`MINUTE`/`HOUR` | `apps/android/.../ads/NextAiDynamicAdEngine.kt` (Dùng Google AdMob Test IDs + 3s Calm Break `ACQ-20261016-002`) | `adapt` | `verified` |
| **Telemetry Batching & Cubic Backoff Queue** | Gom lô sự kiện (ngưỡng 100/1000, chu kỳ 60s) và thử lại theo hàm bậc ba $n^3 \times 1000\text{ ms}$ | `apps/android/.../network/NextAiBackendClient.kt` (`ACQ-20261016-004`) | `adapt` | `verified` |
| **In-Game Ambient Billboard** | Hiển thị bảng thông điệp/quảng cáo ngay phía trên bàn chơi kèm kiểm tra IAB TCF v2.2 | Native Jetpack Compose Card & REST API `/api/v1/in-game-ads/billboard` (Khắc phục lỗi `ERR-20261016-003`) | `replace` | `verified` |
| **Play Billing IAP & Asset Pack Delivery** | Mua gói gỡ quảng cáo / mở khóa toàn bộ đồ chơi và đồng bộ gói tài nguyên động | `NextAiBillingManager.kt` (`nextai.calm.*`) & `/api/v1/asset-packs/nextai_pack_v1` | `adapt` | `verified` |
| **Remote Config, Event Ingestion & Analytics Server** | Phục vụ cấu hình giá sàn, luật tần suất, nhận sự kiện doanh thu và phân tích OLAP | `Backend/src/server.ts`, `Backend/src/cms_html.ts` & `Backend/schema/relational_and_olap_schema.sql` | `rewrite` | `verified` |
