# 2026-12-22 — Kotlin-only line and dungeon identity boundary audit

Branch: `server-0.5.17-protocol-repair`
Audited revision: `d6df4cbb010c6e3de894f9019e7c401f413ce4da`
Evidence scope: current Kotlin runtime and tests only. Legacy C#/Kotlin source archives and legacy configuration are intentionally excluded.

## Verified current implementation

- The TCP session has `currentLineId`, initialized to 1.
- Online peer snapshots carry a `lineId`; peer lookup filters by both `sceneSn` and `lineId`.
- Peer enter/leave broadcasts pass the joining/leaving peer's line.
- The peer snapshot and movement broadcast helpers resolve the sender's active line through its online-peer record.
- Shared ground-drop visibility/ownership checks include `lineId`.
- Monster runtime state is keyed by `(sceneSn, lineNum, spawnSn)`; HP, death, respawn and AI state are therefore line-scoped.
- Current spawn and session call sites pass the active `currentLineId`. The default line remains 1.
- The sub-line UI protocol currently advertises one ordinary line. This is consistent with the fact that the server does not yet have evidence or an operational user-selected second line.

## Critical boundary: dungeon instance is not ordinary line

The inspected Kotlin session and runtime identity model exposes scene and ordinary line, but no independent `dungeonInstanceId` dimension. The stage builder currently derives its instance-like value from the scene SN; this does not create isolated concurrent dungeon runs. A dungeon scene SN plus line 1 is not a unique dungeon run identity.

Consequences:
- Two parties entering the same dungeon scene cannot be safely represented as two isolated instances by the current scene/line identity alone.
- Peer visibility, monsters, drops, broadcasts, and persistence would collide if multiple dungeon runs shared the same scene and line.
- Do not use `lineId` as a substitute for `dungeonInstanceId`.
- Do not advertise or enable multi-party dungeon instances until that independent identity is threaded through every authoritative subsystem.

## Next implementation boundary

A real dungeon-instance implementation requires an explicit instance ID allocated per run and carried through:
1. session state and scene-entry/stage payload;
2. online peer membership and all peer/movement broadcasts;
3. monster keys, spawn subscriptions, respawn and AI sweep scopes;
4. ground-drop storage, visibility and claim ownership;
5. scene object visibility and any instance-scoped interaction;
6. durable role/run ownership and cleanup on completion, disconnect, or expiry.

The current ordinary-line foundation should remain separate and unchanged while this is designed. No evidence in this Kotlin-only audit establishes the exact client-side instance-ID contract or lifecycle.

## Change boundary

Documentation only. No runtime code, task logic, item logic, balances, role grants, or release files changed. No APK produced.
