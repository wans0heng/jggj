# 2027-01-01 All treasure-skill effect configuration audit

Source: original client SQLite `textasset-318294304277049147-1.bin.sqlite`, SHA-256 `beb71af2fc40ce7a349567740abc30b589da4842d622831d1ad5a0784c342092`. Queried directly from the SQLite, not inferred from display text.

## Coverage

- `conf_MagicWrapper.skillType=5`: 112 wrappers across 18 treasure skill IDs.
- Skill IDs 100001–100014 have six levels each; 100015–100018 have seven levels each.
- The 18 skills resolve to distinct localized names and effect chains.
- The effect references contain 194 distinct Aura IDs; 156 have a matching `conf_AuraEffect` row. Missing effect rows must not be fabricated.
- Effects are not all delayed numeric damage. The source includes immediate hit formulas, multi-stage damage, hit Auras, caster Auras, control/debuffs, periodic HP loss, periodic MP loss, and self-buffs.

## Skill map

| Skill ID | Client name | Levels | Source effect pattern |
|---:|---|---:|---|
| 100001 | 八卦神掌 | 6 | Main damage plus a level-specific 2-second delayed one-shot damage (10, 20, 30, 40, 50, 60). |
| 100002 | 否极泰来 | 6 | Main damage with five possible target control/debuff Auras: stun, charm, weakness, sleep, root; 4-second duration. |
| 100003 | 江山如画 | 6 | Main damage plus target 禁食 Aura; 3-second duration. Aura SN changes by level. |
| 100004 | 万毒噬天 | 6 | Three effect slots: critical-hit Auras, critical-damage Auras, and a 100-ms delayed damage/bleed effect. Bleed Aura lasts 4.5 seconds and ticks every second; source description scales its total HP loss by target level from 250% to 1500% across six levels. |
| 100005 | 玉净天华 | 6 | Main damage plus a caster-side Aura; source Aura duration 500 ms. |
| 100006 | 宝塔镇河妖 | 6 | Caster attack buff (12 seconds) plus target HP and MP drain Auras (30.5 seconds, 1-second tick). MP drain formulas use `calc.tickCnt` and `calc.maxTickCnt`, including a final-tick adjustment. |
| 100007 | 烈焰血羽 | 6 | Main damage plus target defense-reduction Aura “击破” (6 seconds). Formula references job passive attribute 3120. |
| 100008 | 四灵血咒 | 6 | Two target Auras: “击破” (8 seconds) and “虚弱” (2 seconds), with a separate main damage formula. |
| 100009 | 摄魂夺魄 | 6 | Main damage plus a short target-side special Aura (500 ms); formula references job passive attribute 3130. |
| 100010 | 刹那芳华 | 6 | Main damage with a target-resource conditional multiplier plus a short target-side special Aura (500 ms); formula references job passive attribute 3130. |
| 100011 | 六合纵横 | 6 | Main damage formula; no hit/caster Aura listed. Formula references job passive attribute 3140 and current-MP ratio. |
| 100012 | 流星赶月 | 6 | Main damage plus “羁绊” Aura (4.5 seconds); formula references job passive attribute 3140 and current-MP ratio. |
| 100013 | 法海轮回 | 6 | Main damage plus a caster-side Aura (500 ms); formula references job passive attribute 3150. |
| 100014 | 金刚降魔 | 6 | Caster-side Aura plus target sleep Aura (2 seconds). |
| 100015 | 噬血珠 | 7 | Main damage plus five effect families: weakness, soul-drain/trigger, damage reduction, MP loss, and lifesteal. Values/durations are level-specific. |
| 100016 | 摄魂 | 7 | Main damage plus stun, attack reduction, and critical-related debuff Auras. Durations scale by level. |
| 100017 | 噬魂 | 7 | Main damage plus stun, weakness, 禁食, and lifesteal Auras. Durations/values scale by level. |
| 100018 | 天琊 | 7 | Three damage stages at 0, 330, and 660 ms. Each level has three separate damage formulas and changing target/caster Auras (curse, dispel, defense reduction, critical buff). |

## Important attribute clarification

The source `conf_Attribute` rows identify these as numeric combat attribute keys, not effect IDs:

| Attribute key | Source name | Source description |
|---:|---|---|
| 3120 | tsQuwu | 驱物，鬼王，天书 |
| 3130 | tsYubao | 驭宝，合欢，天书 |
| 3140 | tsQuwufajue | 驱物法诀，青云，天书 |
| 3150 | tsYuwushentong | 驭物神通，鬼王，天书 |
| 3160 | tsWanwutongda | 万物通达，鬼王，天书 |

Treasure damage formulas explicitly read these attributes. For example, 100001–100006 use 3160; 100007 uses 3120; 100009–100010 use 3130; 100011–100012 use 3140; 100013 uses 3150. Therefore 3160 is a formula input/attribute key, not the ID of the 乾坤之伤 effect. The 乾坤之伤 delayed effect chain remains 10000121–10000126.

The corresponding passive effect rows are job-scoped:
- 3121 is granted by skill 1702, wrapper job 1.
- 3131 is granted by skill 2502, wrapper job 2.
- 3141 is granted by skill 3502, wrapper job 3.
- 3151 is granted by skill 4502, wrapper job 4.
- 3161 is granted by skill 4602, wrapper job 4.

The role's current profession SN resolves through `conf_TransJob.basicJob`. Server-side passive projection must filter by that job before mapping `conf_Attribute.valueId` back to the attribute key; it must never merge every job's passives into every character.

## Server implementation status

- 0.5.139 includes a source-driven resolver and delayed one-shot execution for positive constant delayed formulas. This covers the confirmed 八卦神掌 乾坤之伤 chain, not all treasure effects.
- The server branch now maps the verified passive value IDs 3121–3161 to 3120–3160 and projects only learned passive effects whose wrapper job matches the role's current `conf_TransJob.basicJob`.
- A full 112-wrapper audit script was added to the 0.5.140 build workflow. Its first run exposed a parser bug: `hitAura` and `casterAura` are packed little-endian integer arrays, not scalar integers. The parser was corrected to decode the arrays and resolve each Aura and AuraEffect row.
- The 0.5.140 build has not yet passed the corrected audit and has not been published. No claim is made that the other 17 skill chains are already executing correctly.

## Remaining implementation work

1. Evaluate each source damage formula with the actual role/target attributes, including conditional and multi-hit formulas.
2. Apply each effect's hitAura/casterAura to the correct target/owner, with source duration and conflict rules.
3. Implement AuraEffect types 1/2/3/4/8/42 according to their source semantics, including HP/MP periodic ticks and final-tick adjustments.
4. Preserve effect slot order and delay for multi-stage skills such as 100018.
5. Add unit tests for each effect family and validate with combat logs before calling the full treasure-skill set fixed.
