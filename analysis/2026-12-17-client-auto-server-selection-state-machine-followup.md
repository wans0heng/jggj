# 2026-12-17 自动选服继续分析：连接状态与可用入口

## 本轮新增核对
从原版 IL2CPP dump.cs 确认以下状态枚举：
- INIT = 0
- PRELOAD = 1
- LOGIN = 2
- SWITCHROLES = 3
- CREATEROLE = 4
- NORMAL = 5

网络功能委托（GOEGame.Functions.Net）：
- Connect：SafeAction<string,int>，字段偏移 0x0
- ReConnect：偏移 0x8
- ReturnToLogin：偏移 0x10
- ReturnToServerList：偏移 0x18
- CloseConnect：偏移 0x20
- RemoveConnect：偏移 0x28
- Send：Action<MessageBase>，偏移 0x30

HTTP接口构造器：
- GetLoginUrl(uid, serviceId, token)：RVA 0xF4B310
- GetRoleList(uid, serviceId)：RVA 0xF4B5E0
- GetRecommendList(uid, serviceId)：RVA 0xF4B76C
- GetARecommendServer(uid, serviceId)：RVA 0xF4B8F8
- GetServerListUrl(offset,pageSize,uid,serviceId)：RVA 0xF4BA84
- GetServerMaintenanceInfo(serviceId,serverId,uid)：RVA 0xF4BCB0

事件：
- GOEGame.Events.Common.OnRefreshServerListResult：静态 SafeAction，字段偏移 0x10。
- GOEGame.Events.Net.CSLogin：字段偏移 0x18。
- NetMod.onTcpClientConnected：RVA 0x12CE70C；此前已确认它根据状态机决定是否触发 CSLogin。

## 交叉结论
连接委托与登录消息事件是不同层次：
1. Functions.Net.Connect(ip, port) 发起网络连接。
2. TCP连接成功回调进入 NetMod.onTcpClientConnected。
3. 回调根据 GameState.CurrentState 判断是否触发 Events.Net.CSLogin。
4. CSLogin由LoginMod构造并发送30101。

因此自动选服补丁不能只写 ServerDataMgr.curServerData，也不能盲目将 GameState 强制设置为 LOGIN；必须复用原区服选择确认回调，使状态、选中区服和连接动作保持一致。

## 本轮仍未完成的部分
ILProject 字符串扫描确实命中 UI_LoginPanel.OnClickEnterBtn、UI-LoginServer.prefab、UI-LoginServerList.prefab、IsHaveSelect、CheckSelect、defaultSelect2，但目前没有反编译器/IL解析器，尚未恢复这些 HybridCLR/ILProject 方法体。dump.cs 中也没有这些 UI 类型的原生方法定义。
所以当前证据仍不足以给出 UI 按钮 handler 的 token/RVA 或安全补丁位置。

## 下一步最短路径
1. 获取/恢复 ILProject 对应的 HybridCLR 热更新 DLL 或可反编译的程序集文件（当前 PE32 资源可能是自定义/加密或不完整包装）。
2. 提取 UI_LoginPanel.OnClickEnterBtn、区服列表选中回调、IsHaveSelect/CheckSelect/defaultSelect2 的方法体。
3. 与 OnRefreshServerListResult 事件订阅和 Functions.Net.Connect 委托注册点关联。
4. 只在单个有效服条件下自动调用现有确认流程；多服仍需人工选择。

没有修改服务端、没有生成或发布客户端补丁。v0.5.15现有手动选服流程不变。
