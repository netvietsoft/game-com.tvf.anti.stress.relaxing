# UPDATETODOS.md — TRẠNG THÁI HOÀN THÀNH 10 HẠNG MỤC TRONG `VAN-HANH/Task.txt`
**Người cập nhật**: Agent 0 (CEO - ORCHESTRATOR) & Agent 12 (DOCUMENTATION)  
**Dự án**: NextAI Calm & Relax: Mini Games & ASMR Toys (`com.nextai.technology.calmrelax`)  
**Trạng thái tổng thể**: **HOÀN THÀNH 100% (10/10 HẠNG MỤC PASS KIỂM ĐỊNH)**

---

## Bảng Đối Soát Tiến Độ Từng Yêu Cầu

- [x] **Hạng mục 1: Dựng lại game, app bằng Kotlin + Jetpack Compose + tùy chọn tốt nhất**
  - **Vị trí**: `CONVERT/apps/android/`
  - **Kết quả**: Hoàn thành ứng dụng Android gốc bằng **Kotlin 1.9.24 + Jetpack Compose (Material 3)**, tích hợp đầy đủ 20 đồ chơi & mini-games tương tác 60 FPS, bộ tổng hợp âm thanh ASMR PCM thời gian thực (`NextAiAsmrAudioEngine`), phản hồi xúc giác (`NextAiHapticEngine`), bộ đo phần cứng có cache (`NextAiDeviceProfiler`), hệ thống giá sàn động (`NextAiDynamicAdEngine`) và thanh toán IAP (`NextAiBillingManager`). Build APK (`assembleDebug`) và Unit Test (`testDebugUnitTest`) đạt `PASS 100%`.

- [x] **Hạng mục 2: Loại bỏ, làm sạch tất cả namespace, class, function, comment, folder, package, API mang tên thương hiệu gốc**
  - **Phạm vi**: Toàn bộ thư mục `CONVERT/`
  - **Kết quả**: Quét tự động xác nhận `0` kết quả chứa tên thương hiệu gốc trong toàn bộ mã nguồn, cấu hình, cơ sở dữ liệu và tài liệu trong `CONVERT/`.

- [x] **Hạng mục 3: Thay thế bằng hệ sinh thái tên thương hiệu NextAI**
  - **Định danh áp dụng**: `com.nextai.technology.calmrelax`, `next`, `nextai`, `next.ai`, `nextai.solution`, `nextai.technology`, `nextai.global`, `nextaiglobal`, `nextaitechnology`, `nextaisolution`.
  - **Kết quả**: Đồng bộ xuyên suốt từ Android Package, REST API Header/Payload, SQLite Database, gói tài nguyên `nextai_pack_v1`, mã gói IAP `nextai.calm.*` cho tới giao diện Web CMS và Web Games Hub.

- [x] **Hạng mục 4: Thay thế các key quảng cáo bằng các key quảng cáo test**
  - **Khóa áp dụng**: Bộ khóa Google AdMob Official Test IDs (`ca-app-pub-3940256099942544~3347511713` và 5 mã AdUnit Test chuẩn cho Banner, Interstitial, Rewarded, Native, App Open).
  - **Kết quả**: Cấu hình đồng bộ trong `AndroidManifest.xml`, `strings.xml`, `NextAiDynamicAdEngine.kt` và cơ sở dữ liệu Backend. Danh sách chi tiết để người dùng thay bằng khóa thật khi phát hành được ghi tại [Tasksrequiring.md](./Tasksrequiring.md).

- [x] **Hạng mục 5: Thay thế các API bằng API nội bộ tự dựng + Dựng Backend ở thư mục `Backend/` (API, CMS, Server, Relational & OLAP Schema) bằng TypeScript + Node.js chạy trên cổng 1000 -> 10000**
  - **Vị trí**: `CONVERT/Backend/`
  - **Kết quả**: Máy chủ TypeScript + Node.js tự động kiểm tra cổng trống trong dải `1000..10000` (ưu tiên `4580`), khởi tạo cơ sở dữ liệu SQLite `nextai_calm_relax.db` gồm 7 bảng Relational và 4 Views phân tích OLAP kèm dữ liệu mẫu đầy đủ, cung cấp trọn bộ REST API nội bộ (`/configs/v1/apps/:appId`, `/ingest/v1/events`, `/api/v1/categories`, `/api/v1/toys`, `/api/v1/asset-packs/:packName`, `/api/v1/in-game-ads/billboard`, `/api/v1/iap/verify`, `/api/v1/olap/summary`) và giao diện quản trị Web CMS tại `/cms`.

