# Aura Overlap and DOT runtime findings — 2027-01-02

## Confirmed client behavior

Evidence comes from the original APK's extracted `assets/script_lib.bundle` / `ILProject.dll`, artifact `scriptlib-il-enums.zip` (Actions run `53239745392`).

### Overlap increment

- `HostingServer.AuraBuff.IncrementOverlap`, method token `0x060009b5`, RVA `0x33104`.
- Reads `conf_Aura.overlapMax` (field token `0x04002176`).
- If the current overlap is already at/above the configured maximum, the actual increment is zero.
- Otherwise it computes `min(currentOverlap + requestedIncrement, overlapMax)`, then replaces the requested increment with the actual delta after clamping.
- It calls the AuraEffect collection's `IncrementOverlap` once for each actual added layer. Thus per-effect overlap state is advanced by the accepted delta, not by the unbounded requested amount.
- `AuraBuff.get_Overlap` is method token `0x060009cc`; the DOT trigger reads this value.

### Decrement

- `HostingServer.AuraBuff.DecrementOverlap`, token `0x060009b6`, RVA `0x33258`.
- Rejects decrement when overlap is already <= 1; otherwise subtracts one and dispatches effect overlap-decrement handling.
- This is not equivalent to ending/removing the whole AuraBuff.

### Buff update notification

- `HostingServer.AuraBuff.UpdateAuraBuff`, token `0x060009b4`, RVA `0x330e2`, forwards an update through the Aura/ModAura notification path.
- The inspected body does not establish that a repeated application refreshes the Aura's lifetime. Do not infer refresh semantics from this notification method.

### Caster-specific lookup in an application path

- `HostingServer.MagicFlexibleHandler.OnCreateAuraOnTargetByLap` looks up an existing buff using `ModAura.GetAuraBuffByCaster(auraSn, casterId)`, checks whether it is finished, and reads its current Overlap.
- It validates an overlap-indexed Aura SN array against the current overlap and, on the configured branch, cleans up the previous Aura before creating the selected Aura.
- This is evidence that at least this application path distinguishes caster-owned AuraBuffs and selects behavior by overlap. It is not sufficient to claim every Aura application uses identical stacking or refresh rules.

## Server implementation consequences

1. Preserve an integer Overlap per active AuraBuff and enforce the source Aura's `overlapMax` before changing it.
2. Apply only the accepted delta to any per-effect overlap-dependent state.
3. DOT damage must use the active buff's current Overlap in the Param3 contribution, in addition to the independent Param1 formula result.
4. Do not assume a repeated cast always creates a new independent DOT timer, always refreshes duration, or always increments overlap. The specific application path and Aura conflict/stack policy must be resolved first.
5. Do not implement MP type 42 as DOT: the extracted general AuraBuffEffectType dispatcher still has no type-42 mapping. Keep that path fail-closed.

## Server-side work status

The current branch has a pure `AuraDotDamageMath` helper and unit tests for the verified numeric composition. It does not yet implement AuraBuff lifecycle, Overlap storage, scheduling, target selection, HP mutation, death handling, or client synchronization. No claim is made that Treasure Tower Aura effects are active in server combat.
