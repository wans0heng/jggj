# 2026-12-19：角色列表 30202 与旧服务端字段对齐

## 证据来源

用户上传 `源码.zip`：
- `ZxGame/Build60001.cs` 中 `Build30202`
- `ZxGame/Login.cs` 中 `ToDCharacter` / `HandleCharQuery`
- `ZxProtocol/Messages/DCharacter.cs` 字段定义

当前实现：
- `android-test-server/app/src/main/java/net/zxgl/testserver/GameTcpProtocolServer.kt` 的 `scCharacterQuery`

## 核实到的协议差异

旧版 C# `Build30202` 每个 DCharacter 发送：
- field 1：角色 ID
- field 2：角色名
- field 3：ProfessionSn（CharacterSn）
- field 4：ProfessionSn（Profession）
- field 5：等级
- field 14：最后登录时间（Unix 毫秒）
- field 25：默认脸型 10001
- field 26：默认发型 10015
- field 15：存在时发送删除保护截止时间（Unix 毫秒）

当前 Kotlin `scCharacterQuery` 原先额外发送 field 6 = 0，旧版 Build30202 不发送该字段；并且当 faceId/hairId 为 0 时省略字段25/26，而旧版总是发默认值。

## 已实施修复

提交 `8b374228bfffc3e13b980aa3ca97b532688bbd55`：
- 移除角色列表 DCharacter 中多余的 field 6。
- faceId 为 0 时使用旧版默认 10001。
- hairId 为 0 时使用旧版默认 10015。
- 已保存的非零自定义外观值仍优先使用。

不影响创建角色响应和 30209 进入场景初始快照；本次只调整 30202 角色列表。

## 自动验证状态

提交后触发：
- Android Test Server CI：run `50458153435`
- APK 构建：run `50458153507`

记录时均 queued，等待完成。没有真机角色选择界面验证证据。
