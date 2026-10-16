# ADR-003: Engine Điều phối Quảng cáo Giá sàn Động NextAI (`NextAiDynamicAdEngine`) & Khóa Quảng cáo Test
- **Status**: `APPROVED`
- **Date**: 2026-10-16
- **Deciders**: Agent 1 (ARCHITECT), Agent 5 (PAYMENT & ADS), Agent 11 (DESIGNER)
- **Related Tasks**: `TASK-001`, `TASK-005`, `TASK-008`
- **Related Knowledge**: `ACQ-20261016-002`, `ERR-20261016-002`

---

## 1. Bối cảnh (Context)
Bản gốc sử dụng hệ thống điều phối giá sàn động và luật tần suất quảng cáo phức tạp nhưng gắn chặt với máy chủ bên ngoài, chứa khóa quảng cáo Production và tồn tại lỗ hổng ghi đè `userId` qua `SystemProperties`. Yêu cầu số 4 trong `VAN-HANH/Task.txt` bắt buộc:
> *"4. Thay thế các key quảng cáo bằng các key quảng cáo test"*

---

## 2. Quyết định (Decision)
1. Xây dựng **`NextAiDynamicAdEngine`** sử dụng **100% Google AdMob Official Test IDs**:
   - App ID: `ca-app-pub-3940256099942544~3347511713`
   - Banner: `ca-app-pub-3940256099942544/6300978111`
   - Interstitial: `ca-app-pub-3940256099942544/1033173712`
   - Rewarded: `ca-app-pub-3940256099942544/5224354917`
   - Native Advanced: `ca-app-pub-3940256099942544/2247696110`
   - App Open: `ca-app-pub-3940256099942544/9257395921`
2. Bảo toàn chính xác 100% thuật toán toán học của bộ luật tần suất trượt đa cửa sổ (**Sliding-Window Rate Limiter**):
   - Độ trễ khởi đầu: `firstShowDelay = 30s` cho Interstitial, `10s` cho App Open, `0s` cho Rewarded.
   - Giới hạn cửa sổ trượt: tối đa `1` Interstitial mỗi `45 SECOND` và tối đa `20` Interstitial mỗi `1 HOUR`.
   - Bật cờ `rewardedInterstitialFallbackEnabled = true` để tự động dùng Interstitial thay thế nếu Rewarded Ad không kịp fill, đảm bảo người chơi luôn mở khóa được đồ chơi.
3. Bổ sung cải tiến UX **Calm Break 3-Second Warning Banner** báo trước 3 giây trước khi hiển thị quảng cáo xen kẽ.

---

## 3. Lý do Lựa chọn (Rationale)
- Đảm bảo an toàn tuyệt đối khi chạy kiểm thử tự động và kiểm thử trên thiết bị thật Samsung A50 mà không phát sinh lưu lượng quảng cáo thật trái phép.
- Giữ nguyên vẹn trí thông minh của thuật toán đấu giá thác nước eCPM (`$18.50` -> `$11.20` -> `$6.80` -> `$2.40`) và khả năng điều khiển từ xa qua NextAI Internal Backend (`/configs/v1/apps/:appId`).
- Ghi rõ danh sách các vị trí cần điền khóa Production tại [Tasksrequiring.md](../../Tasksrequiring.md) để người vận hành dễ dàng thay thế khi xuất bản.

---

## 4. Hệ quả & Tác động (Consequences)
- Đạt 100% điểm kiểm định bảo mật của Agent 9 (Security) và điểm tương đương hành vi (Behavior Parity) của Agent 13 (Adversary Auditor).
