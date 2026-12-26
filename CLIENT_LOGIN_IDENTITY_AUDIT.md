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


## 2026-12-19 运行日志补证：客户端网关 UID 与 30101 收包

本次重新检查用户上传的 `源码.zip`，发现归档中包含运行日志，而不只是源代码：

- `ZxUiShell/bin/Debug/net8.0-windows/gateway_requests.log`
- `ZxUiShell/bin/Debug/net8.0-windows/zxgame_console.log`
- `ZxGame/bin/Debug/net8.0/game_run*.log`
- `observe.ps1`（脚本说明其通过 ADB 启动包名 `com.pwrd.zxback.laohu`，并收集网关、游戏服及 logcat 关键行）

### 日志直接支持的事实

1. `gateway_requests.log` 中记录了真实格式的 GET 请求：`/login?serviceId=4001&uid=...&version=...&token=...`。日志中出现两类 UID：
   - 版本 `0.1.29` 的请求使用形如 `9_...` 的 UID；同一归档的 `game_run*.log` 也多次记录 `CSLogin uid=9_...`，随后成功发送 `30102` 并返回该 UID 下的角色列表（其中一份记录显示 2 个角色）。
   - 版本 `0.3.30` 的网关请求使用测试 UID `a12580`。
   - 文档不保存或复述日志中的完整 Token。
2. `zxgame_console.log` 记录了 0.3.30 客户端 TCP 连接后发送的 `30101 CSLogin`，请求体长度为 278 字节。服务端手写 wire-type 解析日志识别到 field 3 UID 为 `a12580`，field 4 是 144 字节字符串；同一条消息还出现 field 23，其值与 field 3 相同。日志中的 field 4 内容已从本审计中省略。
3. 该 30101 同时包含 field 1 `intl`、field 2 `1001`、field 5 `0.3.30`、field 6 Android OS 信息、field 11 `4001`、field 14 设备标识字段。这里仅保留必要的非凭据字段，不记录设备完整标识。
4. 同一运行日志较早的旧解析器曾因 `CodedInputStream: read past limit` 解析该 278 字节消息失败；改用按 protobuf wire type 消费字段的解析后，服务端成功读出 UID 并回包。原始生成类 `CSLogin.cs` 仅定义 field 1..22；field 23 不在该类的已声明字段中。
5. `Login.cs` 的运行时解析器只把 field 3、field 4 作为 UID/Token，其它字段按 wire type 跳过。因此 field 23 在当前登录身份提取中不参与 UID 选择；field 3 仍是当前服务端实际使用的 UID。

### 对网页账号桥接结论的修正

- 现在已有日志证据证明客户端确实会把网关返回的 UID 带入 TCP `CSLogin.field3`；这不再只是协议字段推断。
- 日志还证明至少存在非网页用户名形式的客户端 UID（`9_...`）以及测试网关 UID（`a12580`）。没有任何日志显示客户端提交 `web:<username>`，也没有日志显示网页密码被客户端验证。
- 因此，先前“客户端 UID 到 TCP UID 的传递尚无实证”这一缺口已经缩小：传递关系已由 0.3.30 测试运行日志直接证实；但“UID 从哪个 SDK/账号系统产生”“客户端是否能合法改为网页账号 UID”“网页密码如何安全认证”仍未证实。
- field 23 与 field 3 在这份 0.3.30 样本中值相同，只能记为观察到的重复值；其正式语义尚未从客户端定义或更多抓包确认，不能擅自命名。

### Android 当前实现对照与待办

- Android `CSLoginIdentity.parse` 从 protobuf 解码结果提取 field 3/4；未知字段由 wire decoder 消费，不依赖生成消息类的 1..22 字段访问器。这一实现方向可兼容日志中出现的额外 field 23。
- Android `CSLogin.kt` 是 1..22 字段的协议模型；它不应被误认为完整覆盖了客户端全部扩展字段。
- 下一步优先补一条回归测试：构造包含 field 3 UID、field 4 Token、额外 field 23 字符串的 30101 payload，验证身份提取仍取 field 3，且不会因未知字段破坏后续解析。随后检查 Android 服务端日志路径，确保不输出 Token 内容。
- C# 原始 `Login.cs` 当前有输出完整 Token 的日志语句。该日志方式不应移植到 Android 或生产环境；应只记录 UID 是否存在、Token 长度/字段是否存在等非凭据元数据。

### 本轮证据边界

这些是归档中的历史运行日志，能够证明当时该客户端与该 C# 测试服之间发生过上述请求/收包；不等于当前 Android APK 已经在真机复测，也不证明网页账号注册已接入客户端。


### field 23 回归测试已补充

