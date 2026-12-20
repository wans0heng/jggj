# 30204 角色创建响应字段对齐

## 对照依据

- 上传源码 `源码/ZxGame/Login.cs` 的 `ToDCharacter(RoleRow)`：只设置 DCharacter 的 field 1（Id）、2（Name）、3（CharacterSn）、4（Profession）、5（Level）、14（LastLoginTime）。
- 上传源码 `源码/ZxGame/Login.cs` 的 `HandleCharCreate`：创建成功时将 `ToDCharacter(row)` 放入 `SCCharacterCreate.Character`，返回 30204；失败时只设置 result=1。
- 上传源码 `源码/ZxProtocol/Messages/DCharacter.cs`：字段定义中 field 6 为独立属性；但旧服务端 ToDCharacter 没有赋值，因此其 protobuf 默认值不出现在序列化结果中。

## 当前 Kotlin 差异与修复

- Kotlin `GameTcpProtocolServer.scCharacterCreate` 成功响应原先额外写入 `int64(6, 0)`。这不是旧服务端 ToDCharacter 的实际序列化行为。
- 已删除该多余字段，保留字段 1、2、3、4、5、14，以及 Kotlin 当前扩展的自定义外观/删除保护字段（仅在有值时写入）。
- 修改提交：`8e01a6b8819c6798765c969e528d1a4a4b59c3b1`。

## 验证边界

- 本次为依据上传 C# 源码的静态字段对照和 Kotlin 单点修复。
- 本次修复提交对应的 Android CI、签名 APK 构建尚待触发/完成；未进行原版客户端建角真机验证。
- 旧 C# 的 ToDCharacter 未设置外观 field25/26；Kotlin仅在数据库存在非零自定义外观值时附带这些扩展字段，本次未改动该行为。
