# Treasure Aura formula chain and runtime gap — 2027-01-01

## Source-verified Treasure Tower (宝塔镇河妖) formulas

The authoritative original SQLite was downloaded and SHA-256 verified by GitHub Actions. The following links were resolved across `conf_Aura`, `conf_AuraEffect`, `conf_EffectCommon`, and `conf_Formula`.

For each level 1–6:
- Target HP Aura `1000062N` displays “气血流失”. Its direct AuraEffect is type 8, tickTime 1000 ms, triggerStage 2; `param1` resolves through EffectCommon `1000064N` to the positive HP formula `1000062N`.
- Target MP Aura `1000064N` displays “真气涣散”. Its direct AuraEffect is type 42, tickTime 1000 ms, triggerStage 2; `param1` resolves through EffectCommon `1000066N` to the negative MP formula `1000064N`.
- These are separate nested chains. AuraEffect type identifies the direct handler; the referenced Formula determines the resource delta. Preserve both layers and the formula sign.
- Both Auras have duration 30500 ms. The formula checks `calc.tickCnt == calc.maxTickCnt` for a final bonus; this does not by itself establish the scheduler's exact tick count.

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
- The current catalog resolver also follows the verified `AuraEffect.param1 -> conf_EffectCommon -> damageFormula -> conf_Formula` chain for the source-backed parameter reference. This is decoding only; it does not execute the resulting effect.
- `GameTcpProtocolServer.kt` logs treasure effects with `execution=diagnostic_only`; this is not effect application.
- Existing `AuraAttributeMath` only applies consumable Aura attribute modifiers.
- Existing `scheduleRecoveryAura` is a recovery-item-specific loop and cannot be reused as-is for hostile treasure effects.
- Current attack resolution path shown here resolves scene monsters; player-target/PvP application still needs a separate verified target/state path.

## Required implementation work (not yet claimed complete)

1. Extend the catalog to resolve nested references with a typed, source-preserving representation. Do not reinterpret every integer parameter as a reference; only follow references proven by matching source rows and effect type semantics.
2. Implement both source-backed resource chains: type-8 HP Aura with its positive referenced formula, and type-42 MP Aura with its negative referenced formula. Preserve the original tick count and final-tick behavior, applying both Auras to the hit target.
3. Persist HP/MP changes transactionally with max/min clamping, death/reward handling, and correct client sync. Handle target disconnect/death/scene changes and Aura conflict/refresh/expiry.
4. Support PvP/player targets separately from monster runtime. Online sessions already expose roleId, scene, line, HP/MP and Socket, but the current player-cast target resolver still accepts scene monsters only; do not infer PvP permission or target semantics from the monster attack packet.
5. Add source-fixture tests for all six levels, exactly 30 ticks, final bonus once, HP+MP dual drain, caps at zero, duplicate refresh, cancellation/expiry, and offline/disconnect safety.

This report records verified configuration and the current gap. It does not claim the treasure Aura runtime is fixed or that a new APK is ready.


## Correction after full reference-chain audit (2027-01-01)

The earlier summary table labeled the AuraEffect chains as if each AuraEffect directly represented its resource. That was too simplistic and should not be used as an execution mapping.

Exact source rows show:
- Aura `10000621..10000626` display “气血流失”; their direct AuraEffects `10000621..10000626` are type 8 and have `param1=10000641..10000646`.
- Aura `10000641..10000646` display “真气涣散”; their direct AuraEffects `10000641..10000646` are type 42 and have `param1=10000661..10000666`.
- EffectCommon `10000641..10000646` point to Formula `10000621..10000626` (positive HP-drain formulas).
- EffectCommon `10000661..10000666` point to Formula `10000641..10000646` (negative MP-drain formulas).
- Therefore the top-level AuraEffect type and referenced resource formula are different layers: HP is type 8 with a positive formula; MP is type 42 with a negative formula. Never infer resource type from AuraEffect type alone.
- The direct AuraEffect description, Aura display label, and nested formula target are not interchangeable. The executor must preserve the complete edge sequence and confirm type-8/type-42 semantics before deciding when and how each formula is applied.

Verified formula expressions:
- HP formula level 1..6: `540/30 + finalBonus`, `900/30 + finalBonus`, `1260/30 + finalBonus`, `1620/30 + finalBonus`, `1980/30 + finalBonus`, `2340/30 + finalBonus`; final bonuses 80, 240, 480, 800, 1200, 1600.
- MP formula level 1..6: corresponding negative values, including negative final bonuses.
- All direct AuraEffect rows have 1000 ms tickTime and triggerStage 2; both Auras have 30500 ms duration.
- This confirms the original formula values but does not yet prove exact tick scheduling/count or the runtime interpretation of triggerStage 2.

