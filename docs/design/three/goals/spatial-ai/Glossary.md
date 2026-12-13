# Glossary | Spatial AI · 空间智能

> 统一语言。列仅为 **名称 / Name**、**定义 / Definition**。  
> 名称：中文在前、英文在后。定义：中文在上、英文换行；定义含举例。  
> 本册为**目标态**词表；现行地球仪用语以 [`../../Glossary.md`](../../Glossary.md) 为准。

## Business Domains | 业务域总览

| 名称 / Name | 定义 / Definition |
| ----------- | ----------------- |
| 空间智能 / Spatial AI | 三维场景、空间资产与场景操作贯通对话编排、机器学习与商品预览的目标能力（如：对话描述后在地球仪上放置 glTF）。<br>Target capability that joins 3D scenes, spatial assets, and scene operations across conversation, machine learning, and commerce preview. (e.g. place a glTF on the globe after a conversational description). |
| 三维可视化 / Visualization | 场景图、图层与航线等三维宿主所在的限界上下文（如：WebGPU 地球仪应用）。<br>Bounded context for the 3D host: scene graph, layers, and routes. (e.g. WebGPU globe app). |
| 对话与智能体 / Conversational AI | 会话、三维产物契约与场景工具编排所在的限界上下文（如：AI 场景 MCP 工具）。<br>Bounded context for sessions, 3D artifact contracts, and scene-tool orchestration. (e.g. AI scene MCP tools). |
| 机器学习平台 / ML Platform | 根据少量图片或视频生成空间资产的限界上下文（如：空间生成作业写入对象存储）。<br>Bounded context that generates spatial assets from few images or videos. (e.g. spatial generation job writing to object storage). |

## Domain Kernel | 领域内核

| 名称 / Name | 定义 / Definition |
| ----------- | ----------------- |
| 场景图 / Scene Graph | 以层级节点组织三维物体与变换、并按修订号应用操作的聚合（如：`applyOps` 后 revision++）。<br>Aggregate that organizes 3D objects and transforms as hierarchical nodes and applies operations by revision. (e.g. revision++ after `applyOps`). |
| 场景操作 / Scene Op | 描述对场景图一次结构化变更的值对象（如：kind + payload 放置资产）。<br>Value object describing one structured change to the scene graph. (e.g. kind + payload to place an asset). |
| 场景门面 / Scene Facade | 接收场景操作、解析空间资产引用并驱动宿主更新的接口（如：HTTPS · JSON）。<br>Interface that accepts scene operations, resolves spatial asset references, and drives host updates. (e.g. HTTPS · JSON). |
| 空间资产引用 / Spatial Asset Ref | 指向可加载空间资产的标识与种类（如：assetId + glTF）。<br>Identifier and kind pointing to a loadable spatial asset. (e.g. assetId + glTF). |
| 高斯溅射层 / Gaussian Splat Layer | 以高斯溅射表示的场景图层实体，可启用细节层次（如：SPZ / PLY 资产）。<br>Scene layer entity represented by Gaussian splats, optionally with level-of-detail. (e.g. SPZ / PLY asset). |
| 程序化地球层 / Procedural Globe Layer | 由主题驱动的程序化地球表面图层（如：themeId=bright）。<br>Procedural Earth surface layer driven by a theme. (e.g. themeId=bright). |
| 航线 / Flight Route | 由起点与终点定义的大圆航线实体（如：PVG → LHR）。<br>Great-circle route entity defined by origin and destination. (e.g. PVG → LHR). |
| 三维产物 / Three-D Artifact | 对话侧保存的三维结果元数据：资产标识、URI 与种类（如：会话中预览的 glTF）。<br>Conversation-side metadata for a 3D result: asset id, URI, and kind. (e.g. glTF previewed in a session). |
| 场景工具 / Scene Tool | 可被智能体调用以发出场景操作的命名工具（如：MCP 工具 `place_asset`）。<br>Named tool an agent can invoke to emit scene operations. (e.g. MCP tool `place_asset`). |
| 空间生成作业 / Spatial Gen Job | 从少量媒体生成空间资产并跟踪完成状态的聚合（如：图片→glTF）。<br>Aggregate that generates spatial assets from few media inputs and tracks completion. (e.g. images→glTF). |
| 模型制品 / Model Artifact | 可选的模型权重或其他训练产物 URI（如：作业附带的 ONNX）。<br>Optional URI for model weights or other training artifacts. (e.g. ONNX attached to a job). |
| 地球仪应用 / Globe App | WebGPU 宿主应用：程序化地球层、高斯溅射层与场景宿主（如：Angular · Three.js）。<br>WebGPU host application for procedural globe, Gaussian splat layers, and scene hosting. (e.g. Angular · Three.js). |

## Domain Events | 领域事件

| 名称 / Name | 定义 / Definition |
| ----------- | ----------------- |
| 资产已放置 / Asset Placed | 空间资产已挂入场景图且修订号已更新的事实（如：assetId + revision）。<br>Fact that a spatial asset has been mounted into the scene graph and the revision updated. (e.g. assetId + revision). |

## Protocols & Formats | 协议与格式

| 名称 / Name | 定义 / Definition |
| ----------- | ----------------- |
| WebGPU / WebGPU | 浏览器中面向现代 GPU 的图形与计算 API（目标宿主，相对现行 WebGL）。<br>Modern GPU graphics and compute API in the browser (target host versus as-built WebGL). |
| glTF / glTF | 面向实时渲染的三维资产传输格式；跨产品预览的唯一网格契约。<br>3D asset transmission format for real-time rendering; the sole mesh contract for cross-product preview. |
| SPZ / SPZ | 高斯溅射资产的紧凑存储格式之一（如：溅射层回源对象存储）。<br>One compact storage format for Gaussian splat assets. (e.g. splat layer origin fetch from object storage). |
| PLY / PLY | 点云或溅射相关几何的常见交换格式。<br>Common interchange format for point-cloud or splat-related geometry. |
| MCP / MCP | Model Context Protocol：向智能体暴露可调用工具与资源的协议（如：注册场景工具）。<br>Model Context Protocol: exposes invokable tools and resources to agents. (e.g. register scene tools). |