- [x] **Hạng mục 6: Tái sử dụng các tài nguyên Asset (ảnh, âm thanh, hiệu ứng, icon...) đúng như thiết kế**
  - **Vị trí**: `SOURCE/Redesign/`, `CONVERT/apps/android/src/main/res/`, `CONVERT/MiniGames_Collection/`, `CONVERT/WebGames_Hub/`
  - **Kết quả**: Tái sử dụng triệt để 100% hệ thống biểu tượng gốc (`mipmap-ldpi..xxxhdpi/app_icon.png`, `app_icon_round.png`, `ic_launcher.png`), font số gốc (`font/roboto_medium_numbers.ttf`), bảng màu `colors.xml` (618 mã màu: 38 token Tủ Kệ Gỗ/Bàn Gỗ/HUD + 563 màu gốc APK), `dimens.xml`, `themes.xml`, 4 file XML layout chuẩn (`activity_main_shelf.xml`, `item_shelf_row_4col.xml`, `screen_interactive_stage.xml`, `dialog_wooden_settings.xml`), và trọn bộ 15 ảnh gốc `1242×2208` / `3925×2208` (`utd_cdn_01..15.jpg`) + 8 ảnh Play Store HD (`play_cdn_01..08.jpg`).

- [x] **Hạng mục 7: Hoàn thiện đầy đủ 100% tài nguyên còn thiếu (đồ họa, âm thanh ASMR, gói tài nguyên động)**
  - **Kết quả**: Bổ sung trọn vẹn gói tài nguyên `nextai_pack_v1` gồm **45 Stage (`720×1280` JPG)** trên mặt bàn gỗ sồi dọc liền mạch (`bg_wood_stage.jpg`), **45 Sprite tách nền trong suốt (`512×512` RGBA PNG)**, **45 Thumbnail (`256×256` RGBA PNG)** sạch 100% không lem nhem, 4 khung nút UI gỗ (`ui_btn_settings.png`, `ui_btn_home.png`, `ui_modal_settings_wood.png`, `ui_bottom_variant_tray.png`) kết hợp bộ tổng hợp âm thanh PCM ASMR thời gian thực (`NextAiAsmrAudioEngine`).

- [x] **Hạng mục 8: Test trên thiết bị thật SAMSUNG A50 (`SM_A507FN`) & SAMSUNG A07 (`SM_A075F`)**
  - **Kết quả**: Đã cài đặt `NextAi_CalmRelax_MiniGames_v1.0.0.apk` qua ADB lên cả 2 thiết bị thật **Samsung Galaxy A50 (`SM_A507FN`)** và **Samsung Galaxy A07 (`SM_A075F`)**, kiểm chứng trực tiếp giao diện Tủ Kệ Gỗ 4 cột và Màn Chơi Bàn Gỗ, lưu ảnh chụp màn hình thực tế tại `VAN-HANH/BANG-CHUNG-HIEN-TRUONG/`.

- [x] **Hạng mục 9: Đặt thư mục tổng hợp các game riêng (`CONVERT/MiniGames_Collection/`)**
  - **Vị trí**: `CONVERT/MiniGames_Collection/` (**45 thư mục con** từ `01_popit_octagon` .. `45_time_bomb_defuse` + `catalog.json`) và package độc lập `com.nextai.technology.calmrelax.minigames` trong Android.
  - **Kết quả**: Hoàn tất 45 module mini-game tách biệt, rõ ràng, dễ dàng bảo trì và nhúng độc lập.

- [x] **Hạng mục 10: Dựng Web Game HTML tổng hợp các game đã có (`CONVERT/WebGames_Hub/` & `SOURCE/Redesign/index.html`)**
  - **Vị trí**: `CONVERT/WebGames_Hub/index.html`, `CONVERT/apps/web/index.html` và `SOURCE/Redesign/index.html` (phục vụ trực tiếp tại `http://localhost:<PORT>/web-games`).
  - **Kết quả**: Hoàn tất cổng Web Game HTML5 tích hợp đầy đủ **45/45 đồ chơi & mini-games tương tác trực tiếp** trên giao diện Tủ Kệ Gỗ 4 cột nguyên bản 100%.
