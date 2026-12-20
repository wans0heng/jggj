# 2026-12-17 LoginMod 双程序集交叉验证

对归档中的第二份 ILRuntime 程序集 `a9902510919229aa1a20578c3c96d037_ILProject`（SHA-256 `77eb65ae9af4eeccc41b566dd36954028d6362aef235b27f49f4867a5b7089d6`）重复解析 MethodDef 和 IL 方法体，得到与 `script_lib_ILProject` 一致的关键流程：

- `GOEGame.LoginMod.Start` 在 IL 偏移 `0xE5–0x100` 读取 `CSLogin`，创建指向 `LoginMod.OnCSLogin` 的 Action，执行 `op_Addition`，并写回 `CSLogin`。
- 同一 Start 方法随后对 `CSAccountReconnect` 注册 `LoginMod.OnCSAccountReconnect`。
- `GOEGame.LoginMod.OnCSLogin` 在偏移 `0x35A–0x365` 读取 `GOEGame.Functions.Net.Send`，把新建的 `GOEGame.Message.CSLogin` 请求传给 `Action<MessageBase>.Invoke`。

两份 DLL 的 MethodDef token/RVA 存在小幅变化，不能混用地址；但事件订阅和发送委托的逻辑结构相同。这证明上述登录委托链不是单一 DLL 的偶然字符串命中，而是在两份客户端 ILRuntime 程序集中都能复现的代码结构。

仍未解决的唯一关键连接点是：`GOEGame.Functions.Net.Send` 静态委托具体在哪里绑定到原生发送实现，以及设备运行时是否实际发送出对应登录帧。
