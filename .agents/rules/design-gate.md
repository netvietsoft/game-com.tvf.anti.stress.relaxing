# Antigravity Adapter Rule: Design Gate Enforcement

> **IMPORTANT**: This file is an adapter referencing the canonical Design Gate workflow.

## Mandatory References
- **Canonical Design Workflow**: [Docs/Workflows/design.md](../../Docs/Workflows/design.md)
- **Canonical Design System**: [Docs/Design/DESIGN_SYSTEM.md](../../Docs/Design/DESIGN_SYSTEM.md)
- **Approved Design State**: [.ai/design/approved/DESIGN-0001.json](../../.ai/design/approved/DESIGN-0001.json)
- **Approved Design Spec**: [design/approved/DESIGN-0001_Calm_First_Spec.md](../../design/approved/DESIGN-0001_Calm_First_Spec.md)

## Adapter Constraints
1. When a task has `design_impact` of `MEDIUM` or `HIGH`, production UI implementation is strictly gated on an approved design record in `.ai/design/approved/`.
2. Never treat internal model reasoning as a substitute for a recorded human approval in `.ai/design/approved/`.
3. Production UI implementation belongs to the **Frontend Agent** (`Agent 3`), following the approved Calm-First Design System (`DESIGN-0001`).
