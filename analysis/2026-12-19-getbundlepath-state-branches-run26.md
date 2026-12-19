# 2026-12-19 GetBundlePath完整分支与缓存加载证据（Run 26）

## Run结果
- GitHub Actions Run #50417649785（Run #26）：success。
- Artifact ID：`17280601461`，SHA-256：`c8c853d6bf9697b8be99251a13e6cca5aac62aea0da29cab3aedab1847948f01`。
- 使用原客户端ARM64 `libil2cpp.so` + 匹配的 `global-metadata.dat`，Il2CppDumper成功。

## 1. GetBundlePath已覆盖完整函数
- 托管方法：`GOEngine.Implement.AssetReferenceManager.GetBundlePath(string bundleName)`
- RVA：`0x13F6718`
- 函数返回路径前，根据 `GOEGame.GameState.CurrentState`（对象/静态字段偏移链最终读到状态值）分支。

已从同版dump确认状态常量：
- PRELOAD = 1
- LOGIN = 2
- SWITCHROLES = 3
- CREATEROLE = 4
- NORMAL = 5

### PRELOAD（state 1）
- 读取一个静态Dictionary对象。
- 调用 `Dictionary<string,string>.TryGetValue(bundleName, out value)`（native泛型实例入口RVA `0x21B0204`）。
- 命中时返回映射出的字符串；未命中时返回路径空值/继续走对应回退路径。
- 这说明预加载状态使用Bundle名到路径的映射缓存；具体映射何时填充仍需追踪。

### SWITCHROLES（state 3）
- 读取另一管理对象的实例字段 +0x50。
- 调用 `Func<string,bool>.Invoke(bundleName)`（RVA `0x17D0248`）进行条件判断。
- 条件成立后进一步调用 `ExistBundle(bundleName)`（RVA `0x13FB088`）并检查本地资源状态，再使用管理对象字段 +0x30参与路径/资源处理。
- 该分支不是简单的固定目录拼接；predicate具体委托目标、字段所属类和路径形成过程仍待解析。

### CREATEROLE（state 4）
- 调用 `UnityEngine.Application.get_dataPath()`（RVA `0x15C4138`）。
- 随后调用 `String.Concat(string,string,string)`（RVA `0x1EB3B4C`），参数顺序为 null、dataPath、bundleName。
- 该分支可确认返回值由 `Application.dataPath + bundleName` 拼接形成。
- 这是角色创建状态分支，不可误认为所有游戏状态的Bundle缓存目录。

### 其他状态
- LOGIN、NORMAL等状态走不同的空值/替代分支；不能将CREATEROLE路径泛化到所有状态。

## 2. 本地Bundle读取链确认
`AssetBundleObject.DownloadCallback()` RVA `0x13F6B68`：
1. 从对象 +0x28 读取 bundleName；
2. 调用 `GetBundlePath(bundleName)`；
3. 对返回路径调用 `File.Exists`；
4. 文件存在时调用 `AssetBundle.LoadFromFileAsync(path)`（Unity RVA `0x25CF750`），将请求保存到对象 +0x38。

因此“按当前GameState求路径→检查本地文件→存在则异步从文件加载”已被同版ARM64指令直接证实。

## 3. SysConf字段来源尚未闭环
`GOEngine.SysConf` TypeDefIndex 8507：
- `BUNDLEMAP_FILE_SERVER` static field +0
- `GAME_RES_URL` static field +8
- `BUNDLEMAP_FILE` const = `bundlemap.map.txt`

`.cctor()` RVA `0x15A5114` 将另一托管类 static_fields[0] 复制到 `BUNDLEMAP_FILE_SERVER`。来源TypeInfo slots为 `0x3269028`、`0x3278ED0`，但该两槽位对应的托管类名尚未解析。此cctor没有写入 `GAME_RES_URL`。

## 4. ILRuntime资源请求
`ILRuntimeHelper.LoadFromBundle()` RVA `0xF08514` 通过 `GOEGame.ResMgr` 的 `IProjectResource.LoadAssetAsync`（接口slot 6）请求资源；name参数来自静态字段槽位。当前仍未映射该字段的托管名称和值，不能宣称已确认加载键为 `ILProject.bytes`。

## 5. 下一步
- 解析PRELOAD映射Dictionary的写入点和来源；
- 解析SWITCHROLES分支的委托目标、管理对象字段+0x30/+0x50及路径算法；
- 映射SysConf两个TypeInfo slot的类名，查明BUNDLEMAP_FILE_SERVER和GAME_RES_URL初始化者；
- 追踪bundle下载器如何拼接远程URL并写入本地路径。

未执行登录、设备测试、APK构建或服务端部署。认证安全边界保持不变。
