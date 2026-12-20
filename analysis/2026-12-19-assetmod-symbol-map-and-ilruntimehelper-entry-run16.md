# 2026-12-19 AssetMod 符号映射与 ILRuntimeHelper 入口确认（Run 16）

## 证据来源
- GitHub Actions Run #50415389175，结论 success。
- Artifact：`modulemgr-registration-lifecycle`，ID `17278674899`，约 14.3 MB。
- 原始 APK ARM64 `libil2cpp.so` 与 `global-metadata.dat` 经 Il2CppDumper 生成 `dump/dump.cs`。
- dumper 日志：Metadata v27、IL2CPP 27.1；CodeRegistration `0x323f3a8`，MetadataRegistration `0x3240820`；Dumping、Generate struct、Generate dummy dll 均显示 Done。
- 注意：日志仍出现 `ERROR: This file may be protected.`，故符号映射需与反汇编交叉验证；本轮列出的 RVA 和字段可与原生代码访问位置对应，但不把整个 dump 视为无保护/完全无缺失。

## AssetMod 的托管类型和字段
`dump.cs` TypeDefIndex 10643：
- Namespace：`GOEGame`
- Class：`AssetMod : GOEModule`
- static field：`AssetMod _inst`，偏移 `0x0`
- instance field：`Dictionary<string, AssetMod.PreloadInfo> preloadMap`，偏移 `0x18`
- Property：`Inst`
- 方法：
  - `AddPreload(string assetName, Action callback, bool isUI = false)` RVA `0x10EBD70`
  - `RemovePreload(string assetName, Action callback)` RVA `0x10EBEB4`
  - `PreloadModel(int modelSn, bool isPreloadPart)` RVA `0x10EBFD0`
  - `RemovePreloadModel(int modelSn, bool isPreloadPart)` RVA `0x10EC090`
  - `.ctor()` RVA `0x10EBC94`
  - `get_Inst()` RVA `0x10EBD0C`
  - `.cctor()` RVA `0x10EC148`

## PreloadInfo 与资源加载抽象
`AssetMod.PreloadInfo` TypeDefIndex 10642 implements `IReference`，字段：
- `ReferenceCount`（int，自动属性 backing field，偏移 `0x10`）
- `IsLoaded`（bool，偏移 `0x14`）
- `IResLoader resLoader`（偏移 `0x18`）
- `SafeAction callback`（偏移 `0x20`）
- 方法 `Load`、`AddCallback`、`RemoveCallback`、`Invoke`、`Clear`、`LoadAssetCallback`。

`IResLoader` TypeDefIndex 8287 接口仅声明：
- `GetResId()`
- `Release(float delayTime = -1)`

因此 AssetMod 的证据指向资源预加载、回调与引用计数管理，而不是 CDN 下载或 ILRuntime 程序集装载本身。

## AssetMod 单例构造交叉验证
- `AssetMod..cctor()` RVA `0x10EC148`：经 TypeInfo slot `0x03250DD8` 获取类对象，调用构造函数 `0x10EBC94`，并将实例写入 Il2CppClass static_fields[0]。
- `AssetMod.get_Inst()` RVA `0x10EBD0C`：读取相同 TypeInfo 的 static_fields[0] 并返回。
- `Main.createModules()` 对应位置读取同一 static_fields[0]，传给 `ModuleMgr.AddModule()` RVA `0x12BC8E8`。
- 构造函数在 `this+0x18` 写入一个对象；结合字段布局，它对应 preloadMap 初始化路径。具体泛型字典分配调用仍以反汇编为准，不对内部 helper 的匿名符号强行命名。

## OnILAssemblyLoadFinish 的关键调用映射
原生方法 `Main.OnILAssemblyLoadFinish()` RVA `0x10CB3F4` 的反汇编中：
- RVA `0x16CCB94` 映射为 `Singleton<ILRuntimeHelper>.get_Instance()`。
- 随后 RVA `0xF08B58` 映射为 `ILRuntimeHelper.Start()`。
- RVA `0x1DF989C` 为 `Debug.log(object, object[])`。
- RVA `0x1E0C794` 为 `Debug.warn(object, object[])`。
- 另有 Unity GameObject/component 访问（例如 `get_gameObject`、`GetComponent<T>`、`BadWordManager.Init`）以及环境/状态处理。

因此，已建立原生完成回调到托管 `ILRuntimeHelper.Start()` 的直接调用证据。它是下一阶段应继续反汇编的核心入口。

## ILRuntimeHelper 符号已确认
TypeDefIndex 9682，`ILRuntimeHelper : Singleton<ILRuntimeHelper>`。dump.cs 确认：
- `LoadILRuntimeDll(Action callback)` RVA `0xF084A0`
- `LoadILRuntimeDllEditor(string path, Action callback)` RVA `0xF086F0`
- `LoadDllCorroutine()` RVA `0xF088A4`
- `LoadFromBundle()` RVA `0xF08514`
- `FinishLoadDynamicDLL()` RVA `0xF08768`
- `InitRuntime()` RVA `0xF08B54`
- `Start()` RVA `0xF08B58`
- `CreateDllInstance(string fullname)` RVA `0xF089AC`
- `GetMethod(string typeName, string methodName, int paramCount)` RVA `0xF08BD0`

## 下一步
已更新 workflow，下一轮将对 AssetMod 四个预加载方法，以及 ILRuntimeHelper 的 LoadILRuntimeDll、LoadFromBundle、FinishLoadDynamicDLL、Start 进行定点反汇编。重点回答：
1. `Start()` 是否触发加载程序集，还是只初始化运行时/注册回调；
2. `LoadILRuntimeDll` 的实际资源名、AssetBundle 路径和回调链；
3. `FinishLoadDynamicDLL` 中的 LoadAssembly / 注册流程；
4. 程序集是否来自 CDN、StreamingAssets、AssetBundle 或本地缓存；
5. 哪些具体 URL/文件名可以从代码证据确认，避免猜路径。

本轮没有构建 APK、部署服务端、执行客户端登录或设备测试。既有账号密码认证和 ticket 约束不变。
