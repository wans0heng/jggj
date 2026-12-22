# 2026-12-22 — Transfer refusal: client dungeon-state consumer trace and server scene identity

Branch: `server-0.5.17-protocol-repair`

## New direct source inspection

Inspected the re-downloaded client decompilation artifact `original-client-analysis.zip` (Actions artifact 17065253225), including `NPCMod.cs`, `TransferMod.cs`, `SceneMod.cs`, and `DungeonMod.cs`. Also re-opened the supplied original server source archive `源码.zip`, specifically `源码/ZxGame/Build60001.cs` and `源码/ZxGame/Scene.cs`.

## Findings

1. `NPCMod.TransferImmediatly()` checks only the pending target/party-follow state and calls `Transfer(..., PaidTransfer)`. The paid transfer checks swimming, same-scene walkability, and whether the free teleport item/currency is available. It does not contain a dungeon prohibition.
2. `TransferMod.OnCSTransfer()` checks the patch hook, target scene resource loaded state, and current `SceneConf.isTransfer`. It does not check `DungeonMod.Active` or the dungeon instance ID.
3. `SceneMod.SceneType` is `SceneConf.gameplayType`; `SceneMod.MapType` is `SceneConf.type`. The scene config assigned to `SceneConf` is selected by `DStage.Sn` and committed only in `SceneMod.OnEnterScene()`.
4. `DungeonMod.OnEnterScene()` only enters its dungeon lifecycle when `SceneMod.MapType == EMapType.Dungeon`. Its `ClearDungeon()` resets `mEnterConf`, `Active`, and status, but is called from module `Clear()`, not from every ordinary scene transition. However, the audited transfer gate itself does not use these retained values.
5. The source server's `Build60001.BuildEnterScene` explicitly constructs DStage:
   - field 1 instance ID = `(1 << 32) | sceneSn`
   - field 2 scene SN
   - fields 3/4 position/direction
   - field 5 line number = 1
   This confirms the Kotlin server's matching encoding is intentional; field 5 is line number, not dungeon state.
6. The source server's top-level SCRoleEnterScene writes changeType field 4 and hosting field 6; it omits top-level field 5 SceneType, matching the current Kotlin builder. The client-generated message defaults SceneType to 0, but SceneMod's gameplay SceneType is still derived from ConfScene.
7. The Kotlin server's per-connection state has `currentSceneSn` and `currentLineId=1`, but no `dungeonInstanceId`. Login restores scene SN from the database and sends it in 60001. There is no server-side stale dungeon-instance field to clear in this connection path.

## What is now ruled out

- DStage field 5 being incorrectly interpreted as a dungeon flag.
- The synthetic DStage instance ID format being an accidental dungeon marker; it matches the original server source exactly.
- The current built-in NPC/TransferMod path rejecting based on `DungeonMod.Active`.
- A server dungeonInstanceId leaking from a prior connection; no such state exists in the audited server handler.

## Remaining likely boundary

The reported exact wording `副本内不能传送` is not emitted by the recovered `NPCMod.Transfer` or `TransferMod.GetIsTransfer` paths. The latter emits key 133006 (`当前场景不可以传送`). Thus the observed wording belongs to another UI/localization path or a different client build/resource than the recovered code.

Given no inbound 30366 in the failed-session server log, the block remains client-side/pre-send. The most useful next artifact is a device log/client log around the exact popup, or the exact localized resource entry and call site from the installed build. A server-side bypass would be unsafe and would not resolve a pre-send local popup.

## Change boundary

No gameplay code, transfer policy, item/task code, or main branch was modified. This commit is a source audit only.