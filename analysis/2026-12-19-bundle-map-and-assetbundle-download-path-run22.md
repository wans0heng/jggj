# 2026-12-19 Bundle map 配置入口与资源下载路径初步定位（Run 22）

## 执行
- GitHub Actions Run #50416656209：success。
- Artifact ID `17279837333`，约14.3MB；原版客户端 ARM64 IL2CPP dump 与 targeted disassembly。

## 已确认的资源索引结构
`GOEngine.Implement.AssetReferenceManager` TypeDefIndex 8538，静态字段：
- `asset2BundleMap: Dictionary<string,string>`
- `referenceMap: Dictionary<string,List<string>>`
- `bundleName2AtlasMap: Dictionary<string,string>`
- `downloadedBundleMap: Dictionary<string,byte>`
- `BUNDLE_INFO_PREFIX = "&BundleInfo%"`

方法（dump.cs符号与RVA）：
- `Init()` 0x13FA880
- `GetBundleName(assetName)` 0x13F7F00
- `GetDependencies(assetName)` 0x13F7FC8
- `GetBundlePath(bundleName)` 0x13F6718
- `IsNeedDownload(assetName)` 0x13FB2D4
- `IsNeedDownloadBundle(bundleName)` 0x13FB6B4
- `initMapConfig()` 0x13FA964
- `LoadFile(url,callback)` 0x13FBCB4；其 iterator MoveNext RVA 0x182684C
- `loadMapConfigCallback(text)` 0x13FB7BC
- `parseBundleReference(data)` 0x13FBD2C
- `addBundleDepencies(cacheList,bundleName)` 0x13FC254

## 关键字符串发现
IL2CPP stringliteral table 中有明确资源配置名：
- `/bundlemap.map.txt`，地址 0x3380778
- `bundlemap.map.txt`，地址 0x3394270
- `bundlemap.map.server.txt`，地址 0x3394268
- `&BundleInfo%`，地址 0x337F2A8
- 日志 `<AssetReferenceManager> 资源映射文件准备完成`
- 日志 `<AssetLoader> bundle.map.txt 缺失`
- 日志 `<AssetBundleObject> 开始下载 {0}`
- 日志 `Bundle异步加载失败！路径：`

这证明客户端内存在 bundle map 配置及 server 变体命名；但字符串表本身不能确定 Android 运行时选用哪个文件、URL前缀、文件是否存在于当前CDN、内容编码和版本规则。

## Bundle加载和缓存
- `AssetBundleManager` TypeDefIndex 8532 管理 assetBundleMap、bundleLoadList、bundleUnloadList；LoadBundle 0x13F53B0、CreateBundle 0x13F545C、loadBundle 0x13F580C。
- `AssetBundleObject` TypeDefIndex 8525 持有 bundleName、BundleData、Status、ReferenceCount、Priority、AssetBundleCreateRequest；Init 0x13F5558、LoadBundleAsync 0x13F648C、SetBundle 0x13F695C、DownloadCallback 0x13F6B68。
- Unity AssetBundle API 有 LoadFromFileAsync(path) RVA 0x25CF750；本轮尚未证明 AssetBundleObject 最终调用它时传入的具体 path，也未排除其他加载API。
- AssetBundleManager 的字典和队列表明存在 bundle复用、调度和释放；不能据此推断实际CDN地址。

## ILRuntime入口的进一步校正
- `LoadILRuntimeDll(Action)` 0xF084A0 → `LoadFromBundle()` 0xF08514。
- `LoadILRuntimeDllEditor(path,Action)` 0xF086F0 → WWW协程路径。
- `AssetReferenceManager` 的 map/依赖字典与 `ProjectResource.LoadAssetAsync`、`AssetLoader` 的 bundle依赖流程，是Android主加载链中更值得继续追踪的索引层。
- 目前仍未确认 ILProject.bytes 对应的 bundleName、assetName；静态字符串 `/Res/ScriptLib/ILProject.bytes`、`/../Bin/Res/ILProject.bytes` 只能作为候选资源路径线索，不能当作已验证 key。

## 下一步
Run #23 扩展反汇编：
1. AssetReferenceManager.initMapConfig、LoadFile MoveNext、loadMapConfigCallback、parseBundleReference、addBundleDepencies。
2. AssetBundleObject.LoadBundleAsync、DownloadCallback、AssetBundleManager.CreateBundle/loadBundle。
3. 追踪 bundle map URL构造、Android server map选择、bundle本地缓存路径、下载器与校验流程。
4. 找到 ILRuntimeHelper.LoadFromBundle传入的确切 asset key。

本轮只做静态分析；没有执行登录测试、真机测试、APK构建或服务端部署。服务端账号密码与短期ticket安全约束保持不变。
