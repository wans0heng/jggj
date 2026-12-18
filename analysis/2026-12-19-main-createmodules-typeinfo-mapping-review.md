# 2026-12-19：Main.createModules TypeInfo 映射路径复核

## 本轮查回的原始报告

复核了：
- `analysis/2026-12-17-main-createmodules-typeinfo-slot-map.md`
- `analysis/2026-12-17-typeinfo-global-xrefs.txt`
- `analysis/2026-12-17-typeinfo-xref-scan-review.md`
- `.github/workflows/map-main-module-typeinfo.yml`
- `.github/workflows/trace-typeinfo-global-initializers.yml`

本轮没有重新运行Actions，也没有新的二进制产物；以下结论来自仓库中保存的原始分析输出。

## 已经有的确切结构

### Main.createModules 的十个注册槽
`Main.createModules()` RVA `0x10CADD8` 有十个 `ModuleMgr.AddModule()` 调用，注册顺序对应十个全局间接槽：

1. `0x032852D8`
2. `0x03270468`
3. `0x032924F8`
4. `0x0324C738`
5. `0x032A4FB8`
6. `0x03278120`
7. `0x032A4278`
8. `0x03259778`
9. `0x03295B68`
10. `0x03249DE8`

这些地址是更早的ADRP页面目标加LDR偏移计算得到，报告中曾有十六进制位数错误，已在原始报告后续章节纠正；本轮沿用纠正后的地址。

### AddModule 实际接收什么
逐条指令复核显示，十个注册点均：
1. 从TypeInfo全局槽读取Il2CppClass指针；
2. 检查类初始化标志；
3. 必要时调用类初始化辅助函数；
4. 从 `Il2CppClass + 0xB8` 读取 static-fields 指针；
5. 取 static-fields 块的第一个指针作为 `x1`；
6. 调用 `ModuleMgr.AddModule()`（RVA `0x12BC8E8`）。

因此注册参数不是直接由一个new对象构造出来，而是从各模块类型的静态字段块取出的对象引用。这给后续映射提供了更具体的切入点。

### 已知模块候选与元数据地址
Il2CppDumper导出的候选GOEModule子类有11个，而注册点只有10个：
- GridBuildMgr：TypeDefIndex 10627，ScriptMetadata地址 `0x3340548`
- AnimationCurveMod：10641，`0x333DA28`
- AssetMod：10643，`0x333DC68`
- DownloadMod：10647，`0x333F7B0`
- InputMod：10654，`0x33411B0`
- MainHeroMod：10656，`0x3341C08`
- NetMod：10657，`0x3342268`
- ServerTimeMod：10664，`0x3343758`
- SoundMod：10666，`0x3343A80`
- TimerMod：10668，`0x3344380`
- WaterReflectionProbeMod：10670，`0x3344D90`

不能因为候选类数量是11、注册点数量是10，就擅自认定哪一个未注册；也不能把ScriptMetadata地址误当作Main.createModules全局槽地址。

## 为什么之前的扫描没有完成映射

- 已有xrefs报告统计了十个全局槽的候选指令引用数，但没有WRITE XREF。
- 对上述11个ScriptMetadata地址的简单ADRP/ADD/内存指令扫描均为0。
- 该扫描不解析ELF relocation、IL2CPP metadata-usage table、BSS运行时初始化，也不做完整寄存器/控制流分析。
- Il2CppDumper的`script.json`在已保存的运行中报告`ScriptMetadataUsage`、`ScriptMetadataType`、`ScriptMetadataField`计数为0。因此当前工作流输出缺少把十个全局槽与ScriptMetadata TypeInfo项连接起来的桥梁。

所以，引用次数、类候选列表和静态元数据地址三者目前不能直接拼成slot-to-class映射。

## 下一条更可靠的分析路线

1. 从当前同一Build ID的ELF中解析可写段、重定位和IL2CPP code/metadata registration结构，避免把运行时BSS指针当作文件内静态地址。
2. 从每个候选模块的TypeDef/Field/Method元数据提取静态字段定义、字段类型、静态构造器和模块单例字段顺序。
3. 将`Main.createModules`的`TypeInfo -> Il2CppClass -> static_fields[0]`取值模式，与每个候选类的静态字段布局和静态构造器代码交叉验证。
4. 同时追踪`AssetMod`、`DownloadMod`及ILRuntime AppDomain加载相关方法的真实调用链；模块名字本身不能证明它们负责ILProject DLL加载。
5. 只有出现匹配的元数据索引/初始化写入、类静态字段布局和构造/初始化代码三方证据，才给出具体槽位映射。

## 对登录客户端工作的影响

- `NetMod` 的类型、连接和发送方法已通过其他报告确认，但它对应十个注册槽中的哪一个仍未被此映射证明。
- 即使找到NetMod槽，也不能代替证明ILRuntime程序集加载来源。
- 当前客户端补丁仍没有账号密码提交、roleList Bearer头注入或ILRuntime程序集替换能力。
- 服务端Bearer-only角色查询与TCP短期票据校验继续保持，不回退到UID免密。

## 本轮状态

本轮为仓库已有证据的深度复核和分析路线修正；没有业务代码修改、没有Actions新运行、没有APK构建、没有真机登录。

## 2026-12-19 复核补充：xrefs 计数口径纠正

再次读取原始完整扫描文件 `analysis/2026-12-17-typeinfo-global-xrefs.txt` 后，发现此前不同报告中存在两套计数：
- 较早的摘要记录为 35、9、56、51、53、75、11、8、13、24；
- 后续采用 `ADRP + ADD + memory tracking` 的完整报告记录为 38、15、55、51、55、72、13、9、14、43。

当前应以完整报告文件头部的第二套数字作为该次扫描的最终输出；两套数字来自不同扫描口径/版本，不能混用，也不能把计数差异解释为二进制发生变化。该完整报告仍然没有WRITE XREF，11个候选ScriptMetadata地址仍全部为0条直接指令引用。它依然不提供slot-to-class映射。

进一步核对工作流脚本可见，扫描器只在有限的24条指令窗口中跟踪ADRP/ADD和部分内存操作，未建模完整控制流、寄存器调用约定副作用、ELF relocation和运行时BSS初始化。因此计数只能作为候选定位线索，不能作为语义证明。下一步应先把ELF section/program headers、dynamic/static relocation和IL2CPP code/metadata registration结构提取出来，再追踪TypeInfo初始化桥接；不再重复扩大同一类指令模式扫描。
