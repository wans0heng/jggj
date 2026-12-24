# 2026-12-24 — Original client ConfLevelup point source recovered

## Source discovery

The packaged, SHA-256-verified original client SQLite resource contains `conf_Levelup`, despite the earlier partial table inventory not listing it. The exact database extracted from the CI-built APK has 527 tables; `conf_Levelup` has 200 rows and columns:

- `sn` (level key)
- `skillPoint` (type 1 base points)
- `bookPoint` (type 2 base points)

The first rows include level 1: skillPoint=1/bookPoint=0; level 15: 15/1; level 20: 20/2. The final configured level is 200, with 200/48. Values are read from the original SQLite, not reconstructed from the TSV experience table.

## Client IL confirmation

`HeroMod.GetMagicUpPoint` (0x06007F24) calls `HeroMod.get_Level` then `ConfLevelup.Get(level)`. For `skillType == 1` it adds `ConfLevelup.skillPoint` to the first output accumulator; for `skillType == 2` it adds `ConfLevelup.bookPoint`. The method subsequently iterates learned wrapper data and adjusts accumulators for points already used. Thus the table provides the authoritative base pool, not the complete remaining-point calculation by itself.

## Server implementation

- `MagicProgressionCatalog` reads `sn, skillPoint, bookPoint` from `OriginalClientConfigCatalog`.
- It requires exactly 200 unique, contiguous levels (1..200) and non-negative point values.
- It returns the skill or book base pool according to client skillType 1 or 2; unknown types and absent levels fail closed.
- Pure unit tests cover skill/book column selection, unknown types, and valid zero values.

Commits:
- `61f5493` — catalog implementation
- `9fbe842` — unit tests

## Remaining work

This does not yet implement the client's full accumulated/remaining-point calculation, the requireSkill predicate, or the 32942 learn handler. Those must be ported before claiming martial learning works end-to-end.
