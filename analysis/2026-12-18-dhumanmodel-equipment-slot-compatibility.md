# 2026-12-18 DHumanModel 装备槽位兼容修复

## 依据
- 用户上传客户端源码包：`源码/ZxGame/Build60001.cs`
- 参考实现：`HumanModelBytes(IReadOnlyDictionary<int, (long ItemId, int Sn)> equips)`
- 服务端：`android-test-server/app/src/main/java/net/zxgl/testserver/GameTcpProtocolServer.kt`
- 分支：`server-0.5.17-protocol-repair`

## 源码确认
客户端参考实现明确：
1. `DHumanModel.f1` 是重复 `DEquipSlotInfo`。
2. `DEquipSlotInfo` 字段为 slotId、stateBits、itemId、itemSn、refineLv、slotSettingType（field 1..6）。
3. 装备配置 `pos` 转模型槽位 ID 的规则为 `pos * 10 + 1`。
4. 模型包含固定22个槽位；未穿戴槽位也显式序列化六个零值字段。
5. HumanModel 还包含 titleAvatar(field 6)、wearShowPriority(field 9)、backSkin/aureole/aureoleWeapon(field 13..15)、faceId(field 16)、hairId(field 17)等模板元数据。

## 原 Kotlin 缺口
旧 `scHumanModel` 只序列化数据库中已穿戴的槽位，直接把数据库 `slotId` 写入模型；未转换 `pos * 10 + 1`，未发送空槽，也缺少 DEquipSlotInfo.field 6 和模型尾部元数据。这与上传源码的 `Build60001.HumanModelBytes` 不一致，可能导致场景角色模型装备部件无法正确对槽。

## 修复
提交 `139931444335f6624ad2a30c555946534539a540`：
- 模型槽位按客户端的22个槽位清单输出。
- 数据库装备位置转换为模型槽位 ID（`slotId * 10 + 1`）。
- 每个槽位完整写出6个字段；空槽显式全零。
- 补齐来源模板中的 titleAvatar、wearShowPriority、外观 ID 字段。
- 37401/37421 的装备栏快照协议未改动；本次只修复 60001/60025 使用的 DHumanModel。

## Actions 状态
Run `50212688893` 已由 GitHub Actions 创建，检查时状态为 queued；尚不能声称构建成功。待完成后需检查 job 日志和 Release asset。

## 验证边界
本次是逐字段静态对照并提交代码；尚未进行 Android 客户端实机穿脱装备、场景模型渲染验证。装备属性全量表导入仍未完成。
