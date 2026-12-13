# References

Zero Trust · 零信任（目标）— 目标态身份与访问。总册 [../../../References.md](../../../References.md)；现行 IAM 分册 [../../References.md](../../References.md)；工作区目标索引 [../../../Goals.md](../../../Goals.md)。

## 目录

1. [概念释义](#概念释义)
2. [规范性引用文件](#规范性引用文件)
   1. [国家标准与行业标准](#国家标准与行业标准)
   2. [国际标准](#国际标准)
   3. [协议与技术规范](#协议与技术规范)
3. [参考文献](#参考文献)
   1. [指南与最佳实践](#指南与最佳实践)
   2. [产品与平台文档](#产品与平台文档)
   3. [专著](#专著)
   4. [论文](#论文)

## 概念释义

1. **零信任** — 持续验证，不默认信任网络位置。
   https://csrc.nist.gov/pubs/sp/800/207/final

2. **策略决策点 / 策略执行点** — PDP 求值；PEP 拦截并强制执行。
   https://csrc.nist.gov/pubs/sp/800/207/final

3. **Token Exchange** — 兑换短期、受众受限凭证。
   https://www.rfc-editor.org/rfc/rfc8693

4. **DPoP** — 发送方约束令牌，证明密钥持有。
   https://www.rfc-editor.org/rfc/rfc9449

5. **JWT** — 可验签的紧凑声明。
   https://jwt.io/introduction

6. **JWKS** — 发布验签公钥集合。
   https://www.rfc-editor.org/rfc/rfc7517

7. **Trace Context** — 跨服务关联追踪标识。
   https://www.w3.org/TR/trace-context/

8. **OAuth 2.0** — 委托授权；与登录语义分离。
   https://oauth.net/2/

## 规范性引用文件

> 注日期引用仅该版本适用；不注日期引用适用最新版（含修改单）。

### 国家标准与行业标准

1. GB/T 22239—2019 信息安全技术 网络安全等级保护基本要求
   https://std.samr.gov.cn/

2. GB/T 25069—2022 信息安全技术 术语
   https://std.samr.gov.cn/

3. GB/T 20984—2022 信息安全技术 信息安全风险评估方法
   https://std.samr.gov.cn/

4. GB/T 35273—2020 信息安全技术 个人信息安全规范
   https://openstd.samr.gov.cn/bzgk/std/newGbInfo?hcno=4568F276E0F8346EB0FBA097AA0CE05E

### 国际标准

1. ISO/IEC 27001:2022 ISMS Requirements
   https://www.iso.org/standard/27001

2. ISO/IEC 29115:2013 Entity authentication assurance framework
   https://www.iso.org/standard/45138.html

3. ISO/IEC 24760-1:2019 Identity management — Terminology and concepts
   https://www.iso.org/standard/77582.html

### 协议与技术规范

1. NIST SP 800-207 Zero Trust Architecture
   https://csrc.nist.gov/pubs/sp/800/207/final

2. IETF RFC 8693:2020, OAuth 2.0 Token Exchange
   https://www.rfc-editor.org/rfc/rfc8693

3. IETF RFC 9449:2023, OAuth 2.0 Demonstrating Proof of Possession (DPoP)
   https://www.rfc-editor.org/rfc/rfc9449

4. IETF RFC 7519:2015, JWT
   https://www.rfc-editor.org/rfc/rfc7519

5. IETF RFC 7517:2015, JWK
   https://www.rfc-editor.org/rfc/rfc7517

6. IETF RFC 8705:2020, OAuth 2.0 Mutual-TLS Client Authentication and Certificate-Bound Access Tokens
   https://www.rfc-editor.org/rfc/rfc8705

7. IETF RFC 6749:2012, OAuth 2.0
   https://www.rfc-editor.org/rfc/rfc6749

8. W3C Trace Context
   https://www.w3.org/TR/trace-context/

9. OpenID Connect Core 1.0
   https://openid.net/specs/openid-connect-core-1_0.html

## 参考文献

### 指南与最佳实践

1. NIST SP 800-207 Zero Trust Architecture
   https://csrc.nist.gov/pubs/sp/800/207/final

2. NIST SP 800-63-4 Digital Identity Guidelines
   https://csrc.nist.gov/pubs/sp/800/63/4/final

3. IETF RFC 9700:2025, OAuth 2.0 Security BCP
   https://www.rfc-editor.org/rfc/rfc9700

4. OWASP ASVS
   https://owasp.org/www-project-application-security-verification-standard/

5. OWASP OAuth 2.0 Cheat Sheet
   https://cheatsheetseries.owasp.org/cheatsheets/OAuth2_Cheat_Sheet.html

6. C4 Model
   https://c4model.com/

### 产品与平台文档

1. Spring Authorization Server
   https://docs.spring.io/spring-authorization-server/reference/

2. Spring Security OAuth2 Resource Server
   https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/index.html

3. Google BeyondCorp
   https://cloud.google.com/beyondcorp

4. Google Cloud IAM overview
   https://cloud.google.com/iam/docs/overview

### 专著

1. Richer & Sanso. *OAuth 2 in Action*. Manning, 2017
   https://www.manning.com/books/oauth-2-in-action

2. Parecki. *OAuth 2.0 Simplified*. 2018
   https://www.oauth.com/

### 论文

1. Fett et al. A Comprehensive Formal Security Analysis of OAuth 2.0. *CCS*, 2016
   https://arxiv.org/abs/1601.01229

2. Ward & Beyer. BeyondCorp: A New Approach to Enterprise Security. * ;login:*, 2014
   https://research.google/pubs/pub43231/
