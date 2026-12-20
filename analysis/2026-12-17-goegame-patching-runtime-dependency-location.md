# 2026-12-17 GOEGame.Patching 依赖定位：APK 运行时清单交叉检查

## 本轮检查范围
本地证据目录：`/mnt/data/netmod-analysis`

检查对象：
- `apk-runtime-entry-inventory.txt/json`
- `clientpatch-decompiled/input/*.dll`（6 个 ClientPatch DLL）
- `clientpatch-decompiled/sources/*PatchEntry.cs`
- `il2cpp/DummyDll/*.dll`
- `runtime-payloads/*` 当前已提取的 bundle/payload

## 直接证据
1. APK 运行时清单明确列出：
   - `assets/bin/Data/Managed/Metadata/global-metadata.dat`（9,068,280 bytes）
   - `assets/bin/Data/ScriptingAssemblies.json`（4,112 bytes）
   - Managed Resources 下的若干资源数据
2. 当前清单没有列出 `assets/bin/Data/Managed/*.dll` 形式的常规托管程序集文件；Managed 目录下可见条目主要是 Mono 配置、Metadata 和 Resources。
3. ClientPatch 的 PatchEntry 源码显式引用 `GOEGame.Patching`，并调用 `PatchHost.Install(new DiagnosticPatch())`；DiagnosticPatch 继承 `PatchExtension`。
4. 六个 ClientPatch DLL 里能检索到这些类型名的引用，但当前输入 DLL 的类型导出清单没有 PatchExtension/PatchHost 的定义。
5. 当前已导出的 IL2CPP DummyDll 集合也没有检索到 `PatchExtension` / `PatchHost` / `GOEGame.Patching` 定义字符串。DummyDll 是 IL2CPP 元数据生成的代理程序集，不等同于原始 HybridCLR 运行时热更新 DLL。
6. 已提取的 bundle/payload 清单中暂未发现可直接确认是 Patch 框架程序集的文件；不能仅凭文件名推断依赖身份。

## 结论
目前没有证据支持“PatchExtension 是 APK 中一个普通、独立的 Managed DLL”。更合理的待验证方向是：它可能属于 HybridCLR 热更新程序集/元数据加载链，或由运行时宿主提供。但这只是定位假设，尚未证明。

## 下一步的精确目标
- 解析 `assets/bin/Data/ScriptingAssemblies.json` 的实际内容和 APK 中对应热更新程序集映射；
- 检查 HybridCLR 元数据加载代码及 `LoadMetadataForAOTAssembly` / Assembly.Load 等加载点；
- 由程序集引用表定位真正包含 `GOEGame.Patching` 类型定义的模块；
- 如果 APK 原始包不含该模块，则检查服务端/补丁下载目录或运行时下发资源，而不是继续在当前 ClientPatch DLL 中盲搜。

## 状态
本轮完成运行时清单与现有二进制的交叉检查。没有修改客户端/服务端，没有构建 APK；服务端 v0.5.15 保持不变。