Current implementation change on branch `fix-treasure-aura-reference-chain-0147` resolves and logs `AuraEffect.param1 -> conf_EffectCommon -> damageFormula -> conf_Formula`. It is still a source-chain resolver/diagnostic enhancement, not a live effect executor.


## Atomic role-resource drain primitive added (commit 141338b)

Added `GameDatabase.applyAuraResourceDrainTick(roleId, hpDrain, mpDrain)`:
- one SQLite transaction reads both role resources, subtracts non-negative configured drain amounts, clamps each resource at zero, and persists HP/MP together;
- rejects invalid role IDs, negative drain values, zero/zero ticks, missing roles, and invalid stored resource values without mutation;
- returns before/after values plus `killedNow` so the combat caller can perform the existing death protocol exactly once;
- intentionally does not implement death rewards, aura scheduling, target selection, or client packets by itself.

Added Robolectric database tests for ordinary dual-resource drain, lethal clamping and persistence, and invalid-input no-op behavior in `GameDatabaseSceneDummyTest`.

This is a reusable database primitive, not yet connected to the Aura runtime. No claim is made that Treasure Tower effects are now active in combat. Build/test workflow for latest commit `141338b97dff91865ca8c8e22894f288aa421508` is running.


## Original client ScriptLib IL evidence (2027-01-02, workflow 53236919697)

The original APK's `assets/script_lib.bundle` was extracted and its `ILProject.dll` method bodies were successfully decoded. Artifact: `original-scriptlib-martial-skill-il` (3.45 MB ZIP; extracted text 40.46 MB). This is client source evidence, not a server runtime test.

Confirmed method bodies and boundaries:

- `HostingServer.AuraEffectDot.Trigger` (method token `0x06000a51`, RVA `0x37284`) is a real periodic DOT executor. It reads the AuraEffect context parameters, computes a tick amount, branches on a positive parameter, obtains a target combat attribute, and constructs/submits a damage action. The IL contains both max-resource-relative and current-resource-relative calculation branches (calls into target attribute accessors), so this handler is not equivalent to a fixed consumable recovery loop.
- `HostingServer.AuraBuffEffectExecute.DoEffect` (token `0x06000a28`, RVA `0x362ac`) dispatches Aura buff-effect implementations by effect-type switch. The branch loading `HostingServer.AuraBuffEffectType.Dot` (field token `0x04001186`) dispatches to the Dot implementation. This proves a Dot buff-effect implementation exists and is selected by its own AuraBuffEffectType dispatch.
- `HostingServer.AuraEffectContext.Param1..Param6` resolve the configured effect parameters from the active AuraEffect configuration; `GetEffectSn` returns the source effect SN. The context carries operator/caster, target, Aura, AuraEffect, AuraBuff and mode separately.
- `AuraEffect.Update` and `AuraEffect.HandleEffect` are present; the latter constructs an `AuraEffectContext` and passes it into the configured effect execution path.

Important limits:
- This evidence establishes the existence and shape of the client Dot executor. It does **not yet** establish that top-level configured AuraEffect type 8 or type 42 is directly dispatched to this Dot class; those are separate enum/type layers and must not be conflated.
- The extracted report does not yet identify the exact client method that interprets `triggerStage=2`, nor prove whether it means hit-confirmed, cast-start, or another lifecycle stage.
- Therefore do not wire type 42 to Dot or treat both configured resource chains as executed just because the client contains a Dot class. Next extraction must trace the AuraEffect type factory/dispatcher and the trigger-stage call sites into `HandleEffect`.
- No PvP target semantics or player-target permission was established by this IL slice.

This is the first positive client execution-code evidence in this investigation, but it is not a completed server-side Treasure Tower fix and does not justify a new APK yet.


## Follow-up IL call-chain inspection (2027-01-02)

The extracted method bodies were inspected beyond the initial Dot class:

