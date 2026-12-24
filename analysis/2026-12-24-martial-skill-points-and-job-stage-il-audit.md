# 2026-12-24 客户端武学点数与职业阶段 IL 逆向核验

分支：`server-0.5.17-protocol-repair`

## 证据来源

GitHub Actions run `51576043392` 成功提取原始 APK 内 `ILProject`，artifact `original-scriptlib-martial-skill-il`。分析文件 `scriptlib-magic-treasure-il.txt`。

## 已确认的客户端实现

### 1. 点数来源

- `GOEGame.HeroMod::get_Inst`（`0x060066FA`）返回玩家 HeroMod 单例。
- `GOEGame.HeroMod::get_Level`（`0x06006704`）读取角色等级字段 `_level`（`0x040046C9`）。
- `GOEGame.ConfLevelup::Get`（`0x06003A4C`）按当前角色等级查询 `ConfLevelup` 配置。
- `GOEGame.ConfLevelup::skillPoint`（`0x04002CAB`）是 skillType=1 的基础点数。
- `GOEGame.ConfLevelup::bookPoint`（`0x04002CAC`）是 skillType=2 的基础点数。
- `GetMagicUpPoint`（`0x06007F24`）先清零三个输出累计值，按 skillType 将上述对应字段加入第一个累计输出，然后遍历当前武学/升级组数据继续计算累计点数。
- 因此，武学点数不能当作任意独立货币，也不能用固定值替代。服务端必须加载客户端同源的等级配置，并重现升级组累计算法。

### 2. 学习/升级条件

- `IsLevelCond`（`0x06007F93`）：当前角色等级必须达到目标武学 `requireLevel`。
- `IsMagicCond`（`0x06007F94`）：根据 `requireSkill` 找到前置武学，读取其当前等级，并结合目标升级等级差计算条件；不是简单判断“是否拥有前置技能”。
- `IsPointCond`（`0x06007F95`）：调用 `GetMagicUpPoint(skillType, jobLevel-1, ...)`，将目标配置 `needLastJobLevelTotalPoint` 与第一个累计点数比较。
- `IsMeetUpGradeCondition`（`0x06007F9A`）依次检查升级上限、角色等级、前置武学、累计点数，最后检查职业阶段。

### 3. 职业阶段字段

- `HeroMod::get_TransJobNum`（`0x06006710`）读取 `m_TransJobNum`（`0x040046D5`）。
- `IsMeetUpGradeCondition` 将目标武学的 `jobLevel` 与玩家 `TransJobNum` 比较。
- 这说明职业阶段条件不能直接拿角色等级或数据库 `profession` 字段代替。服务端需要确认并持久化与客户端 `TransJobNum` 等价的转职阶段数据。

## 尚未解决的配置来源

`ConfLevelup.Get` 通过配置框架按字符串键查询数据；当前 SQLite 表清单尚未证明存在对应 `ConfLevelup` 表。不能仅凭类名假定它就在现有 SQLite 中。下一步需要在原始客户端资源/配置包中定位该配置表及其实际字段值，再将它导入服务端配置目录。

## 服务端实现约束

1. 以客户端原始配置为权威，不能手写/猜测 `skillPoint`、`bookPoint`、转职阶段门槛。
2. 武学点数由角色等级配置和已学习武学升级消耗共同计算；不要在 `role_currency` 中伪造一个普通货币扣点流程。
3. 持久化客户端等价的转职阶段（`TransJobNum`），不能复用 `profession` 充数。
4. 学习/升级必须在事务中重新读取当前技能等级、条件与消耗，避免并发绕过条件。
5. 仍需单独解决 32903 请求键与技能槽 `realSn` 映射；不能在未确认客户端请求字段语义前猜测写库键。

本轮仅新增逆向证据记录，未改动运行时代码、未改动 ID1 法宝数据、未声称武学系统已可实机使用。


## 4. 学习协议字段语义（新增客户端 IL 证据）

- `GOEGame.SkillCultivate::OnCSMagicWrapperLearn`（`0x06007F13`）创建 `GOEGame.Message.CSMagicWrapperLearn`，依次写入 `SkillID` 与 `NextLevel`。
- 消息 ID 为 `32942`。消息属性 setter 分别写入 `SkillID`（field token `0x0400A8D4`）和 `NextLevel`（`0x0400A8D6`）。
- 客户端 `GetWrapperConfBySkillIdAndLevel(skillId, level)`（`0x06007F21`）通过 `ConfMagicWrapper` 的 `skillId + level` 查找 wrapper 配置。
- 因此 32942.field1 是 `skillId`，不是 wrapper `sn`，也不是技能槽 `realSn`；服务端必须先用 `(skillId,nextLevel)` 查到唯一客户端 wrapper，再以该 wrapper 的 `sn` 作为学习记录键。
- 当前 Kotlin `MagicCatalog` 已加载客户端 `conf_MagicWrapper` 的完整 2554 行，并已建立唯一 `(skillId,level)` 索引；可直接复用 `getBySkillIdAndLevel`，不能重复造映射或把 skillId 写进 `role_magic.magic_sn`。
- 学习响应消息 ID 为 `32943`，消息类型 `SCMagicWrapperLearn`，字段包括 `MagicSlot`、`SlotIndexList`、`AdditionLevelList`。客户端收到后刷新技能槽及其等级变化。
- 批量学习请求/响应分别为 `32946` / `32947`。请求字段为 `SkillListList`；响应字段为 `MagicListList` 和 `AdditionLevelList`。批量逻辑不能简单循环调用单条处理并分别提交，必须在同一事务内校验全部目标与累计点数。

## 5. 对 Kotlin 实现的直接影响

