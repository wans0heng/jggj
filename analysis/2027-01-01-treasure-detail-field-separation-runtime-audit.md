# 2027-01-01 — 法宝详情技能字段组包核查与日志增强

## 原始 Wrapper 全等级核查

从原始配置审计产物 `original-passive-skill-attribute-audit` 中读取了法宝技能100001的全部六条 Wrapper：

- Wrapper `10000101` 至 `10000106` 对应 skillId=100001、level=1..6、skillType=5、job=0。
- 六条记录的 `passiveSkills` 都是空数组。
- 六条记录的 `activeSkills` 都是单个技能编号，分别对应同一技能的战斗等级编号；因此详情技能本身与实际战斗技能编号是不同层级，不能把 Wrapper SN、skillId 和 activeSkills 的战斗 SN 混为一谈。
- 对照鬼王技能4602，Wrapper `460201/460202/460203` 为 job=4，且各自引用被动效果；它们不在100001的固有技能详情链中。

## 服务端详情组包源码核查

`GameTcpProtocolServer.dMagicWeaponInfoBytes()` 当前明确分开组包：

- field9：遍历 `defaults.exSkillList`，每个元素写入技能 ID 和等级。列表来自原始 `conf_Equipment.exSkill/exSkillLevel`。
- field10：遍历角色法宝灌魔数据中的 `JobSkillList`，写入独立的技能 ID 和等级。
- field11：单独写 `QiGuangSn`，它不是技能列表。
- field12：法宝归属 roleId。

这说明服务端协议层没有把 JobSkillList 合并进 ExSkillList。若客户端把职业技能被动显示在法宝固有技能详情区域，下一步应在客户端 ItemInfo / MagicTreasure UI 的 field9、field10 消费路径查找字段误读或列表绑定错误。

## 新增诊断日志

提交 `535e3ec057c454fc6456923c763ae820ac9b1b77` 在 `dMagicWeaponInfoBytes()` 增加一条日志：

`法宝详情技能列表隔离`

记录法宝 itemId/itemSn、field9 ExSkillList 数量与完整技能ID:等级、field10 JobSkillList 数量与完整技能ID:等级，以及独立的 QiGuangSn。该日志不改变协议字段或技能选择逻辑，目的是让下一份客户端/服务端日志可以直接确认服务端实际发出的两份列表。

## 构建状态与限制

本次提交只进入分支 `fix-server-log-export-complete`。当前可用 GitHub 工具没有 workflow_dispatch / Actions dispatch 能力，提交后查询未返回新的 workflow run；因此没有声称已构建，也没有发布 APK。仓库 app/build.gradle 当前版本为 versionCode 191 / versionName 0.5.139，后续若触发构建应继续使用该版本，不要覆盖0.5.138。

## 3160 属性问题仍未越过的证据边界

原始配置已经证明 `conf_Attribute.sn=3160` 的 `valueId=3161`、`percentId=3162`；被动表中鬼王4602引用的是 attrId=3161；八卦神掌公式读取 `attacker.attr(3160)`。这些数字关系提示 valueId 与公式访问键可能存在映射，但不能仅凭相邻编号证明映射规则。客户端 EProp 访问器和客户端/服务端 SQLite 实际版本哈希仍需真实提取结果确认。继续保持被动属性投影关闭，不把鬼王属性注入所有职业。
