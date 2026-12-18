# AssetMod 精确 GOT 引用的方法范围复核（Run #5）

## 结论摘要

GitHub Actions Run #5（50412911937）成功完成。对 Run #9 已确认的七组 ADRP+LDR 精确读取点，结合同一构建的 Il2CppDumper `dump.cs` 方法 RVA 与 AArch64 函数序言/尾声，得到以下归属：

| 引用指令地址 | dump.cs 方法起始 RVA | 方法 | 范围判断 |
|---|---:|---|---|
| 0x10CAE04 | 0x10CADD8 | `Main.createModules()` | 位于 0x10CADD8 至下一方法 0x10CB3F4 之间 |
| 0x10CB2F4 | 0x10CADD8 | `Main.createModules()` | 同上 |
| 0x10CB324 | 0x10CADD8 | `Main.createModules()` | 同上 |
| 0x10EBD24 | 0x10EBD0C | `AssetMod.get_Inst()` | 位于 0x10EBD0C 至下一方法 0x10EBD70 之间 |
| 0x10EBD38 | 0x10EBD0C | `AssetMod.get_Inst()` | 同上 |
| 0x10EC160 | 0x10EC148 | `AssetMod..cctor()` | 位于 0x10EC148 至下一方法 0x10EC1A4 之间 |
| 0x10EC174 | 0x10EC148 | `AssetMod..cctor()` | 同上 |

## 机器码边界证据

- `Main.createModules()`：0x10CADD8 出现保存 x22/x21、x20/x19、x29/x30 的标准函数序言；三个 AssetMod GOT 读取点都位于该方法地址范围内；dump.cs 的下一方法 RVA 为 0x10CB3F4（`OnILAssemblyLoadFinish()`）。
- `AssetMod.get_Inst()`：0x10EBD0C 出现函数序言；0x10EBD6C 为 `ret`；下一方法从 0x10EBD70 开始。两处 GOT 读取位于 getter 内。
- `AssetMod..cctor()`：0x10EC148 出现函数序言；0x10EC1A0 为 `ret`；下一方法从 0x10EC1A4 开始。两处 GOT 读取位于静态构造函数内。

## 对初始化链的意义

1. AssetMod 的 TypeInfo 不只是被孤立扫描到：它在 `Main.createModules()` 的原生方法范围内被直接读取三次。这是 AssetMod 与主模块创建流程存在静态联系的证据。
2. `AssetMod.get_Inst()` 和 `AssetMod..cctor()` 也直接读取相同 TypeInfo 槽位，说明该类型有独立的单例访问器和静态初始化代码。
3. 这还不能单独证明 `Main.createModules()` 将 AssetMod 实例加入 `ModuleMgr`。需要继续解读 0x10CADD8–0x10CB3F4 完整方法中的构造/赋值/注册调用，以及确认 TypeInfo 初始化辅助函数和后续调用目标。
4. 之前映射出的十个 `Main.createModules()` 模块槽位仍是独立的十项映射；AssetMod TypeInfo 不属于那十个直接重定位槽位。现在可以确认 AssetMod 在同一 createModules 原生方法中被引用，但不能把它擅自添加为第十一个 ModuleMgr 注册槽。
5. 还不能据此确认 AssetMod 实际下载或加载了 `script_lib_ILProject`，也不能证明 APK/热更资源加载路径已经完整。

## 证据与限制

- 运行：Run #5，50412911937，结论 success。
- 原始自动生成上下文：`analysis/2026-12-19-assetmod-exact-xref-method-context.md`。
- 目标 GOT 槽：0x03250DD8；对应 RELA addend：0x0333DC68（AssetMod TypeInfo）。
- 七处精确读取地址：0x10CAE04、0x10CB2F4、0x10CB324、0x10EBD24、0x10EBD38、0x10EC160、0x10EC174。
- 本报告是同一构建的静态反汇编与符号映射，不是设备运行时跟踪。

## 下一步

- 导出并完整反汇编 `Main.createModules()` 的 0x10CADD8–0x10CB3F4，标出每个 TypeInfo 读取后调用的 helper、对象分配、字段写入和 ModuleMgr 注册调用。
- 将三个 AssetMod 读取点与十个已映射模块 TypeInfo 读取点逐一对照，判断 AssetMod 是类初始化/静态字段访问、实例构造，还是注册流程的一部分。
- 沿 `AssetMod.get_Inst()` 的返回对象字段和 `AssetMod..cctor()` 的静态字段写入继续追踪，识别资源加载器入口。
- 只有确认程序集实际加载入口后，再决定客户端登录补丁是否需要修改 ILRuntime 脚本、APK 原生层或服务端。

本轮只完成静态分析与报告；没有修改服务端认证或游戏协议业务代码，没有构建 APK、部署或真机登录测试。
