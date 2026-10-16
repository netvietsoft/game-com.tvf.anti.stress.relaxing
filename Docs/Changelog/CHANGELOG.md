# Docs/Changelog/CHANGELOG.md — LỊCH SỬ PHÁT HÀNH SẢN PHẨM (PRODUCT CHANGELOG)
**Dự án**: NextAI Calm & Relax: Mini Games & ASMR Toys (`com.nextai.technology.calmrelax`)

---

## [v1.0.0-nextai] — 2026-10-16

### Added (Tính năng Mới & Tái dựng Toàn diện)
- **Android Native App (`apps/android/`)**: Xây dựng hoàn chỉnh ứng dụng bằng **Kotlin 1.9.24 + Jetpack Compose (Material 3)** mang package `com.nextai.technology.calmrelax` (`minSdk = 24`, `targetSdk = 36`, `compileSdk = 36`).
- **20 Đồ chơi & Mini-Games ASMR Tương tác 60 FPS**: Triển khai đầy đủ 20 đồ chơi thuộc 5 nhóm cảm giác (`FIDGET`, `SLICING`, `SLIME`, `ZEN`, `MINI_2P`):
  1. `popit_rainbow_3d` (Pop It Fidget 3D Cầu Vồng)
  2. `soap_cutting_asmr` (Cắt Xà Phòng ASMR)
  3. `super_slime_galaxy` (Super Slime Ngân Hà)
  4. `kalimba_zen_bowl` (Đàn Kalimba & Chuông Xoay 432Hz)
  5. `bubble_wrap_pop` (Bóp Màng Xốp Nổ)
  6. `kinetic_sand_slice` (Cắt Cát Động Lực)
  7. `zen_mech_switch` (Công Tắc Cơ Học Thư Giãn)
  8. `hydraulic_press_3d` (Máy Ép Thủy Lực Nghiền Đồ)
  9. `fidget_spinner_neon` (Con Quay Fidget Neon)
  10. `magic_fluid_pond` (Hồ Chất Lỏng Phản Quang)
  11. `bamboo_xylophone` (Đàn Gỗ & Ống Tre Nước)
  12. `crocodile_dentist` (Khám Răng Cá Sấu)
  13. `simple_dimple_keychain` (Móc Khóa Simple Dimple)
  14. `shredder_machine_asmr` (Máy Nghiền Tài Liệu & Đồ Vật)
  15. `tic_tac_toe_wooden` (Cờ Caro Gỗ 2 Người & Minimax AI)
  16. `air_hockey_glow` (Khúc Côn Cầu Trên Không 2P)
  17. `rain_thunder_soundboard` (Bàn Trộn Mưa & Sấm Thiền)
  18. `bean_squeeze_toy` (Bóp Hạt Đậu Edamame)
  19. `glass_bulb_smash` (Đập Bóng Đèn Thủy Tinh)
  20. `claw_machine_plush` (Máy Gắp Thú Bông 3D)
- **Engine Âm thanh ASMR Thời gian thực (`NextAiAsmrAudioEngine`)**: Tổng hợp trực tiếp 20 ngân hàng âm thanh PCM 16-bit `44,100 Hz` kèm biến thiên cao độ `0.94x - 1.08x` và xung rung Haptics (`ACQ-20261016-003`).
- **Hệ thống Điều phối Quảng cáo Giá sàn Động (`NextAiDynamicAdEngine`)**: Tích hợp 100% Google AdMob Official Test IDs, luật tần suất trượt đa cửa sổ (`SECOND`, `MINUTE`, `HOUR`), cơ chế `rewardedInterstitialFallbackEnabled` và thanh báo trước 3 giây *Calm Break* (`ACQ-20261016-002`).
- **Backend Nội bộ TypeScript + Node.js, SQLite OLTP/OLAP & Web CMS (`Backend/`)**: Tự động dò cổng trống `1000..10000`, khởi tạo 7 bảng Relational + 4 Views OLAP trong `nextai_calm_relax.db`, phục vụ REST API nội bộ và giao diện quản trị `/cms`.
- **Thư mục Tổng hợp 20 Game Riêng (`MiniGames_Collection/`)**: Đóng gói 20 thư mục mini-game độc lập kèm `catalog.json`.
- **Cổng Web Game HTML5 Tổng hợp (`WebGames_Hub/index.html`)**: Chơi trực tiếp cả 20 đồ chơi & mini-games trên trình duyệt bằng HTML5 Canvas + Web Audio API Synthesizer.

### Fixed & Hardened (Khắc phục Lỗi Bảo mật & Tối ưu Hiệu năng)
- **`ERR-20261016-001`**: Tắt HTTP Cleartext toàn cục (`cleartextTrafficPermitted="false"`), loại bỏ chứng chỉ Root CA tùy chỉnh và chỉ cho phép loopback `127.0.0.1` phục vụ `adb reverse`.
- **`ERR-20261016-002`**: Loại bỏ hoàn toàn backdoor ghi đè `userId` qua `android.os.SystemProperties` Reflection trên bản Production.
- **`ERR-20261016-003`**: Thay thế `WebView` quảng cáo nội cảnh dùng XOR yếu bằng thành phần Native Jetpack Compose `NextAiAmbientBillboard`, tiết kiệm ~95 MB RAM.
- **`ERR-20261016-004`**: Khóa chặt `AndroidManifest.xml` (chỉ xuất khẩu `.MainActivity`) và loại bỏ 21 `ContentProvider` khởi chạy ngầm, rút ngắn thời gian Cold Start trên Samsung Galaxy A50 xuống `~380ms`.
- **`ERR-20261016-005`**: Bổ sung bộ nhớ đệm 2 tầng (`@Volatile` + `SharedPreferences`) cho phép thăm dò GPU `EGL 1x1 Pbuffer` trong `NextAiDeviceProfiler` (`ACQ-20261016-001`).