- 已在 `LoginMessagePortTest.cs` 对应的 Kotlin 测试文件 `LoginMessagePortTest.kt` 增加 `csLoginIdentityIgnoresObservedExtraField23WhenReadingUid`。
- 测试构造 field 3 UID、field 4 token、field 23 同值字符串，断言 `CSLoginIdentity.parse` 仍只取 field 3/4。
- 提交：`35d8b42b3ee0de4166953f25deace02354c076da`。
- CI 尚未发现该提交对应的 push workflow run；因此测试已提交但尚未验证通过。


### Android 日志脱敏检查

已检查当前分支 `GameTcpProtocolServer.kt` 与 `ClientGatewayProtocol.kt`：
- TCP 登录日志只记录 `uidLength`、`tokenPresent`、accountId，不输出 Token 字符串。
- HTTP 网关日志只记录 `tokenLength`，不输出 Token 内容。
- 这一点与归档中原始 C# `Login.cs` 输出完整 Token 的旧日志不同；Android 当前实现没有照搬该凭据泄露日志。


### 网关请求链与旧版 C# 凭据日志风险（再次核对）

对照归档中的 `GatewayHost.cs`、`ZxGateway/Program.cs` 和网关请求日志：

1. 0.1.29 / 0.3.30 客户端日志可观察到接口链：`/getVersion` → `/login` → `/serverMaintenanceInfo`；后续还会重复请求版本信息。该顺序支持“网关登录后进入选服/维护状态检查”的流程判断。
2. 网关请求日志还出现 `/recommendserverlist`、`/rolelist` 相关处理逻辑；但当前归档请求日志并不能证明每次启动都成功调用这两个接口，不能据此声称完整选服流程已全部实测。
3. `GatewayHost.cs` 和旧 `ZxGateway/Program.cs` 将原始 request target（包含 query string）写入日志。由于 `/login` 的 query 包含 `token`，这会把完整凭据写到 `gateway_requests.log`。归档中确实存在该类日志行。此审计不复制任何 Token 值。
4. 旧 `ZxGateway/Program.cs` 读取客户端 query 中的 token，但当前 `Respond(/login)` 并未对该 token 做认证，而是按请求 UID 生成测试响应。换言之，收到 token 不等于验证 token。
5. `GatewayHost.cs` 与 `ZxGateway/Program.cs` 应将日志改为只记录 method/path、白名单 query 字段和请求 ID；对 `token`、凭据、设备标识等字段一律不记录。对已有历史日志，若曾共享到不可信位置，应删除副本并按真实认证系统能力评估凭据轮换。当前 Android 网关实现的日志已只记录 Token 长度，不输出 Token 内容。

### 本轮结论

- 已确认客户端网关接口调用序列和旧 C# 网关原始 URL 日志泄露风险。
- 仍未找到 SDK 登录回调或 SDK 身份映射源代码；UID 的上游产生者尚不能定论。
- 不改变登录认证行为；此轮仅更新审计结论和 CI 状态。


### SDK 源码/客户端二进制可用性盘点

再次盘点本次上传的 `源码.zip`：
- 归档目录主体是 `ZxGame`、`ZxGateway`、`ZxProtocol`、`ZxUiShell`、`ZxTools` 等服务端/工具工程。
- 未发现原版 Android 客户端 APK、DEX、客户端 AAR、客户端原生 SDK so 或 Unity/Android 客户端工程源码。
- 因此无法从这份归档直接追踪 UID 是由哪家 SDK 登录回调产生，也无法静态确认客户端是否存在自定义 UID 的入口。
- 协议中 `CSLogin` 的 field 1..22 与运行日志里额外出现的 field 23 仍需分别看待。另一个消息 `CSAccountReconnect` 的 field 23 在生成类中有自己的定义，不能把不同消息的相同字段号跨消息套用语义。
- 当前能确定的最小闭环是：历史日志观察到客户端向网关发送 UID，网关响应携带 UID，后续 TCP `30101` field 3 使用相同 UID。UID 上游来源、SDK 认证链和网页账号桥接仍缺少客户端侧证据。


### 2026-12-19：网页账号密码与测试 UID 自动建档边界复核

本轮直接读取 Android ClientGatewayProtocol.kt、GameDatabase.kt、CSLoginIdentity.kt、GameTcpProtocolServer.kt 与 RegistrationWeb.kt，确认以下实现细节：

