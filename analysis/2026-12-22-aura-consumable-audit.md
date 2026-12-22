# Aura 增益道具原版配置与服务端接入审计

日期：2026-12-22  
分支：`server-0.5.17-protocol-repair`  
范围：普通物品效果；任务系统未修改。

## 已确认的物品映射

来源：用户提供的 `源码.zip` 中 `ZxGame/data/all_conf/conf_Item.tsv`。

| 道具 SN | 道具 | useEffect | Aura SN | 道具时长参数 |
|---:|---|---|---:|---:|
| 203534 | 虎魄冰晶（1小时） | `*addAura` | 423 | 3600秒 |
| 203535 | 龟灵冰晶（1小时） | `*addAura` | 424 | 3600秒 |
| 203536 | 虎魄冰晶（8小时） | `*addAura` | 423 | 28800秒 |
| 203537 | 龟灵冰晶（8小时） | `*addAura` | 424 | 28800秒 |
| 203657 | 悟道灵珠（1小时） | `*addAura` | 344 | 3600秒 |
| 203658 | 悟道元珠（1小时） | `*addAura` | 345 | 3600秒 |
| 203792 | 悟道仙珠（1小时） | `*addAura` | 346 | 3600秒 |
| 203793 | 悟道圣珠（1小时） | `*addAura` | 347 | 3600秒 |
| 203794 | 悟道秒珠（1小时） | `*addAura` | 348 | 3600秒 |

## 原版 Aura 效果参数

来源：`conf_Aura.tsv`、`conf_AuraEffect.tsv`。

- Aura 423：攻击固定增加100，同时攻击百分比增加10%（effect 72 参数1000、effect 71 参数100）。
- Aura 424：防御固定增加70，同时防御百分比增加5%（effect 92 参数500、effect 91 参数70）。
- Aura 344–348：打怪经验加成分别为100%、200%、300%、400%、500%（effect 652 参数10000至50000）。
- 423与424分别属于冲突组52、53；344–348属于冲突组11，组内优先级分别为1–5。原始配置能确认组号和数值，但当前提供的源码包中未找到运行时冲突比较器，不能仅凭数值推断“数值越大越优先”或反向规则。
- Aura 423/424在Aura表duration为-1，实际道具时长由conf_Item.useEffect第三个参数控制；不能误当成永久持续。

## 61101/61102协议推进（本轮）

- 新增 `AuraProtocolCodec`：按原版 `DAura` 字段号编码 `SCAuraBegan(61101)`，并编码 `SCAuraEnded(61102)`。
- 登录时读取仍有效的持久化Aura，发送61101，并为每个Aura安排到期同步。
- 使用Aura道具成功后发送61101；到期时若连接仍处于该角色会话且该Aura已不再有效，发送61102。
- 61102按原版字段1=ownerId、字段2=id编码；字段3 endReason未设置，采用协议默认值0，未臆造枚举。
- 新增协议测试验证61101内层DAura字段和61102 owner/id字段。
- 当前仍未实现61103更新、61104刷新；当前同冲突组策略拒绝激活，所以不会发送替换刷新包。

## 已确认的属性键映射与本轮实现

从原版 `conf_Attribute.tsv` 确认：
- 71 = `attack_v`，72 = `attack_p`，对应主属性70（攻击）。
- 91 = `def_v`，92 = `def_p`，对应主属性90（防御）。
- 423效果：攻击百分比1000（按10000=100%换算为+10%）及固定攻击+100。
- 424效果：防御百分比500（+5%）及固定防御+70。

本轮已新增 `AuraAttributeMath`，将上述原版effect键映射为角色攻击/防御主属性修正；角色属性快照与怪物受击伤害计算读取持久化Aura状态。CS_ITEM_USE已接入这两类独立冲突组的道具，成功扣物品并持久化后刷新61351属性快照与60013场景属性。423（组52）和424（组53）可以同时生效；同组已有状态仍安全拒绝，不扣物品。

新增计算测试覆盖攻击+10%/+100、防御+5%/+70、两类效果共存及无Aura时不改变基础属性。新增数据库测试验证攻击、防御两组Aura可以同时激活。

尚未实现61101–61104客户端Aura图标/持续时间展示；目前客户端收到的是属性刷新，不能声称完整Aura UI已完成。防御属性快照已更新，但服务端怪物对角色的完整受击/减伤路径仍需单独核实。

## 协议结构

- `SCAuraBegan`：61101，字段1为`DAura`。
- `SCAuraEnded`：61102，字段1 ownerId、字段2 aura id、字段3 endReason。
- `SCAuraUpdate`：61103，字段1 DAura、字段2 updateReason、字段3 updateCaster。
- `SCAuraRefresh`：61104，字段1 DAura。
- `DAura`字段：1 id、2 sn、3 casterId、4 ownerId、5 overlap、6 duration、7 durationStack、8 level、9 param、10 modifiers、11 state。

