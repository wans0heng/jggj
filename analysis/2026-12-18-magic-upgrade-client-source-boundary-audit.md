# 32903 客户端调用点与配置体系边界补充审计

日期：2026-12-18  
分支：`server-0.5.17-protocol-repair`  
依据：完整读取 `/mnt/data/源码.zip`（7044 个条目），检索全部非 bin C# 源文件、配置表及压缩包内二进制文件清单。

## 本轮新增发现

### 1. ZIP 不是游戏客户端源码包

7044 个条目中，二进制文件主要是本项目自己的 `ZxGame.dll`、`ZxProtocol.dll`、SQLite 依赖和资源模板。未发现：

- Android APK / DEX
- Unity `Assembly-CSharp.dll`
- `global-metadata.dat`
- 客户端 IL2CPP dump
- 客户端 Skill UI / SkillCultivate UI 的源码文件

全量非 bin C# 搜索 `CSMagicLevelup`、`32903`、`OnUpMagic`、`UI_SkillCultivateTip`，命中点只有：
- 协议消息定义 `ZxProtocol/Messages/CSMagicLevelup.cs`
- 协议消息 ID 定义
- 当前参考服务端 `ZxGame/Magic.cs`
- `GameConf.cs` 的成本组查询

没有客户端发送请求的代码路径。当前 ZIP 不能用于确定原版客户端 32903.field1 的实际值。

### 2. 需要区分三套技能目录

#### A. `magic.tsv`

当前 `GameConf.GetMagic(sn)` 读取的目录，字段：

```text
sn, skill_id, level, max_level, require_level, name_id, init_unlock, skill_type
```

当前参考服务端 `MagicEquip.cs` 以此验证 32907 装配的真实技能 SN，并在 DMagic 中回传 skillId、level、realSn。

#### B. `conf_MagicWrapper.tsv`

共 3420 行，字段包括：

```text
sn, skillId, level, ..., maxLevel, skillType, ..., requireLevel, requireSkill, ...
```

这是另一套修炼/秘籍系统。参考服务端 `MagicWrapper.cs` 注释明确对应 32942/32944/32946，不是 32903 的直接调用逻辑。不能直接把它的 maxLevel 套给 32903。

#### C. `conf_MagicUpgradeGroup.tsv` / `magic_cost.tsv`

前者字段：

```text
sn, level, group, magicId, upgradeLimit, lvCost, ...
```

后者提供每组的成本明细。当前 439 个有成本组均只有 level=1 和 upgradeLimit=1；另有 group=11 的升级组行没有成本明细。配置中 magicId 示例为 1019002；该值在 `conf_EffectModifier.tsv` 中作为 effect/modifier 记录出现，并不等于 `magic.tsv` 的 skill_id 或 realSn。

因此，成本组与 `magic.tsv` / `conf_MagicWrapper.tsv` 的具体技能关联尚无直接证据。

### 3. upgradeLimit 不等于技能等级上限的证据不足

`conf_MagicUpgradeGroup.upgradeLimit` 当前全部为 1，但 ZIP 中没有找到 32903 客户端界面如何解释或使用该字段的代码。不能仅凭列名推断它就是角色技能的 maxLevel，也不能忽略它。

另一个独立模块 `Qigong.cs` 确实将其配置表中的 `upgradeLimit` 用作角色等级门槛，但这是气功升级模块，不能外推到 `conf_MagicUpgradeGroup`。

### 4. 32903 的参考服务端与 Android 实现边界

参考服务端 `Magic.cs`：
- field1 作为 magicSn；
- 用 `FindCostGroup` 查成本组；
- 用原始 magicSn 作为 `MagicLevel` 字典键；
- 32902 的技能槽回显按真实装配 SN 读取等级。

Android Kotlin 当前同样把请求值用于成本组查找和 `role_magic.magic_sn` 持久化键。数据库事务扣费/升级是原子操作，但业务键语义仍未证实。

这意味着已能确认“成本查询别名”和“等级账本键”被混用；但还不能证明客户端请求一定不是 realSn。要解决必须有客户端请求实测值或原版调用点。

## 结论与执行约束

- 不修改 32903 运行时代码。
- 不把 `magic.tsv.max_level`、`conf_MagicWrapper.maxLevel` 或 `upgradeLimit` 任一字段直接当作 32903 上限。
- 不将 group / upgrade SN / magicId 猜测性映射为 realSn。
- 下一项决定性证据是实际客户端发出的 32903 field 1（抓包），或客户端二进制/源码。
- 可以继续完善静态配置一致性测试，但不能把它伪装成客户端行为已确认。
