# AssetMod 构造函数与程序集加载回调首段分析（Run 11）

- 日期：2026-12-19
- Workflow：Run #50414177000
- 结果：success
- Artifact：`modulemgr-registration-lifecycle`
- Artifact SHA-256：`c05c8e7d5599f0e07490da7c8c19727a94a055908e862a165707d6bf10fd7857`
- Workflow commit：`0deafe6e5c3fde32a12825c01bf96a93c80271e2`

## 1. AssetMod 实例构造函数

ARM64 RVA `0x10EBC94–0x10EBD0C`：

- 函数接收实例指针（保存于 x19）。
- 经静态字段/类初始化检查后，从全局 TypeInfo slot `0x0328E2D8` 取得对象引用，并调用运行时分配辅助函数（RVA `0xB5FFA8`）。
- 将分配结果暂存于 x20。
- 读取另一静态对象（TypeInfo slot `0x0327A690`）的 static_fields[0]，将其作为参数传给 RVA `0x21AD15C`。
- 将返回对象写入 AssetMod 实例偏移 `+0x18`，随后尾调用 RVA `0xF45C94`（带实例与空参数）。

结论：AssetMod 构造函数至少初始化了一个实例字段 `+0x18`，其值来自 RVA `0x21AD15C` 的返回值；被传入的静态对象和两个辅助函数的具体托管类型/语义尚未完成符号映射，不能仅凭反汇编把它命名为资源下载器或 ILRuntime loader。

## 2. 与单例/注册链的衔接

此前已确认：
- `AssetMod..cctor()` 在 TypeInfo slot `0x03250DD8` 的 static_fields[0] 中存放 AssetMod 实例。
- `AssetMod.get_Inst()` 从同一 static_fields[0] 取回实例。
- `Main.createModules()` 从同一槽取实例并传给 `ModuleMgr.AddModule()`（RVA `0x12BC8E8`）。

Run 11 新增了构造函数字段初始化证据，但尚未将 `+0x18` 的字段类型映射到 dump.cs 的字段名。

## 3. Main.OnILAssemblyLoadFinish 首段

目标函数从 RVA `0x10CB3F4` 开始。当前 artifact 只截取至 `0x10CB5B0`，而指令在截断点仍处于函数内部，因此本次不能声称已拿到完整函数。

在已取到的范围内：
- 先进行一组运行时类/静态字段初始化检查。
- 通过 TypeInfo slot `0x03282090` 取得对象，随后反复访问其偏移 `+0x30` 的引用及对象元数据。
- 后续从 TypeInfo slot `0x32690C88` 取得对象，结合 `0x32A20790` 对象，调用 RVA `0x1DF989C`。
- 再从 TypeInfo slot `0x324D0A50` 取对象并调用 RVA `0x16CCB94`；若返回非空，继续经 RVA `0xF08B58` 处理，随后调用 RVA `0x1DF989C`。
- 这段代码可确认是程序集加载完成回调的一部分，但具体操作对象、迭代集合和回调业务语义仍需完整函数边界及类型字段名支持。

## 4. 本轮边界

- 本轮是静态反汇编；没有设备运行时追踪。
- 尚未证明该回调实际下载或加载 `script_lib_ILProject`。
- 尚未证明 AssetMod 的 `+0x18` 字段是远程文件列表、AssetBundle 管理器或热更新程序集加载器。
- 没有构建 APK、部署服务端或进行登录测试。
- 认证安全约束保持不变。

## 5. 下一步

1. 根据 IL2CPP dump 的方法边界扩展 `OnILAssemblyLoadFinish`，不要再用任意短区间截断。
2. 映射 RVA `0x21AD15C`、`0x1DF989C`、`0x16CCB94`、`0xF08B58` 的托管方法名。
3. 从 dump.cs 确认 AssetMod 字段 `+0x18` 的字段类型/名称。
4. 再追 AssetMod 的 Start/Init/加载回调，验证它是否参与 CDN 文件列表或 ILRuntime 程序集装载。
