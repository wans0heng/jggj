# 2026-12-19 — Monster AI and player damage peer broadcasts

## Finding

After moving monster HP and AI cooldowns to shared server-instance state, the attack animation and damage result still went only to the TCP connection whose worker claimed the monster's shared attack cooldown. Other nearby players could see the monster's HP/death lifecycle but not its attack animation or the target player's damage/death state.

## Change

- Added a nearby-peer broadcaster centered on the affected player.
- Monster `SC_CAST_FIRE` is sent to the selected target and broadcast to other nearby peers in the same scene.
- Monster damage `SC_UPDATE_HP` and `SC_MAGIC_EFFECT` are sent to the target and broadcast to nearby peers.
- Lethal monster damage additionally broadcasts the existing `SC_ROLE_DEATH` payload.
- Existing per-target authoritative HP mutation and shared monster cooldown logic remain unchanged.

## Commit

`a1659ef5aee5b6a2b78fa1525325b4ab8cd50bd2`

## Validation boundary

- This is a server-side scene visibility correction based on the existing verified message IDs/payload builders.
- Android CI/build for this exact commit has not yet been confirmed.
- No multi-device client test has verified animation, HP bars, damage effects, or death UI.
- Broadcasts are limited to peers in the same scene within 130m of the target/player or monster.
