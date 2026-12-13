# C4 模型

Chat 架构视图。源为 `.puml`；PNG 可选。术语见 [Glossary](../../Glossary.md)；产品状态见 [User Story Map](../../User-Story-Map.md)。



---

## 文件

- `C1-Context.puml` — C1: 系统上下文（含 IAM）
- `C2-Container.puml` — C2: 容器（Web / Admin / Expo / SwiftUI iOS / Spring / IAM）
- `C3-Component.puml` — C3: 组件（Web + Expo + iOS + 双轨 JWT）
- `C4-Code-Domain-Model.puml` — Code: 领域模型
- `C4-Code-Domain-Model-Plan.puml` — Code: 规划差分（少聚合根、简化命名；绿增/红删）
- `C4-Deployment.puml` — Deployment: 本地开发（IAM :9100 + Chat :9001）
- `C4-Dynamic-Auth-Login.puml` — Dynamic: 密码 HS JWT **或** IAM Sign in（alt）
- `C4-Dynamic-Iam-Sign-In.puml` — Dynamic: Chat iOS PKCE → IAM → Bearer `/auth/me`
- `C4-Dynamic-Post-Create-Feed.puml` — Dynamic: 发帖 → JPA → fan-out → 读帖
- `C4-Dynamic-Search-FTS.puml` — Dynamic: 搜索（JPA LIKE；文件名历史遗留）
- `style.puml` — Shared: 结构图规范副本（内联用）

---

## Context

[C1-Context.puml](C1-Context.puml)

---

## Container

[C2-Container.puml](C2-Container.puml)

---

## Component

[C3-Component.puml](C3-Component.puml)

---

## Code

[C4-Code-Domain-Model.puml](C4-Code-Domain-Model.puml)

`C4-Code-Domain-Model.puml` 的 PlantUML **package 以 Glossary 业务域命名**
（User / Chat / Message / Post / Call…），不用 Java 包路径。类型为名词；方法为
verb + noun（`createUser`、`createMessage`、`createCall`、`markDeleted`）。

Java feature 包：`controller` / `service` / `domain.model`（无 `domain.vo`） /
`domain.repository` / `infra` / `mapper`，以及 `base/domain`（`AbstractImmutable` →
`AbstractEntity` + `@Version`）。持久化：JPA + Liquibase **仅 `0.1` createTable**
（改基线，无 alter）；`User`→`chat_user` 等保留字表名由
`ChatPhysicalNamingStrategy` 映射。

客户端 Local Chat Projection（Web / Expo）：`ChatCatalog` / `ChatThread` /
`Message` + 值对象均在 `domain/model`；线缆 SSoT：`src/main/im-contract/openapi.yaml`。

### Plan

[C4-Code-Domain-Model-Plan.puml](C4-Code-Domain-Model-Plan.puml)

相对 as-built 的**规划差分**（绿增 / 红删）：少聚合根、简化命名与关系。

- 服务端聚合根：`User` / `Chat` / `Post`；`Message` 降为 Chat 内实体；`Group` 降为实体（会话用 `Chat`）
- 命名从 Glossary：`ChatUser→User`、`SocialPost→Post`、`ActivityNotification→Notification`
- 客户端：仅 `ChatThread` 为聚合根；`ChatCatalog` 为 ReadModel；消息实体 `ThreadMessage`
- 行为收敛：`Chat.ensureParticipant`；可选服务端 `clientMsgId`

```bash
cd docs/design/chat/c4-model && plantuml -tpng -o png C4-Code-Domain-Model-Plan.puml
```

---

## Deployment

[C4-Deployment.puml](C4-Deployment.puml)

本地：`pnpm` 启 Web `:4000` + Spring API `:9001` / Socket `:9002` + IAM `:9100` + H2（或 `DATABASE_URL` Postgres）。生产拓扑以图内 note 简述；**不**默认 docker compose。

---

## Dynamic

仅保留关键运行时路径。

### Auth Login

[C4-Dynamic-Auth-Login.puml](C4-Dynamic-Auth-Login.puml)

密码路径：`POST /api/v1/auth/login` → HS JWT。IAM 路径：native PKCE → Bearer `GET /auth/me`。

### IAM Sign In（native）
[C4-Dynamic-Iam-Sign-In.puml](C4-Dynamic-Iam-Sign-In.puml)

Chat iOS `IamAuthService` → IAM → Bearer `/api/v1/auth/me` → 主 Tab。

### Post Create → Feed

[C4-Dynamic-Post-Create-Feed.puml](C4-Dynamic-Post-Create-Feed.puml)

发帖写入 `social_posts` → 进程内 fan-out `feed_entries` → 再 `GET` 同帖。

### Search

[C4-Dynamic-Search-FTS.puml](C4-Dynamic-Search-FTS.puml)

`/api/v1/search`：`UserRepository` / `SocialPostRepository` / `HashtagRepository`（JPA LIKE / 过滤）；无 FTS5 / Elasticsearch。

---

## 技术栈

- Web / Admin — Next.js、React、TypeScript；`:4000` / `:4001`
- Mobile — Expo / React Native (`src/main/mobile`)
- API — Spring Boot；REST / Socket.IO；`:9001`
- 持久化 — H2 / Postgres（JPA + Liquibase）
- 旁路（可选） — [ml](https://github.com/felixzhu97/lab) `python_ml/` — 单一应用 `:8000`（recommendation、vision、rag、image_playground、speech、video）；`ML_API_URL`
- AI — 本地 Ollama；AI 经 Spring BFF

限界上下文（Java）：`auth` / `users` / `post` / `comments` / `chats` / `search` / `notifications` / …

---

## 渲染

```bash
cd docs/design/chat/c4-model && mkdir -p png && plantuml -tpng -o png *.puml
```

或：

```bash
cd docs/design/chat/c4-model && docker run --rm -v "$PWD":/data plantuml/plantuml -tpng -o png '*.puml'
```

依赖 [C4-PlantUML](https://github.com/plantuml-stdlib/C4-PlantUML) 远程 include。

---

## 相关内容

- [Glossary](../../Glossary.md)
- [Guideline](../../Guideline.md)
- [User Story Map](../../User-Story-Map.md)

## 领域模型

- `C4-Code-Domain-Model.puml` — 领域模型（字段与行为）
- `C4-Code-Domain-Model-Relations.puml` — 关系图（仅结构）
- `C4-Code-Domain-Model-Integration.puml` — 系统对接模型
- `C4-Code-Domain-Model-Integration-Relations.puml` — 对接关系图（仅结构）

文风：标准书面语、断言清晰、删冗。术语：聚合根 / 实体 / 值对象 / 领域事件 / 限界上下文。
