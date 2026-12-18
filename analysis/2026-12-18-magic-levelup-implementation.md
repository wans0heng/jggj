# 技能升级配置导入与32903移植记录（2026-12-18）

## 客户端源文件核对

来源：上传的 `源码/ZxGame/data/magic_cost.tsv`、`源码/ZxGame/data/magic.tsv`、`源码/ZxGame/GameConf.cs`、`源码/ZxGame/Magic.cs`、`源码/ZxProtocol/Messages/CSMagicLevelup.cs`、`SCMagicLevelup.cs`。

- `magic_cost.tsv`：878条数据行、439个group_id。
- 每组均按 `group_id` 聚合；每行包含升级SN、组ID、当前等级、magic_id、upgrade_limit、货币key、消耗值。
- 878行的level字段全部为1；货币key分布为1103（439行）和1146（439行）。
- 其中12行消耗值为0，必须按配置视为免费，不能擅自加铜钱消耗。
- GameConf.FindCostGroup兼容三种请求键：group_id、配置行sn、magic_id。
- Magic.cs结果码：0成功、1无消耗配置、2货币不足、3达到等级上限。
- 上限口径为配置最大level + 1；当前这份表最大level为1，因此可从默认1级升到2级。
- 若目标等级没有任何消耗行，C#参考代码才使用1103铜钱、100*当前等级的兜底；若该等级存在显式0消耗行，则免费升级。

## 当前分支改动

- 新增 `MagicCostCatalog.kt`：解析压缩的源配置资产，按group_id、升级SN、magic_id建立映射。
- `GameTcpProtocolServer.kt` 新增32903处理：读取field1 magicSn，解析消耗组，按当前等级取成本，检查余额，调用SQLite原子升级事务。
- 成功回32904 field1=0，按货币key同步30344，并发送32902技能快照。
- 失败结果按客户端协议返回1/2/3。
- `GameDatabase.tryUpgradeMagic` 在一个SQLite事务中检查等级和所有货币余额，扣费并保存等级，避免部分扣费。

## 重要兼容边界

`magic.tsv`的槽位SN与升级成本表的三个键不是完全相同的编号空间。源数据中有48个group_id与magic.tsv的SN重合；默认槽位101和1201没有直接匹配的消耗组，因此对它们请求32903会按“无消耗配置”返回1。不能把默认技能槽强行映射到不相关成本组。

当前Android技能装配白名单仍是首批技能，不等于完整magic.tsv技能目录已经导入。32902快照的技能等级仍按已装配realSn读取；当客户端请求使用group_id或升级SN而非realSn时，需要进一步验证升级等级与装配槽的关联映射，不能仅凭升级成功回包推断技能槽显示等级已同步。

## 验证状态

GitHub Actions：
- 原子事务提交 `d50201f304b401df96d66deb09fd22ef78947f94`：构建成功。
- 配置目录提交 `676ade693896ef9c794a0978542dce32d1ef8565`：构建和Release发布成功。
- 32903处理器提交 `c59776b83ff049a6bc63e15d07e6c7aa9df55231`：构建仍需最终确认。

APK构建成功不等于客户端实机升级已验证。必须继续检查压缩资产运行时解码、32903请求键实际取值、货币刷新和升级后32902槽位等级。
