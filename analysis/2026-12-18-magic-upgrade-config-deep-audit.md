# 32903 技能升级配置与编号空间深度审计

日期：2026-12-18  
仓库分支：`server-0.5.17-protocol-repair`  
依据：用户提供的 `源码.zip` 原始源码与配置；Android 测试服当前分支 Kotlin 实现。

## 结论摘要

1. 32903 协议只定义了 field 1：`int32 magicSn`。ZIP 中没有找到客户端构造并发送 `CSMagicLevelup` 的调用点，因此不能确认请求值究竟使用 `conf_MagicUpgradeGroup.sn`、`group` 还是 `magicId`。
2. `magic.tsv` / `conf_MagicWrapper.tsv` 的技能真实 SN（例如 1201）与 `magic_cost.tsv` 的 `sn`、`group_id`、`magic_id` 是不同编号空间。成本表中的 magic_id 与 magic.tsv 的 skill_id、sn 均无交集。不能把 `magic.tsv.max_level` 直接作为 32903 升级组上限。
3. `conf_MagicUpgradeGroup.tsv` 有 440 条配置，其中 439 个 group 在 `magic_cost.tsv` 有成本记录；另有 group=11 的一条配置 `lvCost=[]`，成本表中没有对应行。
4. 439 个有成本的 group，每组两条记录，分别是货币 key 1103 与 1146；每组只有 level=1，upgradeLimit=1。6 组为两种货币均显式 0 消耗，其余 433 组有正数成本。
5. 当前 Android 端通过三种候选键（cost sn、group_id、magic_id）查出 group，但仍把原始请求 magicSn 作为 `role_magic.magic_sn` 的等级账本键。这会使同一 group 的不同别名落在不同账本键上，存在同一逻辑升级被重复建立多份等级记录的风险。
6. 当前 Android 端成功升级后推送 32902，但 32902 的装配技能等级是按装配槽 realSn 查询。若 32903 的请求值不是该 realSn，升级账本不会自动反映到对应装配技能槽。客户端请求值尚未确认，不能贸然将其映射到 realSn。
7. 现阶段不修改升级运行时代码；需要先获得客户端实际发送 32903 的 field 1 值，或找到真实客户端调用代码/抓包，才能安全确定 canonical key 与回显映射。

## 原始协议证据

文件：`源码/ZxProtocol/Messages/CSMagicLevelup.cs`

- MessageID = 32903。
- 唯一字段为 `MagicSn`，序列化为 protobuf field 1 int32。
- 文件仅定义协议消息，没有客户端请求构造行为。

文件：`源码/ZxProtocol/Messages/SCMagicLevelup.cs`

- MessageID = 32904。
- 唯一字段为 `Result`，序列化为 protobuf field 1 int32。

ZIP 全部 C# 源码搜索结果：`CSMagicLevelup` / `MagicLevelup` 只命中协议定义、消息映射和服务端 `Magic.cs` 处理器；没有客户端 `new CSMagicLevelup` 调用点。ZIP 中没有 Unity `Assembly-CSharp.dll` 或 Android 客户端 APK/DEX。

## 配置表核验

### `magic_cost.tsv`

表头：

```text
sn, group_id, level, magic_id, upgrade_limit, cost_key, cost_value
```

实际数据：

- 878 行成本记录。
- 439 个不同 group_id、439 个不同 sn、439 个不同 magic_id。
- 每个 group 恰好两条记录，key 分别为 1103、1146。
- 所有记录 level=1、upgrade_limit=1。
- 6 个 group 两种货币均为 0；433 个 group 至少有一种正数成本。
- 每个 group 的 sn、magic_id、level、upgradeLimit 与 `conf_MagicUpgradeGroup.tsv` 对应行一致。

### `conf_MagicUpgradeGroup.tsv`

表头包含：

```text
sn, level, group, magicId, upgradeLimit, lvCost, ...
```

- 共 440 条数据。
- 439 个 group 有 `magic_cost.tsv` 明细。
- 另有 `sn=15001001, group=11, magicId=110000, upgradeLimit=1, lvCost=[]`，没有对应成本明细行。

### 编号空间比较

- `magic.tsv` 有 1815 条技能目录记录，包含真实技能 SN 与 skill_id。
- `magic_cost.tsv.magic_id` 的 439 个值与 `magic.tsv.sn`、`magic.tsv.skill_id` 均无交集。
- 不能把成本表 magic_id 直接写入 `role_magic` 后期待 32902 的 realSn 查询能命中。
- `magic.tsv.max_level` 属于技能目录；它与 32903 成本组并无直接编号连接证据。

### 候选键冲突检查

对每条成本记录的 `sn`、`group_id`、`magic_id` 建立候选查找键，检查是否存在同一数值映射到不同 group 的情况：未发现跨 group 冲突。因此三种候选键查找成本组在当前配置数据中没有映射歧义。

但“能查到同一 group”不等于“可作为相同等级账本键”：三个别名仍是不同整数。

## 参考服务端逻辑

文件：`源码/ZxGame/Magic.cs`

`HandleMagicLevelup` 当前执行顺序：

1. 读取 field 1 为 magicSn。
2. 调用 `GameConf.FindCostGroup(magicSn)` 查成本组。
3. 读取 `sess.MagicLevel[magicSn]`，缺省等级为 1。
4. 以成本行最大 level + 1 计算 maxLv。
5. 按当前 level 选消耗；如果整个组缺少当前 level 行，则添加 1103 的 `100 * level` 临时费用。
6. 扣费后将 `sess.MagicLevel[magicSn]` 加 1，保存并发送 32904、32902。

本数据中每组只有 level=1，因此 maxLv=2；在 level=2 时先命中满级检查，缺省费用分支不会被执行。该 fallback 是参考实现中的代码，但对当前数据的正常路径不可达。

## Android 当前实现风险

文件：`android-test-server/app/src/main/java/net/zxgl/testserver/MagicCostCatalog.kt`

- 从成本表建立 `sn/group_id/magic_id -> group` 的映射。
- 当前配置未发现跨 group 键冲突。
- Catalog 没有把输入值规范化为唯一账本 key。

文件：`android-test-server/app/src/main/java/net/zxgl/testserver/GameTcpProtocolServer.kt`

- 32903 使用原始 `magicSn` 查 group。
- 仍使用原始 `magicSn` 读取等级、执行事务和写入 `role_magic`。
- 因而相同 group 的不同候选别名会产生不同的持久化等级键。
- 32902 技能槽等级按槽位 realSn 读取，不能保证与 32903 的原始请求键一致。

文件：`GameDatabase.kt`

- `role_magic` 主键是 `(role_id, magic_sn)`。
- `tryUpgradeMagic` 的扣费和升级在同一数据库事务内，事务原子性本身合理。
- 风险在于传入的 magic_sn 业务键尚未规范化，而不是事务原子性。

## 下一步建议

1. 取得客户端实际 32903 field 1 的请求值（抓包最直接），或客户端调用源码。
2. 明确请求值属于哪一种编号空间，再决定唯一 canonical key。
3. 查明升级组与角色技能槽 realSn 的正式关联；没有配置依据前不做猜测映射。
4. 之后再调整 Android 端：成本查找键、等级账本键、32902 回显键应分别定义，不能混用。
5. 对 439 个成本组和 group=11 无成本配置增加离线校验测试；保留 6 个显式免费组的零成本语义。
