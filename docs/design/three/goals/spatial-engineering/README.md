# Goals

Spatial Engineering · 空间工程（目标态）。总册 [../../Goals.md](../../Goals.md)；现行 [../../c4-model/](../../c4-model/) · [../../Glossary.md](../../Glossary.md)；相关 [../spatial-ai/](../spatial-ai/)。

## 目录

1. [目标](#目标)
2. [图册](#图册)
3. [边界](#边界)

## 目标

把地球仪收束为工程工作台：在场景中反向生成应用骨架（包目录、空聚合、仓储接口、OpenAPI 草案、测试壳），并投影基础设施拓扑以便观察。两条路径共用场景图与场景操作；AI 可转自然语言为场景操作，但不取代统一语言与活文档。

词表见 [Glossary.md](Glossary.md)；权威源见 [References.md](References.md)。

## 图册

1. `C4-Spatial-Engineering-Target.puml` — 容器目标态
2. `C4-Code-Domain-Model-Spatial-Engineering-Target.puml` — 领域模型
3. `C4-Code-Domain-Model-Spatial-Engineering-Target-Relations.puml` — 领域关系

![C4-Spatial-Engineering-Target](png/C4-Spatial-Engineering-Target.png)

![C4-Code-Domain-Model-Spatial-Engineering-Target](png/C4-Code-Domain-Model-Spatial-Engineering-Target.png)

## 边界

1. 本册不得写入现行 `c4-model`。
2. 生成器不臆造业务规则或基础设施实现细节。
3. 生成队列节点须能对应 Glossary；无法命名则拒绝。
4. 现行文档与源码约束场景；场景不得擅自改写 Glossary 或 User Story Map。
