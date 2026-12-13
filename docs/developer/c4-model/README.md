# C4 模型

工作区级架构真相源。产品分册见 `docs/design/{product}/c4-model/`。此处只画全局：外部系统、内部系统、限界上下文与跨产品领域模型。

目标态见 [`Goals.md`](../Goals.md)；勿与现行模型混写。

结构图用官方 Structurizr default；领域模型用乌鸦脚（IE）表示法，仅五种类型：聚合根 / 实体 / 值对象 / 抽象类与接口 / 领域事件。正交直线、双语、淡彩表头 + 白身。

## 文件

- `C1-Context.puml` — 系统上下文：人 · 外部系统 · 内部八产品
- `C2-Container.puml` — 容器：限界上下文边界内的运行时容器与主链路
- `C4-Code-Domain-Model.puml` — 代码 / 领域：八限界上下文聚合与跨上下文虚线（含字段）
- `C4-Code-Domain-Model-Relations.puml` — 代码 / 关系：同上，仅结构
- `C4-Code-Domain-Model-Integration.puml` — 代码 / 对接：工作区 ↔ 外部平台（含字段）
- `C4-Code-Domain-Model-Integration-Relations.puml` — 代码 / 对接关系：同上，仅结构
- `style.puml` — 领域乌鸦脚样式
- `legend-stereotype.puml` — 聚合根 / 实体 / 值对象 / 抽象类与接口 / 领域事件图例
- `legend-stereotype-integration.puml` — 同上 + 同/跨上下文连线约定
- `style.puml` — C1–C3 / 部署：结构 C4 配色
- `Sequence-Diagram-Plan.md` — 各产品核心流程时序规划

## 样式

- C1 / C2 / C3 / Deployment / Dynamic —
  `!ROUNDED_STYLE=1` → `!include C4_*` → `!include …/developer/c4-model/style.puml`
- 领域类图（Code Domain*） — `!include …/developer/c4-model/style-domain.puml`

产品分册路径示例：`!include ../../../developer/c4-model/style.puml`。

## 限界上下文

- 身份与访问 — [`docs/design/iam/`](../../design/iam/)
- 对话与智能体 — [`docs/design/ai/`](../../design/ai/)
- 社交与即时通讯 — [`docs/design/chat/`](../../design/chat/)
- 电商交易 — [`docs/design/commerce/`](../../design/commerce/)
- 机器学习平台 — [`docs/design/ml/`](../../design/ml/)
- 财富与投组 — [`docs/design/portfolio/`](../../design/portfolio/)
- 低代码创作 — [`docs/design/lowcode/`](../../design/lowcode/)
- 三维可视化 — [`docs/design/three/`](../../design/three/)

跨限界上下文只允许 ID、领域事件与公开契约；细节以产品分册为准。

## 动态图命名

按 C4 规范，目录保持扁平；动态图与结构图同级，不另建文件夹。

- 文件名 — `C4-Dynamic-<Scenario>.puml`
- `<Scenario>` — PascalCase，多词可用连字符（如 `Rag-Ask`、`Iam-Native-Sign-In`）
- 一文件一场景 — 关键运行路径单独成图

现有产品动态图均已落在各 `docs/design/{product}/dynamics/sequence.md`（见 [Sequence-Diagram-Plan.md](./Sequence-Diagram-Plan.md)）。

## 渲染

仓库不提交 UML 生成图（`**/c4-model/png/` 已 gitignore）。需要预览时本地渲染：

```bash
cd docs/developer/c4-model && mkdir -p png && plantuml -tpng -charset UTF-8 -o png \
  C1-Context.puml C2-Container.puml \
  C4-Code-Domain-Model.puml C4-Code-Domain-Model-Relations.puml \
  C4-Code-Domain-Model-Integration.puml \
  C4-Code-Domain-Model-Integration-Relations.puml
```

领域 stereotype 色块见 `legend-stereotype.puml`（对齐 `style.puml` 表头色）。

边界一变，先改此图，再改产品分册。