- `AuraEffect.HandleEffect` (token `0x060009f5`) constructs an `AuraEffectContext` from the effect's operator/target/configuration and calls `AuraBuffEffectExecute.DoEffect` (token `0x06000a28`). This is the actual configured effect dispatch boundary.
- `AuraBuffEffectExecute.DoEffect` switches on the configured AuraBuffEffectType and selects a registered implementation. The Dot enum field is `HostingServer.AuraBuffEffectType.Dot` (field token `0x04001186`). It then invokes the selected implementation through the common effect interface.
- `AuraEffectDot.Trigger` (token `0x06000a51`) is the Dot implementation's trigger method. It reads context parameters and target attributes, computes a numeric delta, and submits a combat damage action. It contains separate branches for percentage-based and flat values; this is not a generic Aura timer or consumable-recovery handler.
- `AuraEffect.Update` (token `0x060009f4`) updates the effect's remaining lifetime. In the branch where its remaining-time counter reaches zero, it calls the owning Aura/Buff `DoEffect(effect, 2)`. Thus stage value 2 is demonstrably passed on this effect-expiration path. This is a strong warning against assuming stage 2 means hit-confirmed application. It does not, by itself, prove that every `triggerStage=2` config row is only an expiry callback; the complete stage comparison/producer paths still need tracing.
- `AuraBuffEffectExecute.DoEffect` receives the configured effect-type value, while the Dot class is selected by the separate AuraBuffEffectType enum. The source SQLite's top-level AuraEffect type values 8/42 must not be equated to the Dot enum without proving the configuration conversion/registration mapping.

Implementation consequence: keep the server executor fail-closed for now. Next inspect the AuraEffect configuration loader/factory and all callers of `AuraEffect.Update`/AuraBuff `DoEffect` to establish the full lifecycle stages and prove whether the 宝塔 type-8 and type-42 chains are actually dispatched through Dot, another implementation, or separate resource handlers. Do not activate either resource drain from the Dot finding alone.


Follow-up clarification from the IL call sites: `HostingServer.Aura.Update` iterates its six configured AuraEffect slots and calls `AuraEffect.Update` for each active effect. When an AuraEffect's own remaining-time counter reaches zero, `AuraEffect.Update` calls the owning Aura's `DoEffect(effect, 2)` path. This confirms stage 2 is used on an effect-expiration path in the original client. It is not evidence that stage 2 means hit-confirmed application. The separate `AuraBuffEffectExecute` type switch and `AuraEffectDot.Trigger` implementation remain distinct layers; config type 8/42 to Dot dispatch is still unproven. The next metadata extraction now includes literal constant values for Aura-related enums so that the configuration-to-runtime mapping can be resolved instead of guessed.


## Definitive Aura tick-stage and Dot enum mapping (2027-01-02, workflow 53239745392)

The expanded metadata extraction read the original client enum literal constants and the exact AuraEffect.Update IL:

- `HostingServer.AuraConst::AURA_EFFECT_START = 1`
- `HostingServer.AuraConst::AURA_EFFECT_TICK = 2`
- `HostingServer.AuraConst::AURA_EFFECT_CLEANUP = 4`
- `HostingServer.AuraBuffEffectType::Dot = 8`
- `HostingServer.AuraBuffEffectType::EffectCommon = 3`
- `HostingServer.AuraBuffEffectType` has values 1..32 (with some gaps) and 101..103; it has no declared value 42.

The `AuraEffect.Update` IL (method token `0x060009f4`) decrements its internal tick countdown by the elapsed delta. When the countdown reaches zero, it resets the countdown using the configured interval and calls `Aura.DoEffect(effect, 2)`. The constant 2 is therefore the periodic tick stage, not a hit-confirmation stage and not the Aura's overall expiry callback. The earlier interpretation that this branch proved expiry handling is corrected and superseded.

The `AuraEffect` constructor reads the configured `ConfAuraEffect.type` into its runtime Type property. `AuraBuffEffectExecute.DoEffect` dispatches that Type through a switch on `AuraBuffEffectType`. Its case for value 8 selects the Dot implementation. Thus the Treasure Tower target HP Aura direct type 8 is source-backed as the client's Dot handler, and triggerStage 2 is the periodic tick callback.

Important unresolved discrepancy: the Treasure Tower target MP Aura direct type 42 is not a declared `AuraBuffEffectType` value and is not among the generic dispatcher's switch cases (which include 1..32 and 101..103). Therefore it does not follow the same generic Dot dispatch path in the extracted client IL. Its nested negative MP formula is present in SQLite, but this IL slice does not establish an execution handler for type 42. Do not map type 42 to Dot or activate MP drain until its separate handling path (if any) is found.

The next implementation step can now be narrowly scoped: implement and test only the confirmed type-8 HP periodic path against the original Dot formula semantics and 1-second tick stage, while leaving type-42 MP execution fail-closed. Keep the existing source-derived six-level formulas and 30-tick/final-bonus logic under review against Dot.Trigger's exact parameter interpretation before enabling it in combat.


