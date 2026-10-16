# Docs/Architecture/frontend.md — KIẾN TRÚC ANDROID KOTLIN + JETPACK COMPOSE & WEB GAMES HUB
**Dự án**: NextAI Calm & Relax: Mini Games & ASMR Toys (`com.nextai.technology.calmrelax`)  
**Vị trí**: `CONVERT/apps/android/`, `CONVERT/MiniGames_Collection/`, `CONVERT/WebGames_Hub/`

---

## 1. Kiến trúc Ứng dụng Android (`CONVERT/apps/android/`)
Ứng dụng Android được tái dựng hoàn toàn bằng **Kotlin 1.9.24 + Jetpack Compose (Material 3)** theo mô hình **Unidirectional Data Flow (UDF)** và **60 FPS Custom Canvas Physics**:

### 1.1. Các Phân hệ Cốt lõi (Core Packages)
1. **`com.nextai.technology.calmrelax.MainActivity`**:
   - Khởi tạo giao diện Calm-First, kết nối đồng bộ bất đồng bộ với `NextAiBackendClient` (tự động đọc cấu hình giá sàn động và danh mục đồ chơi từ Backend nội bộ qua `adb reverse`, đồng thời có dữ liệu offline đầy đủ 100% khi không có mạng).
   - Điều phối chuyển cảnh mượt mà giữa **Màn hình Kệ Đồ Chơi (Toy Shelf Catalog)**, **Sân Khấu Chơi Tương Tác 20 Đồ Chơi (Interactive Playable Stage)**, **Ngăn Kéo Chẩn Đoán AdTech & Phần Cứng (Live Inspector Drawer)** và **Hộp Thoại Nâng Cấp VIP (Billing Sheet)**.
2. **`com.nextai.technology.calmrelax.core.NextAiDeviceProfiler`**:
   - Đo tổng dung lượng RAM (GB), dung lượng bộ nhớ trống (GB), trạng thái bộ rung xúc giác (`Vibrator`), kiểm tra thiết bị thật/máy ảo và thăm dò tên GPU (`GL_RENDERER`) qua ngữ cảnh `EGL 1x1 Pbuffer` có **bộ nhớ đệm 2 tầng (`@Volatile` + `SharedPreferences`)** (`ACQ-20261016-001`).
   - Tự động tính toán mức chất lượng đồ họa (`QualityTier`: `ULTRA_60FPS`, `BALANCED_60FPS`, `BATTERY_SAVER`) để điều chỉnh mật độ hạt (Particles) phù hợp với phần cứng (ví dụ: GPU `Mali-G72 MP3` trên Samsung Galaxy A50).
3. **`com.nextai.technology.calmrelax.audio.NextAiAsmrAudioEngine`**:
   - Bộ tổng hợp âm thanh số thời gian thực (Procedural DSP PCM 16-bit `44,100 Hz` trên `AudioTrack` `MODE_STREAM`) cung cấp **20 ngân hàng âm thanh ASMR chuyên biệt** kèm biến thiên cao độ ngẫu nhiên `0.94x – 1.08x` (`ACQ-20261016-003`) và đồng bộ xung rung Haptics (`10ms – 45ms`).
4. **`com.nextai.technology.calmrelax.minigames.*`**:
   - Cài đặt đầy đủ cơ chế tương tác vật lý, va chạm đa điểm, biến dạng lưới, cắt hạt, nhạc cụ ngũ cung và AI 2 người chơi cho toàn bộ **20/20 đồ chơi & mini-games**.

---

## 2. Cơ chế Vật lý & Tương tác của 20 Đồ chơi ASMR (`apps/android/` & `WebGames_Hub/`)

