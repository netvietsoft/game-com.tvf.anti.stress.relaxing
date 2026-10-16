# PROJECT_MEMORY.md — BỐI CẢNH VÀ BỘ NHỚ VẬN HÀNH HIỆN HÀNH
**Dự án**: NextAI Calm & Relax: Mini Games & ASMR Toys (`com.nextai.technology.calmrelax`)  
**Tiêu chuẩn**: Development Workspace Standard V2.1.2  
**Cập nhật lần cuối**: 2026-10-16

---

## 1. Bối cảnh Dự án Hiện hành (Active Operational Context)
- **Tên Sản phẩm**: NextAI Calm & Relax: Mini Games & ASMR Toys
- **Package Name Chuẩn hóa**: `com.nextai.technology.calmrelax`
- **Thương hiệu Hệ sinh thái**: `next`, `nextai`, `next.ai`, `nextai.solution`, `nextai.technology`, `nextai.global`, `nextaiglobal`, `nextaitechnology`, `nextaisolution`
- **Mã Gói Tài nguyên Động**: `nextai_pack_v1`
- **Mục tiêu Cốt lõi**: Tái dựng hoàn chỉnh 100% hệ sinh thái trò chơi xả stress & đồ chơi ASMR sang nền tảng **Android Kotlin + Jetpack Compose**, kết hợp **Backend TypeScript + Node.js + SQLite (Relational & OLAP)** tự chọn cổng trống trong dải `1000..10000`, **Thư mục Tổng hợp 20 Game Riêng (`MiniGames_Collection/`)**, và **Cổng Web Game HTML5 (`WebGames_Hub/`)**.

---

## 2. Bản đồ Thành phần Hệ thống trong `CONVERT/`
1. **Android Application (`CONVERT/apps/android/`)**:
   - Sử dụng Kotlin `1.9.24` + Jetpack Compose Material 3.
   - Đầy đủ 20 đồ chơi & mini-games thuộc 5 nhóm cảm giác (`FIDGET`, `SLICING`, `SLIME`, `ZEN`, `MINI_2P`).
   - Engine âm thanh PCM thời gian thực `NextAiAsmrAudioEngine` (20 ngân hàng âm thanh ASMR, độ biến thiên cao độ `0.94x - 1.08x`).
   - Hệ thống điều phối quảng cáo động `NextAiDynamicAdEngine` dùng 100% Google AdMob Official Test Keys, luật tần suất trượt đa cửa sổ và cảnh báo *Calm Break 3s*.
   - Đã khắc phục triệt để 5 lỗi bảo mật & hiệu năng (`ERR-20261016-001` .. `ERR-20261016-005`).
2. **Internal Backend, CMS & Relational/OLAP DB (`CONVERT/Backend/`)**:
   - Viết bằng TypeScript + Node.js, tự động quét cổng trống `1000..10000` (ưu tiên `4580`).
   - Cơ sở dữ liệu SQLite `nextai_calm_relax.db` với 7 bảng Relational và 4 Views phân tích OLAP.
   - Phục vụ REST API nội bộ, giao diện quản trị `/cms` và cổng `/web-games`.
3. **Thư mục Tổng hợp Các Game Riêng (`CONVERT/MiniGames_Collection/`)**:
   - Gồm 20 thư mục con từ `01_popit_rainbow_3d` đến `20_claw_machine_plush` cùng tệp chỉ mục `catalog.json`.
4. **Cổng Web Game HTML5 Tổng hợp (`CONVERT/WebGames_Hub/` & `CONVERT/apps/web/`)**:
   - Ứng dụng Web HTML5 Canvas + Web Audio API Synthesizer tích hợp trọn vẹn 20/20 đồ chơi & mini-games chơi trực tiếp trên trình duyệt.

---

## 3. Thông tin Thiết bị Thật Kiểm thử (Real Device QA Context)
- **Thiết bị**: Samsung Galaxy A50 (`SM_A507FN`, Android 11, CPU Exynos 9610, GPU Mali-G72 MP3)
- **Định danh ADB TLS**: `192.168.1.2:35977` / `adb-R58MA581ZZA-n4XnSK._adb-tls-connect._tcp`
- **Cơ chế nối mạng Backend**: `adb reverse tcp:<PORT> tcp:<PORT>` ánh xạ cổng máy chủ nội bộ sang `http://127.0.0.1:<PORT>` trên điện thoại.