- 32942 解码器的 `skillId` 命名是正确的；真正缺失的是服务端 handler、条件计算、持久化事务和 32943 技能槽响应。
- handler 必须先调用 `MagicCatalog.getBySkillIdAndLevel(context, request.skillId, request.nextLevel)`；找不到配置时拒绝请求，不得把请求值直接写入技能表。
- 只有在完成客户端点数配置导入、`TransJobNum` 映射及条件计算后，才能开放学习写入。
- 32903 升级协议仍是独立问题：该请求键的客户端构造调用尚未定位，不能从 32942 的 SkillID 语义推断 32903.field1。


## 6. ProfessionSn 到 TransJobNum 的实际赋值链（第二轮 IL 结果）

客户端 `HeroMod::set_ProfessionSn`（`0x0600670F`）的 IL 已完整还原：

1. 把传入值写入 `HeroMod._professionSn`（`0x040046CE`）。
2. 调用 `ConfTransJob.Get(ProfessionSn)`（`0x060042B8`）。
3. 若配置存在，读取 `ConfTransJob.transNum`（`0x04003603`）；若不存在则使用 0。
4. 将结果写入 `HeroMod.m_TransJobNum`（`0x040046D5`）。
5. 把该值同步到 `MainHeroMod.TransJobLevel`。

因此阶段映射不是按职业类别或角色等级推算，而是精确查 `ConfTransJob` 配置的 `transNum` 字段。

仓库已有 `android-test-server/app/src/main/assets/data/trans_job_basic.tsv`，包含 `trans_job_sn/basic_job/trans_num` 三列，例如 `1001→1`、`1002→2`、`2001→1`。它与客户端的查找键和值语义一致；正式启用前仍应核对该 TSV 全量行与原始客户端 `ConfTransJob` 表逐行一致，并对缺失职业SN保留客户端的默认阶段0行为。

## 7. 点数配置资源缺口的进一步界定

`ConfLevelup` 的客户端字段已确定为 `skillPoint`、`bookPoint`，按角色等级 `sn` 查询。当前原始客户端 SQLite 资产 `original-client-config.sqlite` 已有完整哈希校验，但现有启动检查和表清单没有 `conf_Levelup` 表；因此不能直接假定通过现有 `OriginalClientConfigCatalog.query` 读取它。

仓库历史审计确认，原始源码包曾提供 `conf_Levelup.tsv`（SN 1..149 的角色等级经验阈值），但目前该 TSV 的现存审计摘录只记录 EXP 数据，没有记录 `skillPoint/bookPoint` 两列。不能拿 EXP 阈值文件或其他货币列替代武学点数。必须从原始客户端配置资源/源表中取得这两个字段的完整值，才能实现点数条件。


## 8. 服务端已落地的职业阶段读取

提交 `5b5554f` / `0016daa`：
- `ProfessionCatalog.transJobNum(context, professionSn)` 直接从原始客户端 SQLite 的 `conf_TransJob` 表按 `sn` 查询 `transNum`。
- 缺失配置行时返回客户端 setter 对应的默认值 0。
- 增加 `clientTransJobNum` 纯函数和单元测试覆盖缺失行默认值。
- 这一步只提供权威阶段读取函数，尚未把它接入 32942 学习 handler；也没有更改现有角色数据或技能等级。
- 对应 CI / APK 构建与独立 validation 正在执行，待结果确认。


## 9. 点数配置已从原始 SQLite 资源恢复（2026-12-24 更新）

更正第 7 节的早期判断：之前列举的 SQLite 表清单不完整。直接从 CI 构建的 APK 解出 assets/data/original-client-config.sqlite 后，确认数据库共有 527 张表，包含 conf_Levelup：

- 列：sn, exp, vigorExp, OfflineExp, CreatureSpawnMethodZp, CreatureSpawnMethodXp, KilledExpLimit, skillPoint, bookPoint。
- 行数：200，等级键连续覆盖 1..200。
- skillPoint 范围 1..200；bookPoint 范围 0..48。
- 等级 1 为 1/0；等级 15 为 15/1；等级 200 为 200/48。
- OriginalClientConfigCatalog 启动校验已加入 conf_Levelup == 200，新目录 MagicProgressionCatalog 从原始 SQLite 读取两列并拒绝缺失等级、重复等级和负数点数。

客户端 IL GetMagicUpPoint（0x06007F24）确认：skillType=1 加 ConfLevelup.skillPoint，skillType=2 加 ConfLevelup.bookPoint。此表仅给出角色等级对应的基础点数池；客户端随后还遍历已学习 wrapper，调整剩余点数及当前/前阶段累计点数，不能把基础点数直接当作可用余额。

## 10. 完整学习条件字段纳入服务端目录

提交 3dd316b 扩展 MagicDefinition，从客户端 conf_MagicWrapper 同时加载：

- requireSkill：前置 wrapper SN。
- needLastJobLevelTotalPoint：前阶段累计点数门槛。
- job、jobLevel：职业/转职阶段字段。
- 原有 requireLevel、maxLevel、skillType。

原始 SQLite 实际 skillType 有 1..7 多种类型，不能把所有 wrapper 都按普通武学点数处理。客户端 IsMeetUpGradeCondition（0x06007F9A）按顺序检查升级上限、角色等级、前置武学、点数、jobLevel <= HeroMod.TransJobNum。get_TransJobNum（0x06006710）直接返回字段 m_TransJobNum，与 set_ProfessionSn 写入的 ConfTransJob.transNum 一致。

以上只是把原始条件数据和阶段字段接入目录；完整 GetMagicUpPoint 累计逻辑、IsMagicCond 前置等级算法、32942 单条/32946 批量 handler 仍待完成，不代表学习功能已可实机使用。
