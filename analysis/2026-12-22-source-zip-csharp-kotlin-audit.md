# 2026-12-22 源码.zip：原始 C# 与 Kotlin 对照审计

## 范围与方法

- 输入：用户本轮上传的 `源码.zip`（约 157 MB，7,044 个归档条目）。
- 本地检查：读取 ZIP 目录，选择性提取原始 C# 业务文件及 `data/all_conf` 配置；没有把整个归档或构建输出导入仓库。
- Kotlin 对照：读取 `wans0heng/jggj` 的 `server-0.5.17-protocol-repair` 分支。
- 本报告只记录可从源码/配置直接验证的事实；“原版代码已经实现”与“配置定义了效果”分开判断。

## 一、确认的关键差异

### 1. 装备属性和战斗

**原始 C# 当前实现（源码.zip）：**
- `ZxGame/Equip.cs:181-193` 的 `EQUIP_PANEL_KEY` 只映射 `11→10、711→710、71→70、91→90、111→110、121→120`。
- `ZxGame/Equip.cs:195-228` 读取 `conf_Equipment.baseAttr` 与 `baseAttrSectionMin`，按已映射键累加；没有使用 `baseAttrSectionMax` 做区间抽样，也没有把随机属性账本合入这段战斗属性汇总。
- `ZxGame/Combat.cs:129-137` 的实际伤害计算仍是 `15 + EquipCombatBonus(70) + skillAttack`，然后应用 `minDamage`；当前代码没有把目标防御、装备攻击区间、固定伤害增减和伤害倍率完整接入。其注释明确把多个属性项当作无来源而置零。

**当前 Kotlin 实现：**
- `EquipmentCatalog.kt` 已解析 `baseAttr`、`baseAttrSectionMin`、`baseAttrSectionMax`，并检查数组长度一致。
- `EquipmentAttributeCatalog.kt` 使用明确的 `conf_Attribute.valueId` 映射表，范围比 C# 的旧映射更完整；合并已穿戴装备基础属性和随机属性 `Confirmed`，不激活 `Pending`。
- `CombatDamageFormula.kt` 已实现攻击区间抽样、目标防御、固定伤害加成/减免、技能攻击和 1002/1003 伤害倍率结构。
- 因此这里不是 Kotlin 对旧 C# 的逐行照搬，而是基于原始配置/公式对 C# 旧实现缺口做了扩展。攻击区间与减伤映射需要以配置字段及 `conf_Formula` 为证据，不应声称这些能力原本已存在于 C# 的 `Combat.cs`。

### 2. 装备随机属性

- C# `ZxGame/EquipRandom.cs:158-171` 处理 37428 初始化；`174-205` 处理 37429 重铸并生成待确认值；`208-224` 处理 37431 确认/放弃。
- C# `Equip.cs` 的 `EquipCombatBonus` 目前只读取装备基础配置，没有从随机属性账本读取已确认值。
- Kotlin `EquipmentAttributeCatalog.bonusFromLedger` 只读取当前穿戴 itemId 对应的 `Keys` 与 `Confirmed`，不读取 `Pending`。这属于 Kotlin 新增的属性生效闭环，需继续通过装备穿脱、重铸确认后的属性同步和实机战斗验证。

### 3. 称号物品 310601：已定位真实配置，使用效果仍缺处理

原始配置明确给出：
- `conf_Item.tsv` 中 `310601` 名称为“初入江湖”，`useEffect` 为 `["addTitle","1001","-1"]`。
- `conf_TitleContent.tsv` 中 `1001` 是“初入江湖”称号；穿戴属性类型为 `[71,11,711,91]`，数值为 `[2,6,6,1]`。
- `ZxGame/Title.cs` 实现了称号解锁状态、登录同步、31424/31425 穿戴/卸下、31435/31436 特效开关、31417/31418 特殊称号升级等流程。
- 但 `ZxGame/Item.cs:71-103` 的 `HandleItemUse` 只在 `conf?.HpHeal > 0` 时应用回血；没有处理 `useEffect=addTitle`。因此不能把“C# 有 Title.cs”误认为“使用 310601 已经会激活称号”。
- 当前 Kotlin `GameTcpProtocolServer.kt` 的 `CS_ITEM_USE` 分支只支持已实现的回血物品；对其他效果拒绝且不扣物品。当前 Kotlin 文件中没有 31424/31425、31421、31432 等称号协议处理分支。
- 结论：310601 的无效果问题已经有明确根因方向：Kotlin 缺少称号状态/协议，且 C# 的通用物品使用入口也没有执行 `addTitle`。正确修复应以 `conf_Item.useEffect` 为入口，验证拥有物品和数量后，原子地解锁称号 1001、扣除物品、持久化并发送称号解锁/背包变化/使用结果；重复使用应幂等，不能重复扣除或重复授予。穿戴属性只在称号穿戴后合并，不能在激活时直接当作装备属性加入。

## 二、CI 状态（此前 0.5.48 对应提交 d02a563）

以下是 GitHub Actions 实际返回的结果：
- Android Test Server CI：run `50729312705`，成功；协议回归、Web 注册回归、完整单元测试、Debug APK 构建、完整装备配置校验均成功。
- Android test server validation：run `50729312603`，成功；单元测试与 Debug APK 构建成功。
- 签名 APK 构建：run `50729312629`，成功；永久签名构建、完整装备配置校验、版本化 APK 与校验和发布步骤均成功。

这些是云端自动化构建/测试结果，不代表已在真实 Android 设备上完成登录、称号使用或战斗验证。

## 三、归档安全与处理边界

- 归档含有 `gateway.pfx` 证书文件，以及大量 `bin/Debug` 构建输出。
- 本次没有提取、读取或复制 PFX 证书内容，也不会将其上传到 GitHub；不应把私钥/证书随源码提交。
- 本次只选择性提取业务 C# 文件和配置用于分析，没有把 7,044 个归档条目整体导入仓库。

## 四、建议的下一步顺序

1. 优先实现 `addTitle` 道具使用闭环：复用原始 `conf_TitleContent` 的称号定义和 314xx 协议契约，新增 Kotlin 称号持久化状态及测试。
2. 增加 310601 测试：未拥有、数量不足、首次成功、重复使用、重登后称号仍存在、穿戴/卸下及属性同步。
3. 继续审计 C# 与 Kotlin 的协议覆盖差异，优先检查称号、任务奖励、地图/副本线路、物品 useEffect 等用户已遇到的功能。
4. 每次代码修改后重新跑 GitHub Actions；设备端验证单独记录，不与 CI 混为一谈。
