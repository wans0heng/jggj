# 2026-12-17 ILRuntime LoginMod 定位补充

## 新发现：登录业务不只在 libil2cpp.so

在已保存的客户端分析归档 `netmod-connect-callback-analysis` 中，找到两份 ILRuntime 程序集：

- `ilproject-pe-repaired/script_lib_ILProject`
  - SHA-256：`aecc4ac7d9ecc4a0855f0a12bc170d1b1a8a74918e96c6f60a4ade1d9f2e556f`
- `ilproject-pe-repaired/a9902510919229aa1a20578c3c96d037_ILProject`
  - SHA-256：`77eb65ae9af4eeccc41b566dd36954028d6362aef235b27f49f4867a5b7089d6`

对应类型清单：

- `ilproject-decompiled/77eb65ae9af4eecc.types.txt`
- `ilproject-decompiled/aecc4ac7d9ecc4a0.types.txt`

两份程序集的类型清单均包含 `GOEGame.LoginMod`。第二份比第一份多出15个 `GOEGame.PcMountFlight.*` / `GOEGame.MaintenanceReconnect` 类型；两份程序集不是字节级相同，不能随意把其中一份当成另一份的完全替代品。

## LoginMod 类型证据

类型清单明确包含：

- `GOEGame.LoginMod`
- `GOEGame.LoginMod+<>c`
- `GOEGame.LoginMod+<>c__DisplayClass137_0`
- `GOEGame.LoginMod+<>c__DisplayClass145_0`
- `GOEGame.LoginMod+<TryRuturnToServerList>d__146`
- `GOEGame.Login.UI_LoginServer`
- `GOEGame.Login.UI_LoginServerList`
- `GOEGame.Login.UI_LoginAccount`
- `GOEGame.Login.UI_ChooseCharacter`
- `GOEGame.Login.UI_CreateCharacter`

## LoginMod 相关字符串证据

对两份程序集的 UTF-16 字符串进行本地扫描，均发现以下登录流程标识：

- 登录 API URL：`https://lb.zxgl.net/game/login`
- 本地替换 URL：`http://127.0.0.1:19011/login`
- `LoginMod_CSLogin`
- `OnCSLogin Uid :`
- `LoginMod_SCLogin`
- `LoginMod_ConnectServer`
- `<LoginMod>.OnSCLoginGatwWay Json`
- `<LoginMod>.OnSCGetServerMaintenanceInfo Json`
- `<LoginMod>.OnSCGetServerInfo Json`
- `<LoginMod>.LoadLoginVersionCallback Json`
- `<LoginMod>.LoadReconnectVersionCallback`
- `<CSAccountReconnect> Token`
- `LoginMod_OnCSCharacterCreate`
- `OnSCLoginGateway`

这将登录流程分成两个不同层次：

1. **ILRuntime / LoginMod 层**：网关 HTTP 登录、服务器列表、连接服务器、创建角色以及 CSLogin 业务事件。
2. **IL2CPP / NetMod 层**：TCP socket 连接成功后，按 GameState 分发 `Events.Net.CSLogin` 或 `CSAccountReconnect`。

## 证据边界

- 字符串与类型表证明 LoginMod 及其相关登录方法/日志标识存在于 ILRuntime 程序集中。
- 目前尚未从该 DLL 的 IL 方法体反汇编确认 `LoginMod.Start` 是否执行 `Events.Net.CSLogin += OnCSLogin`，也未确认 `OnCSLogin` 内部是否构造具体协议对象并调用 `NetMod.Send`。
- `LoginMod_CSLogin` 是字符串/日志标识，不应单独作为委托注册已确认的证据。
- 现有 `libil2cpp.so` 分析确认 `NetMod.onTcpClientConnected` 是 CSLogin SafeAction 的分发点，但不等于发送 30101 已发生。

## 下一步优先级

1. 对两份 ILRuntime 程序集做 .NET/ILRuntime MethodDef 与 IL 方法体解析，优先定位 `GOEGame.LoginMod` 的 `Start`、`OnCSLogin`、`SCLogin`、`ConnectServer`。
2. 确认 LoginMod 是否订阅 `GOEGame.Events.Net.CSLogin`，以及事件回调是否构造/发送登录协议。
3. 把 ILRuntime 回调链与原生 `NetMod.Send -> TcpClient.Send`、帧编码链对齐，确认 30101 的消息号和 protobuf 字段。
4. 保留当前全量 native delegate-writer 扫描结果作交叉验证；不要仅凭字符串命中修改客户端补丁。

本轮只分析已有归档，没有修改 APK，也没有宣称客户端登录已成功。
