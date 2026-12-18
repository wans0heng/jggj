# 装备登录恢复链路缺口（2026-12-18）

## 本轮核对范围

对照了当前 Kotlin 测试服的 `GameTcpProtocolServer.kt`、`GameDatabase.kt`，以及上传客户端源码包中的 `源码/ZxGame/Login.cs`、`源码/ZxGame/Equip.cs` 和协议消息定义。

## 已确认的 Kotlin 现状

- 角色登录处理在 `CS_CHARACTER_LOGIN (30207)` 分支恢复角色等级、经验、HP/MP，初始化背包后依次发送 30208、30209、30210、货币、引导和 60001 场景进入消息。
- `scInitRoleDetail(roleId)`（30210）只把 `database.listInventory(roleId)` 写入背包页和 UseInfoList；它没有把 `role_equipment` 的装备实例并入背包，这是正确的库存语义，但意味着装备必须通过装备专用状态或场景角色结构恢复。
- Kotlin 已有 `scEquipmentSnapshot(roleId, touchedSlots)`，可编码 37401 的 DEquipCommon / DEquipSlotInfo；目前它只在 37403 脱装成功后发送。
- 角色登录分支当前没有调用 `database.listEquipment(role.id)`，也没有发送 37401 装备快照。
- 当前 `scEquipmentSnapshot` 只编码槽位、stateBits、itemId、itemSn、refineLevel；尚未编码 slotSettingType、resonanceLevelCount。

## 原始 C# 登录路径的关键证据

`源码/ZxGame/Login.cs` 的角色登录与重连流程都调用：

1. `LoadPlayerState(sess)`：从持久化恢复背包、货币、装备、技能、限购。
2. `ApplyEquipLimits(sess)`：用装备加成恢复 HP/MP 上限。
3. 构造进入场景数据时调用 `EquipSnapshot(sess)`，并将结果传给 `Build60001.BuildEnterScene(...)`。

因此原版的装备恢复不只是背包数据，也不只是面板属性；装备快照会进入 60001 的角色场景结构。原版登录路径还会在收到 60013 查询时单独构建场景对象属性。

## 结论与实现约束

- Kotlin 登录目前存在装备恢复缺口：数据库里即使已有 `role_equipment` 行，角色重登后也没有在 60001 场景结构或独立装备消息中恢复客户端装备表现。
- 不能仅凭已实现的 37401 快照就宣称登录恢复完成；需要继续核对 C# 的 `EquipSnapshot(sess)`、`BuildEnterScene` 中 DSceneRoleStruct 的具体字段编码，并与客户端 60001 消息定义交叉验证。
- 37402 穿戴成功后还必须同步背包变化、37401 装备快照、装备属性（61351 / 60013）和模型外观（60025）；当前 Kotlin 尚未具备完整装备配置目录和这些全部同步步骤。
- 本文是源码对照记录，不代表已修改运行时代码或生成新 APK。

## 下一步

先移植原版 `EquipSnapshot(sess)` / 60001 内嵌装备结构，再从客户端配置导入可验证的装备元数据（槽位、等级、职业、性别、模型部件与属性加成）；在这些数据可用后实现 37402 的服务端校验和原子穿戴事务。
