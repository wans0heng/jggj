# 2026-12-26 登录 URL 与 ARM64 原生代码核验

## 任务与产物
- Actions run: 51874950216（success）
- Artifact: 17883013453（original-client-sdk-login-symbol-map）
- 新增产物：`output/login-native-disassembly.txt`
- 反汇编目标：`GameConfig.GetLoginUrl`、`GameConfig.GetRoleList`、SDK 登录回调，以及 UnityWebRequest 请求头入口。

## 已核验的 URL 模板
来自 IL2CPP `stringliteral.json`：
- `{0}login?serviceId={1}&uid={2}&version={3}`（地址 0x339AA60）
- `{0}login?serviceId={1}&uid={2}&version={3}&token={4}`（地址 0x339AA68）
- `{0}roleList?serviceId={1}&uid={2}&version={3}`（地址 0x339AA80）

来自 `dump.cs`：
- `GameConfig.GetLoginUrl(string uid, string serviceId, string token)` RVA 0xF4B310
- `GameConfig.GetRoleList(string uid, string serviceId)` RVA 0xF4B5E0

ARM64 反汇编确认 GetLoginUrl 保存并处理第三个入参 x2；GetRoleList 仅保存并处理两个业务入参 x0/x1。GetLoginUrl 的反汇编窗口显示其存在多条模板格式化分支；精确判断具体运行时选择条件仍需结合配置字段和调用点，不应把“存在 token 模板”夸大为每次登录都使用 token 模板。

## 请求头能力
`dump.cs` 中存在 UnityEngine.Networking.UnityWebRequest.SetRequestHeader(string,string)，RVA 0x2577E10；底层 InternalSetRequestHeader RVA 0x2577DB8。这证明 Unity 网络层有设置请求头的能力，但尚未证明游戏的角色列表请求实际调用了该方法。当前反汇编只是 Unity API 本身，不是业务调用点。

## 结论
- 登录 URL 的 token 由独立的 GetLoginUrl 参数承载；登录路径有带 token 与不带 token 两种模板。
- 角色列表 URL 没有 token 参数。不能通过改 GetRoleList 的签名或把 token 塞进它现有参数来解决认证。
- 下一步必须找出角色列表请求实际构造/发送点及业务层请求头调用点，或实现安全、范围受限的本地网关桥接。
- 服务端保留账号密码认证、短期票据和 Bearer 校验；不恢复 UID 免密，不把票据写进 URL。
- 修改客户端补丁时保留现有交易、市场、装备、技能功能。

## 下一步工作
1. 利用 script.json 的 Method/MetadataUsage 关系和 ARM64 call-site 搜索，追踪 GetRoleList 的调用者。
2. 搜索业务代码对 UnityWebRequest.SetRequestHeader 的引用，识别统一 HTTP 封装或角色列表专用请求类。
3. 对 SDK 登录回调做完整函数范围反汇编，确认 UID/token 的 JSON 字段和落盘路径。
4. 只有确定注入点后才改 ClientPatch 与服务端。
