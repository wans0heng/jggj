# 2026-12-21 — Original client map-transfer gate audit

Branch: `server-0.5.17-protocol-repair`
Audited server head: `226490a2763043f61b772a3ad9e637af416c8cb8`
Client evidence: Actions artifact `17065253225`, decompiled original client classes.

## Executive finding

Do not remove the server's target-scene validation based only on the current symptom. The original client has a separate local transfer gate that runs before it sends message 30366. This is a stronger first diagnostic target for a user who is already in a normal scene and reports that the map transfer action is blocked.

## Exact client request protocol

From `GOEGame.Message.CSTransfer`:

- Message ID: `30366`.
- Field 1: `TransferType` enum.
- Field 2: repeated int32 `TargetList`.
- Default transfer type: `WORLD_MAP_TRANSFER = 1`.
- For `TransferClientType.WORLD_MAP_TRANSFER`, the client puts exactly the target scene SN in field 2.
- `TELEPORTER_TRANSFER = 2`; `SWITCH_LINE_TRANSFER = 4`; `SPECIAL_SCENE = 5`; `KEEP_ON_SCENE = 6`; other enum values are defined in the client class.

The Kotlin server's field 1 / repeated field 2 decoding matches this wire shape.

## Client-side gates before 30366

From `GOEGame.TransferMod.OnCSTransfer`:

1. `PatchHost.BlockSceneTransfer()` can stop the transfer before any packet is sent. The host fallback is false if no extension is installed; an extension can explicitly block it.
2. The target `ConfScene` must be locally loaded, otherwise the client shows local message 107192.
3. `GetIsTransfer(sceneSn)` checks the **current scene's** `SceneConf.isTransfer`. If it equals 0, the client displays local message key 133006, logs “当前场景不允许传送”, and returns false. In this branch, no 30366 request is sent.
4. Only after these checks does the client construct and send `CSTransfer(30366)`.

This means a user can be on a normal (non-dungeon) scene and still be blocked if that scene's `conf_Scene.isTransfer` is 0. Scene gameplay type and transfer permission are separate configuration fields.

## Scene type semantics

From `GOEGame.ESceneType`:

- `NORMAL = 0`
- `DUNGEON = 1`
- other activity scene types have distinct values.

From `GOEGame.SceneMod`, its public `SceneType` is derived from `SceneConf.gameplayType`, not from `SCRoleEnterScene.SceneType`. `MapType` is separately derived from `SceneConf.type`.

The `SCRoleEnterScene` protobuf field 5 is indeed `sceneType` (int32), but the inspected SceneMod's gameplay SceneType property is derived from local ConfScene.gameplayType. Therefore merely adding field 5 to 60001 is not established as a fix for the client's local transfer gate.

## Server-side status

The Kotlin server handles `CS_TRANSFER = 30366`, reads field 1 as transfer type and the first repeated field 2 value as target scene SN, and currently accepts only scenes 301–306 with a non-empty loaded monster spawn index.

The server source comment records the original server `HandleTransfer` conditions as target `conf_Scene.type == 1` and non-empty `SpawnData.ForScene`. The current spawn-index check is a partial local approximation because scene data coverage is incomplete. Do not remove it or widen the target list without recovering the authoritative scene and spawn configuration.

## Existing client log evidence

The supplied 2026-12-18 server log shows normal scene 301 gameplay and movement, but contains no received `30366` request in that session. This is consistent with a client-side pre-send gate, but does not prove which gate fired. The log predates the current transfer diagnostic and does not include the user's exact failed tap.

## Next implementation steps

1. Recover the exact `conf_Scene` row for the active normal scene, especially `gameplayType`, `type`, `isTransfer`, `asset`, and `enterPoint`. The prior `config_ConfData` artifact was reported as malformed by SQLite; do not invent these values.
2. Inspect the active ClientPatch extension's `BlockSceneTransfer` implementation, if one is installed in the user's client package.
3. Add a client/server diagnostic correlation: record current scene SN, local `isTransfer` result, whether `30366` was sent, then server transfer type and target SN.
4. Only if 30366 reaches the server, validate its type-specific TargetList semantics and server-side target scene checks.
5. Keep normal and dungeon scene types separate. Do not use monster-spawn support as the definition of dungeon status.

## Change boundary

This commit adds this audit report only. No server behavior, scene allowlist, or APK was changed. No real-device reproduction was performed in this audit.
