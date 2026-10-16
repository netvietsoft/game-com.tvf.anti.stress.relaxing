# Docs/CAU_TRUC_THU_MUC.md — CẤU TRÚC THƯ MỤC CHUẨN CỦA DỰ ÁN (`CONVERT/`)
**Phiên bản Chuẩn**: Development Workspace Standard V2.1.2 (`RECONSTRUCTION` + `PRODUCT` Profile)  
**Dự án**: NextAI Calm & Relax: Mini Games & ASMR Toys (`com.nextai.technology.calmrelax`)

---

## Cây Thư mục Tổng thể (`CONVERT/`)

```text
CONVERT/
├── README.md                                  # Tài liệu giới thiệu, hướng dẫn cài đặt & chạy toàn hệ thống
├── AGENTS.md                                  # Hiến pháp vận hành dành cho 14 AI Agents (Start Protocol & 24 Luật cứng)
├── PROJECT_ERROR.md                           # Bộ nhớ lỗi bền vững (ERR-20261016-001 .. ERR-20261016-005)
├── ACQUIREMENTS.md                            # Kiến thức kỹ thuật đã chưng cất (ACQ-20261016-001 .. ACQ-20261016-004)
├── PROJECT_MEMORY.md                          # Bộ nhớ ngữ cảnh vận hành hiện hành
├── TASK_LOG.md                                # Nhật ký tiến độ thực thi của 14 Agents
├── UPDATETODOS.md                             # Bảng theo dõi hoàn thành 10 hạng mục trong VAN-HANH/Task.txt
├── Tasksrequiring.md                          # Danh mục khóa Test/Demo cần thay thế khi lên Production
├── LIBRARY.MD                                 # Danh mục thư viện được phê duyệt
├── CLAUDE.md                                  # Adapter mỏng dành cho Claude Code
├── .clinerules                                # Adapter mỏng dành cho Cline / Roo Code
├── .gitignore                                 # Cấu hình loại trừ file build/tạm
├── .env.example                               # Mẫu cấu hình biến môi trường NextAI
├── build.gradle / settings.gradle             # Cấu hình Gradle gốc của dự án Android
│
├── .agents/                                   # Antigravity Adapter Layer (chỉ tham chiếu canonical law)
│   ├── rules/
│   │   ├── workspace-standard.md
│   │   └── design-gate.md
│   ├── agents/
│   │   └── ui-designer/agent.md
│   └── skills/
│       └── design-mode/SKILL.md
│
├── .ai/                                       # Trạng thái vận hành & Sổ cái Machine-Readable
│   ├── project.yaml                           # Cấu hình dự án, stack, design gate & parity gate
│   ├── agents.yaml                            # Phân quyền đọc/ghi và kỹ năng của 14 Agents
│   ├── state.json                             # Trạng thái sức khỏe toàn dự án & kết quả test thiết bị thật
│   ├── locks.json                             # Quản lý khóa file với lease_id & fencing_token
│   ├── schemas/
│   │   ├── task.schema.json
│   │   └── result.schema.json
│   ├── design/
│   │   └── approved/DESIGN-0001.json          # Hồ sơ phê duyệt thiết kế Calm-First
│   ├── handoffs/
│   │   └── HANDOFF-FINAL.yaml                 # Biên bản bàn giao hoàn chỉnh toàn chiến dịch
│   └── reconstruction/
│       └── ledger.json                        # Sổ cái đối chiếu 8 Core Modules + 20 Mini-Games ASMR
│
├── design/                                    # Đầu ra thiết kế giao diện đã đóng băng (Design Freeze)
│   └── approved/
│       └── DESIGN-0001_Calm_First_Spec.md
│
├── Docs/                                      # Hệ thống Tài liệu Kiến trúc, Hợp đồng & Quy trình
│   ├── rules.md                               # Luật kỹ thuật và coding convention trung tâm
│   ├── CAU_TRUC_THU_MUC.md                    # Tài liệu mô tả cây thư mục (file này)
│   ├── Architecture/
│   │   ├── overview.md                        # Kiến trúc tổng thể End-to-End
│   │   ├── frontend.md                        # Kiến trúc Android Kotlin + Jetpack Compose & Web Games Hub
│   │   ├── backend.md                         # Kiến trúc TypeScript + Node.js Backend & Web CMS
│   │   ├── database.md                        # Kiến trúc SQLite Relational (OLTP) & 4 Views OLAP
│   │   └── security.md                        # Kiến trúc bảo mật & khắc phục 5 lỗ hổng gốc
│   ├── ADR/
│   │   ├── ADR-001-kotlin-compose-engine.md
│   │   ├── ADR-002-typescript-sqlite-olap-backend.md
│   │   ├── ADR-003-nextai-dynamic-ad-rules.md
│   │   └── ADR-004-procedural-asmr-audio-engine.md
│   ├── Contracts/
│   │   ├── openapi.yaml                       # Đặc tả OpenAPI 3.0.3 cho toàn bộ REST API nội bộ
│   │   └── database-schema.md                 # Đặc tả chi tiết 7 bảng & 4 Views OLAP
│   ├── Design/
│   │   └── DESIGN_SYSTEM.md                   # Hệ thống Token màu sắc, Typography & xúc giác Calm-First
│   ├── Workflows/
│   │   └── design.md                          # Quy trình Design Gate 10 pha (D00..D10)
│   ├── Reconstruction/
│   │   ├── overview.md                        # Phương pháp luận tái dựng & ánh xạ sang NextAI
│   │   └── parity.md                          # Báo cáo độ tương đương chức năng (100% Parity)
│   └── Changelog/
│       └── CHANGELOG.md                       # Lịch sử phát hành sản phẩm
│
├── Backend/                                   # Hạng mục 5: Máy chủ Nội bộ TypeScript + Node.js + CMS + DB
│   ├── package.json
│   ├── tsconfig.json
│   ├── schema/
│   │   └── relational_and_olap_schema.sql     # DDL + Seed Data + 4 OLAP Views
│   ├── data/
│   │   └── nextai_calm_relax.db               # Cơ sở dữ liệu SQLite 3 thực thi
│   ├── src/
│   │   ├── server.ts                          # Máy chủ HTTP tự động dò cổng trống 1000..10000
│   │   ├── init-db.ts                         # Script khởi tạo & nạp dữ liệu mẫu SQLite
│   │   └── cms_html.ts                        # Giao diện quản trị NextAI Web CMS (/cms)
│   └── tests/
│       └── api.test.js                        # Kiểm thử tự động toàn bộ REST API & OLAP
│
├── apps/
│   ├── android/                               # Hạng mục 1..8: Ứng dụng Android Kotlin + Jetpack Compose
│   │   ├── build.gradle
│   │   └── src/
│   │       ├── main/
│   │       │   ├── AndroidManifest.xml
│   │       │   ├── java/com/nextai/technology/calmrelax/
│   │       │   │   ├── MainActivity.kt
│   │       │   │   ├── core/NextAiDeviceProfiler.kt
│   │       │   │   ├── audio/NextAiAsmrAudioEngine.kt
│   │       │   │   ├── ads/NextAiDynamicAdEngine.kt
│   │       │   │   ├── billing/NextAiBillingManager.kt
│   │       │   │   ├── network/NextAiBackendClient.kt
│   │       │   │   └── minigames/             # 20 Đồ chơi & Mini-Games ASMR tương tác 60 FPS
│   │       │   └── res/                       # Icon, bảng màu Calm-First, strings.xml & network_security_config.xml
│   │       └── test/
│   │           └── java/com/nextai/technology/calmrelax/NextAiCalmRelaxUnitTest.kt
│   └── web/
│       └── index.html                         # Bản đồng bộ cổng Web Games Hub
│
├── MiniGames_Collection/                      # Hạng mục 9: Thư mục tổng hợp 20 Mini-Games tách riêng
│   ├── catalog.json                           # Manifest tổng hợp 20 đồ chơi & mini-games
│   ├── 01_popit_rainbow_3d/
│   ├── 02_soap_cutting_asmr/
│   ├── ...
│   └── 20_claw_machine_plush/
│
└── WebGames_Hub/                              # Hạng mục 10: Cổng Web Game HTML5 tổng hợp 20 game
    └── index.html
```
