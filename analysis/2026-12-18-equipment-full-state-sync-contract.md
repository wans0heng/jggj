# 装备全量状态同步契约（2026-12-18）

## 源码结论

本次从上传客户端源码包中的 `源码/ZxGame/State.cs`、`Equip.cs`、`Login.cs`、`Scene.cs` 继续追踪装备重登恢复。

### 1. 登录时全量装备恢复顺序

原版 `SyncFullState(sock, sess)` 的关键行为：

1. 普通背包物品以 `DItem` 下发，`bagType=1`。
2. 已装备物品也以 `DItem` 下发，但 `bagType=3`（装备背包），数量固定为 1，quality 取 `GameConf.GetItem(sn)?.Quality`。
3. 同一批次通过 `30001` 物品变化包发给客户端。
4. 如果有已装备槽位，再发送 `37421`，消息体复用 `BuildEquipCommonFull(sess, emptyTouched)` 生成的 `DEquipCommon`。
5. 这一步必须在角色基础初始化（30210）之后，客户端才能先建立背包对象，再按 itemId 绑定装备槽。
6. 随后同步技能（32902）。

源码注释明确指出：只发 30210 的空槽声明、没有将装备实例放入 bagType=3 装备背包，客户端 `ItemMod.InitEquipData` 会通过 `bag.GetItem(slot.ItemId)` 查找失败，导致重登装备栏全空。

### 2. 37421 与 37401 的差别

- `37401`：穿戴/脱装操作后的 `SCPutOnOrTakeOffEquipment`。
- `37421`：登录全量装备恢复使用的 `SCEquipComm`。
- 两者都携带 `DEquipCommon`，槽位项字段为 1=slotId、2=stateBits、3=itemId、4=itemSn、5=refineLv、6=slotSettingType。
- 当前 Kotlin 只有 37401 常量与快照发送；尚未定义/发送 37421。

### 3. 场景模型快照仍然独立存在

`State.cs` 的 `EquipSnapshot(sess)` 复制装备槽字典，传给 `Login.cs` 的 `Build60001.BuildEnterScene(...)`，以及 `Scene.cs` 的场景切换和同伴广播构造器。
`DHumanModel` 的 field 1 是 repeated `DEquipSlotInfo`。这条 60001/60003/60025 模型链路用于角色外观，不等价于 bagType=3 + 37421 的装备背包绑定链路。

### 4. 操作成功后的同步

原版 37402/37403 操作成功后：
- 更新背包物品（30001）；
- 发送 37401 全量装备槽快照（包含被清空的 touched slot）；
- 重算并推送装备属性（61351 面板属性及 60013 场景对象属性）；
- 推送 60025 模型更新，让自己与同场景玩家看到外观变化。

## Kotlin 当前缺口

核对当前分支 `GameTcpProtocolServer.kt`：
- 30210 的 `scInitRoleDetail` 只发送 `database.listInventory(roleId)`，没有将 `database.listEquipment(roleId)` 作为 bagType=3 的装备背包物品加入 30001。
- 没有 37421 常量和登录恢复发送。
- 有 37401 快照序列化，但仅在脱装成功后发送。
- 60001 当前构造路径没有把 `role_equipment` 编码进 DHumanModel。
- 尚未完成装备属性重算与 60025 外观广播。

## 实施注意

- 不要把装备实例重复写进普通背包；装备库存类型应保持 bagType=3。
- 装备行中的 itemId 必须与槽位快照 itemId 完全一致，itemSn、quality 取持久化/权威配置。
- 登录顺序必须先 30001 装备物品，再 37421 槽位绑定。
- 空装备角色不必发送虚构的已装备条目；若协议/客户端初始化要求空槽，需按实测协议处理。
- 本文为源代码追踪记录，不表示 Kotlin 运行时代码已修改或 APK 已构建。
