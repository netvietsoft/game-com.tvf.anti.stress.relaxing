# CLAUDE.md — HƯỚNG DẪN ADAPTER DÀNH CHO CLAUDE CODE

Tài liệu này là adapter mỏng trỏ về bộ luật trung tâm của dự án **NextAI Calm & Relax (`com.nextai.technology.calmrelax`)**. Không sao chép luật riêng tại đây để tránh lệch chuẩn.

## Quy tắc Bắt buộc cho Claude Code
1. **Đọc Hiến pháp Agent**: Bắt buộc đọc [AGENTS.md](./AGENTS.md) trước mọi thao tác.
2. **Đọc Luật Kỹ thuật**: Bắt buộc đọc [Docs/rules.md](./Docs/rules.md).
3. **Đọc Bộ nhớ Tri thức Dự án**: Bắt buộc tra cứu [PROJECT_ERROR.md](./PROJECT_ERROR.md) và [ACQUIREMENTS.md](./ACQUIREMENTS.md) trước khi sửa lỗi hoặc thêm tính năng.
4. **Tuân thủ Task ID & Phạm vi**: Chỉ làm việc khi có `TASK ID` hợp lệ, tôn trọng quyền ghi trong `.ai/agents.yaml` và kiểm tra khóa file tại [.ai/locks.json](./.ai/locks.json).
5. **Kiểm tra Design Gate**: Nếu thay đổi UI/UX (`design_impact` là `MEDIUM` hoặc `HIGH`), phải đối chiếu bản thiết kế đã duyệt tại `.ai/design/approved/DESIGN-0001.json` và `Docs/Design/DESIGN_SYSTEM.md`.
6. **Kiểm thử Thực tế Trước Khi Commit**: Chạy đầy đủ kiểm thử Backend (`npm test`) và Android (`.\gradlew.bat testDebugUnitTest assembleDebug`) trước khi kết thúc nhiệm vụ.