## Server-side fail-closed correction (2027-01-02)

After the client IL enum proof above, `AuraResourceEffectSchedule` now accepts only type 8. Type 42 is rejected because the original client's `AuraBuffEffectType` enum and `AuraBuffEffectExecute.DoEffect` switch do not contain value 42. The previous implementation accepted type 42 solely from its negative formula sign; that was unsafe and is superseded. The independent signed-formula parser remains able to decode the MP source formula for audit purposes, but no type-42 runtime plan is produced. Unit coverage now asserts type-8 HP plan creation and type-42 rejection.

`android-test-server/app/build.gradle` was advanced to versionCode 199 / versionName 0.5.147 so the validation build cannot silently republish the old 0.5.146 package. Build workflow 53241001202 is running; no APK is claimed until its tests, signature checks and release steps complete.


## DOT numeric semantics correction from full Trigger IL and exact source rows (2027-01-02)

A closer stack/data-flow read of `AuraEffectDot.Trigger` corrects the earlier shorthand that described `Param3 * Overlap` as the entire DOT base value.

The client does the following:
1. Resolves `Param1` through the effect context and builds a `CombatDamageCalculator`; `CalcResult()` produces the formula-backed base damage (the referenced `conf_Formula` value).
2. Separately computes `Param3 * AuraBuff.Overlap`.
3. Uses `Param4` to interpret that separate Param3 contribution: mode 1 is flat; mode 2 scales it by target max resource / 10000; mode 3 scales it by target current resource / 10000. The percentage branches call the client's rounding method. Mode 0 falls through without applying a percentage transform.
4. Adds the resulting Param3 contribution to the calculator result field before submitting the damage action.

Therefore the effective damage is not just `Param3 * Overlap`: it is the Param1 formula result plus the separately transformed Param3/Overlap contribution. For the six 宝塔镇河妖 type-8 rows, original SQLite records Param3=0 and Param4=0, so the additional contribution is zero; the referenced positive formula remains the effective tick amount (18/30/42/54/66/78, plus its level-specific final-tick bonus). This reconciles the zero Param3/Param4 values with the nonzero formula damage.

The six source rows also have misleading direct descriptions: AuraEffect 10000621..10000626 are type 8 and their descriptions say “目标持续减真气”, while their nested formulas 10000621..10000626 explicitly say “减少气血（返回正数）”. AuraEffect 10000641..10000646 are type 42 and their descriptions say “目标持续减气血”, while nested formulas 10000641..10000646 explicitly say “减少真气（返回负数）”. Keep the complete chain and do not choose the resource from the direct description alone.

This IL data-flow correction is static client analysis only. It does not connect the server's schedule to combat, establish type-42 execution, or prove PvP handling. Type 42 remains fail-closed.


## Full DOT Trigger data flow correction (2027-01-02, follow-up)

The complete `AuraEffectDot.Trigger` IL shows two separate numeric inputs, not a single base-value pipeline:

- `Param1` is resolved to a formula context and passed into `CombatDamageCalculator`; `CalcResult()` produces the formula-backed damage result.
- Independently, `Param3 * AuraBuff.Overlap` is computed. `Param4` selects whether this additional contribution is flat, max-resource-relative, or current-resource-relative (percentage denominator 10000; percentage branches use the client rounding call).
- The resulting Param3 contribution is added to the calculator result before the damage action is submitted.

For 宝塔镇河妖 rows 10000621–10000626, Param3=0 and Param4=0. Thus the independent contribution is zero and the Param1 formula result supplies the tick damage. This confirms why the nonzero formula damage coexists with zero Param3/Param4. The earlier note's shorthand “baseValue=Param3*Overlap” refers only to the additional contribution, not the complete DOT damage.

The Trigger constructs a `CombatDamageCalculator` with the effect's source and formula context, resolves target resource attributes for Param4 modes, then calls `DamageProcess.ExecuteResult`/system-result path depending on the effect context. This is client-side execution evidence; it is not proof that the server currently has equivalent Aura lifecycle, damage attribution, death handling, or player-target support.

Type 8's switch case in `AuraBuffEffectExecute.DoEffect` selects the DOT handler. The generic dispatcher has no type-42 case. A repository-wide scan of the extracted IL shows many unrelated literal 42 values, so raw literal search is not sufficient to prove or disprove a dedicated type-42 handler. The defensible conclusion remains: no type-42 branch in the generic AuraBuffEffectExecute dispatcher; any separate handler still needs call-graph evidence.
