# Follow-up: Aura application and overlap-indexed replacement path — 2027-01-02

This note extends `2027-01-02-aura-overlap-findings.md` with the complete inspected IL branch for `MagicFlexibleHandler.OnCreateAuraOnTargetByLap` and the generic AuraBuff insertion path.

## 1. Caster-specific Aura lookup

`ModAura.GetAuraBuffByCaster(auraSn, casterId)` (token `0x06000a81`) iterates the active AuraBuffs matching the Aura configuration and compares the owning Aura caster ID with the requested caster ID. It returns the matching buff or null.

Consequently, the flexible effect path below is explicitly scoped to an AuraBuff from the same caster; it does not simply use any target buff with the same Aura SN.

## 2. OnCreateAuraOnTargetByLap

Method `HostingServer.MagicFlexibleHandler.OnCreateAuraOnTargetByLap`, token `0x06000c8c`:

1. Requires delayed effect mode.
2. Resolves the target from the caster's scene using the MagicTarget TargetId.
3. Reads the Aura SN from `NParam1` and looks up an existing buff using `GetAuraBuffByCaster(auraSn, caster.Id)`.
4. If a matching buff exists but `AuraBuff.IsFinished` is true, the path exits rather than treating it as an active stack.
5. Reads the overlap-indexed Aura SN array from `NNParam1`, then compares its length with the existing buff's current `Overlap`. If the current overlap exceeds the array length, it logs and exits.
6. If `NParam2 > 0`, it calls the existing Aura's `Cleaner.CleanupAsync(true, false)`.
7. It selects `NNParam1[currentOverlap - 1]`, resolves that SN as a ConfAura, and calls `Aura.CreateAndStart(target, caster, confAura, magicLevel, magicLevel, ...)`.

This is a specific overlap-tier replacement mechanism: it selects a configured Aura SN based on the current overlap and can clean up the old Aura before starting the replacement. It is not evidence that every repeated application increments the existing AuraBuff, nor that all Auras share this behavior. The method's overlap-indexed selection must be distinguished from `AuraBuff.IncrementOverlap` itself.

## 3. Generic ModAura.AddAuraBuff

Method `HostingServer.ModAura.AddAuraBuff`, token `0x06000a88`:

- Obtains the Aura configuration from the supplied Aura.
- Searches the active collection for an existing AuraBuff under the configuration key.
- Only on the not-found branch does it create a new AuraBuff, register it in the collection, attach the Aura, and perform the collection-size guard (maximum 50).
- It then notifies the target's Aura update path.

This generic insertion method does not itself prove that an existing AuraBuff is automatically incremented or refreshed. Those semantics are decided by the caller/application path and the Aura lifecycle methods.

## 4. What is now established vs still unknown

Established:
- Overlap is bounded by `conf_Aura.overlapMax` in `AuraBuff.IncrementOverlap`; only the accepted delta is dispatched to effects.
- DOT reads the active AuraBuff's Overlap.
- At least one caster-specific flexible-effect path checks an existing buff, selects a replacement Aura by `currentOverlap - 1`, and conditionally cleans up the old Aura first.
- Generic AddAuraBuff creates a new buff only when the Aura configuration is not already present in that target's collection.

Not yet established:
- Whether the 宝塔镇河妖 hitAura path invokes IncrementOverlap, the flexible replacement path, or a different path.
- Whether repeated 宝塔 applications refresh the original 30.5-second duration.
- Whether its type-8 HP DOT is scheduled on the exact server-side hit path and how the final formula tick is counted.
- Whether a type-42 MP handler exists outside the general AuraBuffEffectType dispatcher.
- PvP target authorization, player HP/MP mutation, death flow and client synchronization.

## 5. Safe implementation boundary

Do not ship a generic “every hit adds one overlap and resets duration” implementation. First resolve the actual caller chain for the 宝塔 Aura's configured hitAura reference. Keep type 42 disabled until a real handler path is proven. The current server branch has only the pure DOT numeric composition helper; no Aura lifecycle or DOT scheduler is connected to combat.
