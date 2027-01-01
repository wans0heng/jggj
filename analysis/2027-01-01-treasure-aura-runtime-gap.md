# Treasure Aura formula chain and runtime gap — 2027-01-01

## Source-verified Treasure Tower (宝塔镇河妖) formulas

The authoritative original SQLite was downloaded and SHA-256 verified by GitHub Actions. The following links were resolved across `conf_Aura`, `conf_AuraEffect`, `conf_EffectCommon`, and `conf_Formula`.

For each level 1–6:
- Aura SN `1000062N` is the HP-drain Aura. Its AuraEffect is `1000062N`, type 42, tickTime 1000 ms, triggerStage 2.
- Aura SN `1000064N` is the MP-drain Aura. Its AuraEffect is `1000064N`, type 42, tickTime 1000 ms, triggerStage 2.
- `conf_EffectCommon` rows `1000061N` and `1000066N` both resolve into the level-specific HP/MP formula IDs. The two Aura chains are distinct and must both be applied to the target.
- Both Auras have duration 30500 ms. The level-specific formula checks `calc.tickCnt == calc.maxTickCnt` for a final bonus.

| Level | HP formula | MP formula | Per tick base magnitude | Final bonus |
|---|---:|---:|---:|---:|
| 1 | 540 / 30 + 80 final | -540 / 30 - 80 final | 18 | 80 |
| 2 | 900 / 30 + 240 final | -900 / 30 - 240 final | 30 | 240 |
| 3 | 1260 / 30 + 480 final | -1260 / 30 - 480 final | 42 | 480 |
| 4 | 1620 / 30 + 800 final | -1620 / 30 - 800 final | 54 | 800 |
| 5 | 1980 / 30 + 1200 final | -1980 / 30 - 1200 final | 66 | 1200 |
| 6 | 2340 / 30 + 1600 final | -2340 / 30 - 1600 final | 78 | 1600 |

The sign and source descriptions are explicit: HP formula says “减少气血（返回正数）”; MP formula says “减少真气（返回负数）”. Do not infer that type 42 is only MP drain: in these rows type 42 is used by both HP and MP Aura effects.

## Runtime implementation audit

The current server source on this branch does **not** execute treasure Aura effects:
- `MagicTreasureEffectCatalog.allEffects()` reads direct hitAura/casterAura references and each Aura's direct effectId1..6 rows. It preserves type, triggerStage, tickTime, params and source rows.
- It does not recursively resolve AuraEffect param1 references into `conf_EffectCommon` and `conf_Formula` rows.
- `GameTcpProtocolServer.kt` logs treasure effects with `execution=diagnostic_only`; this is not effect application.
- Existing `AuraAttributeMath` only applies consumable Aura attribute modifiers.
- Existing `scheduleRecoveryAura` is a recovery-item-specific loop and cannot be reused as-is for hostile treasure effects.
- Current attack resolution path shown here resolves scene monsters; player-target/PvP application still needs a separate verified target/state path.

## Required implementation work (not yet claimed complete)

1. Extend the catalog to resolve nested references with a typed, source-preserving representation. Do not reinterpret every integer parameter as a reference; only follow references proven by matching source rows and effect type semantics.
2. Implement type-42 resource drain using the original formula/tick count/final tick behavior, applying both HP and MP Auras to the hit target.
3. Persist HP/MP changes transactionally with max/min clamping, death/reward handling, and correct client sync. Handle target disconnect/death/scene changes and Aura conflict/refresh/expiry.
4. Support PvP/player targets separately from monster runtime, only after target lookup and database update semantics are verified.
5. Add source-fixture tests for all six levels, exactly 30 ticks, final bonus once, HP+MP dual drain, caps at zero, duplicate refresh, cancellation/expiry, and offline/disconnect safety.

This report records verified configuration and the current gap. It does not claim the treasure Aura runtime is fixed or that a new APK is ready.
