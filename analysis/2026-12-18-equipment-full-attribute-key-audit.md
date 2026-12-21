# 2026-12-21 — Equipment attribute mapping audit (corrected)

## Authoritative source evidence

The earlier audit treated several equipment keys as unconfirmed because it only inspected the old `Equip.cs` panel mapping. The complete supplied source archive also contains:

- `ZxProtocol/Messages/EProp.cs`: defines the runtime property keys, including `attackMin=130`, `attackMax=140`, `crit=150`, `critDef=160`, `critDegree=170`, `critDegreeDef=180`, `damageAddition=770`, and `attackRange=1320`.
- `ZxGame/data/all_conf/conf_Attribute.tsv`: its `valueId` column links the equipment source key to the EProp property SN. For example, attackMin has `sn=130,valueId=131`; attackMax has `sn=140,valueId=141`; damageAddition has `sn=770,valueId=771`.
- `ZxGame/data/all_conf/conf_Formula.tsv`: formulas 1002 and 1003 explicitly consume attack(70), random attackMin(130)..attackMax(140), defense(90), fixed damage addition(770), fixed damage reduction(760), and skill attack. Formula 1002 additionally consumes attacker 1180/1200 and defender 1190/3110 modifiers.

## Verified source-key mappings

| conf_Equipment baseAttr key | EProp key | Meaning |
|---:|---:|---|
| 11 | 10 | HP limit |
| 21 | 20 | XP/energy limit |
| 71 | 70 | Attack |
| 91 | 90 | Defense |
| 111 | 110 | Hit |
| 121 | 120 | Dodge |
| 131 | 130 | Attack minimum |
| 141 | 140 | Attack maximum |
| 151 | 150 | Critical chance/value |
| 161 | 160 | Critical resistance |
| 171 | 170 | Critical damage |
| 181 | 180 | Critical damage reduction |
| 761 | 760 | Fixed damage reduction received |
| 771 | 770 | Fixed damage dealt increase |
| 1161 | 1160 | Skill hit |
| 1171 | 1170 | Skill dodge |
| 1181 | 1180 | Damage dealt increase |
| 1191 | 1190 | Damage received reduction |
| 1201 | 1200 | Skill damage increase |
| 1261–1301 | 1260–1300 | Control resistances |
| 1321 | 1320 | Attack distance (not attackMin/attackMax) |
| 1671 | 1670 | Slow resistance |
| 3111 | 3110 | Damage received increase |

Mappings are sourced from `conf_Attribute.valueId` and `EProp`, not guessed from numeric proximity. PercentId-only values such as 12, 72, 152 and 712 are not treated as valueId mappings.

## Original equipment data distribution

The full Debug `conf_Equipment.tsv` contains 20,068 rows. Among nonzero `baseAttrSectionMin` entries, the supplied source has:
- key 131 / attackMin: 2,029 records
- key 141 / attackMax: 2,029 records
- key 151 / critical: 16 records
- key 761 / fixed damage reduction: 21 records
- key 1321 / attack distance: 1,840 records
- key 771 / fixed damage addition: no nonzero base-equipment rows in this table snapshot, but `conf_EquipmentAttribute.tsv` includes 771 in the random affix pool. Confirmed affix values are now aggregated from the equipped-item random ledger and applied as EProp 770.

The catalog uses `baseAttrSectionMin` for equipment values, matching the original `Equip.cs` aggregation behavior. The equipment's attackMin and attackMax attributes are then used as a per-hit random interval by the combat formula; this is separate from rolling random equipment attributes.

## Combat formula contract

- Formula 1003 (basic attack): `max(minDamage, max(0, attack + random(attackMin, attackMax) - defense + damageAddition - injuryRelief + skillAttack) * (1 + damageDealt - damageReceived + targetModifiers))`.
- Formula 1002 (skill): same base expression, with the additional skill-damage modifier.
- Kotlin loads the mapped target-side attributes from `conf_CreatureCommonAttr.tsv`: defense(90), fixed injury relief(760), divineProtection(1190), and sufferMoreDamage(3110). The current source snapshot has nonzero values for 760 and 1190; 3110 is mapped but has no nonzero creature rows in this snapshot. The bundled creature catalog now carries the complete mapped attribute pairs for the 893 creature templates with positive HP, rather than only the original HP/attack/defense projection.
- Critical-related properties are mapped and synchronized. Formulas 1002/1003 do not themselves specify a critical roll or critical multiplier procedure, so the server does not invent one.

## Kotlin implementation

- `EquipmentCatalog.kt` parses the full baseAttr/min/max arrays.
- `EquipmentAttributeCatalog.kt` aggregates source-key values into EProp keys and merges them into the shared attribute snapshot.
- `CombatDamageFormula.kt` rolls an injected attack-range sample and applies fixed damage, defense, skill attack, multiplier and minimum damage.
- `GameTcpProtocolServer.kt` uses the same equipment-aware snapshot for 61351 and 60013, and recalculates HP/MP caps after login, equip, unequip and level-up.

## Verification status

Unit tests have been added for source array parsing, mapping, aggregation, snapshot merge, attack-range boundaries, fixed damage, defense, skill attack, multiplier and minimum damage. CI results must be checked on the latest branch commit before claiming build success. No real-device combat or critical-hit test is claimed.
