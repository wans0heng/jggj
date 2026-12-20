# 2026-12-19：AssetMod 单例构造与 getter 反汇编结果（Run #10）

## 结论

Run #10（50413688037）成功。对原版 APK 同一构建的 ARM64 `libil2cpp.so` 进行精确反汇编，已确认：

1. `AssetMod..cctor()` 在静态字段未初始化时执行对象分配辅助调用，随后显式调用 `AssetMod..ctor()`。
2. 构造函数返回的对象指针被写入 AssetMod TypeInfo 对应的 `static_fields[0]`。
3. `AssetMod.get_Inst()` 读取同一个 TypeInfo 的 `static_fields[0]` 并返回该对象。
4. `Main.createModules()` 随后读取同一单例对象并把它传给 `ModuleMgr.AddModule()`。因此 AssetMod 是真正构造并注册的模块实例，而不是仅注册一个 TypeInfo。
5. 仍然没有证据证明 AssetMod 负责下载或加载 `script_lib_ILProject`；其构造函数和生命周期实现还需要进一步反汇编。

## 证据一：静态构造函数创建并保存单例

方法范围：`AssetMod..cctor()`，RVA `0x10EC148–0x10EC1A4`。

关键指令：

```asm
10ec174: adrp x20, 0x3250000
10ec178: ldr  x20, [x20, #0xdd8]   // AssetMod TypeInfo GOT slot
10ec17c: ldr  x0, [x20]            // Il2CppClass*
10ec180: bl   0xb5ffa8             // object allocation helper (helper identity still to be symbol-resolved)
10ec184: mov  x19, x0              // newly allocated object
10ec188: bl   0x10ebc94            // AssetMod..ctor()
10ec18c: ldr  x8, [x20]
10ec190: ldr  x8, [x8, #0xb8]       // Il2CppClass.static_fields
10ec194: str  x19, [x8]             // static_fields[0] = AssetMod instance
```

在此之前，`0x10EC160–0x10EC170` 是 AssetMod TypeInfo 的一次性类初始化保护；`0x10EC174` 之后才是静态单例实例的创建和赋值。

这证明静态构造函数将构造完成的对象存入 TypeInfo 的第一个静态字段槽。分配辅助函数地址 `0xB5FFA8` 的准确 IL2CPP helper 名称尚未从符号表确认，因此报告只按其调用位置和参数/返回值行为描述，不把猜测的符号名当作已证事实。

## 证据二：getter 返回同一个静态实例

方法范围：`AssetMod.get_Inst()`，RVA `0x10EBD0C–0x10EBD70`。

关键指令：

```asm
10ebd38: adrp x19, 0x3250000
10ebd3c: ldr  x19, [x19, #0xdd8]   // same AssetMod TypeInfo GOT slot
10ebd40: ldr  x0, [x19]            // Il2CppClass*
...
10ebd5c: ldr  x8, [x0, #0xb8]      // static_fields
10ebd64: ldr  x0, [x8]             // static_fields[0]
10ebd6c: ret
```

getter 返回值直接来自 `static_fields[0]`，与静态构造函数在 `0x10EC194` 写入的位置相同。

## 证据三：注册流程消费该单例

`Main.createModules()` 中 AssetMod TypeInfo GOT 读取点为 `0x10CB2F4/0x10CB2F8`，初始化检查后，在 `0x10CB358–0x10CB368`：

```asm
10cb358: ldr x8, [x0, #0xb8]  // static_fields
10cb35c: mov x0, x20           // ModuleMgr instance
10cb360: mov x2, xzr
10cb364: ldr x1, [x8]          // AssetMod.static_fields[0]
10cb368: bl  0x12bc8e8         // ModuleMgr.AddModule
```

这与静态构造函数的对象写入及 getter 返回形成闭环：构造函数写入对象 → getter 读取对象 → Main.createModules 读取对象 → AddModule 注册对象。

## ModuleMgr 生命周期的当前证据边界

`ModuleMgr.Start()`（RVA `0x12BCAB4`）反汇编显示它遍历模块集合并通过对象虚表间接调用模块回调；`ModuleMgr.Init()` 和 `ModuleMgr.Clear()` 也采用类似的集合遍历/虚分派结构。由此可知注册模块会进入统一生命周期分发体系。

但本轮尚未把 AssetMod 对应的虚表槽映射到具体 C# 方法名，也没有确认其 Start/Init/OnStateChange 的具体行为。因此不能把这些通用 ModuleMgr 回调描述成 AssetMod 已经执行的 CDN/ILRuntime 下载动作。

## 运行产物

- GitHub Actions Run #10：50413688037，success。
- Artifact：`modulemgr-registration-lifecycle`，ID `17277992432`。
- Artifact SHA-256：`3cc785bdb3def77b3b64f52b102e458525236f25e13f868e0220b09cb1d8a73d`。
- 关键文件：`assetmod-cctor.txt`、`assetmod-get-inst.txt`、`create-modules.txt`、`start.txt`、`init.txt`、`clear.txt`。

## 下一步

已扩展工作流继续导出：
- `AssetMod..ctor()`（RVA `0x10EBC94–0x10EBD0C`）；
- `Main.OnILAssemblyLoadFinish()`（RVA `0x10CB3F4` 起的一段范围）。

下一轮需进一步：
1. 识别 AssetMod 构造函数写入的实例字段；
2. 根据同版本 dump.cs/metadata 映射 AssetMod 虚表回调名称；
3. 检查 OnILAssemblyLoadFinish 是否直接触发 AssetMod 或其它 ILRuntime 模块；
4. 追踪 AssetMod 实例方法中对 CDN、AssetBundle、ILRuntime Assembly.Load 的调用点。

本轮仅静态分析，没有修改服务端认证/协议代码，没有构建APK、部署或进行登录测试。
