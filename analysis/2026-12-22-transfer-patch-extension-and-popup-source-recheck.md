# 2026-12-22 — follow-up: exact transfer implementation and patch gate

Branch: `server-0.5.17-protocol-repair`

## Direct source reinspection

Reopened `decompiled/GOEGame/TransferMod.cs`, `decompiled/GOEGame.Patching/PatchHost.cs`, and `decompiled/GOEGame.Patching/PatchExtension.cs` from the recovered client analysis artifact.

### Confirmed transfer gate behavior

- `GoToTaregtScene` calls `PatchHost.BlockSceneTransfer()` before team/cross-scene handling.
- `OnCSTransfer` calls `PatchHost.BlockSceneTransfer()` again.
- The base `PatchExtension.BlockSceneTransfer()` returns false.
- `PatchHost.BlockSceneTransfer()` returns false when no extension is registered; it returns true if an extension explicitly blocks or throws.
- If target scene is loaded, `GetIsTransfer` checks current active `SceneConf.isTransfer`; zero shows localization 133006 and logs `当前场景不允许传送`.
- It then builds and sends `CSTransfer` (30366).

### Popup mismatch remains important

The literal phrase `副本内不能传送` does not occur in the recovered decompiled source. The built-in current-scene transfer gate displays localization 133006, mapped in the supplied source localization table to `当前场景不可以传送`. These are not the same text. So the user's popup is not yet attributable to this built-in gate.

The default patch extension does not block transfer. A custom installed extension could, but its behavior must be inspected in the actual installed APK; do not assume it is the cause.

## What this means for next implementation

The existing server endpoint-only APK patch workflow cannot fix this. It only changes `SERVER_LIST_HOST` in the client config and does not modify IL2CPP logic or `ClientPatch.bytes`.

The next useful artifact is the exact APK currently installed by the user, not another server APK. Inspect that APK's `ClientPatch.bytes`, active scene config and localized resource bundle, then compare the actual client build with the recovered decompilation. Until that is available, no safe client patch can be authored and no server-side bypass is justified.

No runtime code, currency, item, task, equipment, transfer policy, or APK was modified or built.
