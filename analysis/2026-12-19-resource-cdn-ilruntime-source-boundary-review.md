# 2026-12-19：资源 CDN、版本接口与 ILRuntime 脚本来源边界复核

## 本轮检查范围
复核当前分支已有的资源更新与运行时加载证据：
- `.github/workflows/trace-client-resource-cdn.yml`
- `.github/workflows/trace-resource-update.yml`
- `.github/workflows/extract-runtime-config-assets.yml`
- `.github/workflows/trace-config-text-loader.yml`
- `.github/workflows/trace-startup-config.yml`
- `docs/client-resource-update-analysis.md`
- `docs/original-cdn-live-probe-2026-12-16.md`
- `analysis/2026-12-17-modulemgr-registration-gamestate-lifecycle.md`

## 已有直接证据

### 1. 版本接口与 CDN 返回
历史只读探测（workflow run 49744965110）记录：
- 请求 `https://lb.zxgl.net/game/getVersion?serviceId=4001&version=0.1.251` 返回 HTTP 200。
- 当时返回资源版本 `0.1.270`，`updateUrl` 为 `https://4007151206.cdn.123clouddisk.com/4007151206/ZZ`。
- CDN根路径的 `version.json` 与 `recommend.json` 曾返回200。
- 同一根路径下的 `filelist.txt`、`insidelist.txt`、`update.txt` 均返回CDN JSON“文件不存在”响应（HTTP 403）；只排除了这些精确路径，不代表其它路径不存在。
- CDN托管的 `version.json` 曾返回 `.cn` 域名，而业务版本接口返回 `.com` 域名，必须保留两条观测，不应擅自归一化。

这些是2026-12-16历史探测结果，不是本轮重新实时探测；资源版本可能已经变化。

### 2. 客户端 CDN 代码路径
现有ARM64静态分析确认：
- `Main.SendGetUpdateCDNPath` 调用SDK获取CDN路径。
- `Main.OnSDKCDNResult(bool,string)` 成功分支把回调域名列表写入 `PlatformSDK.CDNList`（实例偏移 `0x150`）。
- `PlatformSDK.GetCDNPath()`读取该字段；更新管理器调用它并按逗号拆分候选域名。
- `UpdateManager.DownloadRemoteFileList`把CDN候选项拼接成URL并请求文本列表。
- `DownloadRemoteFileList` 与 `DownloadUpdateFileList` 是不同阶段。
- Android Java侧 `BaseSDK.LT_GetUpdateCDNPath()` 在已检查的DEX中是空stub；静态回调链并不能证明运行时一定得到成功CDN列表。

### 3. 当前仓库工作流能力
- `extract-runtime-config-assets.yml` 只提取 APK 内配置资产（config.txt、config.txt-e等），不是完整热更新程序集提取器。
- `trace-client-resource-cdn.yml`、`trace-resource-update.yml` 可下载原APK、提取IL2CPP输入并静态分析资源更新代码；其artifact默认只保留7天。
- `build-local-client-patch.yml` 仅修改 `assets/config.txt` 中的 `SERVER_LIST_HOST` 并重签APK；没有替换ILRuntime DLL、热更新资源或 `script_lib_ILProject` 的步骤。
- 已有候选 `a9902510919229aa1a20578c3c96d037.bundle` 的静态扫描结果只有AssetBundle对象和一个空TextAsset，不能作为ILProject程序集来源。
- 已有 `ModuleMgr` 分析确认 `Main.createModules()` 是十个模块的启动注册入口，GameState状态变化会遍历已注册模块并调用生命周期虚方法；但当前报告尚未把所有模块TypeInfo槽映射为类名，也未确认热更新程序集加载器的完整来源。

## 当前结论
1. 资源更新管线确实存在，且官方版本接口历史上提供过更新URL；但不能据此推断ILRuntime程序集必定通过该CDN下发。
2. 现有资料尚未找到可确认包含 `script_lib_ILProject` 的APK资源、CDN文件路径或下载清单条目。
3. 现有客户端补丁工作流只能改配置并重签，不能完成账号密码输入、HTTPS票据接收、roleList Bearer注入或CSLogin field4写入。
4. 不能根据历史资源版本、文件名相似或空Bundle推测脚本包路径，也不能批量下载或改服务端资源路由。

## 下一步精确追踪
- 从 `Main.createModules()` 的TypeInfo槽映射中确认 `AssetMod`、`DownloadMod`、`NetMod` 等模块实例及其生命周期方法。
- 从 `UpdateManager` 的下载完成/解压/资源加载路径，确认是否会加载DLL、bytes、AssetBundle或脚本程序集。
- 从APK中 `ScriptingAssemblies.json`、启动配置及资源目录索引追踪ILRuntime程序集名称/加载器；将“ILRuntime脚本资源”与“普通Unity资源更新”区分。
- 只有找到确切脚本文件和加载入口后，才评估可重建/替换方案。

## 状态与安全边界
本轮为仓库源码与既有报告复核；未修改客户端/服务端业务代码，未触发CI，未构建APK，未做真机登录。
继续保持：不恢复UID免密，不恢复GET UID登录，不允许roleList按UID查询，不把旧SDK token或密码明文放入TCP；账号密码只走HTTPS，服务端签发短期票据，客户端使用绑定UID和票据完成后续协议认证。
