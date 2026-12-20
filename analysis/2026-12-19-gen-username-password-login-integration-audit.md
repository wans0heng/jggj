# 2026-12-19：Gen 账号密码登录接入前置审计

## 目标流程

按用户确认的目标：原版客户端保留账号、密码输入界面；Gen 登录模块接收账号密码并安全提交测试服；服务端验证网页注册账号，按账号记录解析六位 UID；随后适配原版客户端网关登录响应、选区、角色列表与 TCP 登录。玩家不输入 UID。密码不得进入 GET query、SDK token 或 TCP protobuf token 字段。

## 当前服务端代码事实

检查 `android-test-server/app/src/main/java/net/zxgl/testserver/ClientGatewayProtocol.kt`：

- `POST /login` 已存在，要求 `application/x-www-form-urlencoded`，从 body 读取 username/password；UID 从数据库账号记录读取。可选客户端 UID 仅作一致性校验，不作为身份来源。
- 密码校验调用 `WebAccountAuth.verifyPassword`；日志只记录认证成功/失败及内部 accountId，不记录密码。
- `GET /login` 当前仍是旧客户端兼容分支：只接受 uid/serviceId/version/token，按六位 UID 查询账号，测试模式下免票据返回登录响应。它不验证账号密码。
- 登录成功响应由 `loginResponse(uid)` 生成，含 ret、cdk、token、uid、ts、lastLoginServerSId、serverStatus、serverName、debug、serverNum、result，以及 serverEntry() 的字段。
- 因此 POST 账号密码认证能力已经在服务端，但尚无证据证明原版客户端会调用它；现有 GET 登录路径也没有账号密码认证。

## 客户端侧直接证据

检查同一分支的 `analysis/client-login-server-flow-disassembly.txt`、`analysis/client-login-role-stringliterals.txt` 及 ILRuntime 登录方法报告：

1. 原版客户端包含两种登录 URL 模板：
   - `login?serviceId={1}&uid={2}&version={3}`
   - `login?serviceId={1}&uid={2}&version={3}&token={4}`
2. 原版客户端字符串包含 `https://lb.zxgl.net/game/login` 和本地改写目标 `http://127.0.0.1:19011/login`。
3. 已存档的原生 SDK 类型是 `WMOnePlugin.LoginCallback`；`onLoginSucceed(userId, token)` 接收平台 userId 与 token。此回调本身不是账号密码表单，也不能据此声称已找到名为 Gen 的账号密码 UI/SDK。
4. ILRuntime `GOEGame.LoginMod` 的 `OnCSLogin` 构造 `Message.CSLogin`，写 UID 和 Token 后调用 `Functions.Net.Send`。这属于网关之后的 TCP 登录，不应承载明文密码。
5. 当前活动 ClientPatch 只缓存网关成功响应中的 UID，并在目录 URL 缺 UID 时补 UID；没有已证实的账号密码 UI hook、POST body 生成、Gen 回调接入或 roleList Authorization 注入。
6. 当前 `.github/workflows/build-local-client-patch.yml` 只改 APK 的 `SERVER_LIST_HOST` 配置并重签；工作流说明中的“LoginMod local rewrite”只是路由说明，不代表已实现 POST 登录桥接。

## 结论与实施约束

- 不把现有 POST endpoint 等同于客户端已接通。
- 不把 OneSDK 的 userId/token 当成玩家输入的账号密码，也不把 SDK token 冒充网页账号密码验证。
- 下一步客户端工作必须定位用户所说的 Gen 登录模块的真实程序集/类型、账号密码输入回调、登录按钮处理及请求构造点；将账号密码通过 POST body 送到本地测试服，收到 UID 后再继续原版网关/选区流程。
- 在 Gen 接入完成前，不删除现有 GET 兼容分支，以免破坏当前客户端诊断路径；但不得将 GET UID 登录描述为账号密码登录。
- 登录成功后的 roleList 与 CSLogin 身份传递必须使用服务端绑定的 UID/会话信息；密码绝不进入 URL 或 TCP。
- 登录响应 JSON 字段是否完整，仍须结合目标客户端 LoginMod 的精确 JSON 解析方法和同版本抓包/日志验证；当前只确认服务端返回字段集合，不能宣称客户端已接受。

## 验证边界

本报告为仓库源码与已存档客户端反汇编的静态核查。没有修改客户端 APK、没有接入 Gen SDK/模块、没有执行设备登录测试。