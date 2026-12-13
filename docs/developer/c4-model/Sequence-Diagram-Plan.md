# 时序图补充计划

本文梳理 `Sources/` 下各产品的**核心运行时流程**、现有
`C4-Dynamic-*.puml` 覆盖，以及建议增补的动态图清单。落地约定见同目录
[README.md](./README.md)「动态图命名」。

目标：用最少的新图覆盖**主金钱路径 / 主会话路径 / 跨系统契约**；结构图
（C1–C3、领域模型）已有时不再重复。

## 1. 约定（写图前必读）

| 项 | 规则 |
|----|------|
| 路径 | 产品 `docs/design/{product}/dynamics/sequence.md`（ASCII）；可选 PlantUML `c4-model/dynamics/C4-Dynamic-<Scenario>.puml` |
| 命名 | 一文件一场景；`<Scenario>` PascalCase / 连字符 |
| 样式 | `!include ../../../developer/c4-model/style.puml`（与现有动态图一致） |
| 粒度 | 参与者落到 **Container 或关键类**（Controller / Service / 外部系统），勿画到字段级 |
| 与代码 | 步骤编号对应真实 HTTP/WS 路径与方法名；代码漂移则先改图 |
| 不做 | 不为每个 CRUD 单独开图；不为纯 UI 动效单独开图（除非跨进程） |

推荐图骨架（对齐现有 AI / Chat 动态图）：

```plantuml
@startuml C4-Dynamic-Example-Scenario
!include ../../../developer/c4-model/style.puml
title 动态 — <一句话场景>

actor User as user
participant "Web / API" as ui <<ui>>
participant "…Controller" as ctrl <<java>>
participant "…Service" as svc <<java>>
database "…" as db <<db>>

user -> ui: 1. …
ui -> ctrl: 2. POST /api/…
ctrl -> svc: 3. …
svc -> db: 4. …
svc --> ctrl: 5. …
ctrl --> ui: 6. 2xx

@enduml
```

## 2. 覆盖矩阵（现状）

| 产品 | 现有 Dynamic | 核心流程数（估） | 缺口优先级 |
|------|--------------|------------------|------------|
| ai | 6 | 7+ | P2（Pipeline / MCP / 多模态） |
| iam | 5 | 6 | P2（STS / TOTP） |
| chat | 4 | 7 | P1（消息 + Socket） |
| portfolio | 3 | 7 | P1（下单→清算） |
| three | 1 | 5 | P3（航线 / 主题） |
| commerce | **0** | 7 | **P0** |
| ml | **0** | 7 | **P0** |
| lowcode | **0** | 7 | **P1** |
| shared | **0** | 5 | **P1**（AgentLoop / 编排） |

现有文件索引：

- ai — `Chat-Tools` · `Rag-Ask` · `Document-Upload` · `A2A-Message` · `Iam-Native-Sign-In` · `Scim-Provisioning`
- iam — `Overview` · `Sso-Login` · `Native-Pkce-Login` · `Policy-Evaluation` · `Scim-Provisioning`
- chat — `Auth-Login` · `Iam-Sign-In` · `Post-Create-Feed` · `Search-FTS`
- portfolio — `Auth-Login` · `Portfolio-Aggregate` · `Quotes-Subscribe`
- three — `Globe-Bootstrap`

## 3. 各产品核心流程与建议图

### 3.1 ai（对话与智能体）

| 核心流程 | 入口（代码） | 建议图 | 优先级 |
|----------|--------------|--------|--------|
| Chat + Tools（SSE） | `ChatStreamController` / tools | 已有 `Chat-Tools` | — |
| RAG 问答 | `RagController` `/chat/stream` | 已有 `Rag-Ask` | — |
| 文档上传 | `RagController` upload | 已有 `Document-Upload` | — |
| A2A | `A2aMessageController` | 已有 `A2A-Message` | — |
| Pipeline / 自定义 Agent 调用 | `PipelineController` · `AgentController` · `AgentProfileController` | **新增** `C4-Dynamic-Pipeline-Invoke.puml` | P2 |
| MCP 客户端对话 | `McpClientController` + `:shared-mcp` | **新增** `C4-Dynamic-Mcp-Client-Chat.puml` | P2 |
| 多模态（图/音） | `ImageController` · `AudioController` · `VisionController` | **新增** `C4-Dynamic-Multimodal-Generate.puml`（可合并一图） | P3 |

关键片段（共享循环，Pipeline 图应显式引用）：

