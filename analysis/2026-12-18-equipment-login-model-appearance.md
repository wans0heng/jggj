# 装备登录模型外观同步（2026-12-18）

## 原版协议核对

客户端/服务端源码 `源码/ZxGame/Login.cs` 在登录进入场景时把 `EquipSnapshot(sess)` 传给 `Build60001.BuildEnterScene`。场景对象中的 `DSceneRoleStruct` 使用 field 6 携带 `DHumanModel`；`DHumanModel` 的 field 1 是重复的 `DEquipSlotInfo`。

`源码/ZxGame/Equip.cs` 的实时换装更新另走 `60025`，其 `DSceneRoleStruct.field6` 同样承载 DHumanModel。装备模型部件最终由客户端根据 itemSn 查询装备配置。

## Kotlin 改动

提交 `93ac402`：
- 新增 `scHumanModel(roleId)`，从 `role_equipment` 读取槽位。
- 在 `60001` 的 `DSceneRoleStruct.field6` 写入 DHumanModel。
- 每个装备槽写入 slotId、stateBits=1、itemId、itemSn、refineLevel。

因此登录场景快照现在也携带已装备外观数据；此前提交的 30001 bagType=3 + 37421 负责客户端装备背包实例和槽位绑定，两条链路互不替代。

## 尚未完成

- 穿脱操作后的 `60025` 实时模型广播。
- 装备属性重算和 `61351/60013` 同步。
- `37402` 穿戴请求处理。
- 此提交尚未单独验证 Actions 构建结果。
