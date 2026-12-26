# 2026-12-26 原版客户端请求头调用点追踪

## 本轮结果

- Workflow run: 51875371892
- Commit: ebd9f098ccfa87aae86672a4c92ae9fc7ad45820
- Artifact: 17883401390
- 报告: `output/login-native-callsites.txt`

## 已确认的原生调用点

对 ARM64 `libil2cpp.so` 全量反汇编后，按直接 `BL` 目标地址检索：

| 目标 | 直接调用数 | 结论 |
|---|---:|---|
| `GameConfig.GetLoginUrl` RVA 0xF4B310 | 0 | 没有发现直接 BL；可能经委托/函数指针/间接调用，不能推断方法未使用 |
| `GameConfig.GetRoleList` RVA 0xF4B5E0 | 0 | 同上，继续追踪字符串/函数指针/调用方 |
| `GameSDKListener.OnSDKLoginFinish` RVA 0x1897464 | 0 | 同上 |
| `GameSDKListener.onLoginSuccess` RVA 0x18A774C | 0 | 同上 |
| `UnityWebRequest.SetRequestHeader` RVA 0x2577E10 | 2 | 找到一个游戏程序集调用点，另一个位于 Unity 自身 SetupPost 路径 |

## 关键新发现：业务层确实调用 SetRequestHeader

调用点位于：

- Caller RVA: `0xEFB010`
- 方法：`GOEGame.GreenSDKImpl.<HttpPost>d__6.MoveNext`
- 调用指令地址：`0xEFB0FC`
- 方法字段：`url`、`json`、`failure`、`success`、`<request>5__2`

调用前的 ARM64 参数准备：

- `x0 = request`
- `x1 = [静态字段指针]`（header name）
- `x2 = [静态字段指针]`（header value）
- `x3 = null`（MethodInfo）

因此客户端并非完全没有设置 HTTP 请求头的业务层代码。该调用属于 `GOEGame.GreenSDKImpl` 的通用 SDK JSON POST 协程；目前不能把它等同于角色列表 GET 请求，也不能直接断言它设置的是 Authorization。需要继续解析两个静态字段指针及该协程完整逻辑。

第二个调用点位于 Unity 的 `UnityWebRequest.SetupPost` 内，是 Unity 对 POST 表单的内部处理，不应误认作游戏认证逻辑。

## 对认证方案的影响

1. 不能再说“客户端业务层没有 SetRequestHeader 调用”——本轮已经找到一个真实业务调用点。
2. 该调用属于 GOE SDK POST 路径，尚无证据证明角色列表请求会经过它。
3. 角色列表 URL 模板仍然不包含 token 参数；应继续定位 `GetRoleList` 的间接调用及其最终 request builder。
4. 在证明该请求路径可复用之前，不修改认证流程、不把 bearer token 放入 URL。

## 下一步

- 从 `0xEFB010` 完整方法中解析两个静态字段指针的真实字符串，确认 SDK POST 设置的 header 名称和值。
- 追踪 `GameConfig.GetRoleList` 的地址引用和函数指针调用，不局限于直接 BL。
- 在调用图中区分 GOE SDK POST、角色列表 GET、游戏网关 TCP 登录三条独立路径。
