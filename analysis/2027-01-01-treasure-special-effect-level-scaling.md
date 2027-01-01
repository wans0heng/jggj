# 2027-01-01 Treasure skill special-effect level scaling investigation

## New in-game observation supplied by the user

The client-side special-effect numeric values differ by skill level. Therefore the server must not treat a special effect as a single constant attached only to a skill ID.

For 八卦神掌 / 乾坤之伤, the user's confirmed current observation is: after a target is hit, the target loses 10 HP once after a 2-second delay. The observed +1 is the effect level. The 10 HP is an observation at the tested level, not proof that all levels use 10.

## Required data model to recover from original client configuration

For each treasure skill and each skill/effect level, recover:
- treasure item SN and intrinsic skill SN;
- skill level and special-effect level (do not assume they are identical);
- effect slot index, effect type, effect ID, and delay;
- linked EffectCommon record and Formula record;
- formula constants, referenced attributes, and any level-dependent parameters;
- any per-level rows or level-range selectors in ConfMagicTreasureSkillPool / ConfMagicTreasureLevel / related tables.

## Implementation constraints

- Select the effect value using the actual equipped treasure and its current intrinsic skill/effect level.
- Preserve per-effect delay and one-shot versus periodic semantics.
- Do not hardcode the observed 10 HP as a universal value.
- Do not assume the +1 suffix is the treasure's skill level; verify which config field drives it.
- Do not conflate ConfMagic.effectId/effectDelay, ConfMagicTreasure.skillDisplayLv, and Attr(3160). Prove the joins from client data/IL first.
- Compare at least two treasure skills at multiple levels before designing the generic server resolver.

## Evidence still needed

The Unity config bundles have been extracted but the first string scan only found class/field names in global-metadata; no config rows have been parsed yet. The UnityPy parser step has been added to the main extraction workflow and must produce an artifact before any server-side mapping is changed.
