# 2026-12-21 — Combat formula and equipment attribute integration

This note supersedes the earlier attack-only follow-up.

## Verified original source

- `EProp.cs`: attack=70, attackMin=130, attackMax=140, crit=150, critDef=160, critDegree=170, critDegreeDef=180, injuryRelief=760, damageAddition=770, divinePower=1180, divineProtection=1190, skillAttackBuff=1200.
- `conf_Attribute.tsv`: `valueId` links equipment baseAttr keys to those EProp keys (e.g. 131→130, 141→140, 151→150, 771→770).
- `conf_Formula.tsv`: formula 1002 is the skill damage formula and 1003 is the basic attack formula. Both use a random attack sample between 130 and 140; formula 1002 additionally uses skillAttackBuff 1200.
- `conf_Equipment.tsv`: supplies aligned `baseAttr`, `baseAttrSectionMin`, and `baseAttrSectionMax` arrays. The original C# equipment aggregation uses `baseAttrSectionMin`.

## Kotlin implementation

- `EquipmentCatalog.kt` now parses the attribute key/min/max arrays from the complete configured equipment table.
- `EquipmentAttributeCatalog.kt` maps the verified valueId keys and sums base equipment values plus confirmed `equip_random` affixes by itemId. Pending reroll values remain inactive until confirmation.
- `CombatDamageFormula.kt` samples the attackMin..attackMax range for each hit and applies attack, target defense, fixed damage addition, target fixed reduction, skill attack, multiplier and minimum damage.
- `GameTcpProtocolServer.kt` applies equipment attack and fixed-damage bonuses during combat. It uses configured monster defense plus target fixed injury relief (760), percentage damage reduction (1190), and sufferMoreDamage (3110) from the creature common-attribute catalog.
- Basic attack motion IDs 101–115 use formula 1003 and omit skillAttackBuff; skill casts use formula 1002 and include it.
- The same equipment-aware attribute snapshot is used for 61351 and 60013. HP/MP caps are recalculated after login, put-on, take-off and level-up.

## Critical handling boundary

Critical-related properties are mapped and synchronized. The supplied 1002/1003 formula text does not define how to roll a critical hit or calculate the critical multiplier. No critical-hit algorithm is fabricated; that remains a separate source investigation.

## Tests and verification

Regression tests cover attribute parsing, mapping, aggregation, shared snapshot merge, attack-range endpoints/intermediate sample, fixed damage, defense, skill attack, damage multiplier and minimum damage. Check the latest GitHub Actions run before claiming success. No real-device validation is claimed here.

## Formula selection and build record

- Original `conf_Magic.tsv` identifies magic SN 101–115 as the basic attack motion group (`skillType=2)); Kotlin excludes the skill-damage bonus 1200 for this group and applies it to skill casts, matching the distinction between formulas 1003 and 1002.
- Latest implementation commit: `260a20305f4ef835fd78458b0be541157b79a38b`.
- Android Test Server CI full unit-test step: passed (run 50727734008).
- Signed APK build and complete equipment-data verification: passed (run 50727734021).
- Test APK: `testserver-v0.5.47`, versionCode 99; SHA-256 `d714e97ae9f0ebf72313ab6adf5b6cb07c6292e8850b948862e6ce75fab872b1`.
- Validation workflow run 50727734011 was still running when this note was updated.
- No real-device combat or critical-hit behavior is claimed.
