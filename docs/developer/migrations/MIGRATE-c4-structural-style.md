# MIGRATE — Structural C4 style (c4model.com / Structurizr default)

Status: **palette-done** (structural diagrams use
`docs/developer/c4-model/style.puml`). Content-layer gaps remain
(multi-System C1, workspace Landscape fidelity, fat C3).

## Palette (done)

| Element | Fill | Border / text |
|---------|------|----------------|
| Person | `#FFFFFF` | `#297E06` |
| External Person | `#FFFFFF` | `#1A849C` |
| Software System / Container / Component | `#FFFFFF` | `#1168BD` |
| External System / Container / Component | `#FFFFFF` | `#BF101D` |
| Node / Boundary / Relationship | `#FFFFFF` / dashed | `#444444` |

Include order: `!ROUNDED_STYLE=1` → `!include C4_*` →
`!include …/developer/c4-model/style.puml`.

Domain / class diagrams stay on `style-domain.puml` (crow's foot) — out of
scope for this migrate.

## Content gaps (open)

- `ai` / `portfolio` C1 still compress multi-container systems in places
- Workspace `C1-System-Landscape` may omit actors present in product C1
- Several C3 diagrams remain dense; prefer splitting by bounded context

## References

- https://c4model.com/diagrams
- https://docs.structurizr.com/dsl/cookbook/system-context-diagram/
- https://github.com/plantuml-stdlib/C4-PlantUML
