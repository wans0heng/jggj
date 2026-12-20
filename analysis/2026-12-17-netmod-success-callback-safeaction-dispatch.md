# 2026-12-17 NetMod 成功回调的 SafeAction 分发复核

## 本轮输入

- GitHub Actions run 40 artifact：`17076987096`，本轮重新下载并解压。
- 核心文件：`netmod-connect-callbacks.txt`、`netmod-connect-lifecycle.txt`、`il2cpp-login-server-method-context.txt`、`il2cpp/dump.cs`、`il2cpp/script.json`。
- 匹配 ARM64 Build ID：`bae1389691c47de697b63f1f1108ba7e33892ecc`。

## 新确认：成功回调不是直接调用 LoginMod / CSLogin

`NetMod.onTcpClientConnected()` RVA `0x12CE70C` 的指令级行为：

1. 清零 NetMod 实例的重连计数（对象 `+0x20`）。
2. 从两个静态全局引用槽分别取对象，再读取它们 `+0xB8` 处的嵌套对象/状态字段。
3. 从第一个嵌套对象读取一个 int 状态值。
4. 计算 `state - 2` 并与 `2` 比较：若 state 位于 2..4（含）则选择第二个对象内偏移 `+0x18` 的回调；否则选择偏移 `+0x20` 的回调。
5. 将选中的结构地址传给 `Utils.SafeAction.SafeInvoke()`（RVA `0x15A32A4`）。

`dump.cs` 确认 `Utils.SafeAction` 是值类型，其底层 Action 位于结构偏移 `+0x0`。因此这里执行的是上层 SafeAction 委托，而不是直接调用 `LoginMod.OnCSLogin`，也没有在本函数中构造或发送 `CSLogin(30101)`。

## 重要边界

- 当前已经确认的是：TcpClient 成功连接事件 → NetMod.onTcpClientConnected → 状态条件选择一个 SafeAction → SafeInvoke。
- 两个静态全局引用槽对应的具体类型/字段名尚未从静态 usage 槽可靠解析。
- 被选中的 SafeAction 委托目标尚未解析。
- 尚未确认这两个委托中哪一个负责登录、哪个负责重连/其他流程。
- 不能把分支条件 state=2..4 擅自等同于 `TcpClient.NetStatus`；当前反汇编只证明它是从另一个对象嵌套状态字段读取的整数。即使数值区间巧合，也不能直接映射枚举。
- `NetMod.Send(MessageBase)` 是独立方法；本函数没有直接调用它。

## 进一步追踪路径

1. 将 `0x3292390`、`0x324D3A0` 两个静态引用的初始化写入点定位到具体 TypeInfo/静态字段。
2. 沿两个对象的 `+0xB8` 字段回溯其赋值方法和字段所属类型。
3. 找到偏移 `+0x18`、`+0x20` 两个 SafeAction 的订阅（`op_Addition`）调用点，恢复委托目标 MethodInfo。
4. 对目标方法分别查找 `NetMod.Send` 间接调用或 `CSLogin` 构造/发送，确认登录回调。
5. 设备侧仍需日志确认实际连接与 30101 收发。

## 本轮结论

这次将未闭合问题进一步缩小：并非不知道 TCP 成功回调是否被触发，而是已经定位到成功回调选择并执行的两个 SafeAction 槽；下一步要找出其对象类型与委托订阅者。没有修改服务端 APK，也没有声称真实客户端已登录。