1. RegistrationWeb 只负责网页 POST 注册；成功时调用 registerWebAccount(username, password.toCharArray())。数据库记录 client_uid = web:<username>，并保存 PBKDF2-HMAC-SHA256 密码摘要（160,000 轮、随机 salt）；没有明文密码列。
2. ClientGatewayProtocol.gatewayLogin 从 GET query 读取 uid，随后直接调用 loginOrCreateAccount(uid)；该调用对任意非空 UID 执行 INSERT OR IGNORE 并更新登录时间，不检查 web_username、password_salt 或 password_hash。
3. 同一 HTTP 网关响应返回固定测试 ticket；请求中的客户端 token 没有参与密码验证或签名验证。HTTP 网关日志只输出响应 token 长度，不输出内容。
4. TCP 30101 CSLogin handler 同样只提取 field 3 UID、field 4 token，随后调用 loginOrCreateAccount(uid) 并返回成功 SCLogin；没有验证 token，也没有检查该 UID 是否属于网页密码账号。
5. 因此网页账号的 PBKDF2 密码目前只在注册时生成和存储，没有任何游戏登录路径调用密码校验。只要某客户端/调用方能把 web:<username> 作为 UID 直接送入网关或 TCP 登录，就可能在没有网页密码的情况下命中该账号记录。这是当前测试 UID 登录模型的认证缺口，不是已完成的网页账号登录功能。
6. 由于 C# 参考服务端也采用 UID 自动建档并不验证 token，不能简单把 Android 端改成另一套认证行为后仍声称与原版 C# 登录等价。需要先明确产品目标：保持旧版测试协议兼容，还是增加明确的账号认证边界；两者应通过独立的登录模式/版本切换，不应混在一个默认入口中。

处理决定：本轮只补充审计，不擅自改变 30101 成功/失败响应协议，避免在没有客户端失败码与重试行为证据时造成无法登录。当前网关和 TCP 端口只能用于隔离私人测试网络；不得公开到公网，也不得把网页注册密码当成已经受游戏登录保护。

下一项代码工作：先从客户端实际抓包或登录 UI/SDK 接入点确认，客户端是否能在发送 /login 前完成独立密码认证、并安全携带短期服务端会话凭证；若不能，需要先完成客户端合法接入。生产方案应有密码验证、失败限流、随机短期会话凭证、会话绑定及过期撤销测试，不能把密码放入 GET query 或日志。


### 2026-12-19：当前分支账号密码网关与 TCP 票据链复核（更正旧实现描述）

本轮重新读取当前分支 `ClientGatewayProtocol.kt`、`CSLoginIdentity.kt`、`GameTcpProtocolServer.kt` 和 `GameDatabase.kt`。当前代码已不同于本文件前面记录的早期固定测试票据实现，准确状态如下：

1. HTTP `/login`（含 `/game/login` alias）只接受 POST `application/x-www-form-urlencoded`，严格要求唯一的 `username` 与 `password` 字段；账号规则为3–16位字母/数字/下划线，密码6–32位。GET 返回405，不再按 query UID 自动建档。
2. 服务端按 web_username 查询凭据，使用 PBKDF2 验证密码；未知账号执行 dummy PBKDF2。认证成功后签发随机短期票据，数据库保存票据 SHA-256 摘要；失败响应不返回 UID。
3. HTTP `/roleList` 只接受 Authorization Bearer 票据，解析票据摘要并确认未撤销、未过期后，按票据关联 accountId 返回角色；不再以任意 query UID 查询角色。
4. TCP `30101 CSLogin` 读取 field 3 UID 和 field 4 ticket。当前 handler 调用 `consumeAuthTicket`，要求票据有效、未过期、未使用且票据绑定 UID 与 field 3 一致；通过才设置 activeAccountId 并返回30102。失败则拒绝并关闭连接。票据在首次 TCP 登录时原子消费。
5. TCP `30103 CSAccountReconnect` 当前明确拒绝，直到实现同等强度的服务端认证票据重连；没有恢复 UID 免密入口。
6. 原版客户端历史日志仍显示它向 `/login` 发 GET，query 含 serviceId、uid、version、token。当前服务端要求 POST username/password，因此原版客户端与当前认证接口不兼容；旧 SDK token 的签发方、签名、audience、expiry 验证合同尚未证实，不能直接当作服务端票据。
7. 因此当前服务端账号密码认证和票据校验基础已经实现，但没有证据表明原版客户端能提交网页账号密码、取得此服务端票据并把票据正确带入 TCP field 4。不能宣称原版客户端账号密码登录已完成，也不能通过重新开放 GET UID 免密来制造兼容。

**下一步**：继续从原版客户端 IL2CPP/ILRuntime 登录请求构造、响应解析和 SDK callback handoff 证据中确认可接入点；若客户端没有可用账号密码入口，需要合法的客户端侧接入/补丁，让密码经 HTTPS POST 认证、将返回的服务端票据写入后续 CSLogin field 4，并以 field 3 的可信 UID 与票据绑定值一致。不得把密码放入 URL/TCP 明文字段，不得把未经验证的 SDK token 当票据。

