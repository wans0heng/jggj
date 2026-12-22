# 2026-12-22 — Clarification: no free map-transfer entitlement

Branch: `server-0.5.17-protocol-repair`

The user clarified that their test setup has **no free teleport allowance**. Do not design the fix around granting free transfers or adding a free quota.

## Exact original-client fallback logic recovered from Actions artifact 17065253225

File: `decompiled/GOEGame/NPCMod.cs`

- `CanFreeFly()` returns true only when `HeroDataMod.Inst.FreeFlyTimes < MaxTimes` or the configured teleport item count is greater than zero.
- `MaxTimes` is driven by `PATHFINDING_MAP_FREENUM`, with a privilege extension when `HeroMod.Inst.IsBuyXiaMing` is true.
- If `CanFreeFly()` is false, `Transfer()` next checks `JinDingFly()`.
- `JinDingFly()` checks whether the bound-yuanbao balance (`ECurrency.CURRENCY_BIND_YUAN_BAO = 1102`) is at least `PATHFINDING_MAP_JINDING_SHOPSN`. If true, the client opens quick-buy for the configured teleport item; it does not immediately transfer.
- Otherwise the client displays an alert using configured `PATHFINDING_MAP_MONEY_NUM` (currency SN and amount). On confirmation it checks that configured currency balance; if insufficient, it opens quick-buy and displays a shortage message. If sufficient, it calls `GoToTaregtScene`.

The exact runtime values for `PATHFINDING_MAP_FREENUM`, `PATHFINDING_MAP_ITME_SN`, `PATHFINDING_MAP_MONEY_NUM`, and `PATHFINDING_MAP_JINDING_SHOPSN` were not recoverable from the exported decoded-view by text grep; do not invent the currency key or amount.

## Consequence for this test server

Given the user's clarification (no free allowance) and no teleport item in the bag, the expected client route is the paid fallback. The previous report's “free quota” test case is not applicable to this user's setup.

The current Kotlin `CS_TRANSFER` handler still has no payment check/deduction. Before implementing, obtain the exact four parameter values from the original config archive or the live client config. Then implement only the configured paid path; do not grant free transfers, add 203310, or assume that 1102 is the actual transfer charge (1102 is only used by the separate JinDing quick-buy eligibility check).

No runtime code or currency balance was changed in this clarification.
