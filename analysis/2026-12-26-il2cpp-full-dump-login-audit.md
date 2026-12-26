# 2026-12-26 原版客户端 IL2CPP 完整反编译与登录链审计

## 本轮产物

GitHub Actions run: 51874665019（success）  
Artifact: 17883371195（original-client-sdk-login-symbol-map）

提取后确认存在：
- `dump.cs`：21,328,354 bytes
- `script.json`：57,329,182 bytes
- `il2cpp.h`：41,963,847 bytes
- `DummyDll/Assembly-CSharp.dll`：181,760 bytes
- `DummyDll/SRJ.Game.dll`：2,592,256 bytes
- `DummyDll/OneSDK.dll`：90,112 bytes

修正工作流的输出目录发现逻辑后，完整 dump 终于被正确打包；此前成功任务只拿到字符串扫描产物。

## 已确认的登录相关符号

从 `script.json` 的 ScriptMethod 与 `dump.cs` 交叉核对：

| 方法 | RVA / VA | 说明 |
|---|---:|---|
| `GameConfig.GetLoginUrl(uid, serviceId, token)` | 0xF4B310 | 生成登录 URL，签名接收 token |
| `GameConfig.GetRoleList(uid, serviceId)` | 0xF4B5E0 | 生成角色列表 URL，签名没有 token |
| `GameSDKListener.OnSDKLoginFinish(json)` | 0x1897464 | SDK 登录完成回调 |
| `GameSDKListener.onLoginSuccess(msg)` | 0x18A774C | SDK 登录成功回调 |
| `UnityWebRequest.SetRequestHeader(name, value)` | 0x2577E10 | Unity HTTP 请求头设置入口 |
| `UnityWebRequest.InternalSetRequestHeader(name, value)` | 0x2577DB8 | 底层请求头设置入口 |

dump.cs 提供方法声明与 RVA，script.json 提供方法地址和签名；C# 方法体仍需从 ARM64 native 代码反汇编确认。

## 对登录兼容方案的影响

1. 客户端 Unity 网络栈明确具备 `UnityWebRequest.SetRequestHeader`，因此客户端技术上无法设置 HTTP 请求头的说法不成立。
2. `GameConfig.GetLoginUrl` 接收 token，但 `GameConfig.GetRoleList` 只接收 uid 和 serviceId。需要继续检查方法体和调用点，确认 token 的 URL 用法，以及角色列表是否由其他入口添加请求头。
3. 优先追踪游戏侧对 `UnityWebRequest.SetRequestHeader` 的调用，以及角色列表请求的构造与发送位置。若角色列表链没有设置 Authorization，可在现有补丁层增加范围严格的请求头桥接。
4. 服务端继续保留账号密码认证、短时票据和 Bearer 校验；不恢复 UID 免密，不把 Bearer 票据写入 URL。
5. 修改前保留现有 ClientPatch DLL 的交易、市场、装备、技能等功能，不以精简 DLL 覆盖原补丁。

## 下一步

- 对 ARM64 `libil2cpp.so` 反汇编 `GameConfig.GetLoginUrl`、`GetRoleList`、`GameSDKListener.OnSDKLoginFinish`、`onLoginSuccess`。
- 定位所有业务侧 `UnityWebRequest.SetRequestHeader` 调用点，确认是否存在通用网络请求封装。
- 依据真实调用链确定补丁注入点，再实现服务端兼容与客户端桥接。
