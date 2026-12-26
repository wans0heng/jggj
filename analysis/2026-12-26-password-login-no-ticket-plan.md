# 2026-12-26 账号密码登录（无票据）方案与客户端接入边界

## 用户确认的目标

只保留账号密码登录：
- 不签发 Token / bearer ticket。
- 不要求 Authorization 请求头。
- 不接受 UID 直接免密登录。
- 密码只在登录请求中用于验证，服务端不记录密码。
- 登录成功返回稳定 UID，角色列表按该 UID 查询。

## 服务端实现

提交：`4da99c61e09930887ca26f8cfd1f85c944f051dd`

文件：`android-test-server/app/src/main/java/net/zxgl/testserver/ClientGatewayProtocol.kt`

当前行为：
- `POST /api/auth/login` 和 `POST /login`：读取 JSON username/password，校验数据库 PBKDF2 密码摘要，成功返回 `ret=0` 和 `uid`。
- 不再生成或返回 `token`、`expiresAt`。
- `GET /login`：拒绝旧 UID-only 登录，不能绕过账号密码验证。
- `GET /roleList?uid=...`：按 UID 查询角色，不再要求 Bearer Header。
- 注册接口继续保留账号注册与六位 UID 分配。

注意：roleList 的 UID 本身不是密码凭据；它仅用于已经完成登录后的客户端角色查询。在 loopback 测试网关中使用，不应把这套接口直接暴露到公网。

## 构建与测试

- APK 构建 workflow：51877494318，success。
- 单元测试 workflow：51877494283，success。
- APK 版本：0.5.79。
- Artifact：17883644243。
- SHA-256：`c7faa1bda81eaadfcfe0d7d8e6e261c3180e07d2401a9d01adadeb4b63a23b06`。

## 原版客户端登录链路证据

从原版客户端 IL2CPP dump：
- `GameSDKListener.OnSDKLoginFinish(string json)` RVA `0x1897464`。
- `GameSDKListener.onLoginSuccess(string msg)` RVA `0x18A774C`。
- `PlatformSDK.UserName` 对象偏移 `+0x80`。
- `PlatformSDK.Uid` 对象偏移 `+0x90`。
- `PlatformSDK.Token` 对象偏移 `+0x98`。
- `PlatformSDK.LoginType` 对象偏移 `+0x170`。

`onLoginSuccess` 的机器码路径会从 JSON 提取字段并写入上述 PlatformSDK 对象字段；这是平台 SDK 登录成功回调，不是已证实的本地账号密码表单。

客户端的登录 API 入口：
- `PlatformSDK.Login()` RVA `0x188FC58`。
- `LTSDKImpl_Android.Login()` RVA `0xDE9404`，尾部跳转到 `LTSDKNative_Android.LT_Login()` RVA `0xDE945C`。
- `LTSDKImpl_WMSDK.Login()` RVA `0xDF6314`，是另一套 SDK 实现。

当前证据表明原版 Android 客户端的 `Login()` 会进入 `LTSDKNative_Android.LT_Login()` 平台原生登录桥；这不是本地账号密码 HTTP 登录。尚未找到客户端本地 username/password 输入界面，也尚未证明现有登录 UI 会向上述 POST 接口发送账号密码。

## HTTP 调用扫描修正

Workflow：51877206221，success；Artifact：17883268688。

使用与 objdump 一致的 ELF 虚拟地址扫描后，发现的 `UnityWebRequest.Get(string)` 调用点分别属于：
- `AssetUtils.<DownLoadFile>d__6.MoveNext`，RVA 约 `0xEE4EC4`。
- `FMODUnity.RuntimeManager.<loadFromWeb>d__46.MoveNext`，RVA 约 `0x10BD778`。
- `GOEngine.Implement.AssetReferenceManager.<LoadFile>d__17.MoveNext`，RVA 约 `0x182684C`。

这些调用是资源下载，不是角色列表请求。此前扫描器的零结果属于地址/格式匹配问题，不能据此判断客户端没有 GET 调用。

## 下一步必须完成的客户端工作

1. 追踪 `PlatformSDK.Login()` 到 `LTSDKImpl_Android.Login()` 的完整调用和回调。
2. 确认原版客户端是否存在可复用的账号密码输入 UI；若没有，必须新增本地登录输入入口，不能伪造客户端已经支持。
3. 将输入的 username/password 通过 POST 发送到本地网关，接收 UID。
4. 把成功结果桥接到原版客户端的登录成功状态与 PlatformSDK UID/UserName 字段，不能依赖 UID 免密。
5. 角色列表请求使用登录成功返回的 UID；不添加票据功能。
6. 保留现有 ClientPatch 的交易、市场、装备、技能等既有功能。

当前服务端 APK 已构建且单元测试通过；原版客户端的账号密码输入和回调桥接仍未完成，不能宣称客户端登录已打通。
