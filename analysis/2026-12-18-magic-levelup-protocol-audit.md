# 技能升级协议与配置映射审计（2026-12-18）

## 客户端协议定义

从上传源码 `源码/ZxProtocol/Messages/CSMagicLevelup.cs` 和 `SCMagicLevelup.cs` 核对：
- 32903 请求：field 1 = int32 magicSn。
- 32904 响应：field 1 = int32 result。
- C# 参考处理器的结果码：0 成功、1 无对应消耗配置/技能、2 货币不足、3 已达等级上限。
- 成功后参考实现还推送32902技能快照。

## 参考实现的升级消耗模型

上传包中的 `源码/ZxGame/Magic.cs` 与 `GameConf.cs` 显示：
- 消耗不是从 `magic.tsv` 直接读取，而是由 `magic_cost.tsv` 驱动。
- `magic_cost.tsv` 有878条记录、439个group_id；每条包含sn、group_id、level、magic_id、cost_key、cost_value。
- 请求magicSn可按三种键解析：cost group本身、magic_cost.sn（upgrade SN）、magic_cost.magic_id。
- 每级成本按相同group_id及当前level聚合；明确配置为0的成本是免费，不应擅自加默认扣费。
- 参考实现的等级上限取该group最大level + 1。升级前检查全部货币余额，再扣费、保存新等级，发32904成功和32902快照。
- `magic.tsv` 的技能槽SN（例如101、1201、1301等）与 `magic_cost.tsv` 的upgrade SN（例如10001001）不是同一编号空间；不能假设收到1201就能用同SN查到升级消耗。

## 本轮Kotlin数据库改动

提交 `d50201f304b401df96d66deb09fd22ef78947f94`：
- 新增 `GameDatabase.tryUpgradeMagic(roleId, magicSn, expectedLevel, costs)`。
- 在一个SQLite事务内校验期望等级和全部货币余额。
- 余额足够时统一扣除所有货币并写入新技能等级；任何检查失败则整个事务回滚，不会出现扣了一种货币却没升等级的半成功状态。
- 该方法为后续32903处理器提供原子持久化能力。

## 尚未接入32903的原因

当前Android资产目录还没有完整的 `magic_cost.tsv`，且默认技能槽SN与升级消耗表的键空间不同。若仅按SN猜测成本或给默认技能硬编码铜钱，会产生错误扣费。下一步需要把上传包的完整升级消耗表导入Android assets，并按真实映射实现查组、成本校验、等级上限与32904/32902回包。当前尚未宣称32903已完成，也未做客户端实机验证。
