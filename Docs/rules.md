# Docs/rules.md — LUẬT KỸ THUẬT VÀ CODING STANDARDS CHO TOÀN DỰ ÁN
**Phiên bản Chuẩn**: Development Workspace Standard V2.1.2  
**Dự án**: NextAI Calm & Relax: Mini Games & ASMR Toys (`com.nextai.technology.calmrelax`)

---

## 1. Framework & Ngôn ngữ Sử dụng (Approved Tech Stack)
- **Android Client (`apps/android/`)**:
  - Ngôn ngữ: **Kotlin `1.9.24`** (`jvmTarget = "17"`).
  - Giao diện & Đồ họa: **Jetpack Compose BOM `2024.06.00`** + **Material 3** + Custom 2D/3D Canvas Physics Engine (60 FPS).
  - Âm thanh & Xúc giác: Android Native `AudioTrack` (`MODE_STREAM`, PCM 16-bit `44,100 Hz`) + `Vibrator` / `VibrationEffect`.
  - Android SDK: `minSdk = 24`, `targetSdk = 36`, `compileSdk = 36`.
- **Internal Backend & Web CMS (`Backend/`)**:
  - Ngôn ngữ & Runtime: **TypeScript `5.x`** trên **Node.js `>= 20.x`**.
  - Cổng mạng (Dynamic Port Allocation): Tự động kiểm tra và chạy trên cổng trống trong dải **`1000` -> `10000`** (ưu tiên `4580`).
- **Database (`Backend/data/nextai_calm_relax.db`)**:
  - **SQLite 3** kết hợp 7 bảng Relational (OLTP) và 4 Views phân tích OLAP.
- **Web Games Hub (`WebGames_Hub/` & `apps/web/`)**:
  - **HTML5 Canvas + CSS3 Calm-First Tokens + Web Audio API Synthesizer** (20/20 đồ chơi & mini-games tương tác trực tiếp).

---

## 2. Quy chuẩn Đặt tên & Thương hiệu (Naming & Branding Conventions)
1. **Hệ sinh thái Thương hiệu NextAI**:
   - Package Android: `com.nextai.technology.calmrelax`
   - Các định danh hợp lệ: `next`, `nextai`, `next.ai`, `nextai.solution`, `nextai.technology`, `nextai.global`, `nextaiglobal`, `nextaitechnology`, `nextaisolution`.
   - Mã gói tài nguyên động: `nextai_pack_v1`.
   - **Cấm tuyệt đối**: Không sử dụng bất kỳ tên thương hiệu, package, class, biến, comment hay endpoint nào của bản gốc trong `CONVERT/`.
2. **Quy tắc Đặt tên Mã nguồn**:
   - Tên biến, hàm, thuộc tính: `camelCase` (ví dụ: `canShowAd`, `computeCubicBackoffMillis`, `playAsmrTrigger`).
   - Tên Class, Object, Interface, Composable UI: `PascalCase` (ví dụ: `NextAiDynamicAdEngine`, `NextAiAsmrAudioEngine`, `NextAiDeviceProfiler`).
   - Tên hằng số: `UPPER_SNAKE_CASE` (ví dụ: `ADMOB_TEST_APP_ID`, `MAX_QUEUE_SIZE`).
   - Tên bảng/cột SQLite: `snake_case` (ví dụ: `toy_categories`, `relaxing_toys`, `nextai_ad_units`, `nextai_telemetry_events`).

---

## 3. Quy chuẩn API, Database, Logging & Error Handling
1. **API Convention**:
   - Tuân thủ 100% hợp đồng tại [Docs/Contracts/openapi.yaml](../Docs/Contracts/openapi.yaml).
   - Mọi phản hồi JSON đều dùng UTF-8, có kiểm tra đầu vào chặt chẽ và trả mã trạng thái HTTP chuẩn (`200`, `201`, `400`, `401`, `404`, `500`).
2. **Database Convention**:
   - Bật `PRAGMA foreign_keys = ON;`.
   - Mọi thay đổi bảng hoặc View OLAP phải cập nhật trong `Backend/schema/relational_and_olap_schema.sql` và [Docs/Contracts/database-schema.md](../Docs/Contracts/database-schema.md).
3. **Logging & Security Convention**:
   - Không ghi khóa bí mật, token thực hoặc dữ liệu nhạy cảm ra log.
   - Bắt buộc dùng **Google AdMob Official Test IDs** trong toàn bộ mã nguồn phát triển/kiểm thử; liệt kê các khóa cần thay khi lên Production tại `Tasksrequiring.md`.
   - Cấm bật `cleartextTrafficPermitted="true"` ở cấp độ toàn cục (`base-config`); chỉ mở ngoại lệ `domain-config` cho `127.0.0.1` / `localhost` để phục vụ `adb reverse`.

---

## 4. Quy trình Xử lý Lỗi, Kiểm thử & Commit
1. **Tra cứu Bộ nhớ Lỗi**:
   - Khi gặp lỗi, Agent **BẮT BUỘC** tìm trong [PROJECT_ERROR.md](../PROJECT_ERROR.md) và [ACQUIREMENTS.md](../ACQUIREMENTS.md) trước để không lặp lại vết xe đổ.
   - Khi giải quyết xong lỗi có giá trị tái sử dụng, bắt buộc cập nhật `PROJECT_ERROR.md` và chưng cất nguyên tắc vào `ACQUIREMENTS.md`.
   - Nếu quá `5` chu kỳ sửa lỗi (`max_fix_cycles = 5`) chưa thành công, dừng lại và báo cáo `[NEED_HUMAN_INTERVENTION]`.
2. **Luật Kiểm thử**:
   - Tuyệt đối không sửa bài test chỉ để làm xanh kết quả.
   - Không báo cáo hoàn thành khống; mọi tính năng phải được kiểm chứng bằng Unit Test, Backend Test và chạy thực tế trên thiết bị **Samsung Galaxy A50 (`SM_A507FN`)**.
3. **Định dạng Commit**:
   - `[TASK-ID][agent-name] type(scope): subject` (ví dụ: `[TASK-006][frontend-agent] feat(android): implement 20 interactive ASMR toys`).
