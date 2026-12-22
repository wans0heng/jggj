# 2026-12-22 APK 原始物品/装备配置二次核验

## 权威数据源
- Release asset: `ZZ-Perf227-Dual-test-1.zip` (Asset ID `885431640`)
- APK SHA-256: `0dd75f7b196127c6557a594441510554f4e2e4b28f321254561dcbbc54af8d3f`
- SQLite SHA-256: `beb71af2fc40ce7a349567740abc30b589ad4842d622831d1ad5a0784c342092`
- SQLite integrity_check: `ok`
- `conf_Item`: 4,562 rows; `conf_Equipment`: 7,147 rows; `conf_EquipmentPos`: 22 rows; `conf_Drugs`: 32 rows; `conf_Aura`: 3,021 rows; `conf_AuraEffect`: 1,576 rows; `conf_Award`: 4,812 rows.

## BLOB 编码核验
`conf_Item.useEffect` 是长度前缀字符串数组：4-byte little-endian 元素数量，之后每个元素为 1-byte UTF-8 字节长度及字符串内容。4,562 条记录全部解码成功，172 条非空效果，0 条解码错误。物品名称 `itemName` 采用 1 个字符串的同类数组编码。
装备多个属性数组字段采用 4-byte little-endian 元素数量，随后是对应数量的 4-byte little-endian int32。例如装备 10000001 的 `baseAttr` 解码为 [72,12,712,152]，min/max 分别为 [10000,1000,1000,10000]。不能把装备数组当 UTF-8 字符串解析。

## APK useEffect 完整分布
| useEffect | rows |
|---|---:|
| do_award | 54 |
| addTitle | 46 |
| *do_hp_increase | 12 |
| *do_mp_increase | 12 |
| *gotomap | 10 |
| *addAura | 9 |
| *do_hp_full | 6 |
| *do_nrg_full | 6 |
| *do_mp_full | 4 |
| treasure_box | 3 |
| addMagicTreasureEXP | 2 |
| *reduceEvil | 2 |
| do_changeName | 1 |
| addWarOrderExp | 1 |
| do_chooseNew | 1 |
| acceptQuest | 1 |
| citywarSiege | 1 |
| openRift | 1 |
| **合计** | **172** |

另有 `itemDirectlyUse=1` 的 7 条物品：1101、1102、1103、1115、1171、203905、205943。不可将直接使用标记等同于 `useEffect`。

## 已验证关联样例
- 203644: `*gotomap,301`，说明文本为河阳回城符；目标地图 301。
- 203645: `*gotomap,302`。
- 203653: `*gotomap,306`。
- 203479: `*do_hp_increase,427`，需关联 `conf_Aura` / `conf_AuraEffect`。
- 203981: `acceptQuest,26002`。
- 310601: `addTitle,1001,-1`。
- 203388: `do_award,0,203388`，不能仅根据效果名推断奖励结构，需继续关联 `conf_Award`。

## 当前 Kotlin 分支资源缺口
分支 `server-0.5.17-protocol-repair`：
- `ItemRecoveryCatalog.loadConfigs()` 优先尝试 `items_full.tsv.gz.b64`，不存在时退回 2,991 行 `items_functional.tsv.gz.b64`；`parseFullSourceItems` 本身也把记录数固定为 2,991。此资源不是 APK 的 4,562 行 `conf_Item`。
- `ItemEffectCatalog` 只载入若干功能投影（HP heal、full HP/MP、固定奖励、定时恢复、少量称号）；未建立 18 种效果的全量分类目录。
- `EquipmentCatalog` 固定引用旧 TSV 的 20,068 行、7,923,313 bytes 和旧 SHA-256；APK SQLite 的原始 `conf_Equipment` 只有 7,147 行，数据格式为二进制数组，旧 TSV 不能冒充 APK 权威资源。
- 以上确认了资源入口与 APK 原始配置不一致；但不能仅凭配置缺口断言所有使用/穿戴失败都由此造成。

## 安全边界与下一步
1. 先建立 APK SQLite 原始资源单一权威包和 manifest，保留数据库原始字节，不做有损转换。
2. 生成完整、可复现的解码器与校验：表行数、列数、SN 唯一性、BLOB 解码错误数、源 APK/DB SHA。
3. 逐个效果关联 `conf_Aura`、`conf_AuraEffect`、`conf_Award`、任务、地图和其他引用表；不能按名称猜实现。
4. 再审计 Kotlin 30002/37402 分发、参数解码、校验、事务、扣物、响应、同步和持久化。
5. 未知效果/装备配置必须明确拒绝且不扣物、不改状态；失败不能回成功响应。
6. 本文仅为资源证据记录；未修改运行逻辑，未声称真机验证通过。