```24:42:Sources/shared/llm/src/main/java/com/lab/llm/loop/AgentLoop.java
  /** Runs one user turn and returns the final assistant text. */
  public String run(String userMessage, ToolCallback[] tools, LoopOptions options) {
    return run(userMessage, tools, options, null, null);
  }

  /** Runs one user turn with conversation and system prompt. */
  public String run(
      String userMessage,
      ToolCallback[] tools,
      LoopOptions options,
      String conversationId,
      String systemPrompt) {
    Objects.requireNonNull(userMessage, "userMessage");
    LoopOptions opts = options == null ? LoopOptions.defaults() : options;
    String prompt = maybeCompress(userMessage, opts);
    ChatClient client =
        chatClientProvider.create(new LoopClientRequest(opts, tools, conversationId, systemPrompt));
    return client.prompt().user(prompt).call().content();
  }
```

### 3.2 iam（身份与访问）

| 核心流程 | 入口 | 建议图 | 优先级 |
|----------|------|--------|--------|
| SSO / OIDC | Spring AS `/oauth2/*` | 已有 `Sso-Login` | — |
| Native PKCE | Login + ASWebAuth | 已有 `Native-Pkce-Login` | — |
| 策略求值 | `PolicyController` | 已有 `Policy-Evaluation` | — |
| SCIM | `ScimUserController` | 已有 `Scim-Provisioning` | — |
| STS AssumeRole / 换票 | `StsController` → `TokenExchangeService` | **新增** `C4-Dynamic-Sts-Token-Exchange.puml` | P2 |
| TOTP 登记 / 校验 | `TotpController` | **新增** `C4-Dynamic-Totp-Challenge.puml` | P3 |

### 3.3 chat（社交与即时通讯）

| 核心流程 | 入口 | 建议图 | 优先级 |
|----------|------|--------|--------|
| 本地 / IAM 登录 | `AuthController` | 已有 | — |
| 发帖 → Feed | `PostsController` | 已有 `Post-Create-Feed` | — |
| 搜索 | `SearchController` | 已有 `Search-FTS` | — |
| **私信 / 群消息 + Socket.IO** | `ChatsController` · `MessagesController` · `ChatSocketGateway` | **新增** `C4-Dynamic-Messaging-Realtime.puml` | P1 |
| 通话信令 | `CallsController` | **新增** `C4-Dynamic-Call-Signaling.puml` | P2 |
| 媒体上传 | `MediaController` | 可并入 Messaging 或单独 P3 | P3 |

### 3.4 commerce（电商）— 零动态图，P0

| 核心流程 | 入口 | 建议图 | 优先级 |
|----------|------|--------|--------|
| 注册 / 登录 | `/api/users` · `userController` | `C4-Dynamic-Auth-Login.puml` | P0 |
| 浏览商品 | `/api/products` | 可并入 Checkout 前置，或省略 | P3 |
| **购物车 → 下单** | `/api/cart` · `/api/orders` · `createOrder` | **`C4-Dynamic-Cart-Checkout.puml`** | P0 |
| 推荐 | `/api/recommendations` | `C4-Dynamic-Recommend.puml` | P2 |
| AI Agent 调用 | `/api/ai/agents` | `C4-Dynamic-Ai-Agent-Invoke.puml` | P2 |
| Admin 商品 / 订单 | `apps/admin` + 同 API | `C4-Dynamic-Admin-Catalog.puml` | P2 |

路由挂载：

```93:98:Sources/commerce/server/src/index.ts
app.use('/api/products', productRoutes);
app.use('/api/cart', cartRoutes);
app.use('/api/users', userRoutes);
app.use('/api/orders', orderRoutes);
app.use('/api/recommendations', recommendationRoutes);
app.use('/api/ai/agents', aiAgentRoutes);
```

下单核心（图中应出现：校验用户 → 计价 → 写 Order → 清空 Cart）：

```6:49:Sources/commerce/server/src/controllers/orderController.ts
export const createOrder = async (req: any, res: any) => {
  try {
    const { userId } = req.params;
    const { orderItems, shippingAddress, paymentMethod } = req.body;
    // …
    const order = new Order({
      userId,
      items: detailedItems,
      totalAmount,
      status: 'pending',
      shippingAddress,
      paymentMethod,
    });

    await order.save();

    await Cart.findOneAndUpdate({ userId }, { $set: { items: [] } });
```

### 3.5 portfolio（财富与投组）

| 核心流程 | 入口 | 建议图 | 优先级 |
|----------|------|--------|--------|
| 登录 / 聚合 / 行情 WS | 已有三图 | — | — |
| **下单 → 成交 → 清算 / 支付** | `TradeOrderController` · `SettlementController` · `PaymentController` | **`C4-Dynamic-Order-Settle-Pay.puml`** | P1 |
| 持仓 / 现金 | `PositionController` 等 | 可并入上图 | P2 |

### 3.6 ml（机器学习平台）— 零动态图，P0

