# 2027-01-01 Treasure special-effect level config and server runtime

## Authoritative client data

Source: original release asset textasset-318294304277049147-1.bin.sqlite, SHA-256 `beb71af2fc40ce7a349567740abc30b589da4842d622831d1ad5a0784c342092`. The extraction workflow verifies this exact SQLite asset before querying it.

For 八卦神掌, the source rows establish a level-specific chain:

| Skill level | conf_Magic SN | effect slot 2 ID | effect delay | conf_EffectCommon.damageFormula | conf_Formula.formula |
|---:|---:|---:|---:|---:|---:|
| 1 | 10000101 | 10000121 | 2000 ms | 10000121 | 10 |
| 2 | 10000102 | 10000122 | 2000 ms | 10000122 | 20 |
| 3 | 10000103 | 10000123 | 2000 ms | 10000123 | 30 |
| 4 | 10000104 | 10000124 | 2000 ms | 10000124 | 40 |
| 5 | 10000105 | 10000125 | 2000 ms | 10000125 | 50 |
| 6 | 10000106 | 10000126 | 2000 ms | 10000126 | 60 |

The conf_MagicWrapper rows for these six skill SNs have skillType=5 and levels 1–6. The second effect is therefore a delayed one-shot numeric formula, not a periodic Aura.

The main-hit formulas are also level-specific: their base coefficient rises from 0.01 to 0.06 and the role-level divisor changes from 12 to 7. Each main formula references attacker.attr(3160). This is a separate attribute lookup from the second-effect IDs 10000121–10000126.

## Server implementation

- Added MagicTreasureEffectCatalog, which resolves the level-specific main formula parameters and delayed numeric damage from the original client SQLite via OriginalClientConfigCatalog.
- Updated CombatDamageFormula.calculateEightTrigramPalm to accept the source-derived base coefficient and role-level divisor.
- Updated the cast path to use source-derived parameters for any matching skillType=5 wrapper, rather than hardcoding only skill SN 10000101.
- Added delayed damage scheduling after a successful initial hit. The delayed effect revalidates the shared monster is alive, applies the source-derived one-shot damage, synchronizes HP and combat effect packets, and processes a kill/reward/quest transition if it is lethal.
- Added source-table integrity checks for conf_EffectCommon (2645 rows) and conf_Formula (539 rows).
- Added unit tests for parsing level-specific formula parameters and positive constant effect formulas.

## Limits

This proves and implements the 八卦神掌 six-level chain. It does not yet prove every other treasure skill has the same effect shape. The resolver is generic for skillType=5 skills with a delayed effect whose linked formula is a positive numeric constant; non-constant formulas and Aura-based/periodic effects are intentionally not guessed or executed by this path.


## Verified Aura schema follow-up

A standalone audit of the authoritative original SQLite completed successfully (workflow run 53143577104). It confirms the exact schemas:
- `conf_Aura`: `visableType`, `name`, `desc`, `icon`, `duration`, `durationLvMod`, `conflictGroup`, `groupPriority`, `finishWhenDead`, `finishWhenOffline`, `finishWhenSwitch`, `timeWhenOffline`, `manageByMagic`, `auraTarget`, `isNegative`, `negativeRate`, `sameLiveStyle`, `overlapNum`, `overlapMax`, `reduceOverlap`, `flags`, `radius`, `refreshTime`, `targetNumber`, `signGroup`, `shieldImmune`, `isDebuffImmunity`, and six effect slots.
- `conf_AuraEffect`: `desc`, `type`, `tickTime`, `lvMod`, `triggerStage`, `param1..param12`, and three non-numeric parameter blobs.
- `conf_EffectCommon.hitAura` and `casterAura` are encoded integer arrays. The audit found both target-side and caster-side Aura references among treasure skills.
- Example: treasure skill 100002 (否极泰来) has five target Aura choices: stun, charm, weaken, sleep, and root; each is a 4-second Aura with source-configured effect types/parameters. Treasure skill 100005 uses casterAura; skill 100006 combines caster-side and hit-side Aura.
- Example Aura 10000201 has `duration=4000`, `auraTarget=1`, `conflictGroup=9`; its AuraEffect row 10000201 has `type=2`, `triggerStage=1`, `param1=3`.

The catalog model now preserves the exact original Aura metadata instead of only a subset. This remains configuration decoding only: no claim that control effects, player/monster Aura state, stacking, or periodic execution is complete.
