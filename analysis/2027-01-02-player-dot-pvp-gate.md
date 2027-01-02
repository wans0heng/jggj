# 2027-01-02 — Player-target DOT gate and session ownership

## Confirmed source state

- `GameTcpProtocolServer.handle()` owns mutable per-connection role state: `currentHp`, `currentMp`, `maxHp`, `maxMp`, `isDead`, `stateLock`, and that connection's `output`.
- `onlinePeers` contains published snapshots (`OnlinePeerState`), not authoritative mutable HP/MP state.
- The monster-AI damage path applies player damage inside the owning session closure, under `stateLock`, then sends `SC_UPDATE_HP` and `SC_MAGIC_EFFECT` to the target and broadcasts to nearby peers. Lethal damage additionally sends `SC_ROLE_DEATH`.
- The player-target guard in the skill handler rejects an `onlinePeers` role target before MP consumption and intrinsic treasure cast EXP, with reason `player_target_requires_explicit_pvp_validation`.
- Scene role serialization currently writes `EPKMode.PEACE` (field 13, value 1) for every role.
- `broadcastPeerMessage` uses the target role's current published scene/line/position and sends to nearby peers; it does not itself authorize PvP.

## Consequence

The current protocol server advertises PEACE mode and deliberately rejects player targets. Implementing player Aura DOT now would bypass the existing PvP gate. It is not correct to treat an arbitrary role ID as a legal combat target or to mutate another session's `OnlinePeerState` snapshot.

## Safe implementation boundary

Before player DOT:
1. Identify the original client's authoritative PK-mode configuration and wire update/request message.
2. Persist or otherwise authoritatively track each role's PK mode on the server.
3. Add a target authorization predicate that checks scene, line, range, self-targeting, party/faction rules and both roles' PK states before MP cost, cast EXP or damage.
4. Dispatch damage to the target's owning session state; mutate HP/MP and death state only there (under that session's state lock), then publish a fresh `OnlinePeerState` and send the same HP/effect/death messages used by the existing monster-AI player damage path.
5. Add two-client tests for PEACE rejection, legal PK damage, lethal DOT, disconnect during DOT, and Aura begin/end delivery.

## Explicit non-claim

This is a source audit only. No player-target DOT implementation or two-client device test is claimed. Monster-target type-8 DOT remains separate. Type 42 remains disabled until its client execution path is proven.

## Original client PK-mode protocol confirmation (2027-01-02)

The extracted original-client protocol map resolves the exact message IDs:

- `CSChangePkmode`: client-to-server ID **61304**, response ID **61305**.
- `SCChangePkmode`: server-to-client ID **61305**.
- Request payload: field 1 `pkModeSelected` (int32).
- Response payload: field 1 `result` (int32), field 2 `pkModeSelected` (int32).
- Scene role structure separately carries `pkMode` and `pkModeSelected`; these are not interchangeable.
- The protocol-map row is high-confidence same-name/same-module mapping: `61304 61305 CSChangePkmode SCChangePkmode`.

The server's `SourceProtocolContract` now records IDs 61304/61305 and their field numbers/names, with a dedicated `PkModeProtocolContractTest`.

The actual PK enum values, server-side change eligibility rules, cooldown/scene restrictions, and whether the mode change updates nearby observers are not yet verified. Do not accept arbitrary int32 values or enable player damage until those semantics are extracted from the original client and server behavior.
