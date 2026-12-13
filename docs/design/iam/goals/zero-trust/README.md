# Goals

Zero Trust · 零信任（目标态）。总册 [../../Goals.md](../../Goals.md)；现行 [../../c4-model/](../../c4-model/) · [../../Glossary.md](../../Glossary.md)。

## 目录

1. [目标](#目标)
2. [图册](#图册)

## 目标

IAM 为策略决策点；AI、Chat、ML 为策略执行点。令牌须带正确受众；跨产品调用经令牌交换收窄权限。DPoP 作发送方约束，降低 Bearer 盗用复用。审计关联 `traceparent` 收录签发、访问与吊销。

词表见 [Glossary.md](Glossary.md)；权威源见 [References.md](References.md)。

## 图册

1. `C4-Zero-Trust-Target.puml` — 容器目标态
2. `C4-Code-Domain-Model-Zero-Trust-Target.puml` — 领域模型
3. `C4-Code-Domain-Model-Zero-Trust-Target-Relations.puml` — 领域关系

![C4-Zero-Trust-Target](png/C4-Zero-Trust-Target.png)

![C4-Code-Domain-Model-Zero-Trust-Target](png/C4-Code-Domain-Model-Zero-Trust-Target.png)