本轮仅静态读取当前分支并更正审计文档；未修改认证代码、未触发 CI、未构建 APK、未做真机登录测试。


### 2026-12-19：客户端补丁能力边界与 CSLogin 票据交接点复核

本轮复核了当前客户端补丁构建工作流、既有 ILRuntime 方法体报告和登录路由报告，得到以下可执行结论：

1. 当前 `build-local-client-patch.yml` 只从原 APK 解出 `assets/config.txt`，仅把 `SERVER_LIST_HOST` 改为 `http://127.0.0.1:8787/game/`，随后重打包签名。它没有修改 ILRuntime 程序集、DEX 或 `libil2cpp.so`，因此这个配置补丁本身不可能把网页账号密码接入原版 SDK 登录流程，也不会把新网关票据写入 CSLogin。
2. 当前活动 ClientPatch 已有扩展仅处理网关 JSON UID 缓存、目录 URL UID 补全和角色选择辅助；没有已证实的登录表单 hook、SDK callback hook、LoginMod.OnCSLogin 替换或 TCP Token 改写能力。不能把现有 patch 描述成已具备账号密码桥接。
3. 已有同构建 ILRuntime 反汇编报告确认 `LoginMod.Start` 注册 `Events.Net.CSLogin` 到 `LoginMod.OnCSLogin`；`OnCSLogin` 创建 `Message.CSLogin` 并通过 `Functions.Net.Send` 发送。CSLogin protobuf 字段3是Uid、字段4是Token。该报告还记录从服务器登录 JSON/PlayerPrefs读取 token 的路径线索，但尚需用当前同一客户端构建再次验证完整数据流，不能推断任意新票据一定被写入该字段。
4. 当前原版客户端的HTTP网关URL为GET query模式；当前服务端安全接口要求POST username/password。客户端没有已确认的网页账号密码输入提交接口。把密码塞进GET query、SDK token字段或TCP CSLogin都不安全，也没有协议证据支持。
5. 现阶段最小可行接入方案应是对客户端登录层做受控改造：提供账号密码输入/安全提交（HTTPS POST）到网关；成功后保存短期服务端票据及其绑定UID；登录成功事件构造CSLogin时将服务端票据写入field4、field3使用票据绑定UID；账号切换/登出时撤销或替换票据。若现有补丁框架无法拦截ILRuntime方法，则需修改并重建对应ILProject/客户端脚本包，而不是只改 config.txt。
6. 原版旧SDK token只有在确认可信issuer、签名密钥/公钥、audience、expiry和撤销语义后，才可能走独立的服务端验证与换票流程；目前证据不足，不实现猜测式验签。

本轮没有修改服务端认证代码或客户端二进制；没有新APK、CI或真机验证。下一步需要继续定位同构建 ILProject 程序集的实际来源/可复用构建输入，并核对 `OnSCLoginGateway` 将响应 token 写入 PlayerPrefs 与 `OnCSLogin` 读取 token 的确切方法体数据流，随后评估可控客户端接入方式。


### 2026-12-19：HTTP roleList 与原版客户端请求模板的认证头兼容性阻断

本轮直接读取当前 `ClientGatewayProtocol.kt`，并与已提交的当前 APK URL 字符串模板清单交叉核对：

- 当前客户端字符串表中的角色目录模板是 `roleList?serviceId={1}&uid={2}&version={3}`，可确认其URL模板包含query UID，但该字符串本身不能证明HTTP请求是否另带Authorization header。
- 当前服务端 `/roleList` handler只接受GET/HEAD，但强制从 `session.headers[authorization]` 读取Bearer票据；缺失/无效票据返回401。随后根据票据解析accountId列出角色，完全不使用query UID作为身份。
- 目前没有找到当前APK的HTTP请求封装/调用点证据，证明它会把网关登录响应的 `token` 自动设置为 `Authorization: Bearer ...`。因此不能声称此endpoint已与原版客户端兼容。
- 安全边界：不应为了匹配URL模板而恢复按query UID返回角色。正确客户端侧方案是确认/实现HTTP header注入，把账号密码登录后获得的短期服务端票据作为Bearer头传给roleList；如果该API实际只是平台SDK角色上报/查询而非游戏角色列表，则应重新确认其业务用途和调用顺序，不能擅自让它返回游戏角色。
- 这与TCP 30101 field4票据是两个独立消费点：即使CSLogin.Token最终正确携带票据，也不代表HTTP roleList请求自动携带Authorization头。