| 核心流程 | 入口 | 建议图 | 优先级 |
|----------|------|--------|--------|
| 推荐召回 / 排序 | `recommendation/controller/api.py` | `C4-Dynamic-Recommend-Rank.puml` | P0 |
| Vision 审核 / 预测 | `vision/controller/api.py` | `C4-Dynamic-Vision-Moderate.puml` | P1 |
| **RAG 流式查询** | `rag/controller/query.py` 等 | **`C4-Dynamic-Rag-Stream-Query.puml`** | P0 |
| 图像 / 视频异步任务 | image_playground · video | `C4-Dynamic-Generate-Job.puml` | P2 |
| Speech（含 WS） | `speech/controller/api.py` | `C4-Dynamic-Speech-Transcribe.puml` | P2 |

### 3.7 lowcode（低代码）— 零动态图，P1

前端单仓，动态图以 **浏览器内协作对象** 为主（Canvas Store / Persist / Export）：

| 核心流程 | 入口 | 建议图 | 优先级 |
|----------|------|--------|--------|
| 打开画布 + 拖入组件 | `canvas.tsx` · `component.store.ts` | `C4-Dynamic-Canvas-Compose.puml` | P1 |
| 应用模板 | `template-gallery.tsx` | 可并入 Compose | P2 |
| 导出代码 | `code-export.tsx` | `C4-Dynamic-Code-Export.puml` | P1 |
| 历史 / 本地持久化 | `history.store.ts` · `persistence.manager.ts` | 可并入 Compose | P2 |

### 3.8 three（三维）

| 核心流程 | 入口 | 建议图 | 优先级 |
|----------|------|--------|--------|
| Globe 启动 | 已有 `Globe-Bootstrap` | — | — |
| 航线动画 | `flight-arc.ts` | `C4-Dynamic-Flight-Arc.puml` | P3 |
| 明暗主题路由 | `globe.routes.ts` | 省略或并入 Bootstrap 注释 | P3 |

### 3.9 shared（Agent 运行时）

无 `docs/design/shared/`。建议二选一：

1. 新建 `docs/design/shared/c4-model/`（库级真相源），或  
2. 图仍放在 **ai** 分册，标题标明 `:shared-llm` / `:shared-agent`。

| 核心流程 | 入口 | 建议图 | 优先级 |
|----------|------|--------|--------|
| AgentLoop 多轮工具 | `AgentLoop.java` | `C4-Dynamic-Agent-Loop-Turn.puml` | P1 |
| OrchestrationCore 路由工人 | `OrchestrationCore.java` | `C4-Dynamic-Orchestration-Workers.puml` | P2 |
| MCP ToolCallback 装配 | `McpToolCallbackSource` | 可并入 MCP Client 图 | P2 |

## 4. 落地排期（建议）

### Phase A — P0（先补「零图」产品主路径）

1. commerce `C4-Dynamic-Cart-Checkout.puml` + `C4-Dynamic-Auth-Login.puml`
2. ml `C4-Dynamic-Rag-Stream-Query.puml` + `C4-Dynamic-Recommend-Rank.puml`
3. 更新各产品 `c4-model/README.md`（若有）文件列表

### Phase B — P1（金钱 / 会话 / 共享运行时）

1. chat `C4-Dynamic-Messaging-Realtime.puml`
2. portfolio `C4-Dynamic-Order-Settle-Pay.puml`
3. lowcode `C4-Dynamic-Canvas-Compose.puml` + `C4-Dynamic-Code-Export.puml`
4. shared/ai `C4-Dynamic-Agent-Loop-Turn.puml`

### Phase C — P2+

iam STS/TOTP；ai Pipeline/MCP；commerce Recommend/Admin；ml Vision/Speech/Job；three Flight-Arc。

每张图 **1 Draft PR = 1 图（或同产品紧密相关的 ≤2 图）**，标题形如
`Document cart checkout sequence`（explore-workspace 英文）或与仓库文档语言一致。

## 5. 示例 diff（Phase A 起点）

以下为建议新增文件的完整初稿；合并前请对照最新 Controller 路径核对步骤编号。

### 5.1 commerce — Cart → Checkout

路径：`docs/design/commerce/c4-model/C4-Dynamic-Cart-Checkout.puml`

```diff
--- /dev/null
+++ b/docs/design/commerce/c4-model/C4-Dynamic-Cart-Checkout.puml
@@ -0,0 +1,48 @@
+@startuml C4-Dynamic-Cart-Checkout
+!include ../../../developer/c4-model/style.puml
+title 动态 — 购物车结算下单
+
+actor Customer as user
+participant "Web / Mobile\nNext / Expo" as ui <<ui>>
+participant "Express API\n:server" as api <<node>>
+participant "cartController" as cart <<node>>
+participant "orderController\ncreateOrder" as order <<node>>
+database "MongoDB" as db <<db>>
+
+== 加购 ==
+user -> ui: 1. Add to cart
+ui -> api: 2. POST /api/cart/...
+api -> cart: 3. mutate cart
+cart -> db: 4. upsert Cart.items
+cart --> ui: 5. 200 cart
+
+== 下单 ==
+user -> ui: 6. Checkout
+ui -> api: 7. POST /api/orders/:userId
+api -> order: 8. createOrder
+order -> db: 9. load User + Products
+order -> db: 10. insert Order (pending)
+order -> db: 11. clear Cart.items
+order --> ui: 12. 201 Order
+ui --> user: 13. Order confirmation
+
+@enduml
```