## 当前Android服务端缺口与安全边界

当前分支的`GameTcpProtocolServer.kt`尚未定义61101–61104，且没有完整Aura运行时和属性计算链路。已新增独立配置读取、SQLite持久化/过期清理底层与原子扣物品入口，但尚未接入CS_ITEM_USE和客户端协议。冲突组的原版运行时比较规则未从当前源码包确认，因此当前实现遇到同组已有Aura时一律拒绝并不扣物品，不猜测优先级替换方向。当前战斗伤害路径也没有完整接入Aura属性修正与经验倍率。

因此，本审计只确认配置映射和协议结构，不把这9种道具直接标记为可用；在服务端完整实现前，继续拒绝使用且不扣物品。仅发送61101但不把属性/经验效果纳入服务端计算，会造成客户端显示增益、服务端实际不生效的假成功。

## 实施顺序

1. 新增Aura配置目录，纳入Aura id、conflictGroup、groupPriority、持续时间及effect参数。
2. 设计role_data持久化状态，处理剩余时长、断线/重登、过期和冲突组替换。
3. 实现61101/61102/61103/61104协议编码与登录刷新。
4. 把攻击/防御固定值和百分比修正接入战斗属性快照；把经验倍率接入击杀经验结算。
5. 在同一SQLite事务中校验并扣除物品、更新Aura状态；事务成功后才向客户端同步。
6. 测试时覆盖持续时长、冲突优先级、重登恢复、到期移除、攻击/防御/经验实际计算和失败不扣物品。

本轮未修改任务系统、未启用上述Aura物品，也未进行真机验证。


## 悟道经验Aura接入（本轮）

- 原版 `conf_AuraEffect.tsv` 将Aura 344–348的效果属性标为652，参数依次为10000、20000、30000、40000、50000；对应配置说明为击杀经验+100%至+500%。
- 新增 `AuraExperienceMath`，按10000=100% bonus计算击杀经验，采用四舍五入并限制在Int范围。
- 仅在 `grantKillRewards` 中读取当前有效Aura并修正怪物击杀经验；任务奖励、任务进度和任务提交路径均未修改。
- 新增测试覆盖五档倍率、非经验Aura不生效、无Aura/非正经验、四舍五入。
- 注意：源码包中的 `Combat.cs` 仅显示统一 `AddExp` 与击杀调用顺序，没有实现652的Aura运行时结算；10000=+100%由原版效果描述和配置参数共同支持，倍率计算是本项目按该配置实现的行为，不宣称复制了未提供的原版Aura运行时函数。


## 法宝精力道具核验（本轮）

- 原版 `conf_Item.tsv` 的203661–203666均为 `useEffect=["*do_nrg_full"]`，`potionNum`依次为100000、240000、5000、500、1000、10000；说明均指向法宝精力，不是角色MP。
- 原版 `SCMagicWeaponEnergy` 消息号39209：field1=itemId(int64)、field2=energy(int64)、field3=bagType(enum)。
- 原版 `DMagicWeaponEnergyInfo` 字段1=itemId、2=energy、3=maxEnergy。
- 原版 `MagicTreasure.cs` 的39201/39205/39207/39211只允许bagType=1（背包）或3（装备栏）；这四个请求处理的是聚灵/血炼/归元/附魔，并没有提供精力栏位自动补充逻辑。
- `EBagType.ARTIFACT_BAG=5` 是法宝背包枚举，但现有源码证据不足以证明它就是精力自动补充栏位。不能把5直接当作目标栏位。
- 新增 `MagicWeaponEnergyCatalog.kt` 与 `item_magic_weapon_energy.tsv`，固化六种原版道具的精确恢复量，并增加解析测试。
- CS_ITEM_USE 现在能识别这六种道具，但在没有法宝精力栏位身份/目标法宝itemId的情况下明确拒绝，且不扣除道具。尚未实现精力写入或39209同步；避免误加角色MP或误扣物品。
- 后续必须找到客户端 `*do_nrg_full` 的目标法宝选择/自动补充语义，或原版对应请求协议，再实现数据库能量持久化与39209同步。


## 装备伤害公式复核与修正（本轮）