**下一步**：继续追踪当前APK中 `roleList` URL模板的交叉引用、HTTP client request/header builder、请求调用者及返回JSON消费点；在确认前保持服务端Bearer要求，不开放UID查询。若客户端无法加header，则应在客户端补丁/脚本层实现header注入，或确认并取消不必要的roleList调用，而不是降低服务端身份校验。

本轮只做静态源码与既有字符串报告交叉核对并记录；没有修改服务端行为、没有CI/APK构建或真机验证。

### 2026-12-26：0.5.77 本地网关转发与凭据暴露面收紧

- 原版配置补丁将网关基址设为 `http://127.0.0.1:8787/game/`，而账号认证网关独立监听 19011。此前管理 HTTP 8787 没有把 `/game/*` 转发给 `ClientGatewayProtocol`，导致客户端按配置访问时无法到达新网关。
- 现已在管理 HTTP 路由增加 `/game/*` 本机回环转发；该路径来自远端非回环地址时返回 403。管理 API 与资源接口保持原路由。
- 19011 网关监听地址改为 `127.0.0.1`，不再暴露到局域网；8787 的网关代理同样只允许回环来源访问。
- `roleList` 不再接受 URL query 中的 token，只接受 Authorization Bearer；网关访问日志仅记录 path，不记录 query string。
- 代码提交：`a376ba9d`（路由与回环限制）、`dbdffe3b`（拒绝 query token）、`d56e1fa2`（0.5.77 / versionCode 129）。
- 0.5.77 的 Gradle APK 编译、版本命名及 Artifact 上传步骤均已成功；最终 workflow 清理步骤尚在执行，APK尚未提取和哈希核验。
- 此改动只修复本机配置路由与凭据暴露面，不代表原版客户端已经支持网页账号密码登录。原版 GET `/login` 仍返回 401；客户端仍需实现账号密码 POST、Bearer roleList 请求以及把短期票据写入 TCP CSLogin.field4。
- 真机路由、注册、登录、roleList、TCP 票据消费尚未执行；不得把 CI 编译成功等同于客户端登录通过。

### 2026-12-26：0.5.78 修正原版角色目录 JSON 层级

- 对照当前原版 ILProject 恢复报告，`UI_LoginServerList.LoadMyServerCallback` 将 `roleList` 交给 `ServerDataMgr.ParseMyServerConfig`；每项角色数据必须位于 `roleList[i].role`，而区服连接信息位于同一项外层。
- 旧实现把 `roleId/name/level/faceId` 等角色字段直接平铺在数组项上，并使用 `sid`，缺少客户端解析器实际读取的 `role.id/accountId/profession/name/level/headIcon/isForbid/lastLoginTime/forbidTime/forbidReason`，也缺少外层 `serverId/serverName/serverIp/serverPort/serverStatus/status`。即使认证成功，客户端也无法按预期解析我的区服角色项。
- 0.5.78 已按恢复的结构输出嵌套 `role` 和外层服务器连接字段；推荐服条目补齐 `serverLoadStatus/areaCode/whitelistStatus/maintenanceNotice/type/debug)。网关登录 JSON 补上 `debug` 与 `result.status`，对应 `ServerDataMgr.SetSelectServerData` 已确认读取的字段。
- 角色 `headIcon` 暂以数据库已有 `faceId` 填充；两者语义是否完全等价仍待客户端 UI 实测，故此映射不视为最终验证。
- 代码提交：`499b0612`；APK 版本：0.5.78 / versionCode 130（`26133d23`）。
- 该修正不改变认证：`roleList` 仍只接受 Bearer 短期票据。原版客户端的 HTTP 请求头是否携带 Bearer 仍未证实；因此不能声称原版客户端端到端登录已打通。

### 2026-12-26：原版 ClientPatch 目录钩子实物反编译复核

- 新执行的客户端网关追踪 run：`51870611047`，artifact：`17881941650`。已对 APK 中的唯一 ClientPatch 程序集逐个定向反编译；当前 bundle map 指向的程序集 SHA-256 `17b1635fb6faf655ec9fc9bda1b4c44fbdc4e84724b639c3624336d4a35bb19b` 反编译成功。
- 实际 `AccountDirectoryClient.OnGatewayLogin(json)` 只在 `ret == "0"` 且 JSON 存在 `uid` 时缓存 gatewayUID；不缓存 token。
- 实际 `AccountDirectoryClient.RewriteUrl(url)` 只处理 URL 中已有的 `uid=` 参数：参数值为空时填入 gatewayUID；参数值非空时原样返回。它不会添加 token query、Authorization Bearer header、Cookie，也不会改写请求方法。
- `DiagnosticPatch.OnGatewayLogin` 和 `RewriteDirectoryUrl` 仅委托上述两个方法。因此当前已映射的 ClientPatch 没有给 `roleList` 注入 Bearer 的能力。
- 原版 `LoginMod.OnCSLogin` 的已恢复代码会从 PlayerPrefs `login.ticket` 读取 field 4；成功网关 JSON 的 `token` 已由原版登录回调写入该键。因此 TCP 票据传递机制本身已经存在，服务端应向该客户端返回服务端签发的随机 token，而不是要求客户端另行修改 field 4 的写入代码。
- 端口路径已明确：登录、版本、维护请求由 LoginMod 重写到 `127.0.0.1:19011`；目录/选服/roleList 请求由 `SERVER_LIST_HOST=http://127.0.0.1:8787/game/` 提供，再经 DirectoryUrl 钩子处理。19011 和 8787 必须保持职责分离。
- 结论：0.5.78 修复了 roleList JSON 数据结构，但认证合同仍不兼容原版 roleList 请求：客户端不会发送 Bearer。不能通过声称已有 patch 会自动带 token 来掩盖这个问题。下一步需要在保持网页账号安全的前提下，决定并实现可控的本机测试身份路径，或扩展客户端 HTTP 请求层以支持 Bearer。


