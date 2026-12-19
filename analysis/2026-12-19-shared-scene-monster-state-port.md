# 2026-12-19 — Shared scene monster state and cross-player visibility

## Problem

Monster HP, dead IDs, respawn deadlines, and AI attack cooldowns were declared inside each client TCP handler. Two players therefore had separate health bars and could independently trigger the same spawn's AI attack. This is a per-connection simulation, not a shared scene.

## Implementation

- Moved monster HP, dead-spawn set, respawn deadlines, and AI attack deadlines to server-instance state shared by all TCP workers.
- Added a world-state lock around damage transitions so concurrent hits cannot overwrite each other's HP or both claim the final hit.
- Added a shared cooldown claim for monster AI attacks so connected workers do not each trigger the same spawn's attack on the same cooldown window.
- Broadcast monster HP/effect updates, death leave-view, and respawn enter-view to nearby online peers in the same scene.
- Clear the shared world state when the TCP server stops.

## Commits

- Main shared-state and peer-broadcast implementation: `ff07edeaeb048fd1f8706b92f5d2816b3035ae92`.
- Follow-up AI attack cooldown serialization: `9657b08a5c3b3495ea5a874eccf0339bbc16310d`.

## Validation limits

- Android CI and APK build for the main implementation were triggered and were still running at the time of this report.
- The follow-up commit triggers a new CI/build cycle.
- No two-device runtime test has yet confirmed shared monster HP, one-time death, respawn, or AI cooldown behavior.
- World state is shared within one running GameTcpProtocolServer instance; this is not a distributed/multi-process world-state service.
- Damage formula and reward/drop semantics remain the existing simplified implementation; this change addresses ownership/concurrency/visibility only.
