# 2026-12-19 — Combat and drop-pipeline evidence audit

## Audit scope

Reviewed the current Kotlin TCP combat handler, equipment attribute catalog, packaged Android data assets, and the earlier source-backed combat port report.

## Confirmed current behavior

- Monster HP is initialized from the scene spawn level (60 + 30 × (level - 1)) and stored in the server-instance shared map.
- Skill damage still uses the placeholder base attack of 15 plus the configured `conf_Magic.skillAttack`, with `minDamage` as a floor.
- Equipment attributes are loaded from `data/equipment_attributes.tsv`; key 10 is already used as a max-HP bonus during level-up. Other keys are not yet safely mapped to the old Combat.cs attack/defense formula.
- Kill EXP uses the scene spawn exp field with fallback 5 and the imported level EXP curve.
- Drop rewards still use the level-tier medicine fallback and `ZX_DROP_RATE`.

## Data gap

The repository currently packages equipment attributes, item healing, magic combat, quest, and scene_301 data. It does not package `conf_Creature`, `conf_Award`, or `conf_AwardRand` tables, nor a verified extracted equivalent. The actual weighted drop pipeline therefore cannot be reconstructed from the current repository assets.

The old Combat.cs formula and the attribute-key semantics required to calculate equipped attack/defense are also not present in the current tracked source artifacts. Guessing that a panel key is attack would risk changing damage for every character incorrectly.

## Decision

No speculative damage formula or weighted-drop implementation was added. Next safe port step requires the exact old-source method/config rows (Creature.drop, Award, AwardRand and Combat.cs attack/defense calculation) and their client-visible result semantics. Existing fallback behavior remains explicitly marked as incomplete.

## CI snapshot

At audit time, Android CI and signed APK build for commit `5a3af1b2fcea91ea6058c7fc2a70a0f1ae707a46` were still running; protocol contract check had passed, while web registration regression was running. No success is claimed here.
