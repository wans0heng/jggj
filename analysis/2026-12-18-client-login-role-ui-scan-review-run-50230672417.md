# Run28 客户端登录与角色 UI 扫描复核

- Workflow run: [50230672417](https://github.com/wans0heng/jggj/actions/runs/50230672417)
- Branch: `server-0.5.17-protocol-repair`
- Result: workflow success; APK download, JADX, IL2CPP dump, schema extraction and TCP disassembly completed. Private analysis upload was skipped.

## 结论

本轮扩展了原生 IL2CPP 类声明与方法名扫描，但没有发现可直接确认的游戏内登录/选区/角色 UI 类或方法。不能据此断言客户端没有这些功能；它们可能由资源化 UI、热更新程序集、混淆名称或运行时反射实现。

扫描结果中出现的角色/登录回调主要属于 `WMOnePlugin` 平台 SDK，而不是游戏 TCP Protobuf 协议：

- `WMOnePlugin.LoginCallback` 及其 `onLoginSucceed/onLoginFailed/onLoginCancelled` 回调链；
- `WMOnePlugin.GetRoleInfoListCallback.onGetUserRoleInfo`，使用 `WMOneUserRoleInfo` 以及 `List<WMOneUserRoleInfo>`；
- `WMOnePlugin.PreLoginCallback.getFatigueManageBaseInfo`，参数为 AndroidJavaObject，属于防沉迷/平台登录前置检查；
- `WMOnePlugin.ScanLoginCallback.iScanLoginCallback` 属于扫码登录回调。

这些是平台SDK登录、扫码或角色信息回调，不是游戏内 `CSCharacterQuery/SCCharacterQuery`、`CSCharacterCreate/SCCharacterCreate`、`CSCharacterLogin/SCCharacterLogin` 消息的证据。此前目标消息名仍未在当前 dump/script.json 提取结果中找到。

## 关键扫描结果

新增类声明目标 `UI_LoginServer`、`UI_Login`、`UI_SelectServer`、`UI_CreateRole`、`UI_ChooseRole`、`LoginGateway`、`LoginMod`、`RoleMod`、`RoleManager`、`Character`、`Role`、`Request_ServerList`、`Recv_ServerList`、`Request_MyServerList`、`GetRoleInfoListCallback`、`LoginCallback`、`PreLoginCallback` 均未匹配到完全同名的类声明。

script.json 方法名扫描中：
- `UI_LoginServer`、`UI_SelectServer`、`UI_CreateRole`、`UI_ChooseRole`、`LoginGateway`、`LoginMod`、`RoleMod`、`RoleManager`、`Request_ServerList`、`Recv_ServerList`、`Request_MyServerList` 没有命中；
- `GetRoleInfoListCallback`、`LoginCallback`、`PreLoginCallback` 的命中集中在 `WMOnePlugin`；
- `Character`、`Role` 是过宽关键词，命中大量 .NET/Unity 通用类型，不能用来推断游戏角色业务。

## 对服务端实现的影响

本轮没有得到足以安全修改服务端角色协议的客户端证据。因此不调整现有角色消息 ID、字段、HTTP roleList 行为或 TCP 自动建角行为。现有服务端的 `CSCharacterQuery` 自动创建默认角色、`CSCharacterCreate` 显式建角、`CSCharacterLogin` 登录角色仍需等待真实客户端协议或运行时流量验证。

## 下一步分析方向

1. 扩大到 stringliteral、Unity UI 资源名、AssetBundle/热更资源索引，避免只依赖 C# 类名。
2. 从 `WMOnePlugin.LoginCallback`、`GetRoleInfoListCallback` 的方法体确认它们只处理平台账号/SDK角色列表，避免误接入游戏角色协议。
3. 从原生字符串和 UI 资源线索定位实际登录、选区、建角界面控制器；再对命中的具体 RVA 做 ARM64 调用链分析。
4. 如果资源/热更逻辑仍不透明，需要运行时日志或客户端到服务端抓包来确定真实请求顺序和 message ID。

## 证据边界

本轮成功生成并提交分析产物；没有实机登录、选区或进入游戏测试，也没有证明当前服务端已兼容该 APK 的角色流程。
