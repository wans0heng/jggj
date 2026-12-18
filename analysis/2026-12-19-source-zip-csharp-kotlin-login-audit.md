# 2026-12-19 用户源码归档：C# 登录与 Kotlin 网关/TCP 对照

## 输入与范围

- 输入：本轮上传的 `源码.zip`（约 150 MB，解压总量约 555 MB，7044 个归档条目）。
- 核心原始源码：`ZxGame/Login.cs`、`ZxProtocol/Messages/CSLogin.cs`、`ZxProtocol/Messages/CSAccountReconnect.cs`。
- Kotlin 对照：`android-test-server/app/src/main/java/net/zxgl/testserver/ClientGatewayProtocol.kt`、`GameTcpProtocolServer.kt`。
- 本报告只记录已直接读取的代码事实；不把历史注释、日志或协议字符串当作运行时调用链证明。

## C# 源码事实

### TCP 30101 CSLogin

`CSLogin.cs` 明确声明 UID 为字段 3、Token 为字段 4；序列化代码分别使用 `WriteString(3,...)`、`WriteString(4,...)`。消息 ID 为 30101。

`ZxGame/Login.cs:HandleCSLogin` 手工解析 protobuf wire type，读取 field 3 到 uid、field 4 到 token。若 UID 缺失则设置为 `guest`，随后不验证 token，直接构造 `SCLogin`，设置 `ResultCode=0`、服务器时间和时区并发送 30102。该实现不构成密码或 SDK token 的可信认证。

### TCP 30103 CSAccountReconnect

`CSAccountReconnect.cs` 声明 UID field 3、Token field 4、HumanId field 12（int64）。`ZxGame/Login.cs:HandleAccountReconnect` 读取 UID 和 HumanId，按 HumanId 查角色，再检查 UID 非空、角色存在、未处于删除保护期、角色 Uid 与请求 UID 相等；成功后恢复会话并返回 30104 result=0。此处没有验证 field 4 Token，也没有服务端票据校验。因此这属于 UID + 角色 ID 归属检查，不是强认证重连。

### 角色查询/角色进入

`HandleCharQuery` 使用 `sess.Uid` 调用 `RoleDb.ListByUid`。
`HandleCharLogin` 对角色不存在、角色 ID 非法和 UID 不匹配分别拒绝；UID 不匹配返回 35005。它对“角色属于当前会话 UID”的授权检查是有价值的，但前提是会话 UID 已由可信登录建立。由于旧 `HandleCSLogin` 本身不验证凭据，角色属主检查不能弥补登录入口缺陷。

## 当前 Kotlin 对照（GitHub 分支 `server-0.5.17-protocol-repair`）

### HTTP 网关

`ClientGatewayProtocol.kt` 的 `/login` 仅接受 POST `application/x-www-form-urlencoded`，严格要求 username/password 两个字段，校验账号 `[A-Za-z0-9_]{3,16}` 和密码长度 6..32。使用 WebAccountAuth 校验密码，成功后签发短期随机票据；失败响应不返回 UID。

`/roleList` 要求 Authorization Bearer，解析并验证票据后，以票据关联 accountId 查询角色，不依赖调用者提供的 UID 参数。

### TCP 30101 / 30103

`GameTcpProtocolServer.kt` 的 30101 从 CSLoginIdentity 解析身份声明，并通过 TcpLoginTicket.authenticate + 数据库 consumeAuthTicket 验证服务端签发票据；失败关闭连接，成功后才绑定 activeAccountId 并回 30102。

30103 当前拒绝旧式 UID 免密重连，日志明确记录“UID 免密重连已删除”。这是安全封闭措施，不是完整重连功能。后续应设计服务端签发、可撤销、短期、绑定账号与角色的重连票据，不能恢复仅凭 UID/HumanId 的旧路径。

30201 角色查询要求 activeAccountId；30207 角色进入按已认证账号 ID 检查角色归属。由此避免客户端直接指定 UID 越权。

## 差异与结论

