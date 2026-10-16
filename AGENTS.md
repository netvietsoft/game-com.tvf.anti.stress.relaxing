# AGENTS.md — HIẾN PHÁP VẬN HÀNH DÀNH CHO TẤT CẢ AI AGENT
**Phiên bản Chuẩn**: Development Workspace Standard V2.1.2 (`RECONSTRUCTION` + `PRODUCT` Profile)  
**Dự án**: NextAI Calm & Relax: Mini Games & ASMR Toys (`com.nextai.technology.calmrelax`)

---

## 1. Thứ tự Khởi động Bắt buộc (Mandatory Start Protocol)

Mọi AI Agent (Antigravity, Claude Code, Codex, DeepSeek, Cline, Roo Code...) khi tham gia vào dự án bắt buộc thực hiện theo đúng thứ tự 18 bước sau:

1. Đọc [README.md](./README.md).
2. Đọc [AGENTS.md](./AGENTS.md) (tài liệu này).
3. Đọc [Docs/rules.md](./Docs/rules.md).
4. Đọc [PROJECT_ERROR.md](./PROJECT_ERROR.md) và tra cứu theo module, tag, error signature, dependency của task.
5. Đọc [ACQUIREMENTS.md](./ACQUIREMENTS.md) và áp dụng các entry `VALIDATED` / `STANDARD` liên quan.
6. Đọc tài liệu Kiến trúc liên quan tại `Docs/Architecture/` và ADR tại `Docs/ADR/`.
7. Đọc SPEC và Acceptance Criteria của task trong `.ai/project.yaml`, `.ai/state.json` và `.ai/reconstruction/ledger.json`.
8. Kiểm tra [.ai/locks.json](./.ai/locks.json) để đảm bảo không vi phạm file lock.
9. Kiểm tra trạng thái Git (`git status`).
10. Kiểm tra branch/worktree và phạm vi thư mục được phân công.
11. Tuyệt đối không sửa file ngoài phạm vi `files_allowed` của task.
12. Không bắt đầu viết code nếu chưa hiểu rõ Acceptance Criteria.
13. Được phép phân tích hành vi và tái sử dụng tài nguyên hợp lệ đã làm sạch sang chuẩn thương hiệu **NextAI (`com.nextai.technology.calmrelax`)**.
14. Chỉ sử dụng các thư viện đã được phê duyệt trong [LIBRARY.MD](./LIBRARY.MD).
15. Viết KDoc/JSDoc giải thích rõ **WHY**, **Contract**, **Input/Output** và **Security/Concurrency Invariants** cho các API công khai, thuật toán vật lý/âm thanh ASMR và bộ điều phối quảng cáo động.
16. Đọc [UPDATETODOS.md](./UPDATETODOS.md) và [Tasksrequiring.md](./Tasksrequiring.md).
17. Duy trì bộ nhớ vận hành tại [PROJECT_MEMORY.md](./PROJECT_MEMORY.md) và nhật ký tiến độ tại [TASK_LOG.md](./TASK_LOG.md).
18. Trước khi kết thúc task, rà soát và cập nhật `PROJECT_ERROR.md`, `ACQUIREMENTS.md` và tạo bản bàn giao tại `.ai/handoffs/`.

---

## 2. 24 Luật Cứng Bất Khả Xâm Phạm (24 Hard Rules)

1. Không sửa code/config/data khi chưa có `TASK ID` (hoặc `INCIDENT ID` khi hotfix).
2. Không sửa file ngoài phạm vi task được giao.
3. Không sửa file đang bị khóa trong `.ai/locks.json`.
4. Không commit trực tiếp lên nhánh `main` khi chưa qua cổng kiểm định.
5. Không bao giờ sửa kết quả kỳ vọng của bài test chỉ để làm test xanh (`NEVER change expected test results merely to make tests pass`).
6. Không xóa bài test đang lỗi.
7. Không bỏ qua (`skip`/`disable`) bài test nếu không có phê duyệt rõ ràng.
8. Không tắt lint, typecheck hoặc kiểm tra bảo mật.
9. Không cài thêm thư viện ngoài danh mục `LIBRARY.MD` nếu chưa có ADR phê duyệt.
10. Không thay đổi kiến trúc hệ thống nếu chưa lập ADR tại `Docs/ADR/`.
11. Không thay đổi cấu trúc cơ sở dữ liệu nếu không cập nhật schema/migration có khả năng khởi tạo lại an toàn.
12. Không để lộ khóa bí mật (secrets, production tokens, keystore passwords) trong mã nguồn hoặc tài liệu.
13. Không tự động chạy các lệnh Git hủy diệt (`git reset --hard`, `git clean -fd`).
14. Không dùng `git push --force`.
15. Luôn chạy kiểm thử thực tế (Unit Test, API Test, Build APK, ADB Device Check) trước khi báo cáo hoàn thành.
16. Luôn cập nhật trạng thái task trung thực.
17. Luôn cập nhật `Docs/Changelog/CHANGELOG.md` cho các thay đổi có ý nghĩa.
18. Luôn tạo handoff tại `.ai/handoffs/` trước khi kết thúc phiên làm việc.
19. Dừng vòng lặp tự sửa lỗi (Loop Guard) nếu vượt quá `max_fix_cycles = 5` và báo cáo `[NEED_HUMAN_INTERVENTION]`.
20. Không suy đoán trạng thái dự án; phải kiểm tra mã nguồn, cấu hình, cơ sở dữ liệu và kết quả chạy thực tế.
21. Luôn đọc `PROJECT_ERROR.md` và `ACQUIREMENTS.md` trước khi lập kế hoạch hoặc chỉnh sửa.
22. Không đánh dấu lỗi là `RESOLVED` nếu chưa có bước kiểm chứng lặp lại được (`Verification`) và cơ chế phòng ngừa (`Prevention/Guardrail`).
23. Luôn cập nhật tri thức dự án trong cùng đợt bàn giao khi phát hiện lỗi hoặc giải pháp tối ưu mới.
24. Tuyệt đối giữ sạch thương hiệu **NextAI**: Không để sót bất kỳ định danh thương hiệu gốc hay khóa quảng cáo Production nào của bản cũ trong toàn bộ thư mục `CONVERT/`.

---

## 3. Thứ tự Ưu tiên Pháp lý & Kỹ thuật (Precedence Hierarchy)
Khi có bất kỳ xung đột nào giữa các tài liệu hướng dẫn, thứ tự ưu tiên từ cao xuống thấp là:
1. Yêu cầu Bảo mật & Tuân thủ Chính sách (`Docs/Architecture/security.md`).
2. `AGENTS.md` và `Docs/rules.md` (Canonical Runtime Law).
3. Các bản thiết kế kiến trúc & hợp đồng đã duyệt (`Docs/ADR/*`, `Docs/Contracts/*`, `.ai/design/approved/*`).
4. Kết quả kiểm thử đã xác minh trên thiết bị thật và các mục `STANDARD` trong `ACQUIREMENTS.md`.
5. Các adapter công cụ (`.agents/*`, `CLAUDE.md`, `.clinerules`).
