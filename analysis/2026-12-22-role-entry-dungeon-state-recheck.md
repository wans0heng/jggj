# 2026-12-22 — Role entry and false dungeon-state recheck

Branch: `server-0.5.17-protocol-repair`

## Result

The current evidence does not support the theory that the Kotlin server marks the role as being inside a dungeon during ordinary login.

### Server login state

- A new TCP handler initializes `currentSceneSn = TEST_SCENE_SN` and `currentLineId = 1`.
- On character login, the handler reads the saved scene and applies `RoleSceneRestorePolicy.resolve`.
- An unsupported/unverifiable saved scene falls back to the test scene (301); the saved position is discarded and the fallback scene/entry position is persisted.
- No dungeon-instance ID is stored in the active connection state.
- `CS_QUERY_DUNGEON_INSTANCE` returns `-1` (NONE).

### Scene-enter protocol

The original server source `Build60001.BuildEnterScene` and current Kotlin `scRoleEnterScene` agree on the DStage identity:
- field 1: synthetic scene instance ID `(1L shl 32) | sceneSn`;
- field 2: scene SN;
- field 3: position;
- field 4: direction;
- field 5: line number (1).

Therefore DStage field 5 is not a dungeon flag, and the instance-ID format is not evidence of a dungeon session. The top-level scene-enter message also does not set a dungeon marker.

## Stronger remaining suspect: local scene transfer permission

The original client transfer audit established that the client checks the active local `ConfScene.isTransfer` before it sends `CS_TRANSFER` (30366). If this value is 0, it blocks locally and no 30366 reaches the server. This gate is separate from `SceneConf.gameplayType` / normal-vs-dungeon classification.

The exact runtime config extraction from the original APK did find one 40,960,216-byte SQLite candidate containing the `conf_Scene`, `conf_MapTeleporter`, and `conf_Teleporter` schemas and the local transfer-denial text. However, its SQLite header/page metadata is malformed and SQLite cannot read rows. Thus the row for scene 301, especially `isTransfer`, is not yet verified. No value is inferred.

## Conclusion and next evidence required

- Server-side ordinary login currently appears to enter scene 301 on line 1 with no dungeon instance.
- The screenshot's wording alone cannot prove that the role is classified as a dungeon.
- Because the failed attempt previously had no inbound 30366, the highest-value next check is the installed client's active `ConfScene` row for scene 301 and the local transfer-gate result at the exact popup.
- Do not loosen server transfer validation, change transfer prices, or alter dungeon rules until that client-side value is established.

No gameplay code or transfer policy was changed by this audit.
