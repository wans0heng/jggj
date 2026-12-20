# 2026-12-17 关键修正：PatchExtension / PatchHost 已出现在 ILProject 类型清单

## 本轮发现
重新搜索整个 `/mnt/data/netmod-analysis` 后，发现此前“当前已导出类型清单没有 PatchExtension/PatchHost 定义”的结论不准确。

以下两份 ILProject 类型清单都包含：
- `Class GOEGame.Patching.PatchExtension`
- `Class GOEGame.Patching.PatchHost`

证据位置：
- `ilproject-decompiled/77eb65ae9af4eecc.types.txt` 第 11468–11469 行
- `ilproject-decompiled/aecc4ac7d9ecc4a0.types.txt` 第 11468–11469 行

这意味着这两个类型至少存在于 ILProject 程序集的类型元数据中，而不是只能从 ClientPatch 外部依赖猜测。之前仅检查 ClientPatch DLL 类型清单，范围不完整。

## 当前仍未解决
- 类型清单只有类型名，没有字段、方法签名、方法体。
- `ilproject-decompiled` 当前源码导出主要集中在 HostingServer 命名空间，没有 PatchExtension/PatchHost 的反编译源码。
- `il2cpp/dump.cs` 是 IL2CPP DummyDll 元数据导出，未检索到 GOEGame.Patching 方法定义。
- 因此目前可以确认类型定义在 ILProject 元数据范围内，但还不能列出 PatchExtension 的虚方法/回调签名，也不能确认是否存在选服扩展点。

## 对依赖定位的修正
下一步应直接从两份 `*_ILProject` CLI 元数据中提取：
1. TypeDef 对应 RID 与 Flags、Extends；
2. FieldList / MethodList 范围；
3. PatchExtension 的全部 MethodDef 名称、签名和 RVA；
4. PatchHost 的静态方法与 Install 分发逻辑；
5. DiagnosticPatch 基类方法与实际 override 的映射。

无需再把重点放在寻找独立的 `GOEGame.Patching.dll` 文件上，除非后续程序集引用证据表明另有副本。

## 状态
本轮完成类型清单交叉检索并修正依赖定位方向；未修改客户端或服务端，未构建 APK。服务端 v0.5.15 保持不变。