### 5.2 ml — RAG 流式查询

路径：`docs/design/ml/c4-model/C4-Dynamic-Rag-Stream-Query.puml`

```diff
--- /dev/null
+++ b/docs/design/ml/c4-model/C4-Dynamic-Rag-Stream-Query.puml
@@ -0,0 +1,36 @@
+@startuml C4-Dynamic-Rag-Stream-Query
+!include ../../../developer/c4-model/style.puml
+title 动态 — ML RAG 流式查询
+
+actor User as user
+participant "ml/web\nAngular" as ui <<ui>>
+participant "FastAPI\n:8000 rag" as api <<python>>
+participant "Vector store\n/ embeddings" as vec <<python>>
+participant "LLM provider" as llm <<external>>
+
+user -> ui: 1. Ask question
+ui -> api: 2. POST rag stream query
+api -> vec: 3. Retrieve chunks
+vec --> api: 4. Top-k context
+api -> llm: 5. Prompt + context
+llm --> api: 6. Token stream
+api --> ui: 7. SSE / chunked answer
+ui --> user: 8. Streamed reply
+
+@enduml
```

### 5.3 shared — AgentLoop 单轮（建议放 ai 或 shared）

路径（方案 2）：`docs/design/ai/c4-model/C4-Dynamic-Agent-Loop-Turn.puml`

```diff
--- /dev/null
+++ b/docs/design/ai/c4-model/C4-Dynamic-Agent-Loop-Turn.puml
@@ -0,0 +1,34 @@
+@startuml C4-Dynamic-Agent-Loop-Turn
+!include ../../../developer/c4-model/style.puml
+title 动态 — shared AgentLoop 单轮工具调用
+
+participant "Product ChatClient\nbridge" as bridge <<java>>
+participant "AgentLoop\n:shared-llm" as loop <<java>>
+participant "LoopChatClientProvider" as provider <<java>>
+participant "Spring AI\nChatClient" as client <<java>>
+participant "ToolCallback[]\n(MCP / system)" as tools <<java>>
+participant "LLM API" as llm <<external>>
+
+bridge -> loop: 1. run / stream(user, tools, opts)
+loop -> loop: 2. maybeCompress
+loop -> provider: 3. create(LoopClientRequest)
+provider --> loop: 4. ChatClient
+loop -> client: 5. prompt.user.call/stream
+client -> llm: 6. Chat (+ tool schemas)
+llm --> client: 7. tool_call? / tokens
+client -> tools: 8. execute tools (if any)
+tools --> client: 9. tool results
+client -> llm: 10. continue
+llm --> client: 11. final tokens
+client --> loop: 12. content / Flux
+loop --> bridge: 13. assistant text
+
+@enduml
```

### 5.4 README 索引补丁（developer）

```diff
--- a/docs/developer/c4-model/README.md
+++ b/docs/developer/c4-model/README.md
@@ -49,6 +49,8 @@
 - 一文件一场景 — 关键运行路径单独成图
 
 现有产品动态图均已落在各 `docs/design/{product}/c4-model/` 根下。
+
+补充排期与缺口清单见 [Sequence-Diagram-Plan.md](./Sequence-Diagram-Plan.md)。
```

## 6. 验收标准

- [ ] Phase A 四张图可本地 `plantuml -tpng` 渲染，且步骤与代码路径一致  
- [ ] commerce / ml 分册 README（若存在）列出新 Dynamic 文件  
- [ ] 不为「仅改字段」的领域图重复开 Dynamic  
- [ ] shared 运行时图明确模块坐标（`:shared-llm` / `:shared-agent`）  
- [ ] 发现 `Sources/lowcode/web/pnpm-lock.yaml` 等嵌套 lock 噪音时，文档步骤仍指向**根 workspace 解析结果**

## 7. 参考

- [C4 动态图命名](./README.md#动态图命名)
- [C4-PlantUML Dynamic](https://github.com/plantuml-stdlib/C4-PlantUML)
- 现成范例：[`docs/design/ai/c4-model/C4-Dynamic-Chat-Tools.puml`](../../design/ai/c4-model/C4-Dynamic-Chat-Tools.puml)、[`docs/design/chat/c4-model/C4-Dynamic-Post-Create-Feed.puml`](../../design/chat/c4-model/C4-Dynamic-Post-Create-Feed.puml)
