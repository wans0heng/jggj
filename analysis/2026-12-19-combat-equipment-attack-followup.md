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
- Current implementation commit: `d02a56383a5ebfb4e8005edc29f189fbcbe9b445`.
- Test app version is bumped to `0.5.48`, versionCode `100`.
- Latest full CI run 50729312705, validation run 50729312603, and signed APK build run 50729312629 were still in progress when this note was updated. Do not distribute the earlier 0.5.47 APK as containing this complete update.
- No real-device combat or critical-hit behavior is claimed.
