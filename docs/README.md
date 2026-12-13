# lab 文档

活文档按产品分册（置于 `design/`），册内扁平：术语、模型、契约、故事与运维说明并列。工作区横切 C4 与权威源置于 `developer/`。

## 文风

凡本树文档，一律：

- **标准书面语** — 用规范术语，拒口语与含混直译
- **强有力** — 断言边界与义务，少用「可以」「或许」
- **精简** — 一句一事；能删则删
- **修辞** — 对仗、递进、对照服务清晰，不为辞藻

领域用语取 DDD 通行译名（聚合根、实体、值对象、领域事件等），不以字面硬译。

凡 PlantUML 图：连线一律正交，禁止曲线。样式入口：
[`c4-model/style-domain.puml`](developer/c4-model/style-domain.puml)（领域乌鸦脚）与
[`c4-model/style.puml`](developer/c4-model/style.puml)（结构 C4：c4model.com / Structurizr default）。迁移验收见 [migrations/](developer/migrations/)。时序图为 RFC 风格 ASCII，各产品一份 `sequence.md`，置于各产品 `dynamics/`。规划见 [Sequence-Diagram-Plan.md](developer/c4-model/Sequence-Diagram-Plan.md)。

## 总览

- **全局术语** — [Glossary.md](Glossary.md)：跨产品统一语言
- **工作区总览** — [developer/c4-model/](developer/c4-model/)：外部系统 · 内部系统 · 限界上下文 · 领域模型（现行）
- **产品分册** — [design/](design/)：八个产品分册与目标态（`Goals.md`）
- **目标 / Goals** — [Goals.md](design/Goals.md)：目标态索引；细节在各产品 `goals/`
- **权威源** — [References.md](developer/References.md)：目录 · 概念 · 规范性引用 · 参考文献

每个产品分册通常包含：

- [ai](design/ai) — [Glossary](design/ai/Glossary.md) · [References](design/ai/References.md) · [Guideline](design/ai/Guideline.md) · [USM](design/ai/User-Story-Map.md) · [c4-model](design/ai/c4-model)
- [chat](design/chat) — [Glossary](design/chat/Glossary.md) · [References](design/chat/References.md) · [Guideline](design/chat/Guideline.md) · [USM](design/chat/User-Story-Map.md) · [c4-model](design/chat/c4-model)
- [commerce](design/commerce) — [Glossary](design/commerce/Glossary.md) · [References](design/commerce/References.md) · [USM](design/commerce/User-Story-Map.md) · [c4-model](design/commerce/c4-model)
- [iam](design/iam) — [Glossary](design/iam/Glossary.md) · [References](design/iam/References.md) · [Guideline](design/iam/Guideline.md) · [USM](design/iam/User-Story-Map.md) · [c4-model](design/iam/c4-model) · [goals](design/iam/goals)
- [lowcode](design/lowcode) — [Glossary](design/lowcode/Glossary.md) · [References](design/lowcode/References.md) · [USM](design/lowcode/User-Story-Map.md) · [c4-model](design/lowcode/c4-model)
- [ml](design/ml) — [Glossary](design/ml/Glossary.md) · [References](design/ml/References.md) · [Guideline](design/ml/Guideline.md) · [USM](design/ml/User-Story-Map.md) · [c4-model](design/ml/c4-model)
- [portfolio](design/portfolio) — [Glossary](design/portfolio/Glossary.md) · [References](design/portfolio/References.md) · [USM](design/portfolio/User-Story-Map.md) · [c4-model](design/portfolio/c4-model)
- [three](design/three) — [Glossary](design/three/Glossary.md) · [References](design/three/References.md) · [USM](design/three/User-Story-Map.md) · [c4-model](design/three/c4-model) · [goals](design/three/goals)

## 目录

```text
docs/
├── README.md
├── design/                       # 产品分册 + Goals
│   ├── Goals.md
│   └── {product}/
│       ├── Glossary.md
│       ├── References.md
│       ├── dynamics/
│       │   └── sequence.md       # RFC 风格 ASCII 时序
│       ├── c4-model/
│       └── goals/                # 可选目标态
└── developer/                    # 工作区横切
    ├── References.md
    └── c4-model/                 # 全景 · 跨产品领域 · 样式
```
