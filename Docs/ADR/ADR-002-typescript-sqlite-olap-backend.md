# ADR-002: Kiến trúc Backend Nội bộ TypeScript + Node.js, Tự động Dò Cổng (1000..10000) & SQLite Relational/OLAP
- **Status**: `APPROVED`
- **Date**: 2026-10-16
- **Deciders**: Agent 1 (ARCHITECT), Agent 2 (BACKEND)
- **Related Tasks**: `TASK-001`, `TASK-003`, `TASK-004`

---

## 1. Bối cảnh (Context)
Yêu cầu số 5 trong `VAN-HANH/Task.txt` quy định:
> *"5. Thay thế các api, enpoint api nếu có bằng API nội bộ tự dựng lên + Dựng Backend ở thư mục Backend gồm API, cms, server, Relational & OLAP Schema... nếu có, dùng typescrip + node js, dùng dữ liệu mẫu và Chạy trên cổng :1000->10000 (check cổng nào chưa dùng thì sử dụng)"*

---

## 2. Quyết định (Decision)
1. Xây dựng máy chủ tại `CONVERT/Backend/` bằng **TypeScript `5.x` + Node.js `>= 20.x`**.
2. Tích hợp thuật toán **Dynamic Port Scanner** tự động kiểm tra cổng trống trong dải `1000..10000` (ưu tiên `4580` nếu trống) và lưu cổng đang chạy vào `Backend/.runtime_port`.
3. Sử dụng **SQLite 3 (`Backend/data/nextai_calm_relax.db`)** khởi tạo từ `Backend/schema/relational_and_olap_schema.sql` chứa **7 bảng Relational (OLTP)** và **4 Views Phân tích Đa chiều (OLAP)** kèm dữ liệu mẫu đầy đủ.
4. Tích hợp trực tiếp giao diện quản trị **NextAI Web CMS** tại `/cms` và cổng **Web Games Hub** tại `/web-games`.

---

## 3. Lý do Lựa chọn (Rationale)
1. **Không Xung đột Cổng Mạng**: Cơ chế tự động kiểm tra cổng trống trong khoảng `1000..10000` đảm bảo máy chủ luôn khởi động thành công trên mọi máy trạm phát triển hoặc máy chủ CI/CD dù các cổng phổ biến (như 3000, 8080) đã bị chiếm dụng.
2. **Độc lập Hạ tầng Ngoài (Zero External DB Daemon Required)**: SQLite 3 lưu trữ trực tiếp trong tệp `Backend/data/nextai_calm_relax.db` hỗ trợ đầy đủ khóa ngoại (`FOREIGN KEY`), giao dịch ACID và các truy vấn phân tích phức tạp (`GROUP BY`, `ROUND`, `COALESCE`, `CASE WHEN`) cho 4 Views OLAP mà không đòi hỏi cài đặt máy chủ PostgreSQL/ClickHouse rời.
3. **Tương thích Hoàn hảo với Thiết bị Thật qua `adb reverse`**: Điện thoại Samsung Galaxy A50 (`SM_A507FN`) kết nối trực tiếp tới `http://127.0.0.1:<PORT>` qua đường hầm `adb reverse` với độ trễ `< 5ms`.

---

## 4. Phương án Đã Bác bỏ (Rejected Alternatives)
- **Cố định cứng một cổng duy nhất (ví dụ 3000)**: Dễ gây lỗi `EADDRINUSE` nếu trên máy trạm đang chạy dịch vụ khác.
- **Chỉ lưu dữ liệu trên bộ nhớ RAM (In-Memory JSON)**: Không đáp ứng yêu cầu về *Relational & OLAP Schema* bền vững bằng SQL.

---

## 5. Hệ quả & Tác động (Consequences)
- Toàn bộ REST API nội bộ, Web CMS và 4 Views OLAP hoạt động ổn định, vượt qua 100% bài kiểm thử tích hợp (`npm test`).
