# Same-SN AuraBuff duplicate behavior — 2027-01-02

A full reread of the original client IL for `ModAura.AddAuraBuff` (token `0x06000a88`, RVA `0x38af4`) narrows the generic duplicate policy.

The method:
1. Resolves the Aura configuration from the supplied Aura.
2. Looks up an existing AuraBuff in the target's collection using the Aura configuration key.
3. If an AuraBuff already exists, branches directly to the method return. It does not call `AuraBuff.IncrementOverlap`, does not replace the existing AuraBuff, and does not update its timer in this method.
4. Only when no AuraBuff exists does it create/register a new AuraBuff, attach the supplied Aura, check the collection cap, and notify the target Aura update path.

This is materially different from the dedicated flexible-effect path `MagicFlexibleHandler.OnCreateAuraOnTargetByLap`, which explicitly looks up a caster-owned AuraBuff, reads Overlap, optionally cleans it up, and selects an overlap-indexed replacement Aura SN.

Implications:
- Do not implement every repeated same-SN hitAura application as `overlap += 1`; the generic AddAuraBuff path does not do that.
- Do not assume same-SN reapplication refreshes duration; AddAuraBuff itself does not update the existing buff.
- The overlap-indexed flexible-effect path is a separate mechanic and must not be generalized to all hitAura effects.
- The server still needs the exact Tower target/caster application path and Aura lifecycle to establish whether a repeat is ignored, replaces an Aura elsewhere, or uses a separate configured effect route.

The safe first-pass server policy should mirror only the verified generic path once the concrete call site is matched: one active same-SN AuraBuff per target collection, no invented stacking or duration refresh. Any alternative must be backed by the actual caller and source configuration.
