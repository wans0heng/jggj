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
