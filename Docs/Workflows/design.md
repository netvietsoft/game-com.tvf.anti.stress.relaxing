# Docs/Workflows/design.md — QUY TRÌNH DESIGN GATE CHUẨN (DESIGN -> APPROVAL -> IMPLEMENTATION)
**Phiên bản Chuẩn**: Development Workspace Standard V2.1.2 (Mục 49–55)  
**Dự án**: NextAI Calm & Relax: Mini Games & ASMR Toys (`com.nextai.technology.calmrelax`)

---

## 1. Phân loại Mức độ Ảnh hưởng Giao diện (`design_impact`)
Mọi task trong dự án phải khai báo rõ `design_impact`:
- **`NONE`**: Chỉ thay đổi logic Backend, cơ sở dữ liệu, script hoặc tài liệu nội bộ. Không cần qua Design Gate.
- **`LOW`**: Chỉnh sửa nhỏ về văn bản, icon hoặc căn chỉnh nhưng bám sát hoàn toàn `Docs/Design/DESIGN_SYSTEM.md`. Áp dụng cổng kiểm tra nhẹ (Visual QA + Reviewer).
- **`MEDIUM` / `HIGH`**: Thiết kế lại màn hình kệ đồ chơi, sân khấu tương tác 20 đồ chơi ASMR, cổng Web Games Hub hoặc bảng điều khiển Web CMS. Bắt buộc đi qua đầy đủ 10 pha của Design Gate và có hồ sơ phê duyệt tại `.ai/design/approved/`.

---

## 2. Chuỗi 10 Pha Thực Thi Design Gate (D00 – D10)

```mermaid
flowchart LR
    D00["D00: Design Intake\n(DESIGN-0001)"] --> D01["D01: UI Discovery\n& Asset Inventory"]
    D01 --> D02["D02: Calm-First IA\n& 5 Sensory Tabs"]
    D02 --> D03["D03: High-Fidelity\nToken & Screen Spec"]
    D03 --> D04["D04: Interactive\nHTML5/Canvas Prototype"]
    D04 --> D05["D05: Visual & Audio\nASMR QA"]
    D05 --> D06["D06: Human Approval\n(APPROVED)"]
    D06 --> D07["D07: Design Freeze\n(design/approved/)"]
    D07 --> D08["D08: Production UI\n(Compose + Web Hub)"]
    D08 --> D09["D09: Real Device QA\n(Samsung A50)"]
    D09 --> D10["D10: Design Parity Gate\n(100% PASS)"]
```

---

## 3. Quy tắc Bàn giao Giữa Designer (`Agent 11`) và Frontend (`Agent 3`)
1. `Agent 11 - DESIGNER` chịu trách nhiệm thiết kế hệ thống token tại [Docs/Design/DESIGN_SYSTEM.md](../../Docs/Design/DESIGN_SYSTEM.md), bản đặc tả tại [design/approved/DESIGN-0001_Calm_First_Spec.md](../../design/approved/DESIGN-0001_Calm_First_Spec.md) và cập nhật hồ sơ trạng thái tại [.ai/design/approved/DESIGN-0001.json](../../.ai/design/approved/DESIGN-0001.json).
2. `Agent 3 - FRONTEND` chỉ triển khai giao diện sản xuất trong `apps/android/`, `MiniGames_Collection/` và `WebGames_Hub/` sau khi `DESIGN-0001` có trạng thái `approved`.
3. `Agent 6 - TESTER` và `Agent 13 - ADVERSARY AUDITOR` kiểm chứng trực tiếp giao diện trên thiết bị thật **Samsung Galaxy A50 (`SM_A507FN`)** và trình duyệt Web để xác nhận khớp 100% với bản thiết kế đã đóng băng.
