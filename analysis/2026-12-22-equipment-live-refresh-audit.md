# 在线穿戴后需重新登录才显示：实时同步链路审计

日期：2026-12-22  
仓库：wans0heng/jggj  
分支：server-0.5.17-protocol-repair

## 范围与约束

本次只审计装备实时同步与登录恢复的差异；不修改任务系统、道具系统、线路系统或原版 Equip.cs 穿戴业务逻辑。装备测试发放仍只允许角色 ID 1。

## 已核对的 Kotlin 服务端实现

文件：`android-test-server/app/src/main/java/net/zxgl/testserver/GameTcpProtocolServer.kt`

### 在线穿戴成功后的发送顺序

穿戴事务成功后，当前代码依次发送：

1. 背包物品移除消息 `SC_ITEM_CHANGE`；
2. `37401`（`SC_PUT_ON_OR_TAKE_OFF_EQUIPMENT`），内容由 `scEquipmentSnapshot(roleId, touched)` 生成；
3. `61351` 属性快照；
4. `60013` 场景对象属性更新；
5. `61306` HP 更新；
6. `60025` 场景角色模型更新；
7. 对同场景其他在线玩家广播 `60025`。

脱下装备路径也会发送相应的 `37401`、属性、HP和模型更新。

### 登录恢复发送顺序

登录时当前代码先恢复背包物品，再把已穿戴装备实例作为 bag type 3 的物品发送，随后在装备不为空时发送 `37421`（`SC_EQUIP_COMM`），再发送装备属性和场景属性。

`37401` 与 `37421` 的外层结构都按协议定义包装 field 1 的 `DEquipCommon`。因此登录恢复和在线穿戴使用的是不同消息 ID，但共用同一份装备快照构造函数。

### 快照字段差异

当前 `scEquipmentCommon` 为每个装备槽写入：

- field 1：slotId
- field 2：stateBits
- field 3：itemId
- field 4：itemSn
- field 5：refineLv

它没有写 `DEquipSlotInfo.field 6 slotSettingType`，也没有写 `DEquipCommon.field 2 curEquipSlot` 和 field 3 resonanceLevelCount。

协议源文件 `源码/ZxProtocol/Messages/DEquipSlotInfo.cs` 明确包含 field 6；`DEquipCommon.cs` 明确包含 field 2、3。当前 HumanModel 的 `scHumanModel` 路径则已写入 slotSettingType=0，并写入原版 Build60001.HumanModelBytes 中的默认模型尾部字段。

### 模型更新消息

当前 `scSceneRoleUpdate` 发送：

- 外层 field 1：角色 ID
- 外层 field 2：DSceneRoleStruct
- DSceneRoleStruct field 6：DHumanModel

协议 `SCSceneRoleUpdate.cs` 还定义了可选 field 3 `dataTypeSet`，当前 Kotlin 构造函数未设置该字段。仅凭协议类不能确定客户端是否要求该标志，不能擅自猜测数值。

## 初步结论

1. 服务端代码确实存在在线穿戴后的主动同步，不是完全没有发实时更新。
2. 现有真机日志能证明穿戴请求成功、服务端发送了 37401/属性/场景更新消息；但日志不能证明客户端已正确消费这些消息。
3. 登录恢复使用 37421，在线穿戴使用 37401。需要从客户端接收处理链确认两个消息 ID 的处理行为是否相同，以及 60025 的 dataTypeSet 是否必需。
4. 当前快照省略协议已定义的字段 6、DEquipCommon field 2/3，是可验证的协议完整性差异；但尚无证据证明它们就是“重新登录才显示”的唯一原因。
5. 线路不是当前首要嫌疑：装备更新直接发给当前角色连接；无需切换线路即可触发。当前没有证据证明线路造成装备显示延迟。

## 下一步（不直接猜值或改业务）

- 对照客户端准确构建版本中 37401、37421、60025 的接收处理函数，确认刷新UI/模型所需字段。
- 解析用户下一次提供的完整穿戴日志，核对在线穿戴期间是否实际发出完整 37401 与 60025 帧，以及帧体长度/字段。
- 在协议字段语义确认后，增加回归测试，确保在线穿戴和登录恢复最终得到一致的装备槽位与模型快照。
- 不引用或照搬 `源码/ZxGame/Equip.cs` 的穿戴业务实现。
