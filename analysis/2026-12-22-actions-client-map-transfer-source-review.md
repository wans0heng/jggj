# 2026-12-22 — GitHub Actions client artifact review: map transfer

Branch: `server-0.5.17-protocol-repair`
Reviewed server branch head: `0d140f999a00f407b7bae780d8dea9240b2fb36a`

## Source inspected

Downloaded the historical GitHub Actions artifact `original-client-analysis.zip` (artifact ID `17065253225`). It contains decompiled original Android client C# sources, including:

- `decompiled/GOEGame/TransferMod.cs`
- `decompiled/GOEGame/ConfScene.cs`
- `decompiled/GOEGame/SceneMod.cs`
- `decompiled/GOEGame.Patching/PatchHost.cs`
- `decompiled/GOEGame.Patching/PatchExtension.cs`
- `decompiled/GOEGame.Message/CSTransfer.cs`
- `decompiled/GOEGame.Message/TransferType.cs`

Artifact ZIP SHA-256: `390fd06ce7ec0731dd42987d698bfca39557898b2e81525fc47bb252f43ced58`.

## Exact original-client transfer path

In `TransferMod.GoToTaregtScene`:

1. Calls `PatchHost.BlockSceneTransfer()`; true returns immediately.
2. A followed non-leader can be blocked by team-follow conditions.
3. Cross-scene team transfer may require confirmation.
4. Otherwise calls `OnCSTransfer`.

In `TransferMod.OnCSTransfer`:

1. Calls `PatchHost.BlockSceneTransfer()` a second time.
2. Loads target config using `ConfScene.Get(sceneSn)`.
3. If target config exists but `SceneMod.Inst.IsSceneLoaded(confScene)` is false, displays local message 107192 and sends no transfer request.
4. Otherwise calls `GetIsTransfer(sceneSn)`.
5. `GetIsTransfer` does **not** inspect its `sceneSn` argument. It checks the current `SceneMod.Inst.SceneConf.isTransfer`. If zero, displays localized key 133006, logs `当前场景不允许传送`, returns false, and sends no request.
6. On success, world-map transfer sets type `WORLD_MAP_TRANSFER=1`, puts exactly the target scene SN in TargetList, and sends message 30366.

The protobuf source `CSTransfer.cs` confirms message ID 30366, field 1 enum type and field 2 repeated int32 target list. `SWITCH_LINE_TRANSFER=4` instead places the line number in TargetList; it must not be parsed as a target scene.

## Patch hook behavior

The original `PatchHost.BlockSceneTransfer()` returns `extension?.BlockSceneTransfer() ?? false`; it returns true on callback exception. The base `PatchExtension.BlockSceneTransfer()` implementation returns false.

The previously recovered active DiagnosticPatch inventory contains no `BlockSceneTransfer` override. On that identified patch build, the hook therefore does not explain a transfer veto. This does not rule out a different extension build installed on the device.

## Scene configuration cross-check

The recovered original client configuration review records:

- Scene 301 河阳城: `type=1`, `gameplayType=0`, `isTransfer=1`.
- Ordinary scenes 301–306: `type=1`, `gameplayType=0`, `isTransfer=1`.
- Dungeon copies 8020–8025: `type=2`, `gameplayType=48`, `isTransfer=0`.

Thus, if the live client really has current `SceneConf.sn=301`, the built-in current-scene transfer gate should pass. Dungeon status is not inferred from the ordinary scene's gameplay type or from the server's spawn-index coverage.

## Diagnostic conclusion

For a failed world-map tap while in 河阳城:

- If no outbound 30366 is sent, the fault is in a pre-send client condition: patch hook, team-follow/confirmation path, target scene config/resource loading, or the actual current `SceneConf` value.
- If 30366 is sent, inspect its field 1 and field 2, then correlate the server's 30367 or 60001 response.
- The known built-in `isTransfer` gate alone does not explain a block in scene 301 when the client loaded the verified original configuration.
- Message 107192 corresponds to target scene/resource not loaded in this code path; key 133006 is the current-scene transfer prohibition message. Do not conflate these local messages with a server 30367 rejection.

## Remaining evidence gap

The historical artifact is decompiled client source and config evidence, not a live reproduction of the user's exact installed APK/session. A fresh failed-tap log is still needed to establish the actual current scene SN, whether the client emits 30366, and the exact popup/localized key. The currently identified ClientPatch does not override the transfer hook, but the installed assembly on the user's device has not been fingerprinted in this review.

No application code, server transfer policy, task, item, equipment, or line implementation was changed by this report.
