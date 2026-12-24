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
