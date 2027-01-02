# AuraEffect.Update timing clarification — 2027-01-02

A fresh reread of the extracted original client IL corrects an ambiguity in the earlier notes.

Method `HostingServer.AuraEffect.Update`, token `0x060009f4`, RVA `0x33f34`:

1. Reads the AuraEffect's configured interval field from its ConfAuraEffect.
2. Caps the elapsed-time delta used by this update to 200 ms.
3. Subtracts elapsed delta from the effect's own countdown field.
4. When that countdown reaches zero, it resets the countdown using the configured interval adjusted by the elapsed delta.
5. It then calls `AuraEffect.HandleEffect(ownerAura, 2)`.

Therefore stage 2 is the periodic tick dispatch from AuraEffect.Update, not an overall Aura expiration callback. The earlier note that described this call as an expiry-path call was incorrect and is superseded.

For the verified 宝塔 type-8 rows:
- Configured interval: 1000 ms.
- Aura lifetime: 30500 ms.
- Formula denominator: 30.
- The source formula's final bonus is gated by `calc.tickCnt == calc.maxTickCnt`.

Together, these source facts support a 30-tick periodic schedule, with the final formula bonus on tick 30. They do not justify scheduling a 31st tick at 30500 ms. The 30th tick occurs at the 30-second boundary; the remaining 500 ms is lifetime margin.

The server must still preserve the active AuraBuff overlap and the actual Aura application/refresh/conflict behavior. This timing clarification alone is not a runtime implementation.
