# 2026-12-19 Bundle map 与下载流程 Run 23

## Run 23
- GitHub Actions Run #50416859505：success。
- Artifact ID `17280051999`，约14.3MB。
- 对应原版客户端 ARM64 libil2cpp.so 与 global-metadata.dat，符号来自同版 Il2CppDumper dump.cs。

## 1. SysConf 明确了资源索引配置项
`GOEngine.SysConf` TypeDefIndex 8507，常量/静态字段：
- `BUNDLEMAP_FILE = "bundlemap.map.txt"`
- `BUNDLEMAP_FILE_SERVER`（静态字段，运行时赋值）
- `GAME_RES_URL`（静态字段，运行时赋值）
- `FILELIST = "filelist.txt"`
- `FILELIST_COPY = "filelistcopy.txt"`
- `UpDateFileName = "update.txt"`
- `INSIDE_FILELIST = "insidelist.txt"`
- `GAME_RES_INDEX_MAP = "ResIdxMapFact.bytes"`
- `GAME_RES_INDEX_BUNDLE_NAME = "index_map.bundle"`
RVA `SysConf..cctor = 0x15A5114`。这两个静态字段（BUNDLEMAP_FILE_SERVER / GAME_RES_URL）的赋值和来源是确定真实URL的关键；Run 23尚未导出该cctor反汇编。

## 2. bundle map 下载走 UnityWebRequest
`AssetReferenceManager.<LoadFile>d__17` TypeDefIndex 8537 的字段明确：
- url: string (+0x20)
- callback: Action<string> (+0x28)
- UnityWebRequest request (+0x30)
其 MoveNext RVA `0x182684C` 创建并等待 UnityWebRequest，成功路径读取响应文本交给 callback。它不是前述 Editor-only WWW协程。
`AssetReferenceManager.LoadFile(url,callback)` RVA `0x13FBCB4` 创建该 iterator。
因此 bundle map 是通过单独 URL参数的 UnityWebRequest文本请求获取；URL本身在 initMapConfig 中构造/选择，尚需追踪。

## 3. AssetReferenceManager 的解析结构
`AssetReferenceManager` TypeDefIndex 8538：
- `asset2BundleMap`：资源名到bundle名。
- `referenceMap`：bundle依赖列表。
- `bundleName2AtlasMap`：bundle到atlas映射。
- `downloadedBundleMap`：下载状态。
- `parseBundleReference(string data)` RVA `0x13FBD2C`。
- `addBundleDepencies(List<string>,string)` RVA `0x13FC254`。
- `GetBundlePath(bundleName)` RVA `0x13F6718`。
- `IsNeedDownloadBundle(bundleName)` RVA `0x13FB6B4`。
本轮的函数边界与字段已核对；URL前缀、map具体格式、缓存目录仍需将静态字段和相关字符串引用完整连起来。

## 4. Bundle本体加载
`AssetBundleObject.LoadBundleAsync()` RVA `0x13F648C`读取bundle对象状态与BundleData，按当前状态走不同分支；`DownloadCallback()` RVA `0x13F6B68`接收下载回调并更新状态/结果字段。
`AssetBundleManager.CreateBundle(bundleName)` RVA `0x13F545C`将bundleName放入对象并纳入管理；管理器有load/unload队列。
这仍不足以声称本地文件名/目录或CDN地址已确定；必须继续追踪SysConf初始化、GetBundlePath和DownloadCallback调用者。

## 5. ILProject资源键仍未证实
静态字符串包含：
- `ILProject.bytes`
- `/Res/ScriptLib/ILProject.bytes`
- `/../Bin/Res/ILProject.bytes`
但目前无法证明哪一个被传给 `IProjectResource.LoadAssetAsync`，也没有对应asset2BundleMap条目。因此不能把这些候选字符串当成确切资源key或Bundle名。

## 6. 下一步
Run #24 将补充：
1. SysConf..cctor（0x15A5114）确定 GAME_RES_URL / BUNDLEMAP_FILE_SERVER 的赋值来源。
2. initMapConfig / map callback / parseBundleReference 的完整分支。
3. GetBundlePath 和 AssetBundleObject 下载回调/调用者，确认磁盘路径、文件名、下载器。
4. 追踪 ILRuntimeHelper.LoadFromBundle 的 LoadAssetAsync 实参，锁定真实 asset key。

本轮无登录测试、无真机测试、无APK构建、无服务端部署。认证安全约束保持不变。
