# 2026-12-19：原生 NetMod 连接/发送分支复核

## 本轮检查材料

- 当前分支已有的原始客户端 ARM64 反汇编归档：`analysis/client-login-server-flow-disassembly.txt`（由 libil2cpp.so 生成）。
- 既有 ILRuntime LoginMod 方法体报告：`analysis/2026-12-17-loginmod-cslogin-delegate-writer-confirmed.md`。
- 既有客户端身份/选服边界审计：`analysis/2026-12-19-client-auth-server-selection-integration-gap-review.md`。

## 新确认的原生调用细节

1. `NetMod.Connect(ip, port)` RVA `0x12CE18C` 首先读取 NetMod 实例偏移 `+0x18` 的 TcpClient 指针；非空时直接转发至 `TcpClient.Connect(ip, port)` RVA `0xFACC74`。因此选服最终必须提供正确的 IP/port 并调用原始 Connect 委托/方法；仅修改 ServerDataMgr.curServerData（+0x30）不会建立 TCP 连接。
2. `NetMod.Send(msg)` RVA `0x12CE380` 同样读取实例偏移 `+0x18` 的 TcpClient，并读取其偏移 `+0xAC` 的连接状态字段。状态值为 4 时可见直接调用 `TcpClient.Send(msg)` RVA `0xFAD044`；其余分支进入 NetMod 的其它状态/缓存处理，不应简单等同为每次调用都立即写 socket。
3. `NetMod.onTcpClientConnected()` RVA `0x12CE70C` 清理/更新连接状态后，根据当前 GameState 选择两条 SafeAction 分支：LOGIN/SWITCHROLES/CREATEROLE 走 CSLogin；INIT/PRELOAD/NORMAL 走 CSAccountReconnect。此处是连接成功后的协议分流点，不是账号密码登录入口。
4. `NetMod` 静态构造函数 RVA `0x12CEA18` 创建并保存 NetMod 实例。该构造函数本身未显示给 `Functions.Net.Send` 赋值的直接证据；不能据此宣称 LoginMod 的静态 Send 委托已绑定到该实例。
5. 与 ILRuntime 报告拼接后，当前证据链到达：`LoginMod.OnCSLogin -> Functions.Net.Send.Invoke(CSLogin)`，原生网络侧另有 `NetMod.Send -> TcpClient.Send` 实现；两者之间的静态委托绑定/初始化者仍是断点。还需定位 `Functions.Net.Send` 的写入点（包括初始化脚本、反射、ILRuntime 注册或委托适配器）。

## 对当前客户端修复路线的影响

- 不应通过强制 GameState、直接写 curServerData 或直接调用 NetMod.Connect 绕过原版选服生命周期。
- 优先定位原版连接委托 `Functions.Net.Connect` 与发送委托 `Functions.Net.Send` 的赋值位置，再确定可安全注入的最小补丁点。
- 账号密码仍只允许通过 HTTPS POST 交给测试服认证端；不能放入 GET URL、SDK token 或 CSLogin token 字段。用户当前明确要求免票据测试模式，因此这轮没有引入票据校验。
- roleList Authorization header 的实际请求构造者仍未定位；不得假定现有客户端自动携带 Bearer。

## 验证边界

本轮是对已存档 ARM64 反汇编和 ILRuntime 方法体报告的静态复核；未修改 APK、未生成新客户端补丁、未执行真机连接测试。该结论也不证明当前设备已发送 CSLogin/30101。
