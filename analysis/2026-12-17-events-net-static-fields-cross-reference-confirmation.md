# GOEGame.Events.Net 静态字段区交叉引用确认

## 新增证据：同一全局槽被多个 Net 事件访问点复用

继续复核 run40 的 `netmod-connect-lifecycle.txt`，发现不只是 `onTcpClientConnected()` 使用全局槽 `0x324D3A0`。同一模块的多个方法都从该槽解引用类对象，再读取 `+0xB8` 的 static_fields，并调用不同偏移的 SafeAction：

| 方法/位置 | static_fields 偏移 | dump.cs 对应的 GOEGame.Events.Net 字段 |
|---|---:|---|
| `NetMod.onTcpClientConnected`，RVA `0x12CE70C` | `+0x18` / `+0x20` | `CSLogin` / `CSAccountReconnect` |
| `NetMod` 生命周期片段，RVA `0x12CE1F0` | `+0x50` | `HideLoading` |
| `NetMod` 生命周期片段，RVA `0x12CE284` | `+0x08` | `OnConnectFailed` |
| `NetMod` 生命周期片段，RVA `0x12CE330` | `+0x08` | `OnConnectFailed` |

指令证据（均使用相同全局 TypeInfo 槽 `0x324D3A0`）：

```
12ce1f0: adrp x8, 0x324d000
12ce1f4: ldr x8, [x8, #0x3a0]
12ce1fc: ...
12ce204: ldr x8, [x8, #0xb8]
12ce208: add x0, x8, #0x50
12ce210: b 0x15a32a4

12ce284: adrp x8, 0x324d000
12ce288: ldr x8, [x8, #0x3a0]
12ce28c: ...
12ce294: ldr x8, [x8, #0xb8]
12ce298: add x0, x8, #0x8
12ce29c: bl 0x15a32a4

12ce330: adrp x0, 0x324d000
12ce334: ldr x0, [x0, #0x3a0]
12ce344: adrp x8, 0x324d000
12ce348: ldr x8, [x8, #0x3a0]
12ce350: ldr x8, [x8]
12ce354: ldr x8, [x8, #0xb8]
12ce358: add x0, x8, #0x8
12ce35c: bl 0x15a32a4
```

这形成多字段交叉校验：`+0x08` 与 `OnConnectFailed`、`+0x50` 与 `HideLoading`、`+0x18` 与 `CSLogin`、`+0x20` 与 `CSAccountReconnect` 全部吻合 `GOEGame.Events.Net` 的静态字段布局。

## 当前结论

`0x324D3A0` 对应的 static_fields 布局与 `GOEGame.Events.Net` 多个独立事件字段逐项吻合。相比只匹配两个偏移，这些额外交叉引用显著加强了类型身份判断；在当前可见的静态证据范围内，可以将其认定为 **GOEGame.Events.Net TypeInfo / static_fields 全局槽的高置信映射**。

## 下一步

仍未闭合的是 `CSLogin` 委托注册：
1. 找到写入 static_fields `+0x18` 的位置；
2. 恢复 `SafeAction.op_Addition` 的 Action 参数；
3. 解析委托目标 MethodInfo；
4. 检查目标是否构造并发送 `CSLogin` 消息（30101）。

这仍是静态分析，不证明设备运行时已触发事件或完成登录。本轮没有修改服务端 APK。
