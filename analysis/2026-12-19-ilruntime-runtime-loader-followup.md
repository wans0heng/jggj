# 2026-12-19：ILRuntime 运行时来源追踪续查

## 本轮复核的新增结论

### 1. 两份历史 ILProject 程序集确实存在于旧分析归档
历史分析归档曾保存：
- `script_lib_ILProject`，SHA-256 `aecc4ac7d9ecc4a0855f0a12bc170d1b1a8a74918e96c6f60a4ade1d9f2e556f`
- `a9902510919229aa1a20578c3c96d037_ILProject`，SHA-256 `77eb65ae9af4eeccc41b566dd36954028d6362aef235b27f49f4867a5b7089d6`

两者均含 `GOEGame.LoginMod`、`UI_LoginServer`、`UI_LoginAccount` 等类型；第二份还多出15个PcMountFlight/MaintenanceReconnect类型，因此不能互相当作字节级替代品。类型元数据及已提取方法体证明这些DLL是有价值的登录逻辑分析对象，但不证明当前APK会从某个特定CDN路径加载它们。

### 2. 同名Unity Bundle已排除为程序集容器
APK中的 `assets/a9902510919229aa1a20578c3c96d037.bundle`：
- 大小6,433,532 bytes
- SHA-256 `79beb5e5f71f0fa3820bdb35736a94e9bdf86c101bf065cb49054591853c5f50`
- UnityPy仅发现AssetBundle对象和一个空TextAsset（空名称、0字节）。

因此不能把该Bundle当成ILProject DLL来源；同名只是一种命名关联。

### 3. ModuleMgr注册入口仍是下一条高价值静态路径
当前ARM64分析确认 `Main.createModules()` 通过十个 `ModuleMgr.AddModule` 调用注册模块；`GameState.OnStateChange` 遍历模块列表并调用生命周期虚方法。旧报告尚未把十个TypeInfo/static槽完整映射为类名，因此不能仅凭槽地址推断AssetMod/DownloadMod/NetMod的对应关系。

仓库有 `.github/workflows/trace-main-module-typeinfo.yml`，其脚本下载原APK并导出AddModule调用点前文上下文。但本轮没有取得该工作流的新运行结果或产物，所以不能宣称模块类型映射已经完成。

### 4. 现有自动化不能直接重建ILProject
- 当前客户端补丁工作流只修改配置并重签APK。
- 资源更新追踪工作流能导出IL2CPP更新方法、类声明、SDK桥接和下载路径线索；它不是ILRuntime C#项目的编译工程。
- 旧归档程序集可用于静态分析，但当前Actions artifacts列表未找到名称匹配的ILProject/netmod-connect归档产物。不能将已过期/未列出的历史归档当作当前可下载输入。

## 下一步
1. 获取并解析 `trace-main-module-typeinfo.yml` 的实际运行输出，将十个TypeInfo槽映射到确切模块类型。
2. 重点检查这些模块的生命周期虚方法，确认运行时程序集加载器是否在ILRuntime启动前/后创建。
3. 从程序集加载API的调用点（例如ILRuntime AppDomain加载DLL/符号流）反向追踪DLL文件名、来源和资源目录。
4. 只有在获得当前构建的真实DLL、匹配符号/依赖和可重复编译工程后，才尝试生成替换脚本包。不要用旧程序集盲目覆盖当前版本。

## 安全与验收边界
本轮仅复核已提交的静态分析材料和工作流定义；没有新APK构建、没有真机验证、没有服务端业务代码变更。认证设计继续采用HTTPS账号密码换短期票据，票据绑定账号/UID；不恢复UID免密，不把密码放入URL/TCP，不允许roleList仅凭UID访问。
