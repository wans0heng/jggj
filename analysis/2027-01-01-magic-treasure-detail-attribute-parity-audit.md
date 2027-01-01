# 2027-01-01 — 法宝详情关联与客户端属性配置一致性核查

## 用户提出的核查方向

3160 / 万物通达不能脱离法宝技能详情单独判断。必须从实际装备的法宝实例出发，追踪详情中的固有技能 ID、等级，再追到原始技能 Wrapper、被动效果和属性定义；同时验证服务端打包配置与客户端运行时配置是否为同一版本。

## 已确认的关联链

1. 法宝实例详情通过 `DItem.field19 = DMagicWeaponInfo` 承载。
2. `DMagicWeaponInfo.field9 = ExSkillList`，每项为技能 ID + 等级；`field10 = JobSkillList` 是另一份职业技能列表，不能混为法宝固有技能。
3. 服务端 `MagicWeaponEnergyCatalog.loadWeaponDefaults()` 会重新读取原始 `conf_Equipment.exSkill` 与 `exSkillLevel`，并校验两数组长度，再构建 `exSkillList`。这比仅依赖静态 TSV 的首技能值更接近原始详情来源。
4. 技能 Wrapper 由 `MagicCatalog` 从 `conf_MagicWrapper` 读取，使用 `skillId + level` 找到对应 Wrapper SN；被动效果应继续读取该 Wrapper 的 `passiveSkills`，再查 `conf_MagicPassiveEffect`。
5. 对已审计的法宝技能 `skillId=100001, level=1`，对应 Wrapper `sn=10000101`、`skillType=5`、`job=0`，没有 `passiveSkills`。它是通用法宝技能 Wrapper，本身没有证据关联到鬼王被动 4602。
6. `460201/460202/460203` 是技能 `4602` 的被动效果，Wrapper `job=4`，属性源 ID 为 `3161`。这条链不能仅因八卦神掌公式读取 `attr(3160)` 就自动嫁接到法宝技能 100001。

## 3160 与客户端属性配置的差异风险

- 原始 `conf_Attribute.sn=3160` 名称为 `tsWanwutongda`，描述为“万物通达，鬼王，天书”；其 `valueId=3161`、`percentId=3162`。
- `conf_Formula.sn=10000101` 读取的是 `attacker.attr(3160)`。这是公式属性访问键。
- 被动表的 `attrId=3161` 属于属性配置引用；它不是已证明的公式访问键，也不能按数值相邻关系直接映射。
- 当前服务端 `EquipmentAttributeCatalog.attributeKey(3161)` 没有映射；测试也明确保持该 ID 未映射。当前 `MagicPassiveAttributeCatalog.bonuses()` 没有职业参数，且 `roleAttributes()` 未启用此投影。
- 当前已检查的原始客户端 SQLite 证据来自固定版本资源；现有仓库审计曾记录该 SQLite SHA-256 为 `beb71af2fc40ce7a349567740abc30b589da4842d622831d1ad5a0784c342092`。这只能证明被审计的配置文件内容，不能单独证明用户手机上运行客户端的配置/热更资源与服务端打包 SQLite 完全一致。
- 当前 APK 静态资源检查确认 `assets/config.bundle` 内有 SQLite TextAsset，`assets/script_lib.bundle` 内有 ClientPatch DLL；但此前全量 Bundle 元数据检查未能从普通 UI Bundle 中直接恢复属性运行时实现。已有 `inspect-magic-treasure-ui-assets.yml` 工作流会提取指定原版 APK 的 ClientPatch DLL、法宝 UI prefab 与脚本资源，仍需检查对应工作流产物才能确认客户端运行时读取链。

## 必须完成的对照表

针对每一件法宝，逐项对照：

| 层级 | 必须核对的数据 | 验收条件 |
|---|---|---|
| 法宝实例 | itemSn、itemId、装备槽311 | 详情与战斗引用同一件已装备法宝 |
| 法宝详情 | ExSkillList / JobSkillList 的 ID、等级 | 明确固有技能与职业技能边界 |
| 技能包装 | conf_MagicWrapper.sn、skillId、level、job、passiveSkills | 技能 ID/等级精确命中唯一 Wrapper |
| 被动效果 | conf_MagicPassiveEffect.sn、type、attrId、attrBaseValue | 只应用 Wrapper 明确引用的被动 |
| 属性定义 | conf_Attribute.sn、valueId、percentId、名称、单位 | 区分公式访问键、固定值键、百分比键 |
| 客户端运行时 | EProp/属性访问器、配置 SQLite 版本与热更覆盖 | 确认客户端详情、属性面板、战斗实际读取同一语义 |
| 服务端战斗 | roleAttributes、技能公式输入、伤害日志 | 与客户端属性面板/战斗结果使用同一有效值 |

## 后续执行顺序

1. 从实际法宝详情序列化和原始 `conf_Equipment.exSkill/exSkillLevel` 两侧列出所有固有技能，逐个解析 Wrapper；不要用首技能 TSV 字段替代完整列表。
2. 同时解析 `JobSkillList`，确认其来源和用途，防止把职业技能被动误算到法宝固有技能。
3. 对每个 Wrapper 的 `passiveSkills` 做精确闭环；如果技能 Wrapper 没有引用被动，则不能把其他职业技能被动套进来。
4. 从指定客户端 APK 的 `config.bundle` 提取 SQLite，和服务端 APK 实际打包的 SQLite 比较 SHA-256、表结构及关键行；同时检查 ClientPatch DLL 的 EProp 访问器与配置加载逻辑。
5. 只有确认客户端 `valueId=3161` 对应的运行时属性访问键后，才决定如何把它投影到公式所读的 `3160`。如果客户端配置版本不同，先修复配置来源/版本对齐，不先改公式映射。
6. 增加回归测试：法宝技能 100001、非鬼王角色、鬼王角色、无被动 Wrapper、客户端/服务端配置哈希不一致；确保 job=4 被动绝不泄漏到其他职业。

## 当前结论

目前能证明的是：法宝详情的固有技能列表确实有明确的原始配置入口；八卦神掌 100001 的 Wrapper 与鬼王被动 4602 是两条不同的配置链。客户端属性配置与服务端配置是否完全一致仍未验证，因此 3160 公式贡献当前缺失应继续保持显式诊断，不能通过猜测映射修补。

本次只新增审计记录，不修改生产逻辑，不发布 APK。
