# LIBRARY.MD — DANH MỤC THƯ VIỆN ĐƯỢC PHÊ DUYỆT (APPROVED DEPENDENCY CATALOG)
**Dự án**: NextAI Calm & Relax: Mini Games & ASMR Toys (`com.nextai.technology.calmrelax`)  
**Chính sách**: Mọi Agent chỉ được sử dụng các thư viện trong danh sách này. Việc thêm thư viện ngoài danh mục bắt buộc phải qua kiểm định bảo mật, kích thước gói và lập ADR tại `Docs/ADR/`.

---

## 1. Tầng Android Native (`apps/android/`)

| Nhóm | Artifact / Thư viện | Phiên bản | Mục đích Sử dụng & Lý do Phê duyệt |
| :--- | :--- | :---: | :--- |
| **Language & Async** | `org.jetbrains.kotlin:kotlin-stdlib` | `1.9.24` | Ngôn ngữ cốt lõi cho toàn bộ ứng dụng Android. |
| **Coroutines** | `org.jetbrains.kotlinx:kotlinx-coroutines-android` | `1.8.1` | Quản lý bất đồng bộ cho luồng âm thanh ASMR PCM, hàng đợi sự kiện Telemetry và gọi REST API. |
| **Jetpack Core** | `androidx.core:core-ktx`<br>`androidx.lifecycle:lifecycle-runtime-ktx`<br>`androidx.lifecycle:lifecycle-viewmodel-compose`<br>`androidx.activity:activity-compose` | `1.13.1`<br>`2.8.2`<br>`2.8.2`<br>`1.9.0` | Quản lý vòng đời Activity, ViewModel StateFlow và tích hợp Jetpack Compose. |
| **Jetpack Compose UI** | `androidx.compose:compose-bom`<br>`androidx.compose.ui:ui`<br>`androidx.compose.ui:ui-graphics`<br>`androidx.compose.material3:material3`<br>`androidx.compose.material:material-icons-extended` | `2024.06.00` | Hệ thống hiển thị giao diện Calm-First, đồ họa 2D/3D Canvas Physics 60 FPS và hiệu ứng hạt (Particle Systems) cho 20 đồ chơi xả stress. |
| **Android Platform SDKs** | `android.media.AudioTrack`<br>`android.os.Vibrator` / `VibrationEffect`<br>`android.opengl.EGL14` / `GLES20` | Built-in SDK | Tổng hợp âm thanh ASMR PCM 16-bit thời gian thực, phản hồi xúc giác Haptics và thăm dò GPU có cache. |
| **Unit Testing** | `junit:junit` | `4.13.2` | Kiểm thử đơn vị cho thuật toán `NextAiDynamicAdEngine`, `EventsRepository` Cubic Backoff, vật lý 20 đồ chơi và bộ nhớ đệm thiết bị. |

---

## 2. Tầng Backend, CMS & Database (`Backend/`)

| Nhóm | Package / Thư viện | Phiên bản | Mục đích Sử dụng & Lý do Phê duyệt |
| :--- | :--- | :---: | :--- |
| **Runtime & Compiler** | `node`<br>`typescript`<br>`@types/node` | `>= 20.x`<br>`^5.4.5`<br>`^20.12.7` | Biên dịch và thực thi máy chủ REST API, Asset Pack Server, Web Games Hub và Web CMS với kiểu dữ liệu tĩnh chặt chẽ. |
| **Database Engine** | `sqlite3` / Native SQLite CLI Bridge | `5.x` / Built-in | Lưu trữ cơ sở dữ liệu quan hệ (OLTP) và 4 Views phân tích OLAP (`nextai_calm_relax.db`). |
| **HTTP & Port Scanner** | Node.js `http`, `net`, `fs`, `crypto`, `path` | Built-in | Dò cổng trống tự động trong dải `1000..10000`, định tuyến REST API không phụ thuộc framework nặng hay thư viện bị deprecated. |

---

## 3. Tầng Web Games Hub (`WebGames_Hub/` & `apps/web/`)

| Nhóm | Công nghệ | Phiên bản | Mục đích Sử dụng |
| :--- | :--- | :---: | :--- |
| **Rendering** | HTML5 `CanvasRenderingContext2D` | Chuẩn W3C | Dựng đồ họa tương tác và mô phỏng vật lý 60 FPS cho 20 đồ chơi & mini-games. |
| **Audio Synthesis** | W3C `AudioContext` / `OscillatorNode` / `BiquadFilterNode` | Chuẩn W3C | Tổng hợp âm thanh ASMR thời gian thực trực tiếp trên trình duyệt mà không cần tệp âm thanh rời. |

---

## 4. Danh mục Thư viện Bị Cấm Tuyệt Đối (Forbidden / Deprecated Libraries)
- **Cấm hoàn toàn** việc nhúng lại 26 SDK quảng cáo/theo dõi chồng chéo từ bản gốc (loại bỏ `37,042` class rác gây chậm Cold Start 4.5 giây).
- **Cấm** sử dụng `moment.js`, `request`, hoặc các thư viện HTTP/UI đã ngừng bảo trì.
- **Cấm** nhúng chứng chỉ Root CA tùy chỉnh (`*.crt`) hoặc cấu hình HTTP Cleartext toàn cục.
