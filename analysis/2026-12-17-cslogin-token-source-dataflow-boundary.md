# 2026-12-17 CSLogin.Token 来源追踪：当前证据边界

## 本轮确认

复核了同一客户端构建的两份 ILRuntime 程序集分析报告，以及登录回调/SDK 静态分析工作流。

### 已经确认的链路

1. `LoginMod.OnSCLoginGateway` 在 HTTP 登录响应成功时读取 JSON 的 `token`，保存到 PlayerPrefs 的 `login.ticket`。
2. 成功分支随后调用 `ServerDataMgr.SetSelectServerData(jsonData)` 和 `PatchHost.GatewayLogin(originalJson)`。
3. `LoginMod.Start()` 注册 `Events.Net.CSLogin` 到 `LoginMod.OnCSLogin()`。
4. `LoginMod.OnCSLogin()` 创建 `GOEGame.Message.CSLogin`，并填充包括 `Uid`、`Token`、`ServerId`、设备/平台字段在内的多个属性。
5. `CSLogin.WriteTo()` 以 protobuf field 4（tag 34，length-delimited string）序列化 Token；消息号 30101。
6. 现有静态报告确认 `OnCSLogin` 调用 `Functions.Net.Send`，并有独立原生分析把 `NetMod.Send` 追到 `TcpClient.Send`。但委托实际赋值点/运行时帧到达仍未完成闭环。

### 不能合并为同一来源的两条 Token 线索

- HTTP 成功回调把 JSON token 保存为 `login.ticket`，这是已确认事实。
- `OnCSLogin` 会设置 CSLogin.Token，这是已确认事实。
- **尚未确认** `OnCSLogin` 的赋值指令是否从 `PlayerPrefs.GetString("login.ticket")` 读取，也尚未确认是否直接取 SDK 的 `GameUserInfo/GameSDKListener` 登录结果字段。

现有 `trace-sdk-login.yml` 只 disassemble SDK 初始化和登录回调相关 native 地址并上传 artifact；它不包含对 ILRuntime `OnCSLogin` 的完整字段数据流分析。因此，不能仅凭两个方法都出现 Token，就断言 HTTP 的固定测试票据一定被发送到 TCP field 4。

## 服务端的直接影响

当前 `GameTcpProtocolServer.kt` 的 30101 handler 只读取 field 3 UID，忽略 field 4 Token。当前 HTTP gateway 又返回固定字符串 `zx-local-test-ticket`。即使客户端确实把该值送入 field 4，服务端也没有验证它；固定共享值也不能充当安全会话凭证。

## 账号密码登录边界

当前客户端证据没有证明原生登录 UI 会向本地网关提交账号密码，也没有找到客户端密码注册/登录 API 契约。不能将 UID 首次建档改名为密码注册。独立账号密码系统可以作为服务端管理/测试接口设计，但若要求原客户端登录界面直接使用，必须先定位真实 UI/API 请求和客户端可调用路径。

## 令牌模式选择状态纠正

此前审查稿把 `optional + 永久` 写成已选择配置，但对话中用户尚未明确提交该配置。故本轮不把它视为已确认设置。实现前仍需用户明确选择 required/optional/off 与过期策略；建议测试阶段默认 optional，但不擅自应用。

## 下一步

1. 从 `LoginMod.OnCSLogin` 完整 IL 方法体恢复 Token 的赋值来源，重点跟踪 getter 调用、静态字段和 PlayerPrefs 访问。
2. 若来源是 `login.ticket`，再核对 gateway token 在客户端保存后是否被同一选服流程读取；若来源是 SDK user info，则需要确认 SDK token 的可信签发者和本地测试替代路径。
3. 定位客户端实际登录 UI 的 HTTP 请求参数构造，确认是否存在账号/密码输入或第三方 SDK 身份映射。
4. 在来源和策略确定前，不更改 TCP 认证逻辑，避免错误拒绝客户端或把固定票据当作安全认证。

## 本轮边界

本轮仅复核仓库已有静态分析记录和工作流定义；未取得新的原始 IL 方法体/运行时抓包，未修改服务端代码，未构建 APK，未进行真机登录测试。
