# 2026-12-19：账号密码登录不再要求客户端提交 UID

## 用户界面约束

原版客户端登录界面只有账号和密码输入框，没有 UID 输入框。UID 是网页注册时由服务端分配并绑定到账号记录的六位数字身份。

## 修改内容

文件：`android-test-server/app/src/main/java/net/zxgl/testserver/ClientGatewayProtocol.kt`

提交：`6d54218a9ca439e5bb0b3d485c3f51b06a3757fd`

- POST `/login` 现在要求 `username`、`password`，UID成为可选字段。
- 成功验证密码后，响应UID始终来自数据库中的 `credentials.account.uid`。
- 若兼容客户端仍提交UID，则验证其与数据库绑定UID一致；不一致拒绝登录。
- 同步放宽表单解析器和遗留的body解析器，使其允许不带UID的账号密码请求。
- 密码不写入日志。

## 重要未决问题：原版客户端当前请求是 GET

用户提供的服务端日志显示 `HTTP GET /game/login -> 200`。当前网关GET分支只接受 `uid`、`serviceId`、`version`、`token`，并按UID查询账号；它不会验证账号密码。原客户端历史请求模板为 `login?serviceId={1}&uid={2}&version={3}`，因此UID可能由客户端SDK或登录适配层提供。

因此本次POST改动不能直接解释为已修复用户当前的GET登录失败。还需检查GET请求实际query（尤其UID是否存在、是否为网页注册分配的UID）、客户端账号密码表单到网关的调用链，以及GET响应体中的ret。HTTP状态200本身不代表登录成功；登录业务结果应检查JSON的ret。

## 验证状态

- 已提交代码；本报告提交时尚未运行/验收新的CI。
- 未做真实设备登录回归。
- 未宣称客户端登录已成功。
- 下一步：检查HTTP访问日志是否记录请求query字段（严禁记录密码），补充GET请求的参数/ret诊断；追查原版登录UI调用的SDK适配路径。确认账号密码在客户端侧如何被消费后，再决定是否需要客户端登录桥接，而不是盲目把GET改为匿名登录。

## 测试补充

- 更新 `ClientGatewayLoginParametersTest.kt`：验证原版账号密码表单（仅username/password）可通过参数解析；同时验证旧客户端可选UID仍被接受。
- 保留缺失账号/密码、未知字段、重复字段及非法UID拒绝用例。
- 测试提交：`747ad426c08916ce71b9c3c8240b3eaf59ea109a`。
- 新提交触发的 CI 尚待完成；此前对代码提交 `6d54218` 触发的构建和测试仍在运行中。

## 与原版客户端调用链的交叉核对

进一步对照仓库已有的 `CLIENT_LOGIN_IDENTITY_AUDIT.md`、`analysis/2026-12-17-ilruntime-loginmod-location.md` 和 `analysis/2026-12-17-loginmod-cslogin-delegate-writer-confirmed.md`：

- 原版客户端网关请求是GET `/login?serviceId=...&uid=...&version=...&token=...`，不是账号密码POST。
- 登录界面没有UID输入框并不意味着请求没有UID；UID由客户端登录/SDK链路自动取得并带入网关请求，随后由LoginMod写入TCP CSLogin field 3。用户不需要也不应该手工输入UID。
- 但现有证据并未证明这个SDK UID就是网页注册账号对应的UID，也未证明客户端把用户输入的网页账号密码提交给自建服务端。旧版客户端SDK token不能直接视为自建服务端票据。
- 当前用户目标是自建账号体系且不依赖官方SDK，因此仅改服务端POST不能让原版GET客户端自动完成网页登录。需要客户端侧登录适配：把现有账号密码输入框的值安全提交给自建网关，成功后用服务端返回的UID继续既有选服/CSLogin链路；不能要求用户增加UID输入框，也不能把密码塞进GET query或TCP Token字段。

## CI 与 APK 构建结果（2026-12-19）

针对提交 `747ad426c08916ce71b9c3c8240b3eaf59ea109a`：

- Android Test Server CI：run `50456867521`，结论 `success`。该工作流包含登录参数回归检查、网页注册回归测试、完整单元测试及 debug APK 构建。
- Android APK release build：run `50456867492`，结论 `success`。Actions artifact 上传步骤因仓库配额耗尽被跳过，但构建工作流已将APK与校验文件更新到私有测试 Release。
- 测试APK：`https://github.com/wans0heng/jggj/releases/download/testserver-v0.5.21/zx.server0.5.21.apk`
- SHA-256：`a7abb8b4f35c815a9c0d8026b5311a3a1dec411135f9538e9c08adc5bb0e24c2`
- Release：`https://github.com/wans0heng/jggj/releases/tag/testserver-v0.5.21`

CI通过只证明自动化测试和构建成功，不证明原版客户端已完成账号密码登录。当前GET客户端与POST网页账号认证之间仍缺客户端侧桥接。

## 原版 GET 登录诊断日志增强

为避免把 HTTP 200 误判为登录成功，已在 `ClientGatewayProtocol.kt` 的 GET `/login` 路径增加脱敏诊断：

- 记录 query 参数名集合、UID长度、token是否存在。
- UID未绑定账号时明确记录 `ret=1 accountFound=false`。
- UID格式/参数错误时记录 `ret=400` 与UID长度。
- 成功时记录 `ret=0` 和内部 accountId。
- 不记录UID值、SDK token值或密码。

提交：`5ea952ec5411f2a4f063e5434a5139af6e34332b`。

这项修改不改变 GET 登录协议行为；仅让下一次运行日志能够区分“请求抵达并返回HTTP 200”与“业务ret=0/ret=1”。当前GET仍是隔离测试环境的UID免票据模式。

## 原版 GET query 兼容回归

- `ClientGatewayLoginParametersTest.kt` 增加历史客户端 GET query 测试：包含 serviceId、六位UID、version 和可选 SDK token 时，UID参数解析仍通过。
- 测试只验证旧请求形状兼容；当前私人测试网关按用户要求暂时关闭票据校验，不代表 SDK token 被验证或可信。
- 测试提交：`dd10917233b0acb811da69e7b663ebdec6bcce5c`。
