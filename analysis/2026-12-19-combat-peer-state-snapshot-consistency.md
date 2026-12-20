# 2026-12-19 — Combat-to-scene peer snapshot consistency

## Finding

The TCP worker maintains an `onlinePeers` snapshot used to serialize other players into scene entry-view payloads. Several combat state mutations updated connection-local state but did not refresh that snapshot:

- Player skill MP consumption.
- Monster AI damage to player HP, including lethal damage.
- Revive restoration of HP/MP.
- Kill rewards that can change XP, level, and maximum HP.

A later scene peer could therefore receive stale resource/vitality values even though the active connection had already changed them.

## Change

`GameTcpProtocolServer.kt` now calls `publishPeerState(roleId)` immediately after MP consumption, after monster AI applies HP damage, after revive restoration, and after kill rewards. Town-revive relocation continues to publish its updated position through the existing scene-entry flow.

No client wire fields, message IDs, damage formulas, authentication rules, or packet ordering were changed.

## Validation boundary

- Kotlin source change committed as `4b41678b0ecd69ae993065e798249e719b9420e1`.
- Requires Android unit-test/compile CI.
- No two-client device test has yet verified peer HP/MP refresh in a live scene.
