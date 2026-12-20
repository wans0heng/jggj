# 2026-12-19 SysConf、Bundle本地缓存与ILProject资源参数边界（Run 24）

## 执行结果
- GitHub Actions Run #50417079719：success。
- Artifact ID `17278979234`，约14.4MB。
- 原版客户端 ARM64 IL2CPP 反汇编 + 同版 metadata/dump.cs。

## 1. SysConf 静态初始化不是 URL 字面量初始化
`GOEngine.SysConf` TypeDefIndex 8507：
- `BUNDLEMAP_FILE` 是常量 `bundlemap.map.txt`。
- `BUNDLEMAP_FILE_SERVER` 与 `GAME_RES_URL` 是静态 string 字段，偏移0与8。
- `.cctor()` RVA `0x15A5114` 的实际代码先确保两个外部类型初始化，然后从一个类型的 static_fields 中取值并写入另一个类型的 static_fields；函数体没有直接构造URL，也没有把常量字符串直接写入这两个字段。
- 因此 Run 23 将这两个字段视作“待追踪的URL配置来源”仍然正确；本轮没有解析出具体域名。下一步必须识别该cctor引用的两个 TypeInfo slot 对应的类及源静态字段，再追源字段赋值。

## 2. AssetReferenceManager.initMapConfig 的控制流
- `initMapConfig()` RVA `0x13FA964` 有字符串拼接、文件存在性检查、文件读取、UnityWebRequest回调等分支。
- `System.IO.File.Exists` RVA `0x1320560`；`System.IO.File.ReadAllText` RVA `0x1322754`；`System.String.Concat(string,string)` RVA `0x1EB391C`。
- 这与“本地缓存配置优先/远程map获取”的资源管理流程相符，但仅凭当前局部片段尚不宜断言每个分支的精确优先顺序和URL完整拼接值。
- `LoadFile(url,callback)` 由 `<LoadFile>d__17.MoveNext()` 使用 UnityWebRequest 请求，url是显式协程字段；成功后把文本传给 map callback。

## 3. Bundle本地缓存加载已得到直接证据
- `AssetBundleObject.DownloadCallback()` RVA `0x13F6B68` 读取对象的 bundleName 字段（对象偏移+0x28），调用 `AssetReferenceManager.GetBundlePath(bundleName)` RVA `0x13F6718`。
- 返回路径传入 `System.IO.File.Exists(path)` RVA `0x1320560`。
- 文件存在时，代码调用 Unity `AssetBundle.LoadFromFileAsync(path)` RVA `0x25CF750`，并把返回的 AssetBundleCreateRequest 保存到对象字段。
- 因此可以确认：Bundle对象在本地路径存在时走 AssetBundle.LoadFromFileAsync；路径由 GetBundlePath 统一生成。
- 当前 Run 24 工作流导出的 GetBundlePath 指令范围被截断（仅到RVA 0x13F67BC），不能报告具体缓存目录、文件名后缀或路径拼接公式。Run 25会扩展完整函数范围。
- 下载成功回调与本地加载的关系仍需继续追调用者，不能将该方法单独解释为远端下载本身。

## 4. ILRuntimeHelper.LoadFromBundle 确认使用资源系统，资源名仍需映射
- `ILRuntimeHelper.LoadFromBundle()` RVA `0xF08514` 取得 `GOEGame.ResMgr`（`IProjectResource`）。
- 按 `IProjectResource` 接口签名，slot 6为 `LoadAssetAsync(string name, Type type, Action<string,Object> callback, LoadPriority priority)`。
- 反汇编在该调用前从一个静态字段槽位取出 string 参数，并作为 LoadAssetAsync 的第一个参数传入；另一个静态字段槽位提供 Type，回调为本方法生成的 delegate。
- 这证明资源名不是 Editor WWW路径，而是运行时静态配置字符串。当前尚未将该 TypeInfo/static field slot 映射到具体托管类字段，也未证实它的值就是 `ILProject.bytes` 或带路径版本。
- 候选字符串 `ILProject.bytes`、`/Res/ScriptLib/ILProject.bytes`、`/../Bin/Res/ILProject.bytes` 仍不能直接等同实际调用实参。

## 5. 下一步
Run #25 将：
1. 完整导出 `GetBundlePath`，确认路径拼接和目录来源。
2. 映射 SysConf.cctor 引用的 TypeInfo slots，追踪 GAME_RES_URL/BUNDLEMAP_FILE_SERVER 源字段。
3. 映射 ILRuntimeHelper.LoadFromBundle 的静态 string 字段 slot 到托管类字段，验证真实资源键。
4. 跟踪 DownloadCallback 的调用者、下载器和本地写文件函数，确认下载URL/缓存落盘。
5. 继续保留 Editor WWW与Android AssetBundle两条路径的区分。

本轮未做登录、真机测试、APK构建或服务端部署；认证安全约束保持不变。
