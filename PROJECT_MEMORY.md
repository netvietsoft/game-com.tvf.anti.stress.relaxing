# PROJECT_MEMORY.md — BỐI CẢNH VÀ BỘ NHỚ VẬN HÀNH HIỆN HÀNH
**Dự án**: NextAI Calm & Relax: Mini Games & ASMR Toys (`com.nextai.technology.calmrelax`)  
**Tiêu chuẩn**: Development Workspace Standard V2.1.2  
**Cập nhật lần cuối**: 2026-11-04

---

## 1. Bối cảnh Dự án Hiện hành (Active Operational Context)
- **Tên Sản phẩm**: NextAI Calm & Relax: Mini Games & ASMR Toys (tái dựng từ `com.tvf.anti.stress.relaxing.mini.games v0.3.1`)
- **Package Name Chuẩn hóa**: `com.nextai.technology.calmrelax`
- **Thương hiệu Hệ sinh thái**: `next`, `nextai`, `next.ai`, `nextai.solution`, `nextai.technology`, `nextai.global`, `nextaiglobal`, `nextaitechnology`, `nextaisolution`
- **Mã Gói Tài nguyên Động**: `nextai_pack_v1`
- **Mục tiêu Cốt lõi**:
  1. Tái dựng hoàn chỉnh **100% giao diện gốc (4-Column Wooden Bookcase Shelf & Seamless Vertical Oak Wood Stage)** với **45/45 Đồ chơi & Mini-Games xả stress ASMR** (`01_popit_octagon` .. `45_time_bomb_defuse`), tuyệt đối không thêm chi tiết tạp nham (không header giả, không chữ đè, không huy hiệu khóa).
  2. Chuẩn hóa **100% bộ tài nguyên Drop-in cho Designer** (`SOURCE/Redesign/` & `CONVERT/apps/android/src/main/res/`): 45 Stage (`720×1280` JPG), 45 Sprite tách nền trong suốt (`512×512` RGBA PNG), 45 Thumbnail (`256×256` RGBA PNG), 4 file XML layout chuẩn, `colors.xml` (618 mã màu), `dimens.xml`, `themes.xml`, `design_tokens.json` và `UI_Screen_Specs.md` để khi thiết kế mới chỉ cần chỉnh sửa và ốp vào là xong.
  3. Vận hành đồng bộ trên **Android Kotlin + Jetpack Compose (`CONVERT/apps/android/`)**, **Backend TypeScript + Node.js + SQLite Relational/OLAP (`CONVERT/Backend/`)**, **Thư mục 45 Game Riêng (`CONVERT/MiniGames_Collection/`)**, và **Cổng Web Game HTML5 (`CONVERT/WebGames_Hub/` & `SOURCE/Redesign/index.html`)**.

---

## 2. Bản đồ Thành phần Hệ thống & Tài nguyên Chuẩn 100%
1. **Android Application (`CONVERT/apps/android/` & `CONVERT/NextAi_CalmRelax_MiniGames_v1.0.0.apk`)**:
   - Sử dụng Kotlin `1.9.24` + Jetpack Compose + bộ tài nguyên Android XML chuẩn.
   - Đầy đủ **45/45 đồ chơi & mini-games** hiển thị trên **Tủ Kệ Gỗ 4 cột (12 tầng kệ gỗ cuộn dọc)** và **Màn Chơi Bàn Gỗ Sồi dọc liền mạch (`bg_wood_stage.jpg`)** kèm 2 nút HUD bằng gỗ góc trên (`ui_btn_settings.png`, `ui_btn_home.png`), khay chọn mẫu phía dưới (`ui_bottom_variant_tray.png`) và hộp thoại cài đặt bằng gỗ (`ui_modal_settings_wood.png`).
   - Engine âm thanh PCM thời gian thực `NextAiAsmrAudioEngine` và phản hồi xúc giác `NextAiHapticEngine`.
   - Hệ thống điều phối quảng cáo động `NextAiDynamicAdEngine` dùng 100% Google AdMob Official Test Keys, luật tần suất trượt đa cửa sổ và cảnh báo *Calm Break 3s*.
   - Đã khắc phục triệt để 6 nhóm lỗi bảo mật, hiệu năng & đồ họa (`ERR-20261016-001` .. `ERR-20261104-006`).
