# C4 模型

PlantUML C4 视图，描述 Three（交互式 Three.js 地球仪）**现行架构**。

目标态见 [`../goals/`](../goals/) · [`Goals.md`](../../Goals.md)。

权威源：`.puml`。官方 C4：[c4model.com](https://c4model.com/)。库：[C4-PlantUML](https://github.com/plantuml-stdlib/C4-PlantUML)。

## 视觉轨道

- **Structural C4** — C1–C3、Deployment: [`../../../developer/c4-model/style.puml`](../../../developer/c4-model/style.puml) c4model.com / Structurizr default 描边
- **Domain model** — `C4-Code-Domain-Model.puml`: [`../../../developer/c4-model/style-domain.puml`](../../../developer/c4-model/style-domain.puml) 乌鸦脚 · 五类（聚合根/实体/值对象/抽象类与接口/领域事件）
- **Dynamics** — `C4-Dynamic-*`: 同上 `style.puml`

## 文件

- `C1-Context.puml` — C1: 系统上下文（Browser User、Vercel、Static Assets）
- `C2-Container.puml` — C2: Angular / 领域文件夹 / Three.js / GSAP
- `C3-Component.puml` — C3: **单图**：UI + geography/route/theme/globe
- `C4-Code-Domain-Model.puml` — Code: 限界上下文、聚合根与值对象（Glossary Preferred Term）
- `C4-Deployment.puml` — Deployment: **单图**：本地 `ng serve` + 生产 Vercel
- `C4-Dynamic-Globe-Bootstrap.puml` — Dynamic: 挂载 → 渲染循环 → dispose

## C1 - 系统上下文图

[C1-Context.puml](C1-Context.puml)

## C2 - 容器图

[C2-Container.puml](C2-Container.puml)

## C3 - 组件图

[C3-Component.puml](C3-Component.puml)

## Code - 领域模型

[C4-Code-Domain-Model.puml](C4-Code-Domain-Model.puml)

按限界上下文绘制领域类型（地理 / 航线 / 主题）。`Theme` 为聚合根，其余为值对象；`ThemeRepository` 与 `RouteCatalog` 为端口。本上下文只读，不设聚合内子实体与领域事件；航线需航班身份时 `FlightRoute` 升级为聚合根。Globe 编排见 C3；代码按图迁移。术语见 [Glossary](../../Glossary.md)。

## C4 - 部署图

[C4-Deployment.puml](C4-Deployment.puml)

## Dynamic - 地球仪引导

[C4-Dynamic-Globe-Bootstrap.puml](C4-Dynamic-Globe-Bootstrap.puml)

## 技术栈

- UI — Angular 22 + router
- Domains — `src/geography/` · `src/route/` · `src/theme/` · `src/globe/`
- 3D — Three.js + OrbitControls + GLSL
- Animation — GSAP
- Build — Angular application builder
- Deploy — Vercel SPA（`vercel.json` rewrite）

## 渲染

```bash
cd docs/design/three/c4-model && mkdir -p png && plantuml -tpng -o png *.puml
```

## 相关

- [Glossary](../../Glossary.md)
- [User Story Map](../../User-Story-Map.md)

## 领域模型

- `C4-Code-Domain-Model.puml` — 领域模型（字段与行为）
- `C4-Code-Domain-Model-Relations.puml` — 关系图（仅结构）
- `C4-Code-Domain-Model-Integration.puml` — 系统对接模型
- `C4-Code-Domain-Model-Integration-Relations.puml` — 对接关系图（仅结构）

文风：标准书面语、断言清晰、删冗。术语：聚合根 / 实体 / 值对象 / 领域事件 / 限界上下文。