### 2026-12-26：按用户要求改为纯账号密码登录，不向客户端发票据

用户明确要求只保留账号密码登录，不需要 Token/Bearer/登录票据。按此要求，当前分支已开始替换此前“HTTP 无票据、TCP 仍校验 ticket”的不完整状态。

#### 新的登录合同

1. 客户端向本机网关发送 `POST /login`（或 `POST /api/auth/login`），JSON body 为 `username` 与 `password`。
2. 服务端按 PBKDF2-HMAC-SHA256 校验账号密码；失败不返回 UID。
3. 成功后返回原账号 UID 和原版网关所需的选服状态字段；响应中不返回 token、ticket 或 expiresAt。
4. 服务端仅在内存中创建一个 5 分钟的密码登录授权状态，绑定 UID 与 accountId。客户端不接收、不保存、不传输任何票据。
5. `GET /roleList?uid=...` 只在该 UID 存在有效密码登录状态时返回角色。
6. TCP `30101 CSLogin` 只读取原版已有 field 3 UID，并消费对应的服务端内存授权状态；不再解析、哈希或校验 field 4 token。
7. TCP 服务只绑定 `127.0.0.1`，与本机网关保持同机访问边界。此方案是私人单机测试用的无 bearer 认证设计，不可直接部署公网或跨设备使用。

#### 本轮代码提交

- `66acc29`：新增 `PasswordLoginGate`，实现仅保存在服务端内存的短时 UID/accountId 授权状态。
- `7908d9d`：账号密码登录成功后创建授权状态；roleList 必须匹配有效状态及数据库 accountId。
- `a6e6ecd`：TCP CSLogin 改为消费授权状态，不再要求 field 4 ticket；TCP 监听地址收紧为 loopback。
- `951deeb`：新增授权状态有效期、UID/accountId 绑定、TCP 消费一次性行为的单元测试。

#### 仍未完成的客户端工作

原版客户端现有流程仍然是 GET `/login?uid=...`，并由原有登录代码构造 TCP CSLogin。现有 ClientPatch 的 API18 没有账号密码输入/提交钩子；当前客户端尚未证明会调用 POST `/login`。因此即使服务端这套新合同构建通过，也不能声称原版客户端已能使用账号密码登录。

下一步需要在不破坏原有 ClientPatch 交易、市场、装备、技能等模块的前提下，扩展客户端登录 UI/调用链：让用户输入账号密码、POST 登录取得 UID，再触发原版既有登录流程并将 UID 写入 CSLogin field 3。field 4 不再承载服务端票据。完成前必须保留 GET UID 登录拒绝，不能回退免密。

本轮相关 workflow 正在构建/测试；尚无该轮新 APK、真机登录结果或端到端验证。


### 2026-12-26：原版 LoginMod 可复用的账号登录交接路径已确认

本轮从原版 ILProject 恢复的 `LoginMod` 代码（同一客户端构建）确认：

