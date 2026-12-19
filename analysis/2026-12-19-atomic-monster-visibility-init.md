# 2026-12-19 — Atomic monster visibility initialization

## Finding

The per-connection scene visibility refresh previously filtered `deadMonsterIds` and then initialized shared monster HP in separate unsynchronized steps. A stale candidate list could race with another player's lethal hit: the kill removes shared HP and marks the spawn dead, then the visibility worker could `putIfAbsent` the HP back into the shared map.

## Fix

- Candidate visibility is still computed from the player's 100m view.
- The authoritative dead-marker check and shared HP initialization now run together under `monsterWorldLock`.
- A spawn killed before the lock is acquired is not re-added to the entering-view list and its HP is not recreated.
- Per-connection sent-monster tracking is updated only for candidates accepted by the atomic shared-state check.

## Commit

`95cce8a6983c1d3c4a6375be170cad765427e8b8`

## Validation boundary

The prior shared-state commit `5a3af1b` passed Android CI and signed APK build. This new race fix requires its own CI/build run. No multi-device runtime test has yet been performed.
