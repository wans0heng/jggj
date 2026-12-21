# 物品全生命/全法力恢复接入记录

## 范围
本次只修改物品使用链路，不修改任务系统。

## 原版配置核对
从源码包 `ZxGame/data/all_conf/conf_Item.tsv` 的 `useEffect` 字段核对：
- `*do_hp_full`: 203463、203464、203465、203466、203930、203970
- `*do_mp_full`: 203467、203468、203931、203971

映射保存于 `android-test-server/app/src/main/assets/data/item_full_restore.tsv`。

## 协议核对
- 生命值更新：61306 SCUpdateHP，字段 1=id、字段 2=type、字段 4=value、字段 5=sourcer。
- 法力值更新：61308 SCUpdateMana，字段 1=value。
- 以上协议字段来自源码包 `ZxProtocol/Messages/SCUpdateHP.cs`、`SCUpdateMana.cs` 和 `ZxProtocol/Excluded/MsgILDef.cs`。

## 实现
- `ItemEffectCatalog` 加载全生命/全法力物品映射。
- `GameDatabase.consumeInventoryItemAndRecoverHp` 扩展为同一 SQLite 事务中执行物品扣除和 HP/MP 持久化。
- `CS_ITEM_USE` 根据物品效果执行定量回血、全生命恢复、全法力恢复；成功后发送背包变更及对应的属性协议。
- MP-only 道具不修改 HP。
- 未实现的物品效果仍明确拒绝，不扣除物品。

## 测试
新增数据库测试覆盖全生命、全法力持久化和 MP-only 不修改 HP；新增配置映射测试核对全部 10 个原版物品编号。

## 边界
GitHub Actions 尚需完成最新提交的完整测试与 APK 构建。CI 通过不等于已完成真机验证。

## 固定奖励礼包扩展（本轮追加）

从原版 `conf_Item.tsv` 的 `useEffect=do_award` 与 `conf_Award.tsv` 逐项关联核对，共找到 61 个使用奖励效果的物品。当前只启用其中 14 个**完全确定的固定物品奖励**：
- 奖励只含正数物品 SN；
- 不含铜钱、其他货币、经验；
- 不引用随机奖池或固定奖励组；
- 奖励物品 SN 均存在于原版 `conf_Item.tsv`。

映射资产：`data/item_fixed_award.tsv`（36 条奖励明细，覆盖 14 个礼包物品）。

实现：
- 使用礼包时先校验背包物品与数量；
- 同一个 SQLite 事务内扣除礼包并发放全部奖励；
- 任一奖励写入失败，礼包扣除和已写入的部分奖励一起回滚；
- 客户端收到礼包扣除及每项奖励的背包变更消息；
- 暂不支持批量开启；随机奖池、货币/经验奖励、负数绑定物品等其他 47 个效果仍拒绝使用且不扣礼包。

测试新增：
- 固定礼包正常扣除并发放三项奖励；
- 模拟第二项奖励写入失败，验证第一项奖励与礼包扣除均回滚；
- 配置测试核对支持礼包与随机礼包拒绝行为。

本扩展仍待最新 GitHub Actions 完整测试和 APK 构建完成后确认。
