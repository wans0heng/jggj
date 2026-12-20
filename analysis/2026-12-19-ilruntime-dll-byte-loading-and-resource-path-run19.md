# 2026-12-19 ILRuntime DLL 字节加载与资源系统路径交叉验证（Run 19）

## Run / 输入
- GitHub Actions Run #50416024562 success。
- Artifact ID `17279062138`，约14.3MB。
- 使用同一 APK ARM64 `libil2cpp.so` 与 `global-metadata.dat`，Il2CppDumper metadata v27 / IL2CPP 27.1；仍有保护文件警告，以下以方法/RVA和反汇编调用目标双重校验。

## 1. WWW 协程确实将字节读入 mDllBytes
`ILRuntimeHelper.<LoadDllCorroutine>d__14.MoveNext()` RVA `0xEFB66C`：
- state 0 调用 `Application.get_dataPath()` RVA `0x15C4138`。
- 将 dataPath 与两个静态字符串参数传给 `String.Concat(string,string,string)` RVA `0x1EB3B4C`。
- 以拼接结果调用 `UnityEngine.WWW..ctor(string url)` RVA `0x25D1FCC`。
- 协程等待 `WWW.get_isDone()` RVA `0x25D22C8`。
- 完成后调用 `WWW.get_bytes()` RVA `0x25D2010`，将结果写入 `ILRuntimeHelper.mDllBytes`（字段偏移 +0x28）。
- 随后调用 `ILRuntimeHelper.FinishLoadDynamicDLL()` RVA `0xF08768`。
- 因 URL 由 Application.dataPath 与静态路径片段拼接，该协程看起来是本地路径/文件读取型 WWW 用法，而不是已证明的远端 HTTP CDN 下载。实际拼接的两个静态字符串尚未从静态字段初始化点完成一一映射。

## 2. 资源系统提供另一条 AssetBundle 加载路径
`ILRuntimeHelper.LoadFromBundle()` RVA `0xF08514`：
- 通过 `GameEntry/GOEGame.ResMgr`（托管属性 `IProjectResource ResMgr`，getter RVA `0x17D7E14`）取得资源管理器。
- 对 `IProjectResource` 接口进行转换/调用，使用接口方法 `LoadAssetAsync(string name, Type type, Action<string,Object> callback, LoadPriority priority)`（接口 Slot 6）。
- 返回的 `IResLoader` 保存到 `ILRuntimeHelper.dllLoader`（+0x48）。
- 生成回调 `<LoadFromBundle>b__15_0(string,Object)` RVA `0xF08E10`；成功路径从资源对象调用 `TextAsset.get_bytes()` RVA `0x1583990`，将 bytes 写入 `mDllBytes`，释放 loader，然后调用 `FinishLoadDynamicDLL()`。
- 失败/空对象路径会走错误处理，不应把它误判为已经下载成功。
- `ProjectResource.LoadAssetAsync` RVA `0x15918A0`；`AssetLoader` 负责实际加载，托管类 RVA：`LoadAssetAsync` `0x13F6F5C`、`OnLoadBundleAsync` `0x13F6F8C`、`OnLoadFinishAsync` `0x13F71E4`、`OnLoadAssetAsync` `0x13F759C`。这条链属于资源/AssetBundle系统，是否联网由 bundle 状态、依赖和下载策略决定。

## 3. 确认 Assembly.Load 的字节入口
`ILRuntimeHelper.<FinishLoadDynamicDLL>b__18_0()` RVA `0xF09070`：
- 读取 `mDllBytes`（+0x28）与 `mPdbBytes`（+0x30）。
- 若有符号字节，调用 `System.Reflection.Assembly.Load(byte[] rawAssembly, byte[] rawSymbolStore)` RVA `0x170F658`。
- 若没有符号字节，调用 `System.Reflection.Assembly.Load(byte[] rawAssembly)` RVA `0x170F620`。
- 将返回的 Assembly 保存到 `ILRuntimeHelper.assembly`（+0x38）。
- 然后关闭/释放流资源，并进入完成后续处理。
这是静态代码中真正的 .NET Assembly 加载点；它与外层的资源读取来源分离。

## 4. 加载资源名称线索（不把字符串误当作已证明调用参数）
同一构建的 `stringliteral.json` 确认存在：
- `ILProject.bytes`
- `/../Bin/Res/ILProject.bytes`
- `/Res/ScriptLib/ILProject.bytes`
- `资源加载失败 ILProject`
- `Dll was not found.`
这些字面量证明客户端包含 ILProject bytes 和不同目录布局的路径常量，但当前还未把某个特定字面量与 `LoadFromBundle` 的静态字段参数或 WWW 拼接的两个静态字段逐一绑定。因此不能声称 Android 当前实际访问的唯一文件路径就是其中某一个。

## 5. 当前能/不能下的结论
能确认：
- 客户端至少有两种 DLL bytes 来源代码路径：通过 `IProjectResource.LoadAssetAsync` 从资源系统取得 TextAsset bytes；以及通过 `Application.dataPath + static path pieces` 构造 WWW URL并读取 bytes。
- 最终 Assembly.Load 使用上述字节数组；PDB可选。
- AssetBundle下载行为由 ProjectResource/AssetLoader 资源系统负责，不是 ILRuntimeHelper 自己直接拼 CDN URL。

不能确认：
- 本 APK 实际运行时优先选中哪条路径、WWW 路径的确切拼接值、资源系统的实际 bundle key、远端 CDN URL。
- 不能将 `ILProject.bytes` 等字符串直接当作服务器 URL，也不能根据历史 CDN root 403推断 DLL不存在。

## 下一步
- 继续反汇编 `LoadILRuntimeDllEditor`、`ProjectResource.LoadAssetAsync`、`AssetLoader.LoadAssetAsync/OnLoadBundleAsync/OnLoadFinishAsync/OnLoadAssetAsync`。
- 追踪 `AssetLoader.bundleName` 如何由 `GetBundleName`/bundle map 得到，以及 `IsNeedDownloadBundle`、下载器、CDN path 的关系。
- 反查 WWW 协程调用者，判断该本地路径协程是否为 Editor/Android fallback。
- 静态字段字符串值需要追到其 cctor/字段初始化处后再确定确切路径。

本轮未构建 APK、部署服务端、进行客户端登录或真机测试；账号密码、Bearer ticket 和 TCP 一次性 ticket 安全要求不变。
