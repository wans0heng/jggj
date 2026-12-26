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

## 追加：完整 HttpPost 协程控制流（run 51875645567）

已将 `GOEGame.GreenSDKImpl.<HttpPost>d__6.MoveNext` 从 RVA `0xEFB010` 展开至 `0xEFB2E4`，完整长度约 0x2D8。

可从寄存器与对象字段确认：

1. 协程从字段 `url`（对象偏移 `0x20`）和 `json`（偏移 `0x28`）取参数。
2. 通过 Unity 的 POST 构造路径创建 `UnityWebRequest`，并将 request 存到协程字段 `<request>5__2`（偏移 `0x40`）。
3. 在 `0xEFB0FC` 对该 request 调用 `SetRequestHeader`。header name/value 来自两个静态字段指针；本轮静态初始化反汇编仍需解出最终字符串。
4. 随后设置上传/下载处理器、发送请求并检查 HTTP 状态；成功回调和失败回调分别从协程字段取出执行。

该方法签名和所属类型为 SDK 通用 JSON POST：`GreenSDKImpl.HttpPost(string url, string json, Action<string> success, Action<string> failure)`。其上层 `SDKPost(InputAskArgs args, int result)` 的参数结构含 `roleId`、`uid`、`deviceId`、`content` 等 SDK 内容字段。因此这条路径当前应归类为 SDK 内容/交互提交，不是已经证实的游戏登录或 `roleList` GET 认证链。

**证据边界**：SetRequestHeader 的业务调用已证实；header 的确切名称和值尚未证实。不能据此认定它设置了 `Authorization`，也不能认定角色列表请求复用此协程。

**下一步**：展开 `GreenSDKImpl..cctor`（RVA `0xEFE938`）解析两个静态字符串；同时展开 `GameConfig.GetLoginUrl`（`0xF4B310`）与 `GetRoleList`（`0xF4B5E0`），确认 URL 选择逻辑与 token 参数路径。

## 追加：登录 URL 与角色列表 URL 方法已展开（run 51876013327）

本轮 Workflow 成功，Artifact：`17884125924`，新增反汇编文件：

- `output/login-sdk-static-init.txt`
- `output/login-url-rolelist-methods.txt`

确认的托管签名与原生入口一致：

- `GameConfig.GetLoginUrl(string uid, string serviceId, string token)`：RVA `0xF4B310`
- `GameConfig.GetRoleList(string uid, string serviceId)`：RVA `0xF4B5E0`

静态字符串表中存在两种登录 URL 模板：

- `{0}login?serviceId={1}&uid={2}&version={3}`（地址 `0x339AA60`）
- `{0}login?serviceId={1}&uid={2}&version={3}&token={4}`（地址 `0x339AA68`）

角色列表模板为：

- `{0}roleList?serviceId={1}&uid={2}&version={3}`（地址 `0x339AA80`）

这说明客户端登录 URL 层确实预留了带 token 和不带 token 两种格式；但 `GetLoginUrl` 的三参数签名本身还不能证明运行时一定选中带 token 模板，仍需将原生分支与静态字符串地址逐条对应。角色列表方法的签名只有 uid、serviceId，且其模板不含 token；这与服务端当前要求角色列表请求携带 Authorization Header 的设计形成明确接口差异。

**当前认证阻塞点进一步收敛：** 不能只靠改写 `roleList` URL 补 token；必须找到角色列表 HTTP request builder / header 设置点，或调整本地服务端与客户端之间的认证适配层。继续保持 token 不进入 URL。

本轮静态初始化反汇编只确认了 SDK 类型初始化对静态字段的赋值，尚未解出 HttpPost 请求头两个静态指针对应的字符串，因此不把它们标记为 Authorization。

## 下一步

