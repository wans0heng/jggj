# 2026-12-19 GetBundlePath完整分支与缓存加载证据（Run 26）

## Run结果
- GitHub Actions Run #50417649785（Run #26）：success。
- Artifact ID：17280601461，SHA-256：c8c853d6bf9697b8be99251a13e6cca5aac62aea0da29cab3aedab1847948f01。
- 使用原客户端ARM64 libil2cpp.so + 匹配 global-metadata.dat，Il2CppDumper成功。

## GetBundlePath
托管方法：GOEngine.Implement.AssetReferenceManager.GetBundlePath(string bundleName)，RVA 0x13F6718。路径按 GOEGame.GameState.CurrentState 分支。dump确认状态：PRELOAD=1、LOGIN=2、SWITCHROLES=3、CREATEROLE=4、NORMAL=5。

- PRELOAD（1）：使用 Dictionary<string,string>.TryGetValue(bundleName,out path)，native泛型实例RVA 0x21B0204。说明预加载状态使用Bundle名到路径的映射缓存，写入点尚未追踪。
- SWITCHROLES（3）：读取管理对象字段+0x50，调用 Func<string,bool>.Invoke（RVA 0x17D0248）；条件成立后调用 ExistBundle（RVA 0x13FB088），并使用管理对象字段+0x30参与后续路径/资源处理。委托目标、字段所属类及路径算法仍待解析。
- CREATEROLE（4）：调用 UnityEngine.Application.get_dataPath()（RVA 0x15C4138），随后调用 String.Concat(string,string,string)（RVA 0x1EB3B4C），参数为 null、dataPath、bundleName；该分支返回 Application.dataPath + bundleName。只适用于角色创建状态，不能推广到所有状态。
- LOGIN、NORMAL等状态走其他分支，不能套用CREATEROLE路径。

## 本地Bundle读取链
AssetBundleObject.DownloadCallback() RVA 0x13F6B68：读取对象+0x28的bundleName→GetBundlePath→File.Exists→存在时调用 AssetBundle.LoadFromFileAsync(path)（Unity RVA 0x25CF750），请求保存到对象+0x38。因此“按GameState求路径→检查文件→本地异步加载”有同版ARM64指令证据。

## SysConf来源边界
GOEngine.SysConf TypeDefIndex 8507：BUNDLEMAP_FILE_SERVER static +0；GAME_RES_URL static +8；BUNDLEMAP_FILE const="bundlemap.map.txt"。cctor RVA 0x15A5114 将另一托管类 static_fields[0] 复制到BUNDLEMAP_FILE_SERVER。来源TypeInfo slots为0x3269028、0x3278ED0，类名仍未解析；cctor没有写GAME_RES_URL。

## ILRuntime资源键
ILRuntimeHelper.LoadFromBundle() RVA 0xF08514 通过 GOEGame.ResMgr 的 IProjectResource.LoadAssetAsync（接口slot 6）请求资源，name参数来自静态字段槽位。字段名称和值仍未映射，不能宣称加载键已确认是 ILProject.bytes。

## 下一步
解析PRELOAD映射Dictionary写入点；SWITCHROLES分支委托目标、管理对象字段+0x30/+0x50和路径算法；SysConf两个TypeInfo slot对应类名及字段初始化者；bundle远程URL构造和本地写入。

未执行登录、设备测试、APK构建或服务端部署。认证安全边界不变。
