# 2026-12-18 32903 技能升级请求键与技能槽等级回显核验

分支：`server-0.5.17-protocol-repair`

## 本轮重新打开的源文件

用户上传的 `源码.zip` 中实际存在：
- `源码/ZxProtocol/Messages/CSMagicLevelup.cs`
- `源码/ZxProtocol/Messages/SCMagicLevelup.cs`
- `源码/ZxGame/Magic.cs`
- `源码/ZxGame/MagicEquip.cs`
- `源码/ZxGame/GameConf.cs`
- `源码/ZxGame/data/magic.tsv`
- `源码/ZxGame/data/magic_cost.tsv`
- `源码/ZxGame/data/all_conf/conf_MagicUpgradeGroup.tsv`

重要范围说明：该ZIP中的 `ZxGame/Magic.cs` 是服务端域处理器，不能当作客户端UI调用代码。ZIP内搜索 `CSMagicLevelup` 只找到协议消息定义、协议映射和服务端处理器；没有找到 `new CSMagicLevelup` 或客户端构造32903请求的调用点。因此目前不能确认客户端32903.field1究竟传 realSn、upgrade SN、group_id 还是 magicId。

## 已确认的客户端协议定义

- 32903 field 1：int32 `magicSn`。
- 32904 field 1：int32 `result`。
- 上传包中的参考服务端结果码：0成功、1无消耗配置、2货币不足、3已达等级上限。

## 参考服务端键映射

`GameConf.FindCostGroup(magicSn)` 的顺序为：
1. 如果请求值本身是 group_id，直接取组；
2. 否则按 `magic_cost.tsv.sn` 查组；
3. 否则按 `magic_cost.tsv.magic_id` 查组。

`magic_cost.tsv` 每行还含 `level`、`upgrade_limit`、`cost_key`、`cost_value`。参考处理器按组与当前等级聚合费用；显式0费用是免费，不应擅自收费。表内878行、439组，level值全部为1。

## 当前 Kotlin 实现的关键一致性问题

当前 `GameTcpProtocolServer.kt` 的32903分支：
- 从field1读取 `magicSn`；
- 用 `MagicCostCatalog.group(context, magicSn)` 查组；
- 用 `database.getMagicLevel(roleId, magicSn)` 读取等级；
- 成功后 `tryUpgradeMagic(roleId, magicSn, ...)` 仍按同一个请求值落库；
- 成功后推送32902。

但32902的 `magicSlotsBytes()` 对每个装配槽读取的是：
`database.getMagicLevel(roleId, sn)`
其中 `sn` 是技能槽的 `realSn`。

因此，只有当32903.field1与技能槽 `realSn` 相同，升级等级才能自然回显到对应槽位。如果客户端实际传入的是group_id、upgrade SN或magicId，当前实现会把等级保存到另一个键下，32904虽然返回成功，32902的技能槽等级却不会同步变化。

## 不应贸然做的修复

不能把任意group_id、upgrade SN或magicId猜映射到某个realSn；`magic.tsv` 的 `sn/skill_id` 与 `magic_cost.tsv` 的 `sn/group_id/magic_id` 并无可直接推导的统一关系。默认技能realSn 101、1201没有直接匹配的成本配置，也不能强制套用不相关组。

## 下一步

必须先取得客户端实际32903请求样本，或真正包含客户端 `CSMagicLevelup` 构造调用的客户端程序集/源码。确认field1的真实键后，再把升级进度统一落到对应realSn，并补充端到端回归：
- 32903请求键与技能槽realSn关联；
- 成本组与费用；
- 等级上限；
- 原子扣费；
- 32904结果；
- 32902升级后技能槽等级回显；
- 重登后等级恢复。

本轮仅完成源文件复核与缺口定位，未改动运行时代码、未生成新APK、未进行客户端实机验证。
