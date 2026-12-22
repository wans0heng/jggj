# 2026-12-22 Kotlin map-transfer handler audit (no legacy-source dependency)

Branch: `server-0.5.17-protocol-repair`
Audited revision: `985fe8b7325a8006b7c2180b35f8e45e5c82e1c9`
Scope: current Kotlin runtime and its unit tests only. No original C#/Kotlin source archive or legacy configuration was used as an authority.

## Findings

1. **The current paid transfer path is not actually paid.**
   `MapTransferPolicy.PAID_TRANSFER` is value 11 and `targetSceneSn` accepts it. In `GameTcpProtocolServer.kt` the `CS_TRANSFER` branch validates the current scene, target scene/spawn index, role and entry point, then changes the scene. There is no balance lookup, gold-leaf field, debit, transaction, or currency-sync message in this branch. If a type-11 request reaches this handler and passes scene checks, it can take the same success path as types 1/2 without a server-side charge. Do not treat this as proof that the client's “需要金叶子” popup came from the server: the reviewed 0.5.49 log had no inbound 30366 during the reported click.

2. **Switch-line transfer is deliberately unsupported.**
   The policy rejects type 4 and the handler returns 30367. No line-switch payload contract or line/session transition is implemented here. This is safer than interpreting an unknown target list as a scene number, but it means ordinary line switching is not complete.

3. **Source-dependent scene allowlist is not independently verified.**
   `MapTransferPolicy.kt` hardcodes 301–306 as allowed and 1003 as denied; its comments attribute those values to a legacy source/config. Since that material is currently excluded from the evidence base, these values are unverified assumptions, not established game rules. Do not expand this allowlist or claim dungeon classification is correct based on these comments.

4. **Scene mutation and persistence are not atomic.**
   After validation, the handler broadcasts the old peer leave, mutates in-memory scene/coordinates, clears visibility caches, then calls `savePosition` and `saveScene`. If persistence fails between these operations, memory and database may disagree and the peer may already have been removed from the old scene. This is an independent robustness issue; no failure evidence is available, so no behavior change was made in this audit.

## Relation to the reported popup

The previous 0.5.49 log review found no inbound 30366 or 30367 around the user's map-transfer click. The TCP receive loop logs each complete inbound frame before dispatch. Therefore this handler cannot explain that particular popup from the evidence currently available. The next discriminating evidence remains a fresh complete server log spanning the click through the popup, plus a screen recording showing the exact map UI entry point.

## Changes

Documentation only. No runtime code, currency balances, item grants, task logic, or release assets changed. No APK was produced.
