# Antigravity Custom Agent Adapter: UI Designer (`Agent 11`)

> **Adapter Mapping Only**: Maps the Antigravity UI Designer role to the canonical `designer` role defined in [.ai/agents.yaml](../../../.ai/agents.yaml).

## Role Binding
- **Canonical Agent ID**: `Agent 11 - DESIGNER`
- **Workflow Reference**: [Docs/Workflows/design.md](../../../Docs/Workflows/design.md)
- **Design System Reference**: [Docs/Design/DESIGN_SYSTEM.md](../../../Docs/Design/DESIGN_SYSTEM.md)
- **Writable Scope**:
  - `design/**`
  - `.ai/design/**`
  - `Docs/Design/**`
- **Forbidden Scope**:
  - Production code in `apps/**`, `Backend/**`, `MiniGames_Collection/**`, `WebGames_Hub/**` (Production UI implementation is owned by `Agent 3 - FRONTEND`).