| Mã Số & Tên Đồ Chơi | Cơ chế Vật lý & Tương tác Thực thi (Android Compose Canvas & HTML5 Canvas) |
| :--- | :--- |
| **01. `popit_rainbow_3d`** | Lưới 6x6 (36 bong bóng silicone 6 màu cầu vồng). Hỗ trợ nhấn đơn và vuốt trượt liên hoàn (Swipe-to-Pop). Khi bấm hết 36 nút tự động xoay lật mặt bàn 3D kèm hiệu ứng pháo giấy và âm thanh *pop* trầm ấm. |
| **02. `soap_cutting_asmr`** | Khối xà phòng 3D chia lưới hạt (Voxel Grid). Kéo dao cắt ngang làm từng lớp viên xà phòng văng ra theo trọng lực $g = 9.8\text{ m/s}^2$ kèm âm thanh *crunch* giòn tan. |
| **03. `super_slime_galaxy`** | Bề mặt chất dẻo đàn hồi đa điểm chạm. Ngón tay kéo tới đâu tạo vết lõm đàn hồi, sóng lan tỏa và hạt kim tuyến ngân hà lấp lánh tới đó. |
| **04. `kalimba_zen_bowl`** | 8 phím đàn Kalimba chuẩn âm giai Ngũ cung C Major (`C4..E5`) có hiệu ứng rung thanh kim loại + 1 Chuông xoay Tây Tạng `432 Hz` tạo sóng âm đồng tâm ngân dài. |
| **05. `bubble_wrap_pop`** | Tấm màng xốp hơi 48 túi khí trong suốt. Bấm nổ từng túi hoặc vuốt nhanh làm xẹp túi khí kèm tiếng nổ *snap* đanh gọn. |
| **06. `kinetic_sand_slice`** | Khối cát động lực mịn. Vuốt dao cắt tách khối cát thành hai nửa trượt mềm mại với hàng trăm hạt cát rơi nhẹ. |
| **07. `zen_mech_switch`** | Bảng 6 công tắc cơ học và nút bấm xúc giác (Tactile Toggle, Rocker Switch, Rotary Dial) với hiệu ứng lật góc nghiêng, đèn báo LED và tiếng *click* cơ khí. |
| **08. `hydraulic_press_3d`** | Trục ép thủy lực hạng nặng hạ xuống theo lực nhấn giữ của người chơi, làm biến dạng dẹp và nổ tung các vật thể (vịt cao su, quả bóng, khối tinh thể). |
| **09. `fidget_spinner_neon`** | Con quay 3 cánh phát sáng Neon. Vuốt tạo mô-men xoắn góc ($\omega$), tính vận tốc vòng quay (RPM), ma sát giảm dần và hiệu ứng lưu ảnh quang học (Motion Blur Trail). |
| **10. `magic_fluid_pond`** | Hồ nước phản quang tương tác sóng 2D và đàn cá Koi bơi lội; chạm vào mặt nước tạo các vòng sóng giao thoa lan rộng. |
| **11. `bamboo_xylophone`** | Đàn T'rưng/Xylophone 7 thanh tre kết hợp ống tre gõ nước Nhật Bản (*Shishi-Odoshi*) tự động tích nước và gõ nhịp thiền định. |
| **12. `crocodile_dentist`** | Hàm răng cá sấu 12 chiếc với 1 chiếc răng đau được chọn ngẫu nhiên mỗi ván ($\text{index} \in [0, 11]$). Bấm trúng răng đau cá sấu sẽ sập hàm kèm rung mạnh. |
| **13. `simple_dimple_keychain`** | Móc khóa 3 nút cao su lớn hai màu đối lập, độ nảy màng kép (Dual-Membrane Flip) nhanh và âm trầm sâu. |
| **14. `shredder_machine_asmr`** | Hai trục răng cưa ngược chiều cuốn các tấm thẻ/vật phẩm xuống và cắt thành hàng chục dải nhỏ rơi xuống khay. |
| **15. `tic_tac_toe_wooden`** | Bàn cờ Caro gỗ 3x3 hỗ trợ cả chế độ 2 Người chơi trên cùng màn hình và đấu với **Minimax AI**. |
| **16. `air_hockey_glow`** | Bàn khúc côn cầu phát sáng Neon với vật lý va chạm đàn hồi 2D giữa tay cầm (Mallet), đĩa trượt (Puck) và khung thành. |
| **17. `rain_thunder_soundboard`** | Bàn trộn âm thanh ngủ & thiền định 4 kênh độc lập (Mưa rơi, Sấm xa, Gió rừng, Chuông gió) kèm hiệu ứng hạt mưa rơi trên màn hình. |
| **18. `bean_squeeze_toy`** | Vỏ đậu Edamame đàn hồi; mỗi lần bóp nhẹ làm hạt đậu khuôn mặt ngộ nghĩnh nhô ra theo lực lò xo (`SpringJoint`). |
| **19. `glass_bulb_smash`** | Bóng đèn thủy tinh nhiều màu sắc; chạm để phóng tia sét và làm vỡ tung thành các mảnh đa giác Voronoi bay theo quán tính. |
| **20. `claw_machine_plush`** | Máy gắp thú bông 3D với cần điều khiển ngang và nút thả ngoạm cơ học có tính toán góc kẹp vật lý để gắp thú bông vào hộp quà. |

---

## 3. Thư mục Tổng hợp Game Riêng (`MiniGames_Collection/`) & Web Games Hub (`WebGames_Hub/`)
- **`CONVERT/MiniGames_Collection/`**: Chứa 20 thư mục con từ `01_popit_rainbow_3d` đến `20_claw_machine_plush`, mỗi thư mục có tệp cấu hình, đặc tả vật lý và mô-đun độc lập, quản lý tập trung qua `MiniGames_Collection/catalog.json`.
- **`CONVERT/WebGames_Hub/index.html`** (đồng bộ tại `CONVERT/apps/web/index.html`): Tích hợp đầy đủ 20/20 đồ chơi & mini-games trong một ứng dụng HTML5 duy nhất, sử dụng Web Audio API để tái tạo 100% âm thanh ASMR ngay trên trình duyệt mà không cần cài đặt plugin ngoài.
