# 2026-12-19：选服响应、TCP 连接状态分发与 CSLogin 发送边界复核

## 本轮结论

本轮复核已有同一 ARM64 客户端构建的 IL2CPP/ILRuntime 记录，并与当前 Kotlin 网关代码对照。没有发现足以支持再修改选服 JSON 的新字段错误；当前网关登录响应已经把完整 serverEntry 字段平铺到登录 JSON 根对象，符合客户端 OnSCLoginGateway 将整个 JSON 交给 SetSelectServerData(JsonData) 的调用形态。

## 证据链

1. LoginMod.OnSCLoginGateway 在 ret=0 分支将 token 写入 PlayerPrefs 的 login.ticket，并把整个 JSON 对象传给 ServerDataMgr.SetSelectServerData(JsonData)，随后调用 PatchHost.GatewayLogin。
2. ServerDataMgr.SetSelectServerData(JsonData) 从登录 JSON 根对象读取服务器记录；SetSelectServerJson(JsonData) 再调用 parseServerJson(JsonData) 并保存所选 ServerData。
3. 当前 APK ServerData 模型字段为 id/name/ip/port/recommend/status/platform/whiteliststatus/maintenanceNotice/type/isDebug。已确认 JSON 键 sid→id、recommend→recommend、debug→isDebug；其它字段仍保留兼容别名，不应仅凭字段名删除别名。
4. 当前 Kotlin loginResponse(uid,ticket) 将 serverEntry() 的所有字段复制到登录响应根对象；serverEntry() 含 sid、name、ip、port、recommend、status、platform、whiteliststatus、maintenanceNotice、type、isDebug 和兼容别名。因此先前“登录根对象缺少服务器记录”的旧问题已在当前代码中修复。
5. NetMod.Connect(ip,port) 将 endpoint 转交 TcpClient.Connect；NetMod.Send(MessageBase) 在连接/允许发送分支调用 TcpClient.Send。TCP framing仍是8字节头。
6. NetMod.onTcpClientConnected() 根据 GameState.CurrentState 选择回调：
   - LOGIN(2)、SWITCHROLES(3)、CREATEROLE(4)：CSLogin.SafeInvoke()
   - INIT(0)、PRELOAD(1)、NORMAL(5)：CSAccountReconnect.SafeInvoke()
7. ILRuntime LoginMod.Start 已确认订阅 Events.Net.CSLogin 到 LoginMod.OnCSLogin；OnCSLogin 构造 CSLogin，field3=Uid、field4=Token，并经 Functions.Net.Send 发送。

## 尚未闭环的关键点

- 尚未证明当前客户端运行时何处把 CSLogin.SafeAction 与 ILRuntime LoginMod.OnCSLogin 委托绑定；Start订阅到 Events.Net.CSLogin 是事件订阅证据，但不能自动等同于 native NetMod 的 SafeAction 委托绑定已完成。
- 尚未证明选服完成后 GameState 一定进入 LOGIN，而不是 NORMAL 或其他状态。
- 尚未在真机日志中确认 NetMod.onTcpClientConnected 被调用、CSLogin.SafeInvoke 有订阅目标、30101实际到达服务端。
- HTTP /roleList Bearer兼容仍未证实；不可因TCP field4票据链而推断客户端HTTP请求自动带Authorization。
- 当前账号密码POST与原版客户端GET SDK登录路径仍不兼容；客户端桥接尚未完成。

## CI 状态

GitHub Actions Android Test Server CI run 50404035530（run #214）对应提交 2d19f9c35ba9cf2cf78efa7e9c44feb78008f1ab。最新状态仍为 in_progress，job 155513502247 也为 in_progress，步骤接口未返回可用步骤，artifact列表为空。不能声称构建成功或APK已生成。

## 下一步

1. 追踪 NetMod 初始化/事件绑定，找出 CSLogin.SafeAction 的具体委托订阅点和调用状态设置点。
2. 对照当前客户端安装版本确认选服后 GameState.CurrentState 的真实迁移。
3. 真机采集连续服务端日志：HTTP网关请求→TCP accept→首帧msgId→30101 field3/field4验证结果→30102返回。
4. 若没有TCP连接，先查 SetSelectServerData / PatchHost.GatewayLogin / Connect 调用；若连接成功但无30101，查 GameState与SafeAction绑定；若30101到达，再查角色协议。
5. 保持账号密码认证、短期一次性票据和Bearer角色查询；不恢复UID免密、不信任旧SDK token。

## 本轮范围

静态证据复核与文档整理。没有修改服务端业务代码，没有生成APK，没有真机验证。
