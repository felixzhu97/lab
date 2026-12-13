# References

lab 横切权威源。身份协议以本页与 [iam](../design/iam/References.md) 为准；产品增量见各分册。

## 目录

1. [产品分册](#产品分册)
2. [目标册](#目标册)
3. [概念释义](#概念释义)
4. [规范性引用文件](#规范性引用文件)
   1. [国家标准与行业标准](#国家标准与行业标准)
   2. [国际标准](#国际标准)
   3. [协议与技术规范](#协议与技术规范)
5. [参考文献](#参考文献)
   1. [指南与最佳实践](#指南与最佳实践)
   2. [专著](#专著)
   3. [论文](#论文)
6. [检索工具](#检索工具)

## 产品分册

1. [AI — 对话与智能体](../design/ai/References.md)
2. [Chat — 社交与即时通讯](../design/chat/References.md)
3. [Commerce — 电商交易](../design/commerce/References.md)
4. [IAM — 身份与访问](../design/iam/References.md)
5. [Lowcode — 低代码创作](../design/lowcode/References.md)
6. [ML — 机器学习平台](../design/ml/References.md)
7. [Portfolio — 财富与投组](../design/portfolio/References.md)
8. [Three — 三维可视化](../design/three/References.md)

## 目标册

见 [Goals.md](../design/Goals.md)。不得当作现行架构。

## 概念释义

1. **DDD** — 以统一语言与限界上下文承载复杂业务。
   https://www.domainlanguage.com/ddd/

2. **统一语言** — 业务与代码共用词表。
   https://martinfowler.com/bliki/UbiquitousLanguage.html

3. **限界上下文** — 模型与语言一致适用的边界。
   https://martinfowler.com/bliki/BoundedContext.html

4. **C4** — Context / Container / Component / Code。
   https://c4model.com/

5. **OAuth 2.0** — 委托授权；不定义登录语义。
   https://oauth.net/2/

6. **OIDC** — 基于 OAuth 的身份层。
   https://openid.net/developers/how-connect-works/

7. **JWT** — 可验签的紧凑声明。
   https://jwt.io/introduction

8. **SCIM** — 跨域用户与组供给。
   https://scim.cloud/

9. **OpenAPI** — HTTP API 机器可读契约。
   https://www.openapis.org/what-is-openapi

10. **零信任** — 持续验证，不默认信任网络位置。
   https://csrc.nist.gov/pubs/sp/800/207/final

11. **ISMS** — 信息安全管理体系（ISO/IEC 27001）。
   https://www.iso.org/standard/27001

12. **CI** — 频繁合并并自动验证。
   https://martinfowler.com/articles/continuousIntegration.html

## 规范性引用文件

> 注日期引用仅该版本适用；不注日期引用适用最新版（含修改单）。

### 国家标准与行业标准

1. GB/T 35273—2020 信息安全技术 个人信息安全规范
   https://openstd.samr.gov.cn/bzgk/std/newGbInfo?hcno=4568F276E0F8346EB0FBA097AA0CE05E

2. GB/T 22239—2019 信息安全技术 网络安全等级保护基本要求
   https://std.samr.gov.cn/

3. GB/T 25069—2022 信息安全技术 术语
   https://std.samr.gov.cn/

### 国际标准

1. ISO/IEC 27001:2022 Information security management systems — Requirements
   https://www.iso.org/standard/27001

2. ISO/IEC 27002:2022 Information security controls
   https://www.iso.org/standard/75652.html

### 协议与技术规范

1. IETF RFC 6749:2012, The OAuth 2.0 Authorization Framework
   https://www.rfc-editor.org/rfc/rfc6749

2. IETF RFC 7636:2015, PKCE
   https://www.rfc-editor.org/rfc/rfc7636

3. IETF RFC 7519:2015, JWT
   https://www.rfc-editor.org/rfc/rfc7519

4. IETF RFC 7643:2015, SCIM Core Schema
   https://www.rfc-editor.org/rfc/rfc7643

5. IETF RFC 7644:2015, SCIM Protocol
   https://www.rfc-editor.org/rfc/rfc7644

6. OpenID Connect Core 1.0
   https://openid.net/specs/openid-connect-core-1_0.html

7. IETF RFC 9110:2022, HTTP Semantics
   https://www.rfc-editor.org/rfc/rfc9110

8. IETF RFC 9457:2023, Problem Details for HTTP APIs
   https://www.rfc-editor.org/rfc/rfc9457

9. OpenAPI Specification 3.1
   https://spec.openapis.org/oas/latest.html

## 参考文献

### 指南与最佳实践

1. OWASP Top 10
   https://owasp.org/www-project-top-ten/

2. OWASP ASVS
   https://owasp.org/www-project-application-security-verification-standard/

3. IETF RFC 9700:2025, OAuth 2.0 Security BCP
   https://www.rfc-editor.org/rfc/rfc9700

4. OWASP Cheat Sheet Series
   https://cheatsheetseries.owasp.org/

5. Google AIP
   https://google.aip.dev/

6. C4-PlantUML
   https://github.com/plantuml-stdlib/C4-PlantUML

7. DDD Reference
   https://www.domainlanguage.com/ddd/

### 专著

1. Evans, E. *Domain-Driven Design*. Addison-Wesley, 2003
   https://www.domainlanguage.com/ddd/

2. Vernon, V. *Implementing Domain-Driven Design*. Addison-Wesley, 2013
   https://www.oreilly.com/library/view/implementing-domain-driven-design/9780133039900/

3. Fowler, M. *Patterns of Enterprise Application Architecture*. Addison-Wesley, 2002
   https://martinfowler.com/books/eaa.html

4. Newman, S. *Building Microservices*. 2nd ed. O’Reilly, 2021
   https://www.oreilly.com/library/view/building-microservices-2nd/9781492034018/

5. Kleppmann, M. *Designing Data-Intensive Applications*. O’Reilly, 2017
   https://www.oreilly.com/library/view/designing-data-intensive-applications/9781491903063/

6. Richardson, C. *Microservice Patterns*. Manning, 2018
   https://www.manning.com/books/microservices-patterns

7. Gamma, E., et al. *Design Patterns*. Addison-Wesley, 1994
   https://www.oreilly.com/library/view/design-patterns-elements/0201633612/

### 论文

1. Parnas, D. L. On the Criteria to Be Used in Decomposing Systems into Modules. *CACM*, 1972
   https://dl.acm.org/doi/10.1145/361598.361623

2. Dijkstra, E. W. The Structure of the “THE”-Multiprogramming System. *CACM*, 1968
   https://dl.acm.org/doi/10.1145/363095.363143

3. Dragoni, N., et al. Microservices: Yesterday, Today, and Tomorrow. 2017
   https://arxiv.org/abs/1606.04036

## 检索工具

1. 国家标准全文公开系统
   https://openstd.samr.gov.cn/

2. 国家标准信息公共服务平台
   https://std.samr.gov.cn/

3. TC260
   https://www.tc260.org.cn/

4. 金标委
   https://www.cfstc.org/

5. 中国人民银行
   https://www.pbc.gov.cn/

6. IETF RFC Editor
   https://www.rfc-editor.org/

7. ISO
   https://www.iso.org/

8. W3C Technical Reports
   https://www.w3.org/TR/
