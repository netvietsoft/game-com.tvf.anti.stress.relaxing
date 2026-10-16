# Docs/Architecture/security.md — KIẾN TRÚC BẢO MẬT & KHẮC PHỤC LỖ HỔNG (SECURITY ARCHITECTURE)
**Dự án**: NextAI Calm & Relax: Mini Games & ASMR Toys (`com.nextai.technology.calmrelax`)  
**Người phụ trách**: Agent 1 (ARCHITECT), Agent 7 (FIXER) & Agent 9 (SECURITY)

---

## 1. Bảng Đối Soát Khắc Phục Triệt Để 5 Lỗ Hổng Gốc (`ERR-20261016-001` .. `ERR-20261016-005`)

| Mã Lỗ hổng / Error ID | Điểm Yếu trong Bản Gốc | Giải pháp Bảo mật & Kiến trúc trong `CONVERT/` | Trạng thái |
| :--- | :--- | :--- | :---: |
| **`ERR-20261016-001`**<br>Cleartext HTTP & User Certs MITM | Đặt `<base-config cleartextTrafficPermitted="true">`, tin cậy `<certificates src="user"/>` và nhúng chứng chỉ Root CA tùy chỉnh trong `res/raw/`. | Thiết lập `<base-config cleartextTrafficPermitted="false">` chỉ tin cậy `<certificates src="system"/>`. Chỉ mở ngoại lệ `<domain-config>` cho `127.0.0.1` / `localhost` để phục vụ `adb reverse` tới Backend nội bộ. Loại bỏ 100% file `.crt` nhúng cứng. | **VERIFIED FIXED** |
| **`ERR-20261016-002`**<br>SystemProperty User ID Override Backdoor | Gọi `SystemProperties.get(...)` qua Reflection ngay trên bản Production mà không kiểm tra `BuildConfig.DEBUG`, kèm chuyển hướng máy chủ bằng `appId` đặc biệt. | Loại bỏ hoàn toàn lệnh gọi Reflection `android.os.SystemProperties`. Khóa chặt hàm định danh người dùng trong `NextAiDynamicAdEngine` và cố định kết nối tới NextAI Internal Backend hợp lệ. | **VERIFIED FIXED** |
| **`ERR-20261016-003`**<br>WebView Bridge XSS & XOR Weakness | Tạo `WebView` ẩn với `setJavaScriptEnabled(true)` và tiêm cầu nối JS mã hóa bằng phép XOR tĩnh yếu, vừa dễ bị XSS vừa tốn ~95 MB RAM. | Thay thế hoàn toàn `WebView` bằng thành phần giao diện gốc **Jetpack Compose `NextAiAmbientBillboard`**, chỉ nhận dữ liệu JSON có cấu trúc đã kiểm duyệt từ `/api/v1/in-game-ads/billboard`. | **VERIFIED FIXED** |
| **`ERR-20261016-004`**<br>Exported Components Without Permission | 4 Activity/Receiver/ContentProvider nội bộ đặt `android:exported="true"` không có quyền bảo vệ; 21 ContentProvider khởi chạy đồng thời gây nghẽn Cold Start. | Thu gọn `AndroidManifest.xml`: chỉ duy nhất `.MainActivity` có `android:exported="true"`. Loại bỏ toàn bộ 21 ContentProvider của các SDK quảng cáo bên thứ ba cũ. | **VERIFIED FIXED** |
| **`ERR-20261016-005`**<br>Uncached EGL Pbuffer GPU Probe | Khởi tạo lại ngữ cảnh `EGL 1x1 Pbuffer` trên luồng chính ở mỗi lần gọi `getGpuModel()`, gây trễ `15–40 ms` mỗi lần chuyển màn chơi. | Áp dụng bộ nhớ đệm 2 tầng (`@Volatile` + `SharedPreferences`) trong `NextAiDeviceProfiler` (`ACQ-20261016-001`) kèm giải phóng tài nguyên EGL an toàn trong khối `finally`. | **VERIFIED FIXED** |

---

## 2. Chính sách Quản lý Khóa Quảng cáo & Khóa API (Secret & Test Key Governance)
1. **100% Google AdMob Official Test IDs trong Mã nguồn**:
   - App ID: `ca-app-pub-3940256099942544~3347511713`
   - Banner: `ca-app-pub-3940256099942544/6300978111`
   - Interstitial: `ca-app-pub-3940256099942544/1033173712`
   - Rewarded: `ca-app-pub-3940256099942544/5224354917`
   - Native: `ca-app-pub-3940256099942544/2247696110`
   - App Open: `ca-app-pub-3940256099942544/9257395921`
2. **Làm sạch Thương hiệu Gốc (Zero Legacy Brand Footprint)**:
   - Toàn bộ mã nguồn, cấu hình, cơ sở dữ liệu và tài liệu trong `CONVERT/` đã được kiểm toán tự động để đảm bảo không chứa bất kỳ chuỗi định danh thương hiệu gốc hay khóa bí mật cũ nào.
3. **Bảo vệ Quyền Riêng tư & IAB TCF v2.2**:
   - Lưu trữ và kiểm tra minh bạch trạng thái đồng thuận quyền riêng tư của người dùng trước khi kích hoạt cá nhân hóa quảng cáo.
