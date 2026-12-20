# 2026-12-19 AssetBundle 资源加载链与 ILRuntime 两条入口校正（Run 21）

## Run 21
- GitHub Actions Run #50416389476：success。
- Artifact ID `17279811983`，约14.3MB。
- 原始 APK ARM64 libil2cpp.so + global-metadata.dat；Il2CppDumper v27/IL2CPP 27.1，仍有保护文件警告，符号与反汇编交叉核验。

## 1. 重要校正：WWW 协程属于 Editor 加载入口，不是已证明的 Android 主路径
- `ILRuntimeHelper.LoadILRuntimeDll(Action)` RVA `0xF084A0`：先调用 `LoadMetaDataForAotAssemblies()`，保存 callback，然后直接 tail-branch 到 `LoadFromBundle()` RVA `0xF08514`。
- `ILRuntimeHelper.LoadILRuntimeDllEditor(string path, Action)` RVA `0xF086F0`：保存 callback，把调用参数 path 传给 `LoadDllCorroutine()`，保存协程对象。
- `<LoadDllCorroutine>d__14.MoveNext()` RVA `0xEFB66C`：调用 `Application.get_dataPath()`，拼接传入 path 与两个静态路径片段，创建 `UnityEngine.WWW`，取 bytes 写入 mDllBytes，再 FinishLoadDynamicDLL。
- 因此 WWW + dataPath 路径属于明确命名的 Editor 加载方法。不能把此前 WWW 读取描述为 Android 运行时主加载路径。普通 `LoadILRuntimeDll` 的代码直接进入资源系统 LoadFromBundle。

## 2. AssetBundle / AssetReferenceManager 的结构
托管符号：
- `AssetBundleManager` TypeDefIndex 8532：`assetBundleMap`、bundleLoadList、bundleUnloadList；方法 LoadBundle RVA `0x13F53B0`、CreateBundle `0x13F545C`、loadBundle `0x13F580C`。
- `AssetBundleObject` TypeDefIndex 8525：bundleName、BundleData、Status、ReferenceCount、Priority、AssetBundleCreateRequest；`LoadBundleAsync()` RVA `0x13F648C`。
- `AssetReferenceManager` TypeDefIndex 8538：asset2BundleMap、referenceMap、bundleName2AtlasMap、downloadedBundleMap；常量 `BUNDLE_INFO_PREFIX="&BundleInfo%"`。
- `AssetReferenceManager.GetBundleName(assetName)` RVA `0x13F7F00`；`GetDependencies` `0x13F7FC8`；`GetBundlePath` `0x13F6718`；`IsNeedDownloadBundle` `0x13FB6B4`；`initMapConfig` `0x13FA964`；`LoadFile(url,callback)` `0x13FBCB4`；`loadMapConfigCallback` `0x13FB7BC`；`parseBundleReference` `0x13FBD2C`。
- `IProjectResource` 明确提供 IsNeedDownload、IsNeedDownloadBundle、GetBundleName、LoadAssetAsync 接口。
- `LoadStatus` enum包含 Wait、LoadBundle、Download、LoadAsset、Finish、DownloadFinish、Unload。

## 3. ProjectResource / AssetLoader 的资源调度
- `ProjectResource.LoadAssetAsync(name,type,callback,priority)` RVA `0x15918A0`：取 loader，解析 AssetType，初始化 AssetLoader 并提交调度。
- `AssetLoader` 字段明确含 assetName、bundleName、bundleList、AssetBundleRequest、loadStatus。
- `AssetLoader.LoadAssetAsync()` RVA `0x13F6F5C` 按状态进入 OnLoadBundleAsync / OnLoadFinishAsync / OnLoadAssetAsync。
- OnLoadBundleAsync RVA `0x13F6F8C` 处理依赖 bundle 列表和 AssetBundleManager.LoadBundle；等待 bundle 状态到 Finish，再请求具体 asset。
- OnLoadAssetAsync RVA `0x13F759C` 对 AssetBundle 执行异步 LoadAsset，并保存 AssetBundleRequest。
- 由此确认 Android 正常 ILRuntime 加载入口使用 IProjectResource / AssetBundle 资源系统，而非 WWW Editor 协程。

## 4. 资源下载配置仍待查明
- AssetReferenceManager 有 asset→bundle 映射、依赖表和 downloadedBundleMap。
- `&BundleInfo%` 是 bundle reference 元数据前缀。
- `AssetReferenceManager.LoadFile(url, callback)` 有独立协程状态机；下一轮需反汇编其 MoveNext，及 `initMapConfig`、`loadMapConfigCallback`、`parseBundleReference`，确定 map 文件 URL/内容格式。
- `AssetBundleObject.LoadBundleAsync()` 需继续追到 AssetBundle.LoadFromFileAsync 或 AssetBundle.LoadFromMemoryAsync 及其 path 构造。
- 本轮还不能确认 bundle 文件的 CDN URL、落盘目录、资源 map 配置文件名、实际 ILProject asset key。不能猜测路径或将历史 root 403解释为不存在。

## 5. 下一步
1. 反汇编 AssetReferenceManager.Init/initMapConfig/LoadFile state machine/loadMapConfigCallback/parseBundleReference。
2. 反汇编 AssetBundleObject.Init/LoadBundleAsync 与 AssetBundleManager.CreateBundle/loadBundle。
3. 追踪 bundleName→bundlePath、是否下载判断、下载状态与本地缓存路径。
4. 确认 ILProject 通过哪个 bundle key/asset key被 LoadAssetAsync请求。
5. 区分 Android 主加载与 Editor WWW路径，保持前面校正。

本轮未构建 APK、部署服务端、进行客户端登录或真机测试；账号密码和 ticket 安全约束不变。
