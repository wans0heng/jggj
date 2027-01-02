# Confirmed treasure hitAura execution caller — 2027-01-02

This supersedes the earlier uncertainty recorded in `2027-01-02-hit-aura-call-chain.md`: the extracted IL contains a direct caller.

## Direct caller: EffectCommon.DoEffectOnTarget

- Method: `HostingServer.EffectCommon.DoEffectOnTarget`
- Token: `0x06000c4d`
- The method's resolved references include `ModifierConfEffectCommon.HitAura` and `ConfEffectCommon.casterAura`.
- It first builds the `CombatDamageCalculator` and obtains the combat result.
- It checks the configured effect flags and target dead-state before entering the corresponding application branch.
- It calls `DamageProcess.ExecuteResult` for the target's combat result.
- It then resolves the caster's `ModifierConfEffectCommon.HitAura(level)` list, with condition-based config override when present.
- For each configured hitAura SN, it resolves `ConfAura` and calls `Aura.CreateAndStart(target, caster, confAura, magicLevel, magicLevel, ...)`.
- It separately resolves and iterates `casterAura` for the caster, also calling `Aura.CreateAndStart`.

This is the concrete client path from an EffectCommon target application to configured hitAura creation. The Aura application is performed by the common effect's target execution path, not by the configuration accessor itself.

## Important boundary

The method is an EffectCommon execution path and has several flag/dead-state branches. It is not yet proof that every server-side treasure cast reaches it under identical hit-confirmation conditions. To reproduce it safely, the server must map the specific treasure skill's EffectCommon rows and their effect flags, and must preserve the target/caster distinction and the existing combat result path.

The direct Aura creation call still does not by itself explain duplicate policy: `Aura.CreateAndStart` delegates into Aura creation/initialization; the target's `ModAura.AddAuraBuff` then guards against an already-present Aura configuration. Some flexible effects instead use the separate caster-specific overlap-indexed replacement path. Therefore the 宝塔 Aura's own conflict/stack config and actual call path still need to be applied when deciding duplicate/refresh behavior.

## Server implementation consequence

We can now target the concrete integration boundary: the server's confirmed EffectCommon target-result handling, after the corresponding damage result and before leaving the effect application. Implement only the source-backed type-8 HP Aura at first, preserving its actual Aura duration, effect interval, formula tick counter, and overlap semantics. Keep type 42 disabled. Do not claim the runtime is complete until the server-side target state, DOT timer, HP persistence, death transition, and client synchronization are all connected and tested.


## 万毒噬天六档流血 Aura 的完整配置链（2027-01-02，扩展参数审计后）

The previous audit used a manually curated terminal-ID set and therefore missed the 万毒噬天 DOT formulas. The audit script now derives candidate SNs from every positive AuraEffect param1..param12 and searches every table with an SN column in deterministic chunks. The rerun completed successfully (workflow 53261620438) and regenerated `treasure-aura-effect-semantics.txt`.

Verified source chain for each skill level 1–6:

- Treasure skill wrappers 10000401–10000406 each configure three hitAura slots.
- The third slot references Aura 10000441–10000446 respectively.
- Aura 10000441–10000446 each have one direct AuraEffect of type 8, triggerStage 2, tickTime 1000ms, Param1=10000461–10000466, Param2=1, Param3=0, Param4=0.
- The Aura duration is 4500ms for all six levels. Their localized descriptions say 4 seconds and total HP loss equal to 250%, 500%, 750%, 1000%, 1250%, and 1500% of target level respectively.
- The referenced EffectCommon rows 10000461–10000466 map to Formula rows 10000421–10000426 respectively.
- Exact formulas: `2.5 * defender.attr(1000) / 4.0`, `5.0 * defender.attr(1000) / 4.0`, `7.5 * defender.attr(1000) / 4.0`, `10.0 * defender.attr(1000) / 4.0`, `12.5 * defender.attr(1000) / 4.0`, `15.0 * defender.attr(1000) / 4.0`.
- The denominator establishes four formula contributions. The 4.5-second Aura duration is a lifecycle bound, not a fifth damage tick. The target level comes from defender attribute 1000; it is not the caster's level or the treasure skill level.
- These Aura rows have `visableType=2`, so the normal client Aura display grouping hides them, just like the 宝塔 HP Aura. That UI visibility behavior is separate from the DOT execution.

## Implementation boundary

This confirms the client dispatch family (type 8 -> Dot) and the full source formula reference chain, so 万毒噬天 is the next valid DOT candidate. It is not safe to reuse the current 宝塔 executor unchanged: the current `AuraResourceDeltaFormula` models integer constant ticks plus an optional final-tick bonus, while 万毒's formula is target-level-dependent and can yield fractional per-tick damage. Before connecting it to combat, preserve floating-point formula results/rounding exactly as the original client damage path does, obtain the authoritative target level (monster level now; player target still unsupported), and add six-level/four-tick tests. No 万毒 runtime execution is claimed in this audit-only change.
