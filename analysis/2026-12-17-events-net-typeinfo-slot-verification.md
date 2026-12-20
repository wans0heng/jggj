# Events.Net TypeInfo 槽位验证：当前证据与待完成的原生交叉引用

## 本轮复核发现

在 run40 的 `il2cpp/script.json` 中：

- `GOEGame.Events.Net_TypeInfo` 的 metadata usage 地址是十进制 `53748312`，即 VA `0x3342258`。
- `GOEGame.Functions.Net_TypeInfo` 紧随其后，地址 `0x3342260`。
- `GOEGame.NetMod_TypeInfo` 地址 `0x3342268`。

但 `NetMod.onTcpClientConnected()` 访问的第二个全局槽是 `0x324D3A0`，它不是上述 metadata usage 地址。该方法对它执行：
1. 从全局槽加载指针；
2. 解引用为类对象；
3. 读取类对象 `+0xB8` 的 static_fields；
4. 从 static_fields `+0x18` 或 `+0x20` 取 SafeAction。

因此不能只凭 `dump.cs` 字段偏移一致就断言 `0x324D3A0` 是 `GOEGame.Events.Net_TypeInfo`。之前“高度吻合”的表述仍然成立，但类身份验证尚未完成。

## 新增自动化取证

新增 workflow：
`.github/workflows/trace-events-net-static-fields.yml`

该 workflow 从仓库原始客户端 release asset 提取 ARM64 `libil2cpp.so`，反汇编并收集对以下地址页的 ADRP 上下文：
- `0x324D000`，关注偏移 `0x3A0`
- `0x3342000`，关注偏移 `0x258`
- `0x3292000`，关注偏移 `0x390`

第一次运行的脚本正则/换行转义有误，已立即修正并提交第二次运行。修正后的 workflow commit：
`6e86547fa8891f1266360c07a8f9cafe7dd6c6bb`

运行：
- 初次运行：49987157287（旧脚本，不作为最终证据）
- 修正后运行：49987231055（待完成）

Actions 页面：
https://github.com/wans0heng/jggj/actions/runs/49987231055

## 后续判定标准

只有当对 `0x324D3A0` 的写入/初始化链明确指向 `GOEGame.Events.Net_TypeInfo`，或该槽运行时类对象的 static_fields 布局能与 Events.Net 静态字段逐项对应，才将回调类型身份升级为确证。

随后还需追踪 `CSLogin` 静态字段 `+0x18` 的委托写入点，恢复 Action 目标 MethodInfo，并确认目标方法是否发送消息 ID 30101。

本报告不代表真实设备运行时已触发 CSLogin，也不代表客户端已成功登录；本轮未修改服务端 APK。