1. 通过 `stringliteral.json` 地址和 `script.json` 的方法/字符串引用表定位两种登录 URL 模板的原生使用点。
2. 扫描 `roleList` 字符串地址 `0x339AA80` 的所有 ARM64 ADRP/LDR/引用组合，向上追到调用它的请求构造器。
3. 继续确认请求头回调能否覆盖 GET 角色列表请求；若不能，设计兼容本地 loopback 的认证适配，而不是绕过服务端校验。

## 追加：GetLoginUrl 的 Token 分支已由机器码与方法映射确认

从 Artifact `17883472228` 的 `login-url-rolelist-methods.txt` 可确认：

- `0xF4B378` 将第三个参数（token，保存在 x22）传给 `System.String.IsNullOrEmpty`（RVA `0x1EC27B8`）。
- `0xF4B38C` 根据返回值分支。
- Token 为空时走 4 项格式化参数分支（uid、serviceId、version 等，不含 token）。
- Token 非空时走 5 项格式化参数分支，并把 x22（token）放入第 5 项。
- 两条分支最后都调用 `System.String.Format`（RVA `0x1EC7B8C`）。

因此，**GetLoginUrl 的选择条件已经明确：token 非空才使用带 token 的 URL 模板；token 为空则使用不带 token 的模板。** 这是根据原生控制流和 `script.json` 方法映射交叉确认，不再只是根据静态模板推测。

角色列表方法 `GetRoleList` 仍只有 uid、serviceId 两个业务参数，原生代码构造 3 个格式化项（URL 前缀、serviceId、uid、version 的模板参数布局），不包含 token。它不会从 GetLoginUrl 的 token 参数自动继承认证。

## 下一步聚焦

- 继续从 `GameConfig` 静态构造函数识别登录/角色列表模板字段绑定。
- 追踪谁调用 `GetRoleList`，并找到构造实际 GET 请求的 UnityWebRequest 封装。
- 目前通用 SDK POST 的 SetRequestHeader 仍不是角色列表 GET 的证据，不能把它误接到角色列表上。


## 追加：修正地址映射后的全量 GET 调用点复核（run 51877206221）

本轮修正了之前扫描器的地址空间问题，使用与原版反汇编一致的 ELF 虚拟地址重新扫描。Artifact：`17883268688`，包含完整 `full-native-disassembly.txt`（约 300 MB）。

按真实 `BL` 目标地址匹配，找到的 UnityWebRequest GET 入口调用点映射到以下 IL2CPP 方法：

| 调用点 RVA | 调用目标 | 所属方法 | 归类 |
|---|---|---|---|
| `0xEE5290` | `UnityWebRequest.Get(string)` | `AssetUtils.<DownLoadFile>d__6.MoveNext` | 资源下载 |
| `0xEE5878` | `UnityWebRequest.Get(Uri)` | `AssetUtils.<HttpGet>d__1.MoveNext` | 通用资源 HTTP GET |
| `0xEE5D8C` | `UnityWebRequest.Get(Uri)` | `AssetUtils.<LoadFile>d__3.MoveNext` | 资源加载 |
| `0x10BD814` | `UnityWebRequest.Get(string)` | `FMODUnity.RuntimeManager.<loadFromWeb>d__46.MoveNext` | 音频资源加载 |
| `0x18268D0` | `UnityWebRequest.Get(string)` | `GOEngine.Implement.AssetReferenceManager.<LoadFile>d__17.MoveNext` | 资源文件加载 |

另有 `AssetUtils.<UpLoadFile>d__8.MoveNext` 使用 UnityWebRequest 的发送流程，但不是上述 GET 登录/角色列表调用。

**结论边界：** 本轮已确认扫描到的这些直接 GET 调用点均属于资源或音频加载路径，不是账号密码登录入口，也没有证据显示它们是角色列表请求。此前基于错误地址映射得出的“零调用点”结果作废，不能继续引用。

当前尚未由本轮证据定位到真正的 roleList 请求构造器，也没有证实原版登录界面到本地账号密码 POST 的调用链已在客户端 APK 中完成。后续应从托管层登录界面事件与账号 API 入手，不再把资源 GET 请求作为登录改造点。
