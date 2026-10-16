# ADR-004: Bộ Tổng hợp Âm thanh ASMR Thời gian thực (`NextAiAsmrAudioEngine`) trên Android `AudioTrack` & WebAudio
- **Status**: `APPROVED`
- **Date**: 2026-10-16
- **Deciders**: Agent 1 (ARCHITECT), Agent 3 (FRONTEND)
- **Related Tasks**: `TASK-006`, `TASK-007`
- **Related Knowledge**: `ACQ-20261016-003`

---

## 1. Bối cảnh (Context)
Trong trò chơi thư giãn & xả stress, âm thanh xúc giác ASMR (tiếng bấm bong bóng silicone Pop It, tiếng dao cắt xà phòng giòn tan, tiếng nhào Slime, tiếng ngân của đàn Kalimba Ngũ cung và Chuông xoay Tây Tạng 432Hz, tiếng mưa rào & sấm thiền...) quyết định trực tiếp đến chất lượng trải nghiệm người dùng. Yêu cầu số 6 & 7 trong `VAN-HANH/Task.txt` đòi hỏi hoàn thiện đầy đủ 100% tài nguyên âm thanh, hiệu ứng cho toàn bộ 20 đồ chơi trên cả Android và Web HTML5.

---

## 2. Quyết định (Decision)
Thiết kế và triển khai **Engine Tổng hợp Âm thanh ASMR Toán học Thời gian thực (Procedural Real-Time DSP Audio Synthesizer)** đồng bộ trên cả 2 nền tảng:
1. **Trên Android (`NextAiAsmrAudioEngine.kt`)**:
   - Sử dụng `android.media.AudioTrack` ở chế độ luồng độ trễ thấp (`AudioTrack.MODE_STREAM`, tần số lấy mẫu `44,100 Hz`, định dạng `ENCODING_PCM_16BIT` Mono).
   - Tổng hợp trực tiếp 20 ngân hàng âm thanh (`nextai_popit_silicone.bank` .. `nextai_arcade_claw.bank`) bằng sóng cơ sở điều biến tần số (FM/AM), bộ lọc nhiễu hạt (Granular Noise Burst) và chuỗi họa âm cộng tính (Additive Harmonics).
2. **Trên Web Games Hub (`WebGames_Hub/index.html`)**:
   - Sử dụng W3C `AudioContext`, `OscillatorNode`, `GainNode` và `BiquadFilterNode` cùng bộ đệm nhiễu trắng/hồng để tái tạo chính xác 20 ngân hàng âm thanh tương ứng.
3. **Biến thiên Cao độ Tự nhiên (`0.94x – 1.08x`) & Đồng bộ Rung Xúc giác (`NextAiHapticEngine`)**:
   - Áp dụng hệ số biến thiên cao độ ngẫu nhiên $\alpha \in [0.94, 1.08]$ ở mỗi lần kích hoạt kết hợp xung rung `Vibrator` (`10ms – 45ms`).

---

## 3. Lý do Lựa chọn (Rationale)
1. **Không bao giờ thiếu hụt tài nguyên âm thanh (Zero Missing Audio Assets)**: Cả 20/20 đồ chơi đều phát âm thanh ASMR trung thực ngay lập tức mà không phụ thuộc vào việc tải tệp nhị phân `.bank` hàng chục MB từ bên ngoài.
2. **Phản hồi Tức thì theo Lực vuốt & Tốc độ chạm**: Âm thanh thay đổi linh hoạt theo tốc độ kéo dao cắt xà phòng, tốc độ quay Fidget Spinner hoặc nốt nhạc Kalimba mà người chơi gảy.
3. **Dung lượng Gọn nhẹ & Chạy Offline 100%**: Hoạt động hoàn hảo cả khi không có kết nối Internet trên thiết bị thật Samsung A50 và trên trình duyệt Web.

---

## 4. Hệ quả & Tác động (Consequences)
- Đạt 100% độ bao phủ âm thanh ASMR và hiệu ứng xúc giác cho toàn bộ 20 đồ chơi & mini-games.
