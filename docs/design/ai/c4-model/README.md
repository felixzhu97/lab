# C4 模型

PlantUML 绘制的 C4 架构模型，描述 AI Chat & Agent Platform 完整架构。

唯一事实源：`.puml`。官方 C4：[c4model.com](https://c4model.com/)。库：[C4-PlantUML](https://github.com/plantuml-stdlib/C4-PlantUML)。

## Visual tracks


- **Structural C4** — C1–C3, Deployment: [`../../../developer/c4-model/style.puml`](../../../developer/c4-model/style.puml) c4model.com / Structurizr default 描边
- **Domain model** — `C4-Code-Domain-Model.puml`: [`../../../developer/c4-model/style-domain.puml`](../../../developer/c4-model/style-domain.puml) 乌鸦脚 · 五类（聚合根/实体/值对象/抽象类与接口/领域事件）
- **Dynamics** — `C4-Dynamic-*`: 同上 `style.puml`

## 文件

- `C1-Context.puml` — C1: 系统上下文（含 IAM OIDC + SCIM、AI iOS、LaunchDarkly、Datadog）
- `C2-Container.puml` — C2: 容器图（13 限界上下文 + SCIM Provisioning + AI iOS + IAM）
- `C3-Component.puml` — C3: **单图**：Web + iOS + Backend；Boot 资源服务器、`ScimSecurityConfig`
- `C4-Code-Domain-Model.puml` — **Code**: 领域模型（Entity 行为 + VO / Repository；按业务域分 package：Domain Kernel、Common、Chat、RAG…）
- `C4-Deployment.puml` — Deployment: **单图**：本地（IAM :9100 / AI :9000 / Simulator）+ 生产
- `C4-Dynamic-Document-Upload.puml` — Dynamic: 文档上传 ETL
- `C4-Dynamic-Rag-Ask.puml` — Dynamic: RAG SSE 问答
- `C4-Dynamic-Chat-Tools.puml` — Dynamic: Chat 工具 SSE + A2UI 图表
- `C4-Dynamic-Iam-Native-Sign-In.puml` — Dynamic: AI iOS PKCE → IAM → Bearer `/api/account/me` → Home
- `C4-Dynamic-Scim-Provisioning.puml` — Dynamic: IAM → `/scim/v2/Users`（`write:ai_scim`）→ Account 生命周期 + 删除擦除
- `C4-Dynamic-A2A-Message.puml` — Dynamic: A2A Client → Agent Card → `message:send` / `stream` → AgentService → Worker

> **Code vs Deployment**：C4 官方第 4 层是 **Code**（类与关系）。本仓 `C4-Deployment.puml` 是部署视图；领域类型总览见 `C4-Code-Domain-Model.puml`。图中 stereotype 表示约定，**没有**共享 Java `Entity`/`AggregateRoot` 基类。

### When to open which track

- 边界 / 部署拓扑 → Structural C4（Structurizr default / `style.puml`）
- 统一语言 / 聚合行为与值对象 → Code domain model
- 运行时主链路（上传、RAG、Chat 工具）→ `C4-Dynamic-*`

---

## C1 - 系统上下文图

[C1-Context.puml](C1-Context.puml)

---

## C2 - 容器图

[C2-Container.puml](C2-Container.puml)

---

## C3 - 组件图

[C3-Component.puml](C3-Component.puml)

前后端合并于单图（参照 Academic C3 结构）：Web App 边界 + Backend 四层分组。

---

## Code - 领域模型

[C4-Code-Domain-Model.puml](C4-Code-Domain-Model.puml)

按 `com.ai.*.domain` 分包；乌鸦脚表示法；仅聚合根 / 实体 / 值对象 / 抽象类与接口 / 领域事件（见图例）。成员使用 `+field: Type` / `+method()`。术语见 [Glossary](../../Glossary.md) Appendix A。

---

## C4 - 部署图

[C4-Deployment.puml](C4-Deployment.puml)

本地 dev（`:4200` → `:9000`）与生产（Vercel + Render Starter）合并于单图；详见图内 `cloud-minimal prod` 注释。

---

## Dynamic - 运行时序列

- [C4-Dynamic-Document-Upload.puml](C4-Dynamic-Document-Upload.puml) — 文档上传 → 分块 → 嵌入 → H2
- [C4-Dynamic-Rag-Ask.puml](C4-Dynamic-Rag-Ask.puml) — RAG 提问 → 检索 → SSE 流式回答
- [C4-Dynamic-Chat-Tools.puml](C4-Dynamic-Chat-Tools.puml) — Chat 工具调用 → SSE → A2UI 图表
- [C4-Dynamic-Iam-Native-Sign-In.puml](C4-Dynamic-Iam-Native-Sign-In.puml) — AI iOS IAM PKCE 登录 → Bearer me → Home
- [C4-Dynamic-Scim-Provisioning.puml](C4-Dynamic-Scim-Provisioning.puml) — IAM SCIM 推送 → `write:ai_scim` → 创建 / 替换 / 停用 / 删除并擦除 Account
- [C4-Dynamic-A2A-Message.puml](C4-Dynamic-A2A-Message.puml) — A2A Agent Card 发现 → IAM Bearer → Task → baseline Agent

[C4-Dynamic-Rag-Ask.puml](C4-Dynamic-Rag-Ask.puml)

[C4-Dynamic-A2A-Message.puml](C4-Dynamic-A2A-Message.puml)

---

## 技术栈

### 后端

- **运行时**: Spring Boot 4.1 / Java 25 / Spring AI 2.0
- **架构**: Clean Architecture（`domain/repository/`，非 Hexagonal `domain/port/`）
- **共享 Agent 运行时**: Gradle 模块 `:shared-llm` / `:shared-tools` / `:shared-mcp` / `:shared-agent`（包 `com.lab.*`，无 `com.ai.*` 依赖）。边界说明见 [`../../../Sources/shared/README.md`](../../../Sources/shared/README.md)
- **端口**: dev **9000** / prod **8080** (Render `PORT`)
- **限界上下文**: Chat / Pipeline / Agent façade / A2A / Skill / RAG / Tools / Text Analysis (`textanalysis`) / Eval / Image / Image Analysis (`vision`) / Audio (TTS+ASR) / MCP Server / MCP Client / Metrics
- **持久化**: H2 嵌入式（会话元数据 `ChatSessionRepository` + 消息 `JdbcChatMemoryRepository` + 向量 + AI 调用事件 `ai_invocation_event`）
- **JPA / Hibernate**: 归属聚合继承 `AbstractOwnerAwareEntity`（运行记录与调用事件继承 `AbstractOwnerAwareImmutable`）（`owner_id` NOT NULL，Liquibase `0.1-012` 回填遗留会话为 `c:legacy-orphan`）；领域仓储继承 Spring Data `Repository<T, ID>`，按归属读写以 `OwnerId` 作为显式查询参数（如 `findByIdAndOwnerId`），后台任务使用不带归属的查询；类型化 ID 映射原生 UUID 列；`AiInvocationEvent` 为 `@Immutable`；`Account` 以 `@NaturalId`（provider + subject）查找
- **功能开关**: LaunchDarkly（`ModuleAccessFilter` + `FeatureFlagService`）
- **可观测性**: Datadog RUM（前端，可选）；APM javaagent 可选（Render Starter 512MB 默认关闭）
- **外部服务 (cloud)**: DeepSeek API (LLM) / OpenAI API (DALL-E + TTS) / Serper.dev (Web 搜索) / Resend (Automations 邮件)
- **本地服务 (dev / prod 默认关闭)**: Ollama / ml speech / Tesseract / ONNX Image Analysis

### 共享 Agent 运行时（跨产品库）

AI Backend `implementation` 下列模块；演示 Tools、Workflow HTTP、JPA Skill/RAG/Chat/Account 仍在产品内：

- `:shared-llm` — `AgentLoop`、`ToolEventChannel`、`LoopChatClientProvider` SPI；产品经 `LoopChatClientProviderAdapter` 接线
- `:shared-tools` — 沙箱 Grep/Glob/读写/Bash（`app.tools.system.*`，默认关闭）+ 搜索 SPI；Weather/DateTime 仍只在 AI 注册
- `:shared-mcp` — MCP client 端口；产品 `LabMcpClientGatewayAdapter` 适配既有 registry；MCP Server HTTP 留产品
- `:shared-agent` — `SupervisorRouter` / `HeuristicSupervisorRouter`、`OrchestrationCore`、`WorkerInvoker`、无 Owner 的 A2A 线模型；产品 LLM `SpringAiSupervisorRouter` 与 Pipeline HTTP 留产品

### Pipeline（工作流）限界上下文
路由 `/pipelines`（`module-pipelines`），API `/api/pipelines/*`：

- Worker 列表 / 健康 — `GET /api/pipelines/agent-types`, `.../health`: `PipelineController`, `PipelineService`
- 单 Worker SSE — `POST /api/pipelines/{type}:streamInvoke`: `SpringAiWorkerAgentInvoker`
- Supervisor SSE — `POST /api/pipelines/supervisor:streamInvoke`: `SpringAiSupervisorRouter`（产品 LLM 路由；共享启发式在 `:shared-agent`）
- 画布图 SSE — `POST /api/pipelines:streamInvoke`: `PipelineOrchestrationService`；节点可带 `systemPrompt`/`tools` 快照

Worker 定义来自 Pipeline 内置目录：`AgentTemplateCatalog`（`classpath:agent-templates/{lang}.json`）经 `CatalogAgentRegistry` 提供调色板种子；画布双击编辑的是**图内节点副本**。Classpath Agent Skills：`AgentSkillsRuntime`（`com.ai.common`，`app.agent-skills`；暂不抽到 shared）。

### Agent façade + A2A（`module-pipelines`）
Sibling / 外部 Agent 的 Published Language；不暴露 system prompt。默认 A2A skill / Agent Type：`research`。MCP 是工具协议（peer），不是跨 Agent 协议。

- 列表 / 详情 — `GET /api/agents`, `GET /api/agents/{type}`: `AgentController`, `AgentService`
- 同步 / SSE 调用 — `POST /api/agents/{type}/invoke`, `...:streamInvoke`: 委托 `PipelineService`
- Agent Card — `GET /.well-known/agent-card.json`: `AgentCardController`（公开）
- A2A Task — `POST /a2a/v1/message:send`, `.../message:stream`: `A2aMessageController`（IAM `write:ai_agent`）

### Prompt Catalog（横切）

提示词作为工程资产，外置到 `src/main/resources/prompts/`：

- `shared/style-minimal.st` / `format-gfm.st` — 极简风格 + GFM（单一事实源）
- `chat/` — 默认 system 角色、工具策略、A2UI
- `rag/` — RAG system + 多语言 user / no-context
- `agent/` — 历史 Worker `.st` 参考（权威定义已迁至 `agent-templates/`）
- `agent-templates/` — 多语言 Agent 模版 JSON（en/zh/ja/fr/es）
- `task/` — 摘要 / 翻译 / Q&A
- `guards/after-tools.st` — 工具调用后最终作答提醒

组合入口：`PromptTemplates` + `ClasspathPromptTemplate`；RAG/Vision user：`LocalizedRagPromptBuilder`。

### Image Analysis 限界上下文（`com.ai.vision`）
独立 `/vision` 页面，**不经过 Ollama**（受 `module-vision` flag 守卫）：

- Caption — `POST /api/vision/caption`: `OnnxBlipCaptioner`; `models/blip_*.onnx`
- Detect — `POST /api/vision:detect`: `OnnxYoloDetector`; `models/yolov8n.onnx`
- OCR — `POST /api/vision/ocr`: `Tess4jOcrEngine`; Tesseract + `models/tessdata/`
- Health — `GET /api/vision/health`: —; 各 Provider 就绪状态

> **区分**: **Image Analysis** (`/vision`, `/api/vision/*`) vs **Vision Chat** (RAG 流式多模态，Ollama qwen3.5)

### Metrics 限界上下文（`com.ai.metrics`）
路由 `/metrics`（Work 导航，无 feature flag），API `/api/metrics/*`：

- 概览 — `GET /api/metrics/overview`: `MetricsController`, `MetricsService`
- 能力快照 — `GET /api/metrics/capabilities/{capability}`: `JdbcMetricsQueryRepository`
- 时序 — `GET /api/metrics/series`: `SeriesSnapshot`
- 下钻 — `GET /api/metrics/drilldown`: `AiInvocationEvent`, `JpaAiInvocationEventRepository`（JPA persist 写入，JDBC 下钻）

业务路径通过 `AiInvocationRecorder` 旁路写入 `ai_invocation_event`（Chat / RAG / Agents / Tools / Vision）。
LLM 调用另由 Spring AI Micrometer Observation 导出 GenAI 语义指标（`/actuator/prometheus`）；业务域计数仍以 `AiInvocationRecorder` 为准。
RAG 检索经 `H2SpringAiVectorStore`（Spring AI `VectorStore` SPI）+ `VectorStoreDocumentRetriever`；本地 profile 默认关闭 MCP client，避免 STDIO 阻断启动（生产用 Streamable HTTP）。

### 前端

- **框架**: Angular 22 + TypeScript
- **路由**: `/chat` `/chat/:sessionId` / `/generate` / `/rag` / `/metrics` + flag `/pipelines` `/skills` `/vision` `/mcp` `/eval` `/speech-to-text`（`/asr` 重定向）
- **对话壳**: `app/chat-shell/`（message-pane / sender-bar / bubble-list / welcome + markdown、mermaid、`a2ui-*`），供 Chat / RAG / Pipelines 共用
- **实现目录**: 每个限界上下文一个扁平文件夹 `app/<context>/`（page、service、component、`<context>.routes.ts` 平铺；文件夹、路由、i18n 区段与导航 key 同名）；跨上下文代码放在 `app/layout`、`app/http`、`app/i18n`、`app/feature-flags`、`app/ui`（zard 组件库，按组件分文件夹）和 `app/chat-shell`；禁止 `core` / `shared` / `*.model.ts`；类型内联在 service 或使用处
- **API 服务**: 每个上下文的 `<context>.service.ts`（`ChatService` / `RagService` / `ImageService` / `TtsService` / `VisionService` / `SpeechToTextService` / `PipelinesService` / `AgentsService` / `MetricsService`）+ `http/sse-client.ts` + `metrics/` 下的 ECharts 面板
- **浏览器存储**: 键名统一为 `ai.<area>.<key>`（`app/storage-keys.ts`），启动时一次性迁移旧键 `language` / `ea_oauth_return` / `ai-privacy-consent`
- **功能开关**: `FeatureFlagService` + `moduleEnabledGuard`（LaunchDarkly Client SDK）
- **可观测性**: `privacy/datadog-rum.config.ts`
- **端口**: dev 4200 (proxy `/api` → `:9000`) / prod Vercel 静态托管

### Chat 流式 API

- `POST /api/chat/stream` — SSE 流式对话（`TextController`）
- `GET /api/chat/providers` — 可用 LLM Provider
- `GET /api/chat/models` — 模型列表
- `POST /api/chat` — 非流式对话（`ChatController`）
- `GET/POST /api/chat/sessions` — 会话 CRUD

---

## 部署拓扑

### 本地开发

```
Browser :4200 → Angular Dev Server → proxy /api/* → Spring Boot :9000
                                              ↘ H2 ./data/ai
                                              ↘ Ollama :11434 / ml :8000 / Tesseract
                                              ↘ DeepSeek / OpenAI / Serper / Resend
```

### 生产（cloud-minimal）
```
Browser → Vercel (Angular static) → Render Starter ai (:8080 + H2 ephemeral)
        ↘ Datadog RUM (us5, 可选)        ↘ 无 APM sidecar（Starter 512MB，不启 javaagent）
        ↘ LaunchDarkly Client            ↘ LaunchDarkly Server
                                         → DeepSeek / OpenAI / Serper / Resend
```

**Prod frontend**: `https://www.felixzhu.chat` (Vercel)  
**Prod API (browser)**: same-origin `/api` → Vercel rewrite → Render  
**Prod OAuth (browser)**: same-origin `/oauth2/*` + `/login/oauth2/*` → Vercel rewrite → Render  
**Prod API (direct)**: `https://explore-ai-3krr.onrender.com/api`  
**Google OAuth redirect URI**: `https://www.felixzhu.chat/login/oauth2/code/google`  
**GitHub OAuth redirect URI**: `https://www.felixzhu.chat/login/oauth2/code/github`

**Deploy target**: `Sources/ai/web/deploy-target.json` is the only place the Render origin is written. `pnpm run deploy:sync` (in `Sources/ai/web`) regenerates the Vercel rewrites and the production WebSocket URL; the build fails when those files drift from it.

**cloud-minimal**: `module-pipelines` / `module-skills` **开启**；Vision / ASR / MCP / Eval / Ollama **关闭**；Docker `bootJar -PcloudMinimal`（不含 ONNX/Tess4J/MCP jars）；Automations due-scan 默认关闭

---

## 部署端口汇总

- Spring Boot Backend (dev) — **9000**
- Spring Boot Backend (prod) — **8080**
- H2 Embedded — 内嵌 (dev `./data` / prod `/app/data` volume)
- Ollama (Embedding/RAG Vision) — 11434 [local]
- ml (speech: Qwen3 ASR/TTS) — 8000 [local]
- Tesseract OCR — 系统安装 (JNA) [local]
- Image Analysis ONNX Models — `models/` 本地文件 [local]
- Angular Dev Server — 4200
- Vercel (prod frontend) — HTTPS
- Render ai (prod backend) — HTTPS → :8080（Starter：always-on / 无持久盘）
- DeepSeek / OpenAI / Serper / Resend — HTTPS
- LaunchDarkly / Datadog us5 — HTTPS

---

## 功能开关（LaunchDarkly）
- `module-pipelines` — Pipeline（工作流）: `/pipelines`; `/api/pipelines`; `true`
- `module-skills` — Skills: `/skills`; `/api/skills`; `true`
- `module-vision` — Image Analysis: `/vision`; `/api/vision`; `false`
- `module-audio-asr` — Speech-to-Text (ASR): `/speech-to-text`; `/ws/audio`; `false`
- `module-mcp` — MCP: `/mcp`; `/api/mcp`; `false`
- `module-eval` — Eval: `/eval`; `/api/eval`; `false`

---

## 模型配置

- LLM Chat / Agent — deepseek-v4-flash: DeepSeek API
- Embedding — qwen3-embedding:0.6b: 1024 维 (Ollama, local Qwen3 Embedding)
- Vision Chat (RAG) — qwen3.5: Ollama 多模态对话 (local)
- Caption — BLIP base ONNX: ONNX Runtime 本地
- Detect — YOLOv8n ONNX: COCO 80 类
- OCR — eng + chi_sim: Tesseract tessdata
- ASR — Qwen3-ASR-1.7B: ml speech `:8000`
- Image Gen — dall-e-3: OpenAI API
- TTS — Qwen3-TTS (default) / gpt-4o-mini-tts: ml speech `:8000` / OpenAI

---

## 查看与更新

- [PlantUML Online Editor](https://www.plantuml.com/plantuml/uml/)
- VS Code PlantUML 插件
- 重新生成 PNG：

```bash
cd docs/design/ai/c4-model && mkdir -p png && plantuml -tpng -o png *.puml
```

若本机无 `plantuml` CLI：

```bash
cd docs/design/ai/c4-model && docker run --rm -v "$PWD":/data plantuml/plantuml -tpng -o png /data/*.puml
```

## 相关文档

- [术语表](../../Glossary.md) — Ubiquitous Language 与代码映射
- [用户故事地图](../../User-Story-Map.md)

## 领域模型

- `C4-Code-Domain-Model.puml` — 领域模型（字段与行为）
- `C4-Code-Domain-Model-Relations.puml` — 关系图（仅结构）
- `C4-Code-Domain-Model-Integration.puml` — 系统对接模型
- `C4-Code-Domain-Model-Integration-Relations.puml` — 对接关系图（仅结构）

文风：标准书面语、断言清晰、删冗。术语：聚合根 / 实体 / 值对象 / 领域事件 / 限界上下文。
