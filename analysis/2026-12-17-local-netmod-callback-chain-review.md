# 2026-12-17 本地回看：NetMod / TcpClient 登录回调链

## 本轮执行方式与输入

本轮没有启动新的 GitHub Actions 扫描。直接在当前执行环境检查了已保存的分析归档：

- 归档：GitHub Actions artifact `netmod-connect-callback-analysis`（artifact ID `17076987096`）
- 本地归档大小：约 60 MB
- 关键输入：`il2cpp/dump.cs`、`netmod-connect-callbacks.txt`、`netmod-connect-lifecycle.txt`、`goegame-tcpclient-connect-send-receive.txt`、`netmod-methodinfo-pointer-xrefs.json`
- 客户端 Build ID：`bae1389691c47de697b63f1f1108ba7e33892ecc`

注意：这份归档含已有反汇编片段和 IL2CPP dump，不包含原始 `libil2cpp.so` 全文件。因此本轮属于本地二次分析，不等同于重新对原始库完成全量反汇编。

## 本轮核对的类型布局

`dump.cs` 中：

### GOEGame.TcpClient（TypeDefIndex 10690）

- `OnSocketConnect` backing field：对象偏移 `+0x78`
- `OnSocketConnectFailed` backing field：对象偏移 `+0x80`
- `mIP`：对象偏移 `+0x90`
- `mPort`：对象偏移 `+0x98`
- `netStatus`：对象偏移 `+0xAC`
- `Connect(string ip, int port)`：RVA `0xFACC74`
- `WriteBuffer(IMessage msg)`：RVA `0xFACE18`
- `Send(MessageBase msg)`：RVA `0xFAD044`
- `BeginConnect()`：RVA `0xFAC430`
- `EndConnect(IAsyncResult result)`：RVA `0xFAE074`

### GOEGame.NetMod（TypeDefIndex 10657）

- `Connect(string ip, int port)`：RVA `0x12CE18C`
- `Send(MessageBase msg)`：RVA `0x12CE380`
- `onTcpClientConnected()`：RVA `0x12CE70C`
- `onTcpClientConnectFailed()`：RVA `0x12CE798`

这进一步确认：TCP Socket 层自己的连接回调（TcpClient 对象 +0x78/+0x80）与 `GOEGame.Events.Net` 的全局 `CSLogin` SafeAction 不是同一组字段，不能把 socket 回调属性直接当作 CSLogin 的委托写入点。

## 与 Events.Net 的关系

`GOEGame.Events.Net`（TypeDefIndex 10782）静态字段布局：

- `OnConnectFailed` +0x08
- `OnSendMsg` +0x10
- `CSLogin` +0x18
- `CSAccountReconnect` +0x20
- `CSPing` +0x28
- `CSClientWakeUp` +0x30
- `HideLoading` +0x50

已保存的 NetMod 成功回调反汇编表明：TCP 连接成功后，`onTcpClientConnected()` 根据 `GameState.CurrentState` 选择 Events.Net 的 +0x18 或 +0x20，再调用 `SafeAction.SafeInvoke()`。这证明的是“连接成功后的分发点”，不是委托目标是谁，也不是消息 30101 已经发出。

此前 `NetMod.Start()` 中确认的三处 `SafeAction.op_Addition` 写入属于独立的 `GOEGame.Functions.Net` 静态槽（ReConnect / CloseConnect / RemoveConnect），不是 Events.Net.CSLogin 的订阅。

## 本轮结论

1. TCP socket 层连接回调与 Events.Net 登录回调是两层不同的委托机制。
2. NetMod 成功连接后的状态分支已经定位：LOGIN / SWITCHROLES / CREATEROLE 选择 `CSLogin`；其他状态选择 `CSAccountReconnect`。
3. 目前仍没有证据确认哪个方法向 Events.Net 静态字段 +0x18 注册 Action，也没有确认该 Action 是否构造并发送 30101。
4. 不能因为 `NetMod.Send` 和 `TcpClient.Send` 已有方法地址，就推断登录包已经发送或服务端已接受。

## 下一步

- 先读取正在运行的 delegate-writer 扫描结果：`analysis/2026-12-17-events-net-cslogin-delegate-writers.txt`。
- 若扫描仍不能解析 +0x18 的 writer，则围绕 `GOEGame.Events.Net` TypeInfo 槽 `0x324D3A0` 做定向函数级追踪，重点追踪 static_fields +0x18 的写入和 SafeAction.op_Addition 的 Action 参数。
- 最终用客户端运行日志验证 30101 实际收发；静态分析本身不构成运行时成功证明。

本轮未修改服务端 APK，未声称客户端已成功登录。
