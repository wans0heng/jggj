# 2026-12-17 NetMod 成功回调条件分支与 SafeAction 槽位地址复核

## 本轮复核对象

Run 40 artifact `17076987096`，Build ID `bae1389691c47de697b63f1f1108ba7e33892ecc`。复核文件：
- `netmod-connect-callbacks.txt`
- `netmod-callback-global-slots.json`
- `il2cpp/script.json`
- `il2cpp/dump.cs`

## 指令级确认

函数 `NetMod.onTcpClientConnected()` RVA `0x12CE70C` 的核心指令窗口：

- `0x12CE74C`：清零 NetMod 实例 `+0x20`。
- `0x12CE74C–0x12CE760`：从全局槽 `0x3292390` 取对象，再读取对象 `+0xB8`。
- `0x12CE760–0x12CE76C`：从全局槽 `0x324D3A0` 取对象，再读取对象 `+0xB8`；同时从第一个嵌套对象取状态整数。
- `0x12CE770–0x12CE778`：计算 `state - 2` 并与 `2` 比较。
- `0x12CE77C`：若 state 为 2、3、4，选择第二个嵌套对象的 `+0x18` 槽。
- `0x12CE784`：其他状态选择第二个嵌套对象的 `+0x20` 槽。
- `0x12CE794`：尾调用 `Utils.SafeAction.SafeInvoke()` RVA `0x15A32A4`。

所以本函数分支的准确语义是：**状态整数在 2..4（含）时执行第二个对象的 SafeAction +0x18；否则执行 +0x20。**状态整数来自第一个对象的 `+0xB8` 嵌套字段，不能未经证明就映射为 TcpClient.NetStatus。

## 对象引用与委托布局

- 全局引用槽 A：`0x3292390`（函数中通过 `ADRP 0x3292000 + LDR #0x390` 访问）。
- 全局引用槽 B：`0x324D3A0`（通过 `ADRP 0x324D000 + LDR #0x3A0` 访问）。
- 两个引用槽解引用后都再读取对象偏移 `+0xB8`。
- `dump.cs` 的 `Utils.SafeAction` 定义确认底层 `Action act` 位于结构偏移 `+0x0`，`SafeInvoke` RVA 为 `0x15A32A4`，`op_Addition` RVA 为 `0x15A3194`。

## 仍未确认的关键点

当前静态产物没有把全局槽 A/B 可靠映射到具体类名/静态字段，也没有给出两个 SafeAction 槽的订阅者方法名。故还不能说哪个回调会发送 `CSLogin(30101)`。

下一步应针对这两个全局槽追踪静态字段/TypeInfo 初始化写入，并沿两个对象 `+0xB8` 的字段定义追到包含 `SafeAction` 字段的具体类型；再追踪对 `+0x18`、`+0x20` 的写入和委托 `op_Addition` 绑定点。最后对订阅方法检查 `NetMod.Send` 与 `CSLogin` 的构造路径。

## 结论

本轮把条件分支和两个对象引用的地址精确到指令级，但尚未识别委托目标。未修改服务端 APK，未声称设备端 TCP 登录成功。
