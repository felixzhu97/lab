# Glossary | Zero Trust · 零信任

> 统一语言。列仅为 **名称 / Name**、**定义 / Definition**。  
> 名称：中文在前、英文在后。定义：中文在上、英文换行；定义含举例。  
> 本册为**目标态**词表；现行身份用语以 [`../../Glossary.md`](../../Glossary.md) 为准。

## Business Domains | 业务域总览

| 名称 / Name | 定义 / Definition |
| ----------- | ----------------- |
| 零信任 / Zero Trust | 不默认信任网络位置，持续验证主体、设备与请求上下文后再放行（如：NIST SP 800-207）。<br>Do not trust network location by default; continuously verify subject, device, and request context before allowing access. (e.g. NIST SP 800-207). |
| 身份与访问 / Identity & Access | 认证、授权、令牌生命周期与策略求值所在的限界上下文（如：IAM 作为策略决策点）。<br>Bounded context for authentication, authorization, token lifecycle, and policy evaluation. (e.g. IAM as policy decision point). |
| 资源访问 / Resource Access | 受保护资源侧拦截请求并向策略决策点求值的限界上下文（如：AI / Chat / ML 策略执行点）。<br>Bounded context where protected resources intercept requests and evaluate against the policy decision point. (e.g. AI / Chat / ML policy enforcement points). |
| 审计 / Audit | 收录签发、访问与吊销等安全事件的可核查记录（如：带 `traceparent` 的审计记录）。<br>Verifiable records of issue, access, and revocation events. (e.g. audit records with `traceparent`). |

## Domain Kernel | 领域内核

| 名称 / Name | 定义 / Definition |
| ----------- | ----------------- |
| 策略决策点 / Policy Decision Point (PDP) | 求值访问策略并返回允许或拒绝的权威点（如：IAM 策略引擎）。<br>Authoritative point that evaluates access policy and returns allow or deny. (e.g. IAM policy engine). |
| 策略执行点 / Policy Enforcement Point (PEP) | 在资源边界拦截请求、校验令牌并向 PDP 求值的执行点（如：AI API 资源服务器）。<br>Enforcement point that intercepts requests at the resource boundary, validates tokens, and queries the PDP. (e.g. AI API resource server). |
| 访问令牌 / Access Token | 授权访问受保护资源的令牌；目标态须携带正确受众与可选发送方约束（如：`aud=ai` 的 JWT）。<br>Token authorizing access to protected resources; target state requires correct audience and optional sender constraint. (e.g. JWT with `aud=ai`). |
| 令牌受众 / Token Audience | 令牌预期消费方标识（如：`ml`）。<br>Identifier of the intended token consumer. (e.g. `ml`). |
| 发送方约束 / Sender Constraint | 将令牌绑定到持有证明密钥的客户端，降低被盗 Bearer 复用风险（如：DPoP `cnf.jkt`）。<br>Binds a token to a client that holds a proof key, reducing reuse of stolen Bearer tokens. (e.g. DPoP `cnf.jkt`). |
| 令牌交换 / Token Exchange | 将主体令牌兑换为受众更窄、权限更小的下游令牌（如：RFC 8693；`act=ai`）。<br>Exchanges a subject token for a narrower-audience, reduced-privilege downstream token. (e.g. RFC 8693; `act=ai`). |
| 下游令牌 / Downstream Token | 令牌交换产出的、面向特定下游受众的短时凭证（如：AI 调用 ML 时的 `aud=ml`）。<br>Short-lived credential produced by token exchange for a specific downstream audience. (e.g. `aud=ml` when AI calls ML). |
| 策略引擎 / Policy Engine | 根据主体、动作与资源求值访问决定的领域服务（如：Deny > Allow > 隐式拒绝）。<br>Domain service that evaluates an access decision from principal, action, and resource. (e.g. Deny > Allow > implicit deny). |
| 访问决定 / Access Decision | 策略求值结果及其原因码（如：Allow / Deny + reasonCode）。<br>Outcome of policy evaluation and its reason code. (e.g. Allow / Deny + reasonCode). |
| 访问请求 / Access Request | 主体对资源执行动作的请求描述（如：principal · action · resource）。<br>Description of a principal performing an action on a resource. (e.g. principal · action · resource). |
| 审计记录 / Audit Record | 按事件种类追加、并与追踪标识关联的安全事件记录。<br>Security event record appended by kind and correlated with a trace identifier. |

## Domain Events | 领域事件

| 名称 / Name | 定义 / Definition |
| ----------- | ----------------- |
| 令牌已签发 / Token Issued | 访问令牌或下游令牌签发完成的事实（如：含受众与 `traceparent`）。<br>Fact that an access or downstream token has been issued. (e.g. includes audience and `traceparent`). |
| 令牌已吊销 / Token Revoked | 令牌族被吊销、不得再用于访问的事实。<br>Fact that a token family has been revoked and must not authorize access. |
| 访问已评估 / Access Evaluated | 策略执行点完成一次拦截与求值的事实（如：outcome + `traceparent`）。<br>Fact that a policy enforcement point completed one intercept-and-evaluate cycle. (e.g. outcome + `traceparent`). |

## Protocols & Standards | 协议与标准

| 名称 / Name | 定义 / Definition |
| ----------- | ----------------- |
| DPoP / DPoP | Demonstrating Proof of Possession：用私钥证明持有令牌的发送方约束机制（RFC 9449）。<br>Demonstrating Proof of Possession: sender-constraining mechanism proving token possession with a private key (RFC 9449). |
| 追踪父标识 / Traceparent | W3C Trace Context 中跨服务关联一次调用链的请求头字段（如：审计汇入 SIEM）。<br>W3C Trace Context request header field that correlates a call chain across services. (e.g. audit export to SIEM). |
| mTLS / mTLS | 双向 TLS：通信双方均出示证书，用于私网下游调用加固。<br>Mutual TLS: both parties present certificates; used to harden private downstream calls. |