- 原版 `conf_Attribute.tsv` 确认：131=攻击下限值、141=攻击上限值、151=暴击值、161=抗暴、171=暴击伤害、181=暴伤减免、771=固定伤害增加、761=固定伤害减免。
- 这些属性已由 `EquipmentAttributeCatalog` 映射到EProp 130/140/150/160/170/180/770/760；装备属性目录测试已覆盖映射和属性快照合并。
- 原版 `conf_Formula.tsv` 1002/1003以1为倍率基准，再加减万分比属性。发现战斗调用方曾把攻击/技能伤害加成预先加1，同时把目标减伤缺省为1，导致基准被重复计算。
- 已修正 `GameTcpProtocolServer`：调用方传入原始万分比增量，目标减伤缺省0；由 `CombatDamageFormula` 统一添加1.0基准。
- 新增测试：无增减伤时倍率严格为1.0；攻击伤害增加10000点万分比时倍率严格为2.0。
- 暴击属性目前已映射并进入属性快照，但暴击触发/随机判定仍未接入战斗伤害流程；没有在缺少原版暴击公式证据时自行发明概率算法。

## CI测试问题修复（本轮）

- 旧验证run `50938915300` 的417项测试中有1项失败：`AuraConsumableCatalogTest.rejectsDuplicateAuraItemMappingsAndMalformedFlags`。
- 原因是配置解析器对非法flag使用Kotlin `error()`，抛出IllegalStateException，而测试期望非法配置统一抛出IllegalArgumentException。
- 已把非法flag分支改为明确抛出IllegalArgumentException；修复提交 `787316cde7221fa3340badc85eff97074379ad96`。
- 新提交的验证正在运行，尚未有最终结果。


## 原版战斗属性公式进一步核对

直接复核 `源码/ZxGame/data/all_conf/conf_Formula.tsv` 的1002/1003原始行：
- 技能：`max(minDamage, max(0, attack70 + random(attackMin130, attackMax140) - defense90 + damageAddition770 - injuryRelief760 + skillAttack) * (1 + attacker1180/10000 + skill1200/10000 - defender1190/10000 + defender3110/10000))`
- 普攻：同一固定伤害与随机攻击区间，但不包含技能伤害属性1200和技能附加攻击参数。
- `conf_Attribute.tsv`再次确认攻击区间 valueId 131/141、暴击151、抗暴161、暴击伤害171、暴伤减免181；其EProp基础键分别为130/140/150/160/170/180。
- `EProp.cs`确认EProp枚举中对应键130/140/150/160/170/180以及固定伤害增加770。
- 当前Android实现按1002/1003结构计算随机攻击区间、固定伤害、固定减伤和万分比倍率。普攻识别依据conf_Magic 101–115。
- 已在上一轮修正倍率调用方的重复1.0基准。
- 在提供的源码包中，`Combat.cs`是简化版伤害实现，没有暴击概率判定、暴击伤害乘数执行细节；只看到EProp枚举和属性配置。因此暴击触发仍标记为未实现，不能根据属性名称擅自假设概率/倍率算法。


## 装备属性同步链路与CI复核（本轮）

- 已逐一检查 `GameTcpProtocolServer.kt` 的装备穿戴/卸下、装备随机属性初始化、重铸属性保存、登录初始化和主动属性查询路径。
- 登录完成装备恢复后发送 `SC_QUERY_ATTRIBUTES(61351)` 与 `SC_UPDATE_SCENE_OBJECT_ATTR`；穿戴/卸下、随机属性初始化、重铸保存后也重新发送这两个同步包。
- `roleAttributes()` 将角色基础属性与 `EquipmentAttributeCatalog.merge()` 合并，再叠加Aura属性；因此攻击下限130、攻击上限140、暴击150、暴击伤害170、固定伤害770等键进入同一属性快照。登录、穿脱、随机属性变更及客户端主动查询共用该快照。
- `EquipmentAttributeCatalogTest.mergedAttributeSnapshotContainsEquipmentValuesForBothSyncPackets` 覆盖攻击区间、暴击、暴伤、固定伤害合并；原有测试还覆盖原版valueId映射、装备聚合、已确认随机属性和忽略未知键。
- 旧版源代码包的 `Combat.cs` 只实现了简化攻击扣血，没有暴击触发/暴伤执行。虽然 `EProp.cs` 有 crit=150、critDef=160、critDegree=170、critDegreeDef=180，以及 addedCrit=610、addedCritDef=620、addedCritDegree=630、addedCritDegreeDef=640，但没有相应运行时判定函数或概率公式证据。故暴击仍保持属性映射和同步，不凭猜测加入概率计算。
- 提交 `787316cde7221fa3340badc85eff97074379ad96` 的完整CI（run `50939509266`）通过：协议回归、web注册回归、完整单元测试、Debug APK构建、APK内完整装备数据检查、测试APK上传全部成功。
- 同一提交的Android test server validation（run `50939509029`）也已通过：单元测试、Debug APK组装和APK上传均成功。
- Build Android Test Server App（run `50939509063`）成功。
- 这些是GitHub Actions自动化测试/构建结果，不代表真机连接游戏服验证。
