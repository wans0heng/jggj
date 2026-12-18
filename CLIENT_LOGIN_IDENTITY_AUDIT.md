# 客户端登录身份链路审计（2026-12-19）

## 审计范围

依据本地完整源码归档 `源码.zip`（解压目录 `ZxGame`、`ZxGateway`、`ZxProtocol`）及 Android 分支 `server-0.5.17-protocol-repair` 当前实现核对：

- C#：`ZxGame/GatewayHost.cs`、`ZxGateway/Program.cs`、`ZxGame/Login.cs`、`ZxProtocol/Messages/CSLogin.cs`
- Android：`ClientGatewayProtocol.kt`、`CSLoginIdentity.kt`、`GameTcpProtocolServer.kt`、`GameDatabase.kt`、`RegistrationWeb.kt`

## 已确认的链路

1. 客户端网关登录接口为 HTTP `GET /login`。C# 网关从 query string 读取 `uid`，缺省值为测试 UID；Android 网关从 `session.parameters["uid"]` 读取 UID。
2. C# 网关生成测试格式 `zxlt2` token，并将同一 UID、Token 返回 JSON；Android 网关也返回固定测试 ticket。两者均为测试网关，不是平台账号认证服务。
3. 客户端随后通过 TCP 消息 `30101 CSLogin` 登录。生成协议确认 field 3=`uid`、field 4=`token`；field 1/2 是 `snId`/`serverId`，field 5..22 是版本、设备及渠道元数据。
4. C# `Login.HandleCSLogin` 只解析并保存 UID，记录 Token，不校验 Token，随后返回成功 `30102 SCLogin`。Android `CSLoginIdentity.parse` 与 TCP handler 采用相同策略。
5. 后续角色查询按 UID 查找角色；角色创建把当前 Session UID 写入角色归属。故 UID 是当前测试服务端的账号主键，Token 并未形成实际认证边界。
6. Android 网关 `ClientGatewayProtocol.gatewayLogin` 当前调用 `GameDatabase.loginOrCreateAccount(uid)` 自动建档；网页注册则创建 `client_uid = "web:" + username`，并保存 PBKDF2 密码摘要。

## 网页账号与游戏客户端的实际关系

- 如果客户端实际发出的 `/login?uid=` 和 TCP `CSLogin.field3` 都使用完全相同的 `web:<username>`，Android 网关的 UID 查找会命中网页注册的账号记录，角色列表也会使用同一账号。
- 但当前客户端登录请求没有向 Android 网关提交网页密码；`gatewayLogin` 不校验 `web_username/password_hash`，而是按请求 UID 自动创建/查找账号。因此不能把仅仅传入 `web:<username>` 描述为安全的网页登录，也不能把固定测试 ticket 当成密码验证。
- 当前没有可直接检查的客户端登录 UI/SDK 源码或真实 HTTP/TCP 抓包，无法证明原版客户端允许用户把 SDK UID 改为 `web:<username>`。服务端协议字段支持该 UID 字符串，不等于客户端已经提供账号输入或身份转换能力。

## 安全边界与风险

- C# 网关允许调用方通过 query string 指定 UID；Token 是测试生成值。游戏 TCP 登录不验证 Token。
- Android 网关同样按 GET query UID 自动建档/查找，并返回固定测试 ticket；TCP 登录不验证 ticket。
- 因此任何能访问测试网关和 TCP 端口的调用方，都不能依赖 Token 阻止其冒用任意 UID。此设计仅可用于隔离的私人测试网络，不能公网部署或用于真实用户账号。
- 不应把网页密码放进 GET query、日志或明文 CSLogin 字段；也不应伪造平台 SDK 身份或声称完成了真实 SDK 登录。

## 下一步实施顺序

1. 获取客户端真实登录抓包：至少保留 `/login` 的脱敏 query 参数名（UID 值打码）、返回 JSON 字段名，以及随后 `30101` 的 protobuf 字段号/长度；禁止记录明文密码或完整 Token。
2. 检查客户端是否有可控的账号输入/登录回调或可配置 UID 来源。如果客户端不能控制 UID，则必须先做客户端侧合法接入，服务端单改不能完成网页账号登录。
3. 如要支持网页账号密码登录，新增独立 POST 凭据验证流程：按 `web_username` 查询 salt/hash、PBKDF2 校验、限流/失败延迟，并签发短期随机服务端会话凭证；客户端必须通过受保护流程取得凭证并把经过验证的 UID 绑定到游戏连接。不要沿用无认证 GET UID 入口作为生产登录。
4. 在身份验证实现前，保留当前测试网关仅用于隔离测试，并在 UI/文档明确“测试 UID 登录，不代表账号认证”。

## 结论

协议层已经确认 UID 字段位置，Android 服务端数据库也已具备网页账号记录；但客户端 UID 可控性和网页密码到游戏会话的安全认证桥接均未验证/未实现。当前状态是“服务端可按同一 UID 复用账号记录”，不是“网页注册账号已能安全登录原版客户端”。
