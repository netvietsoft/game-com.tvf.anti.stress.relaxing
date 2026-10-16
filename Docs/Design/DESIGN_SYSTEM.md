# Docs/Design/DESIGN_SYSTEM.md — HỆ THỐNG THIẾT KẾ "CALM-FIRST" (CANONICAL DESIGN SYSTEM)
**Dự án**: NextAI Calm & Relax: Mini Games & ASMR Toys (`com.nextai.technology.calmrelax`)  
**Người thiết kế**: Agent 11 — DESIGNER  
**Phiên bản**: `1.0.0` (Approved under `DESIGN-0001`)

---

## 1. Nguyên tắc Thương hiệu & Cảm giác (Brand & Sensory Principles)
1. **Calm-First Dark Aesthetics**: Sử dụng nền xanh đêm sâu (`#0F142C`) giảm mỏi mắt, kết hợp các thẻ bề mặt nổi (`#1A2142`, `#242D57`) tạo chiều sâu xúc giác 3D (Tactile Neumorphism).
2. **Instant Sensory Gratification**: Mọi thao tác chạm, nhấn giữ hoặc kéo vuốt trên 20 đồ chơi đều phải có phản hồi hình ảnh ngay trong khung hình tiếp theo (`< 16.6ms` ở 60 FPS), kèm âm thanh ASMR biến thiên cao độ (`0.94x – 1.08x`) và xung rung Haptics.
3. **Respectful Monetization (Không làm giật mình người chơi)**: Không bao giờ bật quảng cáo Interstitial bất ngờ giữa lúc người dùng đang tương tác; luôn tuân thủ `firstShowDelay = 30s`, `45s cooldown` và hiển thị thanh đếm ngược 3 giây *"Calm Break"*.

---

## 2. Hệ thống Token Màu Sắc (Color Tokens)

### 2.1. Bảng màu Nền & Thương hiệu NextAI
- `bg_deep_zen`: `#0F142C` (Background chính)
- `bg_surface_card`: `#1A2142` (Bề mặt thẻ đồ chơi)
- `bg_surface_elevated`: `#242D57` (Bề mặt nổi / Hộp thoại / Thanh công cụ)
- `primary_indigo`: `#6952F5` (Nút CTA chính, trạng thái chọn)
- `secondary_teal`: `#00D2B8` (Điểm nhấn ASMR, trạng thái đồng bộ `nextai_pack_v1`)
- `accent_amber`: `#FFCC00` (Huy hiệu VIP, ngôi sao đánh giá)
- `success_emerald`: `#24CA62` (Nhãn `FREE` / `UNLOCKED`)
- `danger_coral`: `#FF4D6D` (Cảnh báo / Va chạm)
- `text_primary`: `#F8FAFC` (Chữ chính, độ tương phản `> 14:1`)
- `text_secondary`: `#94A3B8` (Chữ phụ, thông số vật lý)

### 2.2. Bảng màu Xúc giác 6 Sắc Cầu Vồng (Tactile Toy Palette)
- `toy_popit_pink`: `#FF5E97`
- `toy_popit_orange`: `#FF9F43`
- `toy_popit_yellow`: `#FECA57`
- `toy_popit_green`: `#1DD1A1`
- `toy_popit_cyan`: `#48DBFB`
- `toy_popit_purple`: `#9B59B6`

---

## 3. Hệ thống Chữ, Khoảng cách & Bo góc (Typography, Spacing & Radius)
- **Font Family**:
  - Display & UI: `'Plus Jakarta Sans'`, `'Segoe UI'`, `Roboto`, `sans-serif`.
  - Thông số kỹ thuật & AdTech Telemetry: `'JetBrains Mono'`, `monospace`.
- **Thang kích thước chữ (Type Scale)**:
  - `Hero Title`: `22sp` / `1.65rem` (Bold `700`)
  - `Section Title`: `18sp` / `1.15rem` (SemiBold `600`)
  - `Card Title`: `15sp` / `0.95rem` (SemiBold `600`)
  - `Body`: `13.5sp` / `0.85rem` (Regular `400`)
  - `Badge / Caption`: `11sp` / `0.72rem` (Medium `500`)
- **Spacing & Corner Radius**:
  - Hệ lưới cơ sở `4dp` (`4dp`, `8dp`, `12dp`, `16dp`, `24dp`).
  - Bo góc thẻ đồ chơi (`Card Radius`): `16dp`; Bo góc nút bấm/chip (`Pill Radius`): `999dp`.

---

## 4. Thông số Phản hồi Xúc giác & Âm thanh (Tactile Haptics & ASMR Tokens)
- `pop_it_bubble`: Xung rung `18 ms`, biến thiên cao độ `[0.94, 1.08]`.
- `mechanical_switch`: Xung rung `25 ms`, tiếng lẫy cơ khí đanh gọn.
- `soap_slice_tick`: Xung rung `10 ms` mỗi hạt xà phòng/cát tách rời.
- `singing_bowl_strike`: Xung rung `45 ms`, tần số cơ sở `432 Hz` + họa âm ngân dài.

---

## 5. Các Mẫu Giao diện Bị Cấm (Forbidden UI Patterns)
- Cấm dùng nền trắng chói (`#FFFFFF`) cho màn hình chọn đồ chơi hoặc sân khấu thư giãn.
- Cấm đặt khung quảng cáo đè lên vùng điều khiển hoặc vùng vuốt của đồ chơi.
- Cấm dùng `WebView` ẩn chạy JavaScript để vẽ banner nội cảnh trong màn chơi Android.
