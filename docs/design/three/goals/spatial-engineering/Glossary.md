# Glossary | Spatial Engineering · 空间工程

> 统一语言。列仅为 **名称 / Name**、**定义 / Definition**。  
> 名称：中文在前、英文在后。定义：中文在上、英文换行；定义含举例。  
> 本册为**目标态**词表；现行地球仪用语以 [`../../Glossary.md`](../../Glossary.md) 为准。场景操作语义与 [`../spatial-ai/Glossary.md`](../spatial-ai/Glossary.md) 对齐。

## Business Domains | 业务域总览

| 名称 / Name | 定义 / Definition |
| ----------- | ----------------- |
| 空间工程 / Spatial Engineering | 在三维场景中建模并反向生成应用骨架，同时管理、观察基础设施的工程工作台目标（如：从场景导出空聚合与 OpenAPI 草案）。<br>Engineering-workbench target that models in a 3D scene, reverse-generates application skeletons, and manages or observes infrastructure. (e.g. export empty aggregates and OpenAPI drafts from the scene). |
| 工程可视化 / SE Visualization | 工程场景、视图种类与场景节点所在的限界上下文（如：基础设施 / 领域 / 应用生成三视图）。<br>Bounded context for the engineering scene, projection kinds, and scene nodes. (e.g. infra / domain / app-generate projections). |
| 活文档 / Living Docs | 以现行 C4 等文档只读对照场景断言的限界上下文（如：核对容器图标识）。<br>Bounded context that read-only asserts the scene against as-built C4 and related docs. (e.g. check container diagram ids). |
| 运行拓扑 / Runtime Topology | 服务、端口、依赖与健康状态等运行描述所在的限界上下文（如：Compose 清单投影到场景）。<br>Bounded context for runtime descriptors: services, ports, dependencies, and health. (e.g. project Compose inventory into the scene). |

## Domain Kernel | 领域内核

| 名称 / Name | 定义 / Definition |
| ----------- | ----------------- |
| 工程场景 / Engineering Scene | 承载基础设施、领域与应用生成视图的聚合；接收场景操作并请求反向生成（如：`switchProjection` · `requestGenerate`）。<br>Aggregate hosting infra, domain, and app-generate views; accepts scene operations and requests reverse generation. (e.g. `switchProjection` · `requestGenerate`). |
| 视图种类 / Projection Kind | 工程场景当前投影模式：基础设施、领域或应用生成。<br>Current projection mode of the engineering scene: infrastructure, domain, or application generate. |
| 场景操作 / Scene Op | 对工程场景的一次结构化变更（如：摆放限界上下文占位）。<br>One structured change to the engineering scene. (e.g. place a bounded-context placeholder). |
| 场景节点 / Scene Node | 场景中的可导航实体，带节点标识与语义标签（如：semanticTag=AggregateRoot）。<br>Navigable entity in the scene with a node id and semantic tag. (e.g. semanticTag=AggregateRoot). |
| 场景边 / Scene Edge | 节点之间的关系边，可标记是否跨限界上下文。<br>Relationship edge between nodes; may mark cross-bounded-context links. |
| 领域意图 / Domain Intent | 节点上可选标注的限界上下文名与聚合名，供生成器对齐统一语言（如：boundedContext=iam）。<br>Optional node annotation of bounded-context and aggregate names so generators align with ubiquitous language. (e.g. boundedContext=iam). |
| 生成请求 / Generate Request | 触发反向生成的值对象，标明生成种类（如：骨架包 + 测试壳）。<br>Value object that triggers reverse generation and names the generate kind. (e.g. skeleton packages + test shells). |
| C4 断言 / C4 Assertion | 对照现行 C4 图标识的只读核对实体（如：diagramId=C2-Container）。<br>Read-only entity that checks against an as-built C4 diagram id. (e.g. diagramId=C2-Container). |
| 服务描述 / Service Descriptor | 运行拓扑中的服务名称、端口与健康状态。<br>Service name, port, and health in the runtime topology. |
| 工程场景应用 / Engineering Scene App | 工程师使用的三维工作台宿主（如：Angular · Three.js WebGPU）。<br>3D workbench host for engineers. (e.g. Angular · Three.js WebGPU). |
| 场景投影接口 / Scene Projection API | 接收场景操作、切换视图并对照现行文档与拓扑的接口。<br>Interface that accepts scene operations, switches projections, and checks as-built docs and topology. |
| 应用生成器 / Application Generator | 依据领域意图写出包目录、空聚合、仓储接口、OpenAPI 路径草案与测试壳；不臆造业务规则。<br>Writes package dirs, empty aggregates, repository interfaces, OpenAPI path drafts, and test shells from domain intent; does not invent business rules. |
| 应用骨架 / Application Skeleton | 生成器产出的可编译结构与契约壳，不含业务规则实现（如：空聚合 + 仓储接口）。<br>Compilable structure and contract shells produced by the generator, without business-rule implementations. (e.g. empty aggregate + repository interface). |

## Domain Events | 领域事件

| 名称 / Name | 定义 / Definition |
| ----------- | ----------------- |
| 应用骨架已导出 / Application Skeleton Exported | 生成器已写出路径列表并可供合并请求审查的事实。<br>Fact that the generator wrote a path list ready for merge-request review. |

## Engineering Rules | 工程约束

| 名称 / Name | 定义 / Definition |
| ----------- | ----------------- |
| 反向生成 / Reverse Generation | 由场景中的设计意图驱动仓库骨架写出；文档与源码约束场景，场景不得擅自改写 Glossary 或 User Story Map。<br>Writes repository skeletons from design intent in the scene; docs and source constrain the scene; the scene must not rewrite Glossary or User Story Map on its own. |
| 语义标签门禁 / Semantic Tag Gate | 进入生成队列的节点必须能对应 Glossary 术语；无法命名则拒绝生成。<br>Nodes entering the generate queue must map to Glossary terms; unnamed nodes are rejected. |
