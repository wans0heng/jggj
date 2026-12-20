# Main.OnILAssemblyLoadFinish 扩展反汇编复核（Run 12）

- 日期：2026-12-19
- Workflow：Run #50414372611
- 结果：success
- Artifact：`modulemgr-registration-lifecycle`
- Artifact SHA-256：`77014496d37068a5e052c6db4315037e3349885fb69dc189ca9eb61b8353aaa0`
- Workflow commit：`914d9fb2049728526df9d5adea8bb2ec3f575d2f`

## 1. 已覆盖的代码范围

本次取得 `0x10CB3F4–0x10CBA00` 的 ARM64 指令。函数主体在 `0x10CB3F4` 开始；正常返回路径位于 `0x10CB854–0x10CB864`。异常处理分支延伸至 `0x10CB9FC`，因此此前在 `0x10CB5B0` 截断的主体与异常路径现已补齐。

## 2. 主体控制流

- 入口先初始化一组 TypeInfo/static-field 依赖，随后取得 TypeInfo slot `0x03282090` 对应的静态对象。
- 从该对象偏移 `+0x30` 取出集合/包装对象，并继续读取其内部引用；代码对对象执行 IL2CPP 类初始化/静态字段检查。
- 多处对 TypeInfo slot `0x032690C88`、`0x032A20790`、`0x0324D0A50`、`0x0324C8D0`、`0x0329A028`、`0x0329E950` 等对象取值。
- 观察到多次调用 RVA `0x1DF989C`，以及 RVA `0x16CCB94`、`0xF08B58`。在当前证据中它们是 native call targets，尚未完成托管方法符号映射。
- 从 `this+0x18` 读取对象，随后按对象头/vtable 偏移 `+0x258`、`+0x260` 执行间接调用。
- 后续还通过 RVA `0x15D5C00`、`0xCBE0D0`、`0x117DC34`、`0x10F2A64`、`0x15813A8`、`0x15B24C0`、`0x1EB391C`、`0x1E0C794` 等路径处理对象，并在正常路径返回。
- 异常路径包含 `__cxa_begin_catch` / `__cxa_end_catch`，根据异常状态分支，并最终重抛或恢复异常。

## 3. 当前可以下的结论

这是一个包含对象遍历、间接回调、多个业务对象操作和异常处理的较长程序集加载完成回调。已知代码中**没有直接可读的字符串常量或符号名**足以证明它负责从 CDN 下载 `script_lib_ILProject`，也没有直接证据证明 RVA `0x1DF989C` 等调用就是 ILRuntime.LoadAssembly。

因此仍不能把 `Main.OnILAssemblyLoadFinish` 等同于 ILRuntime 程序集加载器；它也可能是在程序集加载完成后触发的业务资源/模块回调。

## 4. 下一步的符号映射工作

已扩展工作流，准备从完全匹配的 APK `libil2cpp.so + global-metadata.dat` 重新运行 Il2CppDumper，并从同一版本的 dump.cs 提取：
- `Main.OnILAssemblyLoadFinish` 的准确方法边界；
- `AssetMod` 类型字段与构造函数的字段名/类型；
- RVA `0x21AD15C`、`0x1DF989C`、`0x16CCB94`、`0xF08B58` 对应的托管方法名。

该新工作流 Run #50414487723 在本报告生成时仍在运行，尚无符号映射结果。

## 5. 证据边界

静态反汇编；无设备运行时调用栈、无 CDN 下载抓包、无热更新文件加载日志。没有构建 APK、部署服务端或进行登录测试。
