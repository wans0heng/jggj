# 2026-12-22 — Exact PatchHost transfer callback behavior (recovered client source)

## Directly inspected files

- `decompiled/GOEGame.Patching/PatchHost.cs`
- `decompiled/GOEGame.Patching/PatchExtension.cs`
- `decompiled/GOEGame/TransferMod.cs`

## Exact callback behavior

`PatchHost.BlockSceneTransfer()` is implemented as:

```csharp
try
{
    return extension?.BlockSceneTransfer() ?? false;
}
catch (Exception ex)
{
    Log("[ClientPatch] transfer callback failed: " + ex);
    return true;
}
```

The base `PatchExtension.BlockSceneTransfer()` implementation returns false.

Therefore, the host wrapper itself cannot block when no extension is installed. A block requires either:
1. the installed extension explicitly returns true; or
2. the extension callback throws, in which case the host fails closed and returns true.

This is now confirmed from the actual recovered source, not inferred from method names.

## Transfer path and second gate

The callback is invoked twice along the paid/world transfer path:
- `TransferMod.GoToTaregtScene()` before routing to `OnCSTransfer()`;
- `TransferMod.OnCSTransfer()` again immediately before checking scene-loaded state and `GetIsTransfer()`.

After both callback checks pass, `GetIsTransfer()` rejects only when the currently active `SceneMod.Inst.SceneConf.isTransfer == 0`; only after that does the client construct and send `CSTransfer` (30366).

For paid transfer, type is 11 and target list contains scene SN plus X/Y/Z multiplied by 100.

## What the current evidence does not reveal

The recovered bundle does not contain the actual runtime `ClientPatch.bytes` implementation. The host/interface source cannot tell whether the extension returns true for a particular scene, so we must not claim that ClientPatch is the confirmed cause.

The previously inspected server source configuration says scene 301 has `isTransfer=1`, while listed dungeon scenes have `isTransfer=0`. This does not prove which scene config object is active in the installed APK at the time of the user's attempt.

## CI status

A push-event workflow lookup for the immediately preceding audit commit `e4a7acdc45bda9946ca3fa46abd87355cdb49283` returned no associated workflow runs. This is not a test result and does not prove a build passed or failed.

## Next exact diagnostic

Capture the client log for one failed attempt and inspect:
- whether ClientPatch initialized and installed its extension;
- any `[ClientPatch] transfer callback failed` log;
- current scene SN and active `SceneConf.isTransfer`;
- whether a 30366 packet is emitted.

If callback logs are absent, inspect the exact installed APK's `ClientPatch.bytes` and scene config bundle. Do not weaken the dungeon gate or alter service behavior without that evidence.

No runtime code changed. No main-branch changes.
