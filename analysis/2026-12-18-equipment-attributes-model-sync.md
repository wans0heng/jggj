# 2026-12-21 — Equipment attributes and model synchronization

## Separation of responsibilities

Equipment inventory ownership, equipment-slot snapshots, visual model updates and character-stat bonuses are separate concerns. Stat activation must not alter item ownership or model slot serialization.

## Attribute source and mapping

- Read `baseAttr` and `baseAttrSectionMin` from the complete configured `conf_Equipment.tsv`.
- Map source keys using `conf_Attribute.valueId` to `EProp` keys.
- Verified mappings include 131→130 attack minimum, 141→140 attack maximum, 151→150 critical, 161→160 critical resistance, 171→170 critical damage, 181→180 critical damage reduction, and 771→770 fixed damage addition.
- 1321→1320 is attack distance, not attackMin or attackMax.
- PercentId-only keys are not inferred as valueId mappings.

## Runtime behavior

- Base equipment bonuses are aggregated from the full `conf_Equipment` arrays.
- Confirmed random affixes are also aggregated from the `equip_random` ledger by equipped itemId, using `Keys` and `Confirmed`. Pending rerolls are deliberately excluded.
- Random attribute keys are mapped through the same verified `conf_Attribute.valueId` table; percentId-only keys are not guessed.
- The same merged attribute snapshot feeds both 61351 SCQueryAttributes and 60013 SCUpdateSceneObjectAttr.
- Random-attribute initialization and successful confirmation refresh both attribute packets and recalculate HP/MP caps; reroll preview alone does not activate pending values.
- Base HP/MP caps are combined with equipped HP/MP limit bonuses. Login restoration, put-on, take-off and level-up use the same calculation.
- The 60025 scene model update remains independent and continues to serialize the 22 model slots.

## Combat

The supplied `conf_Formula` 1002/1003 defines the damage structure using base attack plus a random sample between EProp 130 and 140, minus target defense, plus fixed damage addition 770, minus fixed damage reduction 760, plus skill attack, then applies the relevant multipliers and minimum damage.

Kotlin now:
- Adds the equipped attack bonus to base attack.
- Samples attackMin..attackMax on each hit.
- Applies fixed damage addition and configured target defense.
- Loads target fixed injury relief (760) and percentage damage reduction (1190) from the full creature common-attribute catalog.
- Applies target sufferMoreDamage (3110) when present; no nonzero values exist in the current creature snapshot.
- Uses the skill-damage modifier only for skill formulas; basic-attack magic IDs 101–115 omit it.

Critical and critical-damage attributes are mapped and synchronized. The 1002/1003 formula text does not define the critical roll procedure, so critical-hit damage behavior is not guessed.

## Tests

Regression tests cover equipment source-array parsing, key mapping, multiple equipped-item aggregation, 61351/60013 snapshot merging, random attack-range boundaries, fixed damage, defense, skill attack, multiplier and minimum damage.

CI must pass on the latest branch commit before the APK is distributed. Real-device verification remains separate.
