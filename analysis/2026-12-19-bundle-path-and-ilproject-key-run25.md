# 2026-12-19 Bundle路径函数与资源键参数追踪（Run 25）

## Run 25
- GitHub Actions Run #50417402427：success。
- Artifact ID `17279493433`，约14.4MB。
- 同版 IL2CPP 27.1 dump + ARM64 disassembly。

## 1. SysConf.cctor 实际行为
`GOEngine.SysConf` TypeDefIndex 8507，静态字段：
- `BUNDLEMAP_FILE_SERVER`（static_fields +0）
- `GAME_RES_URL`（static_fields +8）
- `BUNDLEMAP_FILE="bundlemap.map.txt"`（const）

完整 `.cctor()` RVA `0x15A5114`：
- 确保两个 TypeInfo 初始化（TypeInfo slots：`0x3269028`、`0x3278ED0`）。
- 读取第一个类的 static_fields 指针（class +0xB8），再读取第二个类 static_fields[0]。
- 将第二个类 static_fields[0] 写入 SysConf static_fields[0]。
- 没有在此函数中构造URL或读写 GAME_RES_URL（+8）。
因此 `BUNDLEMAP_FILE_SERVER` 来自另一托管类的静态字段；本轮尚未映射这两个 TypeInfo slot对应的类名，不能给出真实URL或配置来源类名。

## 2. GetBundlePath 仍未完整导出
- 方法 RVA `0x13F6718`。
- Run25 的 workflow 实际导出范围仍只覆盖至 `0x13F6800`，在函数中途结束，未覆盖返回路径的 String.Concat/路径组合逻辑。
- 因此当前不能声称缓存目录是 persistentDataPath、temporaryCachePath、Application.dataPath 或其他具体目录。
- Run26 已扩展到 `0x13F6A00`，将继续确认函数终点和完整字符串拼接。

## 3. Bundle本地读取链已成立
`AssetBundleObject.LoadBundleAsync()` RVA `0x13F648C`：
- 读取 bundleName 字段（对象 +0x28）。
- 调用 `AssetReferenceManager.GetBundlePath(bundleName)`。
- 对返回路径调用 File.Exists。
- 文件存在时调用 Unity `AssetBundle.LoadFromFileAsync(path)`（RVA `0x25CF750`），并保存 AssetBundleCreateRequest。
因此“Bundle缓存文件存在→从本地文件异步加载”有直接指令证据。

## 4. ILRuntime运行时资源请求
`ILRuntimeHelper.LoadFromBundle()` RVA `0xF08514`：
- 通过 GOEGame.ResMgr 取得 IProjectResource。
- 组装回调并调用 IProjectResource 接口 slot 6（签名：LoadAssetAsync(string name, Type type, Action<string,Object> callback, LoadPriority priority)）。
- string参数来自静态字段槽位，不是 Editor WWW路径参数。
- 目前仍未映射该静态字段槽位对应的具体托管字段/运行时值，所以不能断言调用参数就是 `ILProject.bytes` 或 `/Res/ScriptLib/ILProject.bytes`。
候选字符串只能作为候选，不能当成实参结论。

## 5. Run26计划
1. 完整GetBundlePath函数：路径根目录、文件名格式、扩展名/哈希。
2. 将SysConf.cctor两个TypeInfo slot映射到托管类名，追踪BUNDLEMAP_FILE_SERVER和GAME_RES_URL的来源。
3. 追踪LoadFromBundle传入的静态string slot，确认真实assetName。
4. 追踪Bundle下载器调用与本地写入，确认远程URL构造和文件保存函数。

未执行登录、设备测试、APK构建或服务端部署。认证策略不变。
