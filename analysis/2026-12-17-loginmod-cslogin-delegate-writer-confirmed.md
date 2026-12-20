# 2026-12-17 ILRuntime LoginMod 登录委托写入点与发送链确认

## 结论

已经从本地解析的 ILRuntime 程序集 `script_lib_ILProject` 的 MethodDef 和 IL 方法体中，确认了此前缺失的 `GOEGame.Events.Net.CSLogin` 委托注册点：

- 注册者：`GOEGame.LoginMod.Start()`
- 注册目标：`GOEGame.LoginMod.OnCSLogin()`
- 静态事件字段：`GOEGame.Events.Net.CSLogin`
- 发送委托字段：`GOEGame.Functions.Net.Send`（类型为 `Action<MessageBase>`）
- 请求对象：`GOEGame.Message.CSLogin`

因此，CSLogin 的写入者不是此前全量 native scan 中未找到的某个 IL2CPP 原生函数，而是在 ILRuntime 的 LoginMod 脚本中。

## 直接证据一：LoginMod.Start 注册 CSLogin

程序集：`script_lib_ILProject`，SHA-256：

`aecc4ac7d9ecc4a0855f0a12bc170d1b1a8a74918e96c6f60a4ade1d9f2e556f`

通过解析 PE/CLI 元数据 MethodDef 表，定位：

- `GOEGame.LoginMod.Start` RVA `0x1BC278`
- `GOEGame.LoginMod.OnCSLogin` RVA `0x1B95C0`
- `GOEGame.LoginMod.Dispose` RVA `0x1BC57C`

`Start` 的 IL 在偏移 `0xE5–0x100`：

1. 读取 `GOEGame.Events.Net.CSLogin`
2. 取当前 LoginMod 实例的 `OnCSLogin` 函数指针（`ldftn`）
3. 创建 Action 委托
4. 调用 SafeAction 的 `op_Addition`
5. 将结果写回 `GOEGame.Events.Net.CSLogin`

该 MemberRef 的父类型元数据解析结果是 `GOEGame.Events.Net`，字段名是 `CSLogin`。这不是根据字符串猜测，而是实际 IL 字段引用和委托加法指令。

同一个 Start 方法还注册：

- `GOEGame.Events.Net.CSAccountReconnect += LoginMod.OnCSAccountReconnect`
- `GOEGame.Events.Net.OnConnectWebFailed += LoginMod.OnConnectWebFailed`
- `GOEGame.Events.Net.OnNetworkReconnect += LoginMod.OnNetworkReconnect`

`Dispose()` 中有对应的 `op_Subtraction` 和字段写回，移除上述订阅。

## 直接证据二：OnCSLogin 构造 CSLogin 请求并调用 Send

`LoginMod.OnCSLogin()` RVA `0x1B95C0`，IL 方法体长度 946 bytes。

IL 先执行：

- 从 `ServerDataMgr.GetSelectServerData()` 获取选中的服务器数据。
- `newobj` 创建 `GOEGame.Message.CSLogin` 对象（MethodDef token `0x0600BFDE` 的所属类型解析为 `GOEGame.Message.CSLogin`）。
- 根据真机 SDK 分支或非真机分支，填充请求字段。

可确认的请求属性包括：

- `Uid`
- `Token`
- `Udid`
- `Platform`
- `PlatformOS`
- `Mediaid`
- `Language`
- `DeviceModel`
- `DeviceSys`
- `DeviceRam`
- `Ip`
- `SnId`
- `ServiceCode`
- `DeviceId`
- `ServiceId`
- `Mac`
- `Version`
- `ServerId`
- `Os`
- `Seed`
- `ChannelUid`
- `DeviceUuid`

IL 在偏移 `0x35A–0x365`：

1. 读取 `GOEGame.Functions.Net.Send`
2. 将创建并填充的 `CSLogin` 请求对象压入参数栈
3. 调用委托 `Invoke(req)`

元数据解析确认 `Send` 的父类型是 `GOEGame.Functions.Net`，而 IL2CPP dump 中该字段定义为：

`public static Action<MessageBase> Send; // offset 0x30`

这明确证明 LoginMod 的 OnCSLogin 会将 CSLogin 请求交给 Functions.Net.Send。尚需继续追踪 Send 委托实际绑定到哪个原生目标，以及后续帧编码/Socket 写入。

## 与原生 NetMod 的完整衔接

现在可以建立以下静态调用/事件链：

`NetMod.onTcpClientConnected()`
→ 根据 GameState 选择 `Events.Net.CSLogin`
→ `SafeAction.SafeInvoke()`
→ `LoginMod.OnCSLogin()`
→ 构造 `GOEGame.Message.CSLogin`
→ `GOEGame.Functions.Net.Send.Invoke(req)`
→ （待继续确认 Send 的实际委托目标）
→ `NetMod.Send / TcpClient.Send`
→ TCP frame 编码与发送。

注意：第一步到 Send.Invoke 已由原生反汇编和 IL 方法体共同确认。最后的 Send 目标绑定与设备运行时实际发送，仍需独立验证。

## 消息号边界

ILRuntime 的 `CSLogin` 类型与已有测试服务端的 CS_LOGIN 流程名称对应；但本次 IL 方法体本身没有直接出现十进制消息号 `30101`。因此 30101 的对应关系仍以协议消息号映射/抓包证据为准，不将类名单独当成数值消息号证明。

## 下一步

1. 找到 `GOEGame.Functions.Net.Send` 的赋值/委托绑定位置，确认它是否绑定到 `NetMod.Send`。
2. 追踪 `NetMod.Send` 到 `TcpClient.Send` 的真实调用和消息帧编码，确认 MessageBase 如何取消息号。
3. 核对 `CSLogin` protobuf 字段编号与服务端 30101 解码字段，特别是 uid/token/serverId/serviceId。
4. 再用客户端和服务端运行日志确认 TCP 实际收到 30101。

本轮只解析已有归档中的 ILRuntime 程序集，没有修改客户端或服务端 APK，也没有宣称客户端已经登录成功。
