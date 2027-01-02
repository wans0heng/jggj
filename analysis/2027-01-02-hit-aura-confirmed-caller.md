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
