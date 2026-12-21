# 2026-12-21 Map transfer path: exact client behavior and server data boundary

Branch: `server-0.5.17-protocol-repair`

## Additional original-client source recovered

Source: historical original-client decompilation artifact `artifact-17065253225`, files:
- `decompiled/GOEGame/TransferMod.cs`
- `decompiled/GOEGame.Patching/PatchHost.cs`
- `decompiled/GOEGame.Message/CSTransfer.cs`
- `decompiled/GOEGame.Message/TransferType.cs`

### Actual client call path

For map transfer:
1. `TransferMod.GoToTaregtScene(...)` calls `PatchHost.BlockSceneTransfer()` before team/cross-scene confirmation.
2. After confirmation, `OnCSTransfer(...)` calls `PatchHost.BlockSceneTransfer()` a second time.
3. It resolves the target with `ConfScene.Get(sceneSn)`. If a non-null target config is not loaded, it displays local message 107192.
4. It then calls `GetIsTransfer(sceneSn)`. Despite the parameter name, the method checks **the current** `SceneMod.Inst.SceneConf.isTransfer`, not the target scene's isTransfer. A current-scene value of 0 displays message 133006 and returns without sending.
5. On success, `WORLD_MAP_TRANSFER` writes exactly one target scene SN into `CSTransfer.TargetList`, with enum value 1, then sends message ID 30366.

This confirms that current scene 301 with original `isTransfer=1` passes the built-in local scene gate. The target's own `isTransfer` is not checked by this method. The client also checks the patch hook twice, so an installed extension can still veto either stage.

### PatchHost fallback behavior

The recovered original `PatchHost.BlockSceneTransfer()` implementation:
- returns `extension?.BlockSceneTransfer() ?? false`;
- catches exceptions, logs `[ClientPatch] transfer callback failed`, and returns true.

Therefore, if no extension is installed, the host does **not** block transfer. If an extension is installed, its override decides. The currently available extracted base metadata confirms the abstract hook exists, but the installed ClientPatch assembly's actual override body has not yet been recovered. Do not infer that the override blocks.

## Original scene configuration correction

The recovered SQLite database `config_ConfData_recovered.db` passed `PRAGMA integrity_check = ok`. Exact `conf_Scene` rows show:

- Main ordinary maps 301–308, 310–311: `type=1`, `gameplayType=0`, `isTransfer=1`, `subline=15`.
- Ordinary sub-scenes 312–315: `type=1`, `gameplayType=0`, `isTransfer=1`, `subline=1`.
- 8014 凌霄城战: `type=1`, `gameplayType=0`, `isTransfer=1`, `subline=1`.
- Dungeon scenes 8020–8025: `type=2`, `gameplayType=48`, `isTransfer=0`, `subline=0`.
- The table has 43 rows in total; the scene IDs are sparse. Do not treat ranges such as 1003–1015 or 2001–2016 as continuous IDs.

## Server-side data boundary

The server currently accepts a map target only if it is in `SUPPORTED_MONSTER_SCENE_SNS = {301,302,303,304,305,306}` and `SceneMonsterSpawnIndex.hasScene(targetSceneSn)` is true.

The repository's packaged spawn assets are only:
- scene 301 (four gzip chunks)
- scene 302
- scene 303
- scene 304
- scene 305
- scene 306

No original spawn dataset for 307, 308, 310, 311, 312–315, or 8014 is currently packaged. The recovered `conf_Scene` table does not contain a `SpawnData.ForScene` table; the client spawn/scene data is supplied through a separate runtime resource pipeline. Therefore, widening the server allowlist now would move the character into scenes for which this server has no verified spawn data and no verified entry points.

## Decision and next safe step

- Do not change the transfer allowlist yet.
- Do not conflate ordinary sub-scenes with dungeon instances.
- Recover the installed `ClientPatch.bytes` assembly or its source and inspect the concrete `BlockSceneTransfer()` override.
- Separately recover the original runtime spawn bundle / `SpawnData.ForScene` for the additional ordinary maps, then import matching spawn rows and entry points with integrity checks.
- Add correlated diagnostics for current scene, transfer type, target scene, and whether 30366 reached the server. Existing historical logs are not correlated to the failed tap.

No application code was changed, no transfer rule was widened, and no real-device reproduction was performed in this audit.
