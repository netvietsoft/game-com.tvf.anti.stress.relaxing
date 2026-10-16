# DESIGN-0001: ĐẶC TẢ THIẾT KẾ GIAO DIỆN "CALM-FIRST" ĐÃ PHÊ DUYỆT (APPROVED DESIGN SPECIFICATION)
- **Design ID**: `DESIGN-0001`
- **Revision**: `v1.0.0`
- **Task ID**: `TASK-002`
- **Owner**: `Agent 11 - DESIGNER`
- **Status**: `APPROVED` (Frozen for Production Implementation by `Agent 3 - FRONTEND` & `Agent 2 - BACKEND`)
- **Target Platforms**:
  1. Android Native Jetpack Compose (`CONVERT/apps/android/`)
  2. Consolidated HTML5 Web Games Hub (`CONVERT/WebGames_Hub/index.html` & `CONVERT/apps/web/index.html`)
  3. NextAI Internal Web CMS (`CONVERT/Backend/` -> `/cms`)

---

## 1. Triết lý Thiết kế "Calm-First" (Calm-First Sensory UX)
1. **Nền Đêm Thiền Định (`Deep Zen Night #0F142C`)**: Bảo vệ mắt người chơi khi thư giãn ban đêm, làm nổi bật màu sắc xúc giác của 20 đồ chơi ASMR mà không gây chói.
2. **Phân loại theo 5 Nhóm Cảm giác ASMR (Mood & Sensory Filter)**:
   - `ALL` — Tất cả (20 Đồ chơi & Mini-Games)
   - `FIDGET` — Bấm Xúc Giác (Tactile & Fidget Toys)
   - `SLICING` — Cắt, Gọt & Nghiền ASMR (Slicing & Destruction)
   - `SLIME` — Slime & Mô Phỏng Chất Lỏng (Slime & Fluid Simulation)
   - `ZEN` — Nhạc Cụ Thiền & Âm Thanh Tự Nhiên (Musical & Sound Zen)
   - `MINI_2P` — Mini-Game Giải Trí Nhanh & 2 Người (Quick Casual & 2P)
3. **Nhịp Quảng cáo Êm dịu (*Calm Break 3-Second Pacing*)**:
   - Hiển thị trực quan thanh trạng thái **NextAI Dynamic Ad Pacing** (30s bảo vệ đầu phiên, 45s Cooldown, trần 20 quảng cáo/giờ) và hộp thoại báo trước 3 giây *"Calm Break Incoming..."* trước khi hiển thị Interstitial.
4. **Khung Quảng cáo Nội cảnh Không Xâm lấn (*NextAI Non-Intrusive Ambient Frame*)**:
   - Đặt gọn ở mép trên bàn chơi bằng Native Compose Card (trên Android) hoặc CSS Banner (trên Web), không bao giờ che khuất vùng chạm của đồ chơi và ẩn ngay lập tức khi bật chế độ VIP.

---

## 2. Bảng Token Màu Sắc Chuẩn Hóa (Approved Color Tokens)

| Token Name | Hex Value | Vai trò Sử dụng |
| :--- | :---: | :--- |
| `bg_deep_zen` | `#0F142C` | Nền chính toàn màn hình (Deep Night Calm Background) |
| `bg_surface_card` | `#1A2142` | Nền thẻ đồ chơi (Toy Card) và khung điều khiển |
| `bg_surface_elevated` | `#242D57` | Nền hộp thoại, thanh công cụ nổi và thẻ đang chọn |
| `primary_indigo` | `#6952F5` | Nút hành động chính (Primary CTA), tab đang kích hoạt |
| `secondary_teal` | `#00D2B8` | Nhãn trạng thái gói tài nguyên `nextai_pack_v1`, chỉ báo ASMR |
| `accent_amber` | `#FFCC00` | Huy hiệu VIP, ngôi sao yêu thích, điểm thưởng |
| `success_emerald` | `#24CA62` | Trạng thái Mở khóa (`FREE` / `UNLOCKED`), xác nhận thành công |
| `danger_coral` | `#FF4D6D` | Cảnh báo hoặc trạng thái khóa / va chạm |
| `text_primary` | `#F8FAFC` | Chữ tiêu đề và nội dung chính (Độ tương phản AAA > 14:1) |
| `text_secondary` | `#94A3B8` | Chữ phụ đề, nhãn cơ chế vật lý, thông số kỹ thuật |
| `toy_popit_pink` | `#FF5E97` | Hàng 1 cầu vồng Pop It & hạt hiệu ứng |
| `toy_popit_orange` | `#FF9F43` | Hàng 2 cầu vồng Pop It & hiệu ứng cắt |
| `toy_popit_yellow` | `#FECA57` | Hàng 3 cầu vồng Pop It & tia sáng |
| `toy_popit_green` | `#1DD1A1` | Hàng 4 cầu vồng Pop It & tre trúc Zen |
| `toy_popit_cyan` | `#48DBFB` | Hàng 5 cầu vồng Pop It & sóng nước |
| `toy_popit_purple` | `#9B59B6` | Hàng 6 cầu vồng Pop It & Slime ngân hà |

---

## 3. Đặc tả Bố cục 5 Khu vực Giao diện Cốt lõi

1. **Top App Bar & NextAI Status Header**:
   - Hiển thị thương hiệu **NextAI Calm & Relax**, huy hiệu trạng thái đồng bộ gói tài nguyên động `nextai_pack_v1 (100% Synced)`, nút bật/tắt nhanh **ASMR Audio**, **Haptic Vibration**, nút mở **AdTech & Device Profiler Inspector** và nút **VIP Pass / Remove Ads**.
2. **Sensory Filter Bar & Instant Search**:
   - Thanh cuộn ngang 6 chip lọc danh mục cảm giác + ô tìm kiếm nhanh theo tên tiếng Việt/tiếng Anh của 20 đồ chơi.
3. **20-Toy Interactive Grid Catalog**:
   - Lưới 2 cột trên điện thoại dọc (Portrait Mobile) và tự động mở rộng 3–4 cột trên màn hình lớn/Web.
   - Mỗi thẻ hiển thị biểu tượng đồ họa, tên song ngữ Việt/Anh, cơ chế vật lý (`Mesh_BlendShape_Raycast`, `Voxel_Cube_Fracture`...), mã ngân hàng âm thanh ASMR, trạng thái mở khóa (`FREE`, `REWARDED_AD`, `VIP_OR_AD`) và thời lượng thư giãn trung bình.
4. **Interactive Playable Stage (Sân khấu Tương tác 20 Đồ chơi & Mini-Games)**:
   - Khung Canvas tương tác đa điểm 60 FPS kết hợp thanh điều khiển **ASMR Pitch & Volume Mixer**, bộ đếm tương tác (Pop Count / Slice Progress / Score 2P), nút **Reset Stage** và khung **NextAI Ambient Billboard**.
5. **AdTech & Device Profiler Live Drawer + VIP Billing Sheet**:
   - Hiển thị trực tiếp thông số phần cứng từ `NextAiDeviceProfiler` (GPU Renderer có cache, RAM, Storage, Haptics), trạng thái thác nước giá sàn động (`NextAiDynamicAdEngine`) và hộp thoại mua gói `nextai.calm.remove_ads` (`$2.99`) / `nextai.calm.vip_all_toys` (`$4.99`).
