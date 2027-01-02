# Hit Aura call-chain findings — 2027-01-02

## Verified IL boundaries

Original client IL method bodies show:

- `ModifierConfEffectCommon.HitAura` (token `0x060001f5`) resolves the effective configuration row and returns its `hitAura` field. This is the configuration accessor only; it does not itself create or apply an Aura.
- `Aura.CreateAndStart` (token `0x06000999`) delegates object construction/initialization to `Aura.Create`, then starts the Aura object. The adjacent `Aura.Init` path initializes its configured lifetime and constructs its cleaner/effect state.
- `AuraEffect.HandleEffect` (token `0x060009f5`) constructs an `AuraEffectContext` with operator, target, AuraEffect and AuraBuff context, then invokes `AuraBuffEffectExecute.DoEffect`.
- `AuraEffectContext` constructor stores the AuraBuff separately from the Aura and effect. The DOT executor therefore obtains Overlap from the actual active buff, not from a free-standing cast counter.
- `Scene/actor AuraContainer.AddAura` (token `0x0600487f`) is a separate world-object/container path. Its body contains additional routing and target-module logic; it is not safe to equate it with `ModAura.AddAuraBuff` without following the concrete caller for the treasure hitAura.

## Important limitation

The IL slice now establishes configuration accessor -> Aura creation -> effect dispatch and the separate caster-specific overlap-tier replacement path. It still does not establish which concrete caller invokes the treasure skill's `hitAura` accessor after a confirmed hit, nor whether the six 宝塔 hitAura rows enter `OnCreateAuraOnTargetByLap`, `AuraContainer.AddAura`, or another effect handler.

Therefore no server-side generic Aura scheduler has been added yet. The next required evidence is the caller chain from the treasure skill's `ModifierConfEffectCommon.HitAura` result into the post-hit effect application method, including target selection and duplicate/refresh policy. Only then can the type-8 HP DOT be wired without inventing stacking or lifetime behavior. Type 42 remains disabled.
