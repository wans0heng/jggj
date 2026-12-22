# 2026-12-22 — PatchHost transfer gate and exact client pre-send rejection audit

## Findings

### PatchHost.BlockSceneTransfer is extension-delegated, not a built-in dungeon rule

The recovered `GOEGame.Patching.PatchHost` loads an external asset named `ClientPatch.bytes`, loads assembly `ClientPatch`, and calls `ClientPatch.PatchEntry.Initialize()`. That entry must install a `PatchExtension` with API version 18.

`PatchExtension.BlockSceneTransfer()` is virtual and its base implementation returns `false`. `PatchHost.BlockSceneTransfer()` delegates to the installed extension:
- no extension installed: returns false;
- extension callback returns true: blocks transfer;
- callback throws: logs `[ClientPatch] transfer callback failed` and fails closed (returns true).

The decompiled source bundle contains the host and abstract extension interface, but not the `ClientPatch.bytes` asset or its implementation. Therefore it cannot establish whether the user's installed patch extension blocks transfer in a dungeon or ordinary map.

### All three call sites

- `TransferMod.GoToTaregtScene()`: returns immediately when the extension blocks.
- `TransferMod.OnCSTransfer()`: checks again before loading target scene / `GetIsTransfer` / network send.
- `SceneMod.SwitchSubline()`: also blocks line switching through the same extension.

No built-in check against `DungeonMod.Active` exists in these host methods.

### Built-in local scene flag remains a separate gate

After the extension gate, `OnCSTransfer()` calls `GetIsTransfer(sceneSn)`. That method checks the **currently loaded** `SceneMod.Inst.SceneConf.isTransfer`; if zero, it shows localization key 133006, logs `当前场景不允许传送`, and returns false before `Net.Send(CSTransfer)`.

This is not a check of the target scene's `isTransfer` field; the method parameter `sceneSn` is not used by the condition. Consequently a scene configuration mismatch or wrong currently loaded SceneConf can suppress all transfers before 30366.

### Transfer enum and payload cross-check

Both client enums define `PaidTransfer/PAID_TRANSFER = 11`. The `CSTransfer` payload for this mode contains repeated target values: target scene SN, then rounded X/Y/Z multiplied by 100. The Kotlin service handler now accepts type 11 and extracts the first value as target scene SN. Original server handler uses the target scene entry point rather than these client coordinate tail values.

## What is established vs unknown

Established:
- PatchHost itself does not default-block.
- An installed ClientPatch extension can block, and its exception path blocks.
- Built-in `GetIsTransfer` blocks on current SceneConf.isTransfer=0 before sending 30366.
- Kotlin service now accepts PAID_TRANSFER=11 after a request arrives.

Unknown:
- The contents and behavior of the installed `ClientPatch.bytes` extension.
- The exact `ConfScene` object and `isTransfer` value in the user's running client at the moment of the popup.
- The exact popup text from the user's running client; the recovered source's built-in key 133006 is logged as `当前场景不允许传送`, which is not proof it matches the user's wording.

## Next decisive evidence

To distinguish the two remaining client-side gates, collect client log lines around the failed attempt:
- `[ClientPatch] loaded ClientPatch.dll`
- `[ClientPatch] initialize failed`
- `[ClientPatch] transfer callback failed`
- `当前场景不允许传送`

Also record current scene SN and the installed client's `ConfScene.isTransfer` for that scene. If the extension callback is responsible, inspect the exact `ClientPatch.bytes` from the user's installed build; if the local flag is responsible, correct the scene config/data mismatch rather than weakening all dungeon restrictions.

No runtime code changed in this audit. No main-branch changes.