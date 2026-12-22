# 2026-12-22 Kotlin 物品使用/装备穿戴请求链审计（基于当前分支代码）

分支：`server-0.5.17-protocol-repair`
文件：`android-test-server/app/src/main/java/net/zxgl/testserver/GameTcpProtocolServer.kt`

## 30002 CS_ITEM_USE 已确认链路
1. TCP主分发器定义 `CS_ITEM_USE=30002`，回包 `SC_ITEM_USE=30003`。
2. 请求读取 field 1 为 itemId，field 2 为 requestedCount。
3. 当前代码把 count<=0 改成 1，而不是拒绝畸形请求。
4. 背包查询同时接受 `it.itemId == itemId` 或 `it.itemSn == itemId`（仅当itemId可转正Int）。
5. 随后调用数据库消费函数时仍把原始 `itemId` 传入，不会把通过 itemSn 找到的背包实例ID替换为真实 `ownedItem.itemId`。
6. 支持效果当前只有恢复、固定奖励、称号、Aura等目录中已配置类别；其他原始 useEffect 全部走拒绝分支，且会发 30003 field2=0。
7. 成功时先事务写入再发 30001 背包变化及状态同步，最后30003 field2=1；拒绝时发30003 field2=0并写日志。

## 高置信度风险点
- **itemSn 兼容查找与实例ID消费参数不一致**：当客户端 field1 实际传物品SN而非背包实例itemId时，查询可能找到物品，但后续事务仍使用SN作为实例ID，造成消费失败；日志会落入“背包不存在”以外的保存失败/拒绝路径。是否实际触发需结合客户端抓包和实机日志确认。
- **非法数量被静默归一为1**：0/负数不会被拒绝，而会变成单件使用，协议边界不严格。
- **缺失 itemId 默认为0**：不立即以格式错误结束，而继续进入背包查询/失败回包。
- **效果目录覆盖不全**：APK有18类效果；当前处理器只执行少数已建映射类别，其余被安全拒绝。该行为本身避免误扣，但会让合法原版道具不能使用。
- **能量道具虽读取 MagicWeaponEnergyCatalog，但没有执行事务分支**：明确拒绝且不扣除；不是已支持功能。

## 37402 CS_PUT_ON_EQUIPMENT 已确认链路
- 请求字段1/2通过 `EquipmentPutOnRequest.parse` 严格配对。
- 仅主背包bag_type=1/page_id=0/count=1。
- 依赖 `EquipmentCatalog.get(itemSn)`，再检查等级、职业、槽位映射。
- 目录找不到时直接拒绝，日志reason为 `equipment_metadata_missing`。
- 成功后调用 `database.equipInventoryItem`，发送30001背包变更和37401装备快照。
- 当前目录仍固定旧TSV：20,068行、7,923,313 bytes、旧SHA；不是APK SQLite的7,147条原始装备表。

## 关键结论
当前“穿戴请求不通”的一个直接、可验证原因是：APK原始装备目录没有接入，而处理器完全依赖旧TSV目录；APK数据源与目录校验基准不一致，导致许多APK装备SN查不到。
物品使用方面，已发现一个潜在ID语义不一致和数量参数宽松处理问题，但必须先以协议抓包/请求样本确定field1究竟是实例ID还是SN，再改写，不能贸然调整数据库消费语义。

## 暂不修改的原因
本次是只读代码审计。未将APK SQLite解码器/完整目录安装到APK，未更改运行逻辑。下一步应先做真实请求字段样本验证，并实现基于APK权威资源的目录，再编写针对实例ID/SN两种请求的测试。
