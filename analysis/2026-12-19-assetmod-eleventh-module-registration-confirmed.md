# 2026-12-19：AssetMod 确认注册为 Main.createModules 的第十一个模块

## 结论

Run #6（50413200970）成功产出完整的 `Main.createModules()` 反汇编。逐条核对该函数中对 `ModuleMgr.AddModule()`（RVA `0x12BC8E8`）的调用，发现共有 **11 个注册点**：10 个普通 `bl` 调用，以及函数末尾一个尾调用 `b`。

AssetMod 的 TypeInfo GOT 槽 `0x03250DD8` 在 `Main.createModules()` 中被读取后，程序：
1. 取出对应 Il2CppClass；
2. 检查/执行类初始化；
3. 从 `Il2CppClass + 0xB8` 读取 static_fields；
4. 从 static_fields 第一个指针取出模块单例对象；
5. 将该对象作为参数传给 `ModuleMgr.AddModule()`。

AssetMod 对应的注册调用位于 **RVA `0x10CB368`**，目标为 `0x12BC8E8`。因此可确认 AssetMod 实际进入 ModuleMgr 注册流程，不只是 TypeInfo 被引用。

## 十一个注册槽与调用位置

下表按 `Main.createModules()` 的实际执行顺序排列。前十个模块名称来自先前 TypeInfo slot-to-class 映射报告；AssetMod 槽由本次 GOT relocation 与精确引用扫描识别。

| 顺序 | TypeInfo GOT 槽 | 模块 | AddModule 调用位置 | 调用形式 |
|---:|---:|---|---:|---|
| 1 | 0x032852D8 | InputMod | 0x10CAF30 | BL |
| 2 | 0x03270468 | NetMod | 0x10CAFA8 | BL |
| 3 | 0x032924F8 | SoundMod | 0x10CB020 | BL |
| 4 | 0x0324C738 | ServerTimeMod | 0x10CB098 | BL |
| 5 | 0x032A4FB8 | TimerMod | 0x10CB110 | BL |
| 6 | 0x03278120 | MainHeroMod | 0x10CB188 | BL |
| 7 | 0x032A4278 | WaterReflectionProbeMod | 0x10CB200 | BL |
| 8 | 0x03259778 | AnimationCurveMod | 0x10CB278 | BL |
| 9 | 0x03295B68 | DownloadMod | 0x10CB2F0 | BL |
| 10 | 0x03250DD8 | AssetMod | 0x10CB368 | BL |
| 11 | 0x03249DE8 | GridBuildMgr | 0x10CB3EC | B 尾调用 |

## AssetMod 调用点的机器码证据

关键指令（地址均为该 ELF 的 RVA）：

```asm
10cb2f4: adrp x21, 0x3250000
10cb2f8: ldr  x21, [x21, #0xdd8]    // GOT slot 0x03250DD8: AssetMod TypeInfo
...
10cb338: ldr  x0, [x21]             // Il2CppClass*
...
10cb354: cbz  x20, 0x10cb3f0
10cb358: ldr  x8, [x0, #0xb8]       // Il2CppClass.static_fields
10cb35c: mov  x0, x20               // ModuleMgr instance
10cb360: mov  x2, xzr
10cb364: ldr  x1, [x8]              // static_fields[0]: module instance
10cb368: bl   0x12bc8e8             // ModuleMgr.AddModule
```

在 `0x10CB2F4` 与 `0x10CB368` 之间的代码还执行类初始化检查；如类尚未初始化，会调用运行时初始化辅助函数。传给 AddModule 的对象来自该类 static_fields 的第一个指针，而非本函数中直接 new 出来的对象。

函数尾部对 GridBuildMgr 使用尾调用：
```asm
10cb3d0: ldr x8, [x0, #0xb8]
10cb3d4: mov x0, x19
10cb3e0: ldr x1, [x8]
10cb3e4: mov x2, xzr
10cb3ec: b   0x12bc8e8
```

## 对先前分析的纠正

先前 `analysis/2026-12-19-main-createmodules-typeinfo-mapping-review.md` 记录了十个注册槽，并因候选模块子类有十一个而暂不判定未注册项。该统计不完整：完整函数体中还存在 AssetMod 的第十个 BL 注册调用，之后 GridBuildMgr 通过尾调用完成第十一个注册。

因此，正确结论是：
- `Main.createModules()` 注册 **11 个模块**；
- 先前已映射的十个槽位仍然成立；
- AssetMod 是第十个 BL 注册点；
- GridBuildMgr 是第十一个尾调用注册点；
- 先前“AssetMod 尚未证明注册”的保留结论由本次完整反汇编推翻。

## 运行与产物

- GitHub Actions Run #6：50413200970，success。
- Job：155544566827，success。
- Artifact：`modulemgr-registration-lifecycle`，ID `17278780175`。
- Artifact SHA-256：`1f46cf3733efc4c08e60bb3e820cb43d3974295db5c81b904e6486a44dc33dcd`。
- 原始文件：`create-modules.txt`、`assetmod-createModules-summary.md`。
- 注意：本次artifact中的摘要脚本有转义问题，导致 `assetmod-createModules-summary.md` 未提取到匹配行；本报告的结论直接依据 `create-modules.txt` 完整反汇编逐条核对，而不是依赖该摘要文件。

## 还未证明的事项

本次只证明 AssetMod 单例对象被注册到 ModuleMgr。仍未证明：
- AssetMod 的 static_fields[0] 对象具体由哪个静态构造/初始化方法创建；
- AssetMod 生命周期回调何时调用；
- AssetMod 是否负责从 CDN 下载或加载 `script_lib_ILProject`；
- 实际加载的 ILProject DLL 是哪个版本/哈希；
- 客户端登录层的账号密码提交与 roleList Bearer 注入是否已实现。

## 下一步

1. 反汇编并标注 `AssetMod..cctor()`（RVA `0x10EC148`）对静态字段的写入，确认单例对象的创建入口。
2. 沿 `AssetMod.get_Inst()`（RVA `0x10EBD0C`）与模块生命周期方法追踪其字段和回调。
3. 检查 `ModuleMgr.Start/Init` 对第十一个模块的遍历、调用顺序，结合 GameState 状态切换，确认AssetMod生命周期触发条件。
4. 继续沿 AssetMod 的调用链追踪 CDN/ILRuntime assembly loader；不能仅凭类名推断它加载脚本程序集。

本轮没有修改服务端认证或游戏协议业务代码，没有构建APK、部署或进行登录测试。
