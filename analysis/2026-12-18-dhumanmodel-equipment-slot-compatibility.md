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

## 后续发现：60001 场景进入消息字段对齐

继续逐字段比较 `源码/ZxGame/Build60001.cs` 的 `BuildEnterScene` 与 Kotlin `scRoleEnterScene`，发现此前 Kotlin 消息还存在独立于装备模型的问题：
- DStage.field1 应为 `(1L << 32) | sceneSn`，而不是固定实例 ID 1。
- DSceneObject 应携带角色实际 HP/maxHP、阵营、Aura、XP/maxXP、速度、护盾、owner/inCombat、MP/maxMP、vigor；旧 Kotlin 省略多项并把若干属性固定为100。
- DSceneRole 应携带实际 HP/XP/MP 与恢复速度等字段；旧 Kotlin 缺少若干源字段。
- SCRoleEnterScene.field6 是 hostingServerMsg，源实现写 1；旧 Kotlin 写成 bool false。
- 源实现不发送外层 field3/field5，旧 Kotlin 的 field3 spawn、field5 false 不符合该参考序列化实现。

修复提交：`29f8c5069b93792c2d4862b758acad20663e111e`。
Kotlin 登录入口现在把当前 HP/maxHP、MP/maxMP、XP 和当前等级经验阈值传入 60001 构造函数；场景消息字段按 C# 参考实现重建。

## 新提交的 Actions 状态
- DHumanModel 修复：Run `50212688893`，检查时 in_progress。
- 60001 场景消息修复：Run `50212770050`，检查时 queued。
- 两个提交都尚未取得最终构建结论；不得提前发布“构建成功”。

## 验证边界
这两项修复均来自上传客户端源码的序列化字段逐项对照。尚未通过 Android 客户端实机验证场景进入、装备部件渲染和血蓝经验显示。

### 构建复核更新
- Run `50212688893` 已完成 success；Job `build` 的 Gradle APK 构建与 Release asset 上传步骤均 success。该 run 上传并覆盖了 Release `testserver-v0.5.17-r19` 的 APK。
- Run `50212770050`（包含后续 60001 场景消息字段修复）检查时仍为 in_progress，尚未确认发布结果。
