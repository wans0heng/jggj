# Scene transfer flag investigation

Date: 2026-12-22
Branch: server-0.5.17-protocol-repair
Source: uploaded 源码.zip, ZxGame/data/all_conf/conf_Scene.tsv and ZxGame/Scene.cs

## Confirmed scene configuration

The source archive's conf_Scene.tsv has distinct fields `type`, `gameplayType`, `enterDungeon`, and `isTransfer`.

| Scene | Name | type | gameplayType | enterDungeon | isTransfer |
|---|---|---:|---:|---:|---:|
| 301 | 河阳城 | 1 | 0 | 1 | 1 |
| 302 | 青云山 | 1 | 0 | 1 | 1 |
| 1003 | 首领挑战1003 | 2 | 6 | 0 | 0 |

Thus `enterDungeon=1` is not equivalent to being inside a dungeon and must not be used as a teleport prohibition. The source explicitly marks scene 301 as transferable (`isTransfer=1`) and dungeon scene 1003 as non-transferable (`isTransfer=0`).

## Protocol path already present in Kotlin

The current Kotlin 30366 handler reads transfer type from field 1 and target scene SN from repeated field 2, then validates the target scene and spawn data. It does not check the current scene's `isTransfer` property. The scene entry packet (60001) carries the scene SN in stage fields 1 and 2 and uses changeType=9 for world-map transfer, matching the supplied C# implementation's documented convention.

The Kotlin source currently contains stale comments saying only type 1 is accepted, although MapTransferPolicy was updated to accept types 1 and 2. This comment/log-reason inconsistency is not itself a reason for a client-side “cannot teleport” popup.

## What this proves and does not prove

- If the client shows the warning before sending TCP message 30366, the rejection is client-side; changing the server handler cannot remove that local gate.
- If 30366 is sent, the server log should show `currentScene`, `type`, `targets`, `target`, and whether 30367 was returned. That distinguishes target validation failure from a client-only block.
- The uploaded archive contains server C# and shared configuration, not the Unity client source that implements the popup. Therefore the exact client condition and localized message cannot yet be proven from this archive alone.
- The strongest configuration conclusion is that scene 301 must be treated as transferable and `enterDungeon` must not be used as the prohibition flag. The relevant original config field is `isTransfer`.

## Next verification

Capture a log beginning immediately before tapping the map teleport item and ending after the popup. Check whether a TCP 30366 request appears. If it does not, inspect the client-side scene-state/config initialization for scene 301; if it does, inspect the server's 30366 decision and 30367 response. No speculative bypass of dungeon safety checks is introduced.
