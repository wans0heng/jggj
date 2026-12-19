# 2026-12-19 — Synchronize peer monster visibility membership

## Finding

The death cleanup path broadcast `SC_SCENE_OBJECT_LEAVE_VIEW` to nearby peers, but only removed the monster ID from the killer connection's local `sentMonsterIds`. Other connections retained stale IDs in their local visibility sets. If a peer moved away and later returned before/after the respawn cycle, its refresh logic could incorrectly assume the monster was already visible and skip the enter-view packet.

## Fix

- Added a server registry mapping each online role to the same concurrent monster-visibility set used by its TCP handler.
- Register the set when a role takes over an online session; remove it only when that exact session disconnects.
- Monster leave-view broadcasts remove the spawn ID from every receiving peer's set.
- Monster respawn enter-view broadcasts add the spawn ID to every receiving peer's set.
- Clear the registry during server shutdown.

## Commits

- `1a3ba8ec814fcb6b8ff8974fe1e44045bbf8626e` — visibility registry and broadcast synchronization.
- `a411e997a1e88fcd23ce84647b9a5731b0754390` — shutdown cleanup.

## Validation boundary

The change is committed but the Android CI and APK build for this exact code have not yet been confirmed. No two-client device test has verified move-away/re-enter/respawn behavior.
