# 2026-12-17 账号密码登录与令牌开关实现前审查

## 本轮结论

当前分支 `server-0.5.2-client-test-gateway` 的账号登录仍是 UID 测试模式，账号密码登录与令牌开关均未实现。本轮完成了网关、数据库、主界面和 TCP 登录入口的源码复核；没有修改 APK 业务代码，也没有发布新版本。

## 已核实的现状

### HTTP 网关

文件：`android-test-server/app/src/main/java/net/zxgl/testserver/ClientGatewayProtocol.kt`

- 网关只接受 GET/HEAD；POST 会返回 405。
- `/login` 从 query 参数 `uid` 读取客户端 UID。
- `gatewayLogin` 调用 `GameDatabase.loginOrCreateAccount(uid)`，缺少 UID 会直接失败。
- 响应 token 固定为 `zx-local-test-ticket`，不是随机签发的会话凭证。
- `/roleList` 只按 UID 查账号和角色。
- 文件注释明确说明当前网关不认证平台账号。

### SQLite 数据库

文件：`android-test-server/app/src/main/java/net/zxgl/testserver/GameDatabase.kt`

- schema version 仍为 1。
- `accounts` 仅保存 client_uid、创建/登录时间和状态。
- 没有 password hash、salt、token/session 表，也没有账号密码验证方法。
- `onUpgrade` 保留迁移骨架；后续必须增加真实的 v2 migration，不能删除既有账号/角色数据。

### TCP 登录

文件：`android-test-server/app/src/main/java/net/zxgl/testserver/GameTcpProtocolServer.kt`

- `CS_LOGIN(30101)` 从 protobuf field 3 取 UID。
- 收到后直接调用 `loginOrCreateAccount(uid)` 并绑定当前 socket 的 accountId。
- 当前 TCP 登录没有接收或验证 HTTP token，也没有与 HTTP 密码认证结果做会话绑定。
- 因此只在 HTTP 层增加密码登录，不能自动让 TCP 连接获得可信身份；必须设计 HTTP 登录后签发的凭证如何被客户端带入 TCP，以及对应 protobuf 字段证据。

### Android 管理界面

文件：`MainActivity.kt`

- 当前只有服务状态、启动/停止、资源设置和日志。
- 没有账号管理或令牌策略设置入口。
- 令牌策略如要可自由切换，应由持久化配置保存，而不是只存在内存或写死常量。

## 当前确认的令牌策略选择

本项目当前交互状态显示：

- 验证模式：`optional`（兼容模式）
- 有效期：`0`（永久）

该策略应解释为：在令牌机制接入后，允许旧测试客户端在无 token 时继续走兼容路径；携带 token 时必须验证其有效性。永久表示不因时间自动过期，但仍应支持主动撤销。此设置不等于免除账号密码验证，也不等于生产环境安全配置。

## 推荐实施顺序

1. **先做账号凭证存储**：数据库升至 schema v2，增加密码盐值与强哈希摘要字段；明文密码不得落库、不得写日志。迁移保留旧 UID 账号，旧账号标记为尚未设置密码。
2. **定义网关认证接口**：在确认客户端真实请求格式前，先实现独立、明确的测试注册/登录接口，不擅自把现有 GET /login 改成不兼容的参数格式。
3. **会话 token**：使用密码学安全随机数签发不可预测 token，数据库保存 token 摘要、创建时间、撤销状态；永久有效也必须支持注销/撤销。
4. **令牌策略配置**：将 required/optional/off 持久化；optional 只兼容旧测试路径，off 关闭 token 校验但不关闭账号密码验证；required 拒绝缺失或无效 token。
5. **HTTP 到 TCP 身份绑定**：必须先从客户端 IL/抓包确认 token 是否以及如何进入 CSLogin。确认 field/tag/wire type 后再实现 TCP token 验证；不能猜 protobuf 字段。
6. **验证**：数据库迁移保留旧角色、注册/登录/错误密码、token签发/撤销、三种策略、旧 UID 兼容、HTTP/TCP身份一致性，最后再构建 APK。

## 本轮未完成事项与边界

- 未确认客户端账号密码注册/登录请求的 URL、HTTP method、参数名、签名或错误码。
- 未确认客户端 TCP CSLogin 是否存在 token 字段；目前已知 UID 位于 field 3。
- 未实现密码哈希、token表、令牌策略配置、管理界面或TCP token验证。
- 未修改客户端 APK。
- 未进行 Android 真机运行测试。
- 不应将当前固定测试 ticket 描述为真实令牌认证。

## 下一步

优先从客户端现有 IL/资源/网络调用证据中定位账号密码登录接口与 CSLogin 的完整 protobuf 定义。取得请求格式和字段证据后，再按上述策略实现，避免服务端接口与客户端实际调用不匹配。