1. `LoginMod.OnCSLoginGateway(string uid, string serviceId, string token = null)` 是 public 方法。它设置 `Account = uid`，调用 `GameConfig.GetLoginUrl(uid, serviceId, token)`，再通过 `Main.Inst.LoadWebFile` 发起网关 GET。
2. `OnSCLoginGateway(jsonStr)` 在 `ret == 0` 时将 JSON 的 `uid` 写入服务器数据状态，将 JSON 的 `token` 写入 `PlayerPrefs["login.ticket"]`（如果 JSON 没有 token，则写入空字符串），然后调用 `PatchHost.GatewayLogin(jsonStr)` 并显示原版选服界面。
3. `OnCSLogin()` 中 SDK 分支是编译后固定为 `if (false)` 的不可达分支；实际走非 SDK 分支：`CSLogin.Uid = Account`，`CSLogin.Token = PlayerPrefs.GetString("login.ticket")`，然后发送原版 TCP 30101。因而只要把经密码验证的 UID 设置为 Account，field 3 就会携带该 UID；field 4 为空时可由当前服务端忽略。
4. `LoginMod.Inst` 是 public static 属性，`OnCSLoginGateway` 是 public，可作为补丁调用原版登录流程的明确交接点。推荐路径：补丁取得账号密码输入 -> POST `/login` 验证并返回 UID -> 调用 `LoginMod.Inst.OnCSLoginGateway(uid, GameConfig.SERVICE_ID, null)`。
5. 为兼容该原版方法随后发出的 GET `/login?uid=...`，Android 服务端现已调整为：GET 只有在同一 UID 存在由前一步密码 POST 创建的服务端内存授权状态时才返回成功；没有先完成密码验证的 UID-only GET 仍返回 401。该 GET 不签发 token，随后 TCP CSLogin 消费服务端内存授权状态。
6. 原版 UI 类型清单中存在 `GOEGame.Login.UI_LoginAccount` 与 `UI_LoginAccount_Base`，此前不能再简单断言客户端完全没有账号登录 UI。新一轮 workflow 正在提取这两个类型及其基类字段，确认它们是否已有用户名/密码输入框、按钮回调和账号验证逻辑。

相关服务端提交：
- `4b17ed7`：GET `/login` 仅允许作为密码 POST 成功后的兼容续接，不恢复 UID 免密。
- 先前 `66acc29` / `7908d9d` / `a6e6ecd` / `951deeb`：服务端内存授权、roleList 授权检查、TCP 无票据登录与测试。

边界：以上确认了原版 LoginMod 的 UID/TCP 交接点；还没有确认 `UI_LoginAccount` 的具体字段和按钮行为，也没有把账号密码 POST 接入原版客户端 UI。最新服务端构建/测试正在执行；客户端 UI 反编译工作正在执行。


### 2026-12-26：原版账号密码登录界面已恢复，确认真实输入控件

新 workflow `51878945250`（artifact `17884458867`）成功恢复同一构建的以下 ILProject 类型：

- `GOEGame.Login.UI_LoginAccount`
- `GOEGame.Login.UI_LoginAccount_Base`
- `GOEGame.Login.UI_LoginMain`
- `GOEGame.Login.UI_LoginServer`

确认的 UI 结构：
- `UI_LoginAccount_Base` 有两个真实输入控件：`m_inputAccount`、`m_inputPassword`，类型均为 `GameInputField`；另有 `m_btnEnter`。
- `UI_LoginAccount.OnShow` 将 `PlayerPrefs["login.user"]` 载入账号输入框，并删除 `PlayerPrefs["login.pswd"]`。
- 点击登录按钮的现有实现读取账号和密码，但把密码写入 `ILConst.LOGIN_VIDEO_PATH`，再编码成 `b:` + Base64Util.Encode(password) 作为 `OnCSLoginGateway` 的第三个 token 参数。这个旧实现最终把编码后的密码放入 GET 登录 URL 的 token query，不能继续沿用。
- SDK 登录自动分支同样是编译期 `if (false)`，正常运行时使用账号密码 UI 的非 SDK 分支。

这意味着无需新造登录页面。正确的客户端改造点已精确定位到 `UI_LoginAccount.OnClickEnterBtn`：保留原有账号/密码输入框和按钮，只把当前“Base64 密码塞进 GET token 参数”的调用改成 JSON POST `/login`；成功取回 UID 后调用 `LoginMod.Inst.OnCSLoginGateway(uid, GameConfig.SERVICE_ID, null)`。随后现有 LoginMod 会继续完成网关 JSON 解析、选服 UI、roleList 和 TCP 30101；field 4 将为空，服务端只用先前密码 POST 创建的内存授权状态放行。

**当前状态**：账号密码 UI、输入字段、按钮回调和 LoginMod UID 交接点均已确认；服务端 POST/GET continuation 与 TCP 无票据授权已实现。客户端 `OnClickEnterBtn` 的 POST 改造及重新打包 `script_lib.bundle` 仍未完成。不能把当前服务端 APK 描述为已完成原版客户端端到端登录。


### 2026-12-26：追查原版 Rod269 登录界面扩展

原版 `UI_LoginAccount.OnInit()` 还会调用 `Rod269Hook.Install(this)`。反编译确认该 hook 当前只做以下工作：
- 把 `Btn_注册` 接到 `Rod269Ui.OpenRegister`；
- 把 `Btn_找回密码` 接到 `Rod269Ui.OpenFindPwd`；
- 查找并绑定 `UI-RegisterPanel`、`UI-FindPwdPanel`。

