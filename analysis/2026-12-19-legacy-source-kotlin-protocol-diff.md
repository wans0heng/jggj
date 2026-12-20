# 2026-12-19：旧版服务端经验与 Android 协议实现对照

## 对照结果

在旧源码分析基础上，进一步读取当前分支 Kotlin 实现：
- `ClientGatewayProtocol.kt`
- `GameTcpProtocolServer.kt`
- `CSLoginIdentity.kt`
- `ProtoWireRuntime.kt`
- `CSLogin.kt`、`SCLogin.kt`、`CSCharacterLogin.kt`、`SCCharacterLogin.kt`
- `LoginMessagePortTest.kt`

### 已经吸收/具备的实现

1. **登录未知字段兼容**：实际 TCP 30101 入口使用 `CSLoginIdentity.parse`，它通过 `ProtoWireRuntime.decode` 解析完整字段列表，解码时按 wire type 0/1/2/5 消费未知字段；测试已覆盖未知 varint/fixed64/bytes/fixed32 以及客户端额外 field 23。此处已经具备旧版 `Login.cs` 手写解析器所要解决的向前兼容能力。
2. **角色归属检查**：当前 TCP 30201 以 activeAccountId 查询角色；30203 从当前会话账号创建角色；30207 通过 `findOwnedRole(accountId, roleId)` 检查角色归属，之后才绑定在线角色和加载状态。这与旧 `Login.cs` 在进世界前检查 `row.Uid == sess.Uid` 的原则一致，且当前以数据库账号ID为权威关联。
3. **HTTP 网关**：当前实现有账号密码 POST 登录、测试模式 GET UID 登录、真实角色列表、服务器列表和维护信息。与旧版默认 UID/假 token/空角色列表不同，当前角色列表由账号ID查数据库。
4. **持久化**：当前 `GameDatabase` 将角色绑定账号ID，并按数据库操作管理角色、删除状态、位置及角色数据；不是照搬旧版桌面 SQLite 表结构。

### 发现并修复的兼容性缺口

Kotlin 消息类的 `mergeFrom` 在未知 tag 的 `else` 分支原本只消费 tag、不消费 field value。实际 30101 入口当前绕开该消息类而使用安全的 `CSLoginIdentity`，因此这不是已确认的当前 TCP 登录入口故障；但这些可复用消息解析类若遇到新增字段，会失去流对齐并可能解析失败。

参考旧版 `Login.cs` 的 wire-type 安全跳过策略，已在：
- `ProtoWireRuntime.Reader` 新增 `skipField(tag)`，支持 wire type 0/1/2/5，边界检查失败则拒绝；
- `CSLogin`、`SCLogin`、`CSCharacterLogin`、`SCCharacterLogin` 的未知字段分支改为调用 `skipField`；
- `LoginMessagePortTest.kt` 将“未知 tag 只消费 tag”的旧行为测试改为验证未知 length-delimited 字段后仍能正确读取已知 resultCode，并验证截断未知字段被拒绝。

代码提交：
- ProtoWireRuntime：`e2b9ff1c9a65cd1a4555e41a4139e5b19360dbb5`
- CSLogin：`b6fade8ec8f77d58da4271c983bd0e0230cb1c5b`
- SCLogin：`64ca047be4602cb1c43238db03861675574a78d1`
- CSCharacterLogin：`1938315cc0a29e2008303a1849b6e8c7dd83f769`
- SCCharacterLogin：`e4963b28f4c7d2097521b9aed110125677d9d101`
- 回归测试：`854cae75f1c5543e40f399a5fc1936c989e3199d`

## 验证状态

提交 `854cae75f1c5543e40f399a5fc1936c989e3199d` 已触发：
- Android Test Server CI：run `50457832369`
- Android APK build：run `50457832389`

报告记录时两个 run 均为 queued，尚不能宣称测试通过或新 APK 可用。真机登录/选区/进入场景仍未验证。

## 后续优先级

1. 等待两项 CI 完成，失败则查看日志并修复。
2. 对照旧版协议定义继续检查 30202 角色列表中 DCharacter 字段、30204 创建返回、30208 角色登录返回及后续初始化包。
3. 继续客户端账号密码桥接；不增加 UID 输入框，不将密码放入 GET query 或 TCP token。
