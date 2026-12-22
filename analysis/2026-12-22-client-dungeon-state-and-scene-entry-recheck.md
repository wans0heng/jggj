# 2026-12-22 — Client dungeon-state and scene-entry field recheck

Branch: `server-0.5.17-protocol-repair`

## Recovered source artifact

Re-downloaded Actions artifact `original-client-analysis.zip` (artifact ID `17065253225`) and directly inspected:

- `decompiled/GOEGame.Message/SCRoleEnterScene.cs`
- `decompiled/GOEGame.Message/DStage.cs`
- `decompiled/GOEGame/ESceneType.cs`
- `decompiled/GOEGame/SceneMod.cs`
- `decompiled/GOEGame/TransferMod.cs`
- `decompiled/GOEGame/DungeonMod.cs`
- `decompiled/GOEGame.MainMiniChat/UI_MainMiniChatAndFunctionBtn.cs`

## Corrections to the prior hypothesis

1. `DStage.field5` is `LineNum`, not a dungeon flag. The server's value 1 correctly represents ordinary line 1.
2. Top-level `SCRoleEnterScene.field5` is `SceneType`. The server currently omits it. The generated client message defaults the backing integer to 0, and `ESceneType.NORMAL=0`; omission alone therefore does not default to DUNGEON.
3. Client `SceneMod.SceneType` is computed from the locally loaded `SceneConf.gameplayType`, not from `SCRoleEnterScene.SceneType`. It is `NONE` only while SceneConf is null.
4. `SceneMod.OnLoadScene` sets `mLoadingSceneConf = ConfScene.Get(StageInfo.Sn)`; `OnEnterScene` later assigns `SceneConf = mLoadingSceneConf`. The server's scene SN 301 therefore selects the client's local ConfScene 301, assuming the matching resource/config is present and scene entry completes.

## Transfer gate reconfirmed

`TransferMod.GetIsTransfer(sceneSn)` checks only the current `SceneMod.Inst.SceneConf.isTransfer`; if zero it displays localization key 133006 and returns false before sending 30366. It does not inspect `SceneType`, `DungeonMod.Active`, StageId, or the destination's gameplay type.

The supplied original scene configuration identifies scene 301 as `gameplayType=0` and `isTransfer=1`. Thus the known built-in `GetIsTransfer` gate should permit transfer after a successful scene entry into correctly loaded scene 301.

## Dungeon-state consumers found

The recovered client uses `SceneMod.SceneType == ESceneType.DUNGEON` in UI and module decisions, including dungeon UI refresh and item-prompt selection. `DungeonMod.OnCSDungeonInfo` uses SceneType to decide whether to send dungeon-info requests. This confirms local SceneConf gameplayType is the key client-side classification source.

No exact literal `副本内不能传送` or `不能传送` string was found in the decompiled C# files in this artifact. The observed wording is therefore not yet mapped to a specific client method or localization key.

## Current conclusion

The fixed line number and omitted top-level SceneType are not supported as the cause. The leading remaining possibilities are:

- the device's active client config/resource for scene 301 differs from the supplied source config;
- the client has not completed `OnEnterScene`, leaving `SceneConf` stale or null;
- the observed popup is from a separate gate outside `TransferMod.GetIsTransfer` (for example a UI-level dungeon-state check);
- the running client build differs from the recovered client artifact.

The supplied server log still contains no 30366 request, so the rejection is before the server transfer handler. No server behavior, item/task logic, or main branch was changed by this audit. Do not weaken dungeon restrictions until the exact popup path is identified.

## Next decisive diagnostic

Add server-side login/scene-entry diagnostics for the exact values sent in 60001: scene SN, DStage line number, DStage ID, changeType, and whether top-level SceneType is present. Correlate those with the active client build and a failed transfer attempt. If possible, capture client logs around the popup to identify its localization key/call site.