2. **Bộ Redesign Kit Chuẩn 100% cho Designer (`SOURCE/Redesign/` & `CONVERT/apps/android/src/main/res/`)**:
   - **XML Layouts (`layouts/` & `res/layout/`)**: `activity_main_shelf.xml`, `item_shelf_row_4col.xml`, `screen_interactive_stage.xml`, `dialog_wooden_settings.xml`.
   - **Values & Tokens (`values/`, `design_tokens.json`, `UI_Screen_Specs.md`)**:
     - `colors.xml`: 618 mã màu (38 token kệ gỗ/bàn gỗ/HUD/dialog chuẩn xác + 563 mã màu gốc decompile từ APK).
     - `dimens.xml` & `themes.xml`: Kích thước chuẩn theo lưới `360×640 dp` (`720×1280 px`) và theme Fullscreen Immersive.
   - **Assets Đầy Đủ 100% Không Lem Nhem**:
     - `assets/shelf/`: `bg_shelf_row_4col.jpg`, `shelf_part_1..3.jpg`, `shelf_hd_1..2.jpg`.
     - `assets/stages/`: `bg_wood_stage.jpg` (mặt bàn gỗ dọc không vết ghép ngang) + 45 `toy_stage_01..45.jpg` (`720×1280`).
     - `assets/sprites/`: 45 `toy_sprite_01..45.png` (`512×512` RGBA tách nền trong suốt kèm bóng đổ mềm).
     - `assets/thumbs/`: `bg_wood_plank.jpg` + 45 `thumb_01..45.png` (`256×256` RGBA).
     - `assets/ui/` & `drawable-nodpi/`: `ui_btn_settings.png`, `ui_btn_home.png`, `ui_modal_settings_wood.png`, `ui_bottom_variant_tray.png`.
     - `assets/cdn_assets/`: 15 ảnh gốc Uptodown độ phân giải tối đa `1242×2208` / `3925×2208` (`utd_cdn_01..15.jpg`), 8 ảnh Play Store HD (`play_cdn_01..08.jpg`), `play_feature_00.jpg` (`512×512`).
     - `mipmap-ldpi..xxxhdpi/` & `font/roboto_medium_numbers.ttf`: Bộ icon và font chữ gốc trích xuất nguyên bản từ APK.
3. **Internal Backend, CMS & Relational/OLAP DB (`CONVERT/Backend/`)**:
   - Viết bằng TypeScript + Node.js, tự động quét cổng trống `1000..10000` (ưu tiên `4580`).
   - Cơ sở dữ liệu SQLite `nextai_calm_relax.db` với 7 bảng Relational và 4 Views phân tích OLAP.
   - Phục vụ REST API nội bộ, giao diện quản trị `/cms` và cổng `/web-games`.
4. **Thư mục Tổng hợp 45 Game Riêng (`CONVERT/MiniGames_Collection/`)**:
   - Gồm 45 thư mục con từ `01_popit_octagon` đến `45_time_bomb_defuse` cùng tệp chỉ mục `catalog.json` (45 entries).
5. **Cổng Web Game HTML5 Tổng hợp (`CONVERT/WebGames_Hub/`, `CONVERT/apps/web/` & `SOURCE/Redesign/index.html`)**:
   - Ứng dụng Web HTML5 Canvas + Web Audio API Synthesizer tích hợp trọn vẹn **45/45 đồ chơi & mini-games** trên giao diện Tủ Kệ Gỗ 4 cột chuẩn bản gốc.

---

## 3. Thông tin Thiết bị Thật Kiểm thử (Real Device QA Context)
- **Thiết bị 1**: Samsung Galaxy A50 (`SM_A507FN`, Android 11, CPU Exynos 9610, GPU Mali-G72 MP3, ADB: `192.168.1.13:40857` / `adb-R58MA581ZZA-n4XnSK._adb-tls-connect._tcp`)
- **Thiết bị 2**: Samsung Galaxy A07 (`SM_A075F`, Android 14, ADB: `192.168.1.8:43375` / `adb-R83L80E1LXX-HyWueN._adb-tls-connect._tcp`)
- **Cơ chế nối mạng Backend**: `adb reverse tcp:<PORT> tcp:<PORT>` ánh xạ cổng máy chủ nội bộ sang `http://127.0.0.1:<PORT>` trên điện thoại.
- **Bằng chứng Hiện trường (`VAN-HANH/BANG-CHUNG-HIEN-TRUONG/`)**: `samsung_a07_authentic_shelf.png`, `samsung_a50_authentic_shelf_top.png`, `samsung_a50_authentic_stage_01.png`, `samsung_a50_authentic_stage_02.png`.
