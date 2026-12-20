# 2026-12-19：CSLogin 事件订阅证据与当前连接链重新核对

## 本轮目的
重新检查当前分支已有客户端分析记录，核实上一份 `server-selection-connect-cslogin-boundary-review` 将“CSLogin.SafeAction 绑定尚未证明”列为未闭环是否准确，并核对分页 CI 的最终状态。

## 关键纠正：ILRuntime 订阅者已被直接确认
仓库已有报告 `analysis/2026-12-17-loginmod-cslogin-delegate-writer-confirmed.md`，其证据来自原始 ILRuntime 程序集 `script_lib_ILProject`（SHA-256 `aecc4ac7d9ecc4a0855f0a12bc170d1b1a8a74918e96c6f60a4ade1d9f2e556f`）的 MethodDef/MemberRef 和实际 IL 方法体，而非字符串猜测：

- `GOEGame.LoginMod.Start()`（RVA 0x1BC278）读取 `GOEGame.Events.Net.CSLogin`，对 `LoginMod.OnCSLogin` 执行 ldftn、创建 Action、调用 SafeAction.op_Addition，并将结果写回该静态字段。
- 同一方法还注册 `CSAccountReconnect`、`OnConnectWebFailed`、`OnNetworkReconnect`，Dispose 有对应移除逻辑。
- `LoginMod.OnCSLogin()`（RVA 0x1B95C0）创建 `GOEGame.Message.CSLogin`，填充 UID、Token及设备/渠道/服务器字段，并调用 `GOEGame.Functions.Net.Send.Invoke(req)`。
- 因此，原先“没有找到 CSLogin.SafeAction 订阅者”的表述已过时。正确链路是：
  `NetMod.onTcpClientConnected`按GameState选择`Events.Net.CSLogin`
  → `SafeAction.SafeInvoke`
  → `LoginMod.OnCSLogin`
  → 构造`Message.CSLogin`
  → `Functions.Net.Send.Invoke`。

## 仍未证实的边界
- `Functions.Net.Send` 静态委托具体绑定到哪个原生发送目标（是否绑定 `NetMod.Send`）仍未由本轮资料直接证明。
- 客户端 `CSLogin` IL 方法本身没有直接出现十进制消息号；30101 对应关系需以协议注册/消息映射/抓包证据为准。
- 尚无真机连续日志证明选服后TCP连接成功、GameState处于LOGIN/SWITCHROLES/CREATEROLE、30101实际到达服务端并收到30102。
- 账号密码POST网关与原版SDK GET登录仍不兼容；不能因此信任旧SDK token或恢复UID免密。
- HTTP `/roleList` 是否携带 Bearer 仍需独立确认。

## GameState 的状态来源
已有 `analysis/2026-12-17-gamestate-transition-lifecycle-audit.md` 确认状态枚举 INIT=0、PRELOAD=1、LOGIN=2、SWITCHROLES=3、CREATEROLE=4、NORMAL=5；但静态调用扫描仅发现两个直接调用 `EnterState` 的位置，且都传入 INIT。状态2/3/4可能经间接/委托/热更新路径设置，当前不能据此推断它们不可达。选服UI热更新方法链已有部分 CIL 调用证据，但还未把选服确认与状态切换、Connect 完整闭环。

## CI 状态更正
- Android Test Server CI run #214（50404035530）最终为 `cancelled`，job 155513502247 同样 cancelled，artifact为空。之前报告中的 `in_progress` 已过时。
- 分页代码对应的 Build Android Test Server App run #545（50404048361），提交 `5d9b7c600aaedb6d94f82e518832b017ff43c54`，结论 `success`。这是APK构建工作流成功，不代表 #214 的测试CI成功，也不证明真实客户端登录。

## 下一步优先级
1. 沿 `Functions.Net.Send` 的静态字段赋值点追踪委托目标，确认它是否转发到 `NetMod.Send`。
2. 沿 `UI_LoginServer.OnClickEnterBtn`、`OnSCLoginGateway`、选服回调与 `GameState.EnterState` 继续核对状态迁移及连接调用。
3. 追踪客户端HTTP请求封装的 Authorization header，确认 `roleList` 的Bearer兼容。
4. 保持网关账号密码认证、短期票据和服务端绑定UID的安全边界；不恢复UID免密，不直接接受未知SDK token。

## 本轮范围
本轮是对仓库既有反汇编/ILRuntime证据和Actions状态的重新审计，未修改服务端业务代码，未生成新APK，未进行真机登录验证。
