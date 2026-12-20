# 30208 角色登录响应字段 presence 对齐

## 依据

上传源码 `源码/ZxGame/Login.cs` 的 `HandleCharLogin` 在成功时创建 `SCCharacterLogin`，只设置：
- `Result = 0`
- `ServerTimeZone = 8`

非法角色和非属主角色分支设置 Result 错误码后返回。成功路径没有设置 BanEndTime（field 2）。

## 修复

Kotlin `scCharacterLogin` 原先始终序列化 `field2=0`。Proto2 optional 字段的“未设置”与“显式设置为零”在 wire presence 上不同。已移除 field2，保留 field1 result 与 field3 timezone=8。

代码提交：`5e9b615223d337bab374cbbd54d4d6b6df5ec0e4`。

## 验证边界

- 这是基于旧 C# 实际赋值行为的确定性协议修复。
- 本次提交对应 CI 与签名 APK 构建尚待完成。
- 未进行原版客户端真机登录验证。