因此 `Rod269Hook` 本身不是登录按钮的密码验证实现，不能误认为已有登录 POST。与此同时，原版 ILProject 中还存在 `Rod269Api`、`Rod269Req`、`Rod269Gate`、`Rod269Safe`、`Rod269Bind`、`Rod269Ui`、`Rod269Rules` 等同一 Rod269 子系统类型。已启动 workflow `51879517251`，继续提取这些类的完整方法体，重点确认是否已有可复用的 HTTP POST、账号注册/登录端点及 JSON 请求封装。该结果将决定是复用现有 Rod269 API 还是在原有客户端补丁扩展中新增最小登录请求。当前尚未修改客户端 ILProject 或生成客户端 APK。


### 2026-12-26：确认可复用的表单 POST 实现，服务端已兼容

完整反编译 `Rod269Api` / `Rod269Req` 后确认：
- `Rod269Api.Post(path, body, ok, err)` 会以后台线程发起 HTTP POST。
- `Rod269Api.Raw(true, ...)` 明确设置 `Content-Type: application/x-www-form-urlencoded`，写入请求体，读取响应后通过 `Main.Inst.RunOnMainThread` 执行回调。
- `Rod269Api.BaseUrl()` 读取 `GameConfig.SERVER_LIST_HOST`，当前本地客户端配置的 `http://127.0.0.1:8787/game/` 可直接使 `Post("login", ...)` 命中本机 `/game/login`。
- 因此客户端补丁可以直接调用既有 `Rod269Api.Post("login", "username=" + Esc(account) + "&password=" + Esc(password), success, error)`，无需另写 HTTP 网络层；成功回调解析 `uid` 后再调用 `LoginMod.Inst.OnCSLoginGateway(uid, GameConfig.SERVICE_ID, null)`。

服务端 `ClientGatewayProtocol.readJsonBody` 已于提交 `9fa6d239` 增加对 `application/x-www-form-urlencoded` 的解析，并将原版 Rod269 字段名 `loginName` 兼容映射为 `username`。因此最终客户端调用可使用 `username/password`；也兼容既有 `loginName/password` 字段约定。服务端 APK build run `51879851421` 成功，单元测试 run `51879851448` 成功；APK SHA-256 为 `69410043a7802bb0efeee574953b28066fc8231641432d7d138dd8add1d728ec`。

新的资产检查 run `51880067230` 正在读取原版 APK 的 UnityFS bundle，目标是定位包含 `script_lib.bytes` 与 `lib/ilproject.bytes` 的实际 TextAsset，确定如何只替换 ILProject 热更新程序集并保留其余资源。客户端登录按钮目前仍未改写、客户端 APK 尚未生成。


### 2026-12-26：原版账号密码登录客户端补丁已构建成功

workflow `51881245714` 成功完成，构建结果：
- 从原版 APK 的两个 `script_lib.bundle` 中提取并分别修改 `ILProject` TextAsset。
- 通过 Mono.Cecil 将 `UI_LoginAccount.OnClickEnterBtn(GameObject)` 改为调用 `Rod269PasswordLoginPatch.OnLoginSubmit(object)`；反编译复核两个程序集副本均确认新调用点。
- 新处理器从原界面的 `m_inputAccount` / `m_inputPassword` 读取账号密码，调用原版 `Rod269Api.Post("login", formBody, success, error)`，请求体为表单编码 `username/password`。成功后解析服务端 UID，并调用原版 `LoginMod.Inst.OnCSLoginGateway(uid, GameConfig.SERVICE_ID, null)`。不再执行旧的 Base64 密码 GET query 逻辑，也不保存密码。
- 同时把 `SERVER_LIST_HOST` 设置为 `http://127.0.0.1:8787/game/`，保留原版选服和 TCP 登录流程。
- APK 重新对齐、签名，并通过 `apksigner verify --verbose`。
- 原版 APK 来源 SHA 与新 APK SHA 已写入该 workflow artifact 的校验文件；当前新 APK 完整文件大小超过 2 GiB，单个 artifact 下载工具无法直接取回，因此已新增拆分工作流 `51881587830`，将生成两个可分别下载的 APK 分片及 SHA-256 校验说明。

**重要边界**：静态 IL 修改、bundle 回写、APK 重打包与签名验证均已通过；尚未在 Android 真机安装运行，也没有账号密码实际登录、角色列表或 TCP 30101 的端到端设备日志。因此当前状态是“客户端登录补丁构建成功”，不是“真机登录已验证”。
