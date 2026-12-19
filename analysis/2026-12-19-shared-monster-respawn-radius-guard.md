# 2026-12-19 — Shared monster respawn visibility guard

## Review finding

During review of the shared-world migration, the respawn claim was found to have lost the original 100m player-distance guard when the per-connection state transition was moved under the shared lock. Without the guard, the first worker processing a due spawn could claim the respawn even when its player was far away.

## Fix

The shared-lock claim now checks both the respawn deadline and that the claiming player remains within the 100m spawn visibility radius before removing the dead marker and restoring shared monster HP. Only one worker can claim the transition.

## Commit

`5a3af1b2fcea91ea6058c7fc2a70a0f1ae707a46`

## Validation

Requires the current Android CI/build. No live multi-client respawn test has been performed.
