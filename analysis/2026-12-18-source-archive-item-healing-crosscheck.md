# 2026-12-18 — Source archive cross-check: consumable healing configuration

## Source provenance
Reviewed the user-supplied `源码.zip` archive. The relevant source files are:
- `ZxGame/Item.cs`: `HandleItemUse` resolves the persistent item ID (with a legacy item-SN fallback), validates and consumes quantity, looks up `GameConf.GetItem(sn)`, applies `HpHeal * num`, caps HP at `HeroMaxHp`, emits `SCUpdateHP(61306)`, and always returns `SCItemUse(30003)`.
- `ZxGame/data/items.tsv`: nine-column item table; `hp_heal` is column 8 (zero-based index 7).
- `ZxGame/Equip.cs` and `ZxGame/Combat.cs`: source domains exist and provide candidates for subsequent Kotlin protocol ports; their behavior must be matched against client message evidence before porting.

## Verified healing rows
The supplied `items.tsv` contains exactly 12 rows with positive `hp_heal` values:
| itemSn | name | hp_heal |
|---:|---|---:|
| 203479 | 狗皮膏药 | 427 |
| 203480 | 粗制小黄丹 | 428 |
| 203481 | 精制小黄丹 | 429 |
| 203482 | 秘制小黄丹 | 430 |
| 203483 | 特级小黄丹 | 431 |
| 203484 | 完美小黄丹 | 432 |
| 203485 | 粗制大黄丹 | 433 |
| 203486 | 精制大黄丹 | 434 |
| 203487 | 秘制大黄丹 | 435 |
| 203488 | 特级大黄丹 | 436 |
| 203489 | 完美大黄丹 | 437 |
| 203490 | 御制大黄丹 | 438 |

## Kotlin port
- Added `ItemEffectCatalog.kt` to load the safe, minimal runtime projection from `assets/data/item_hp_heal.tsv`.
- Replaced the hard-coded `itemSn == 203480` / `428 * count` branch with catalog lookup and `hpHealPerItem * count`.
- Existing consumption, SCItemChange, SCUpdateHP absolute-value semantics, max-HP cap and SCItemUse success/failure response remain unchanged.
- The archive's certificate, build outputs and private data were not copied into the repository.

## Verification boundary
GitHub Actions runs 50204831822 and 50204844707 were queued when this note was written. Build success and real-device item-use behavior are not yet confirmed. The data projection covers the 12 positive-healing entries found in the supplied source table; it does not claim to implement every possible item useEffect.