| 项目 | C# 原始行为 | Kotlin 当前行为 | 结论 |
|---|---|---|---|
| 30101 | UID 缺失可落到 guest；不验证 Token 即成功 | 验证短期服务端票据 | Kotlin 安全性更严格；不能照搬旧逻辑 |
| 30103 | UID + HumanId + 角色归属检查；不验证 Token | 暂时拒绝 | 安全封闭正确，但重连兼容尚未完成 |
| 30201 | 按会话 UID 查角色 | 按已认证 accountId 查角色 | 身份来源更可信 |
| 30207 | 检查角色 UID 属主 | 检查角色 accountId 属主 | 都有属主校验，Kotlin身份链更强 |

## 下一步

1. 从 C# `Program.cs`、`Net.cs`、`GatewayHost.cs` 和账号/角色数据库代码继续梳理 HTTP → TCP → 角色的身份映射。
2. 读取 Kotlin `CSLoginIdentity`、`TcpLoginTicket` 与票据数据库实现，确认 field 3/4 映射、票据一次性消费和 UID/account 绑定的边界测试。
3. 不把网页账号名、SDK UID 或游戏角色 UID 视为同一标识，除非存在可信绑定记录。
4. 只在获得客户端实际票据交接证据后实现 30103 安全重连；不得恢复 UID 免密。

## 归档安全注意

压缩包内含 `gateway.pfx`、数据库/备份及大量 `bin/obj` 构建产物。未将这些二进制、密钥或数据库上传至仓库；本次只提交本分析文档。


## 2026-12-19 深入核查：旧网关 Token 生成与验证缺口

### GatewayHost.cs / ZxGateway/Program.cs

- 进程内 GatewayHost.Respond 的 GET /login 从 query 读取 uid（缺省值 a12580），生成 zxlt2|uid|timestamp|expiry|...|publicIp|... 形式的字符串并直接返回 ret=0、UID、Token 和游戏服地址端口。
- 时间戳与过期时间由网关当前时间计算，过期窗口为 1,800,000 毫秒（30 分钟）；字符串中另含固定字面量、_publicIp 和固定尾部摘要样式字符串。当前源码证据只证明“拼接并返回”，不证明该值是有效签名 Token。
- 独立 ZxGateway/Program.cs 存在同类 zxlt2 生成逻辑。ZxGame/Login.cs 的 30101 与 30103 handler 都未验证该 Token；在本次扫描的 ZxGame、ZxGateway、ZxProtocol C# 源文件中，未找到对应 zxlt2 解析/签名校验实现或 HMAC/SHA256 token verifier。此结论限定于上述源码目录与本次检索范围，不外推到归档外部组件。
- /rolelist 在该网关实现中固定返回 {"ret":0,"roleList":[],"serverNum":1}，因此它只是占位响应，不是按账号查角色的真实接口。
- /recommendserverlist 返回单个固定区服信息；/servermaintenanceinfo 返回固定维护状态结构；getversion 返回版本字段。这些响应可用于还原客户端接口形状，但不能证明有真实账号或角色认证。

### 对重连的补充判断

- CSAccountReconnect 的 protobuf 定义确有 Token field 4，但 HandleAccountReconnect 实际只读取 UID field 3 和 HumanId field 12；field 4 在 handler 中没有参与任何判断。
- 因此不能把旧 Token 字段“存在”解释成重连认证，也不能把旧网关生成的 zxlt2 token 直接当作 Kotlin 服务端票据。

### 对当前 Kotlin 兼容工作的影响

1. 保持 /login 不接受 GET UID/token 作为密码登录替代品，不恢复 UID 免密。
2. 真实登录仍以网页账号密码验证后签发本服务短期票据；TCP 30101 只接受服务端签发且绑定账号 UID 的票据。
3. 30103 应另行设计可撤销、短期、绑定 accountId + roleId 的重连票据，并在客户端可携带字段确认后再实现；不能复用未验证的旧 field 4。
4. 旧 C# /rolelist 是空数组占位；Kotlin /roleList 的真实角色列表必须继续按已认证账号查库，不能为了响应旧占位接口而退化成空列表。

### 本次检查边界

- 已直接读取进程内 GatewayHost.cs、Login.cs、CSAccountReconnect.cs，并扫描归档内 ZxGame、ZxGateway、ZxProtocol 的 C# 源文件。
- 没有运行 C# 服务端，没有解密/使用归档中的证书或数据库，没有修改认证实现，也没有构建 APK。
