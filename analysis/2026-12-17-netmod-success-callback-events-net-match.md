# 2026-12-17 NetMod 成功回调与 GOEGame.Events.Net 字段布局匹配

## 本轮新增发现

对 run 40 artifact（17076987096）中的 `il2cpp/dump.cs`、`il2cpp/script.json` 和 `netmod-connect-callbacks.txt` 交叉检查，发现成功回调第二个嵌套对象的两个槽位与 `GOEGame.Events.Net` 静态字段布局精确匹配：

```
public static class Net // TypeDefIndex: 10782
{
    public static Action OnStopHttp;            // 0x0
    public static SafeAction OnConnectFailed;   // 0x8
    public static SafeAction<object> OnSendMsg;// 0x10
    public static SafeAction CSLogin;           // 0x18
    public static SafeAction CSAccountReconnect;// 0x20
    ...
}
```

`NetMod.onTcpClientConnected()` RVA `0x12CE70C` 的指令：
- 从第二个全局 TypeInfo 槽 `0x324D3A0` 取出对象。
- 读取该对象 `+0xB8` 的静态字段区指针。
- 若第一个对象 `+0xB8` 中的状态整数为 2..4（含），选择静态字段区 `+0x18`。
- 否则选择静态字段区 `+0x20`。
- 对选中的 SafeAction 尾调用 `Utils.SafeAction.SafeInvoke()` RVA `0x15A32A4`。

## 证据等级与当前解释

**高度吻合，但还差最后一项类型身份验证。**

理由：
1. `GOEGame.Events.Net` 的字段偏移 `+0x18` 和 `+0x20` 正好是 `CSLogin` 与 `CSAccountReconnect`。
2. 成功回调恰好从同一个静态字段区取这两个偏移并执行 SafeAction。
3. `script.json` 存在 `GOEGame.Events.Net_TypeInfo` 元数据项（地址 `0x3342258`）。
4. 但当前 run40 摘要尚未把全局 TypeInfo 槽 `0x324D3A0` 直接映射到该 metadata usage，因此严格来说仍需确认它确实是 `GOEGame.Events.Net` 的 TypeInfo，而不是另一个布局巧合相同的类型。

若该 TypeInfo 映射成立，则分支语义就是：
- 状态 2..4：触发 `GOEGame.Events.Net.CSLogin`。
- 其他状态：触发 `GOEGame.Events.Net.CSAccountReconnect`。

注意：事件触发本身仍不等于已找到事件订阅者，更不等于已证明 30101 的实际发送。下一步要找 `CSLogin` 的 `op_Addition` 订阅写入位置及对应 Action 目标，确认订阅方法是否构造/发送 CSLogin 消息。

## 相关地址

- `NetMod.onTcpClientConnected`: RVA `0x12CE70C`
- 第二个全局 TypeInfo 槽候选：`0x324D3A0`
- `GOEGame.Events.Net_TypeInfo` metadata usage：`0x3342258`
- `GOEGame.Events.Net` TypeDefIndex：10782
- `SafeAction.op_Addition`: RVA `0x15A3194`
- `SafeAction.SafeInvoke`: RVA `0x15A32A4`

## 下一步

1. 将 `0x324D3A0` 的 metadata usage 精确映射到 `GOEGame.Events.Net_TypeInfo`。
2. 搜索对 `GOEGame.Events.Net.CSLogin`（静态字段偏移 `+0x18`）的写入/读取，定位 `SafeAction.op_Addition` 调用点。
3. 解析加入该事件的 Action 委托 MethodInfo。
4. 追踪委托目标是否调用 `NetMod.Send` 并构造 `CSLogin(30101)`。

## 结论

这是目前最接近闭合 TCP 成功回调 → 登录事件 → 30101 发送链的一条静态证据。尚未证明真实客户端运行时已触发该事件或成功登录。本轮没有修改服务端 APK。
