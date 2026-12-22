# 2026-12-22 — client paid world-map transfer callback trace

Branch: `server-0.5.17-protocol-repair`

Source bundle: Actions artifact `original-client-analysis.zip` (artifact ID `17065253225`).

## Confirmed source flow

- `GOEGame.WorldMap.UIItem_MapBtn.OnClickMapBtnBtn` only selects a map and opens `UI-MainMap.prefab`; it does not send a transfer request.
- `SceneMod.Teleport(..., type= WORLD_MAP_TRANSFER)` stores target scene/position/type and invokes `Hero.OnGoToTargetScene`.
- `TransferMod.OnInit` subscribes `GoToTaregtScene` to that event.
- `TransferMod.GoToTaregtScene` first calls `PatchHost.BlockSceneTransfer()`. If blocked, it returns without sending. Otherwise it can show a cross-scene team confirmation, or call `OnCSTransfer`.
- `TransferMod.OnCSTransfer` calls `PatchHost.BlockSceneTransfer()` again. It then loads `ConfScene.Get(sceneSn)`; if target config exists but target scene is not loaded, it displays local message 107192 and returns. Next it calls `GetIsTransfer(sceneSn)`; if current scene config exists and `isTransfer == 0`, it displays local message 133006 and returns. Only after these gates does it build `CSTransfer` and call `Net.Send(msg)`.
- For `TransferClientType.WORLD_MAP_TRANSFER`, the outgoing message uses `TransferType.WORLD_MAP_TRANSFER` and puts the target scene SN in target_list.

## Important implications

1. The screenshot's paid-consume confirmation and the transfer protocol send are distinct stages. The paid prompt being shown does not prove `Net.Send(CSTransfer)` ran.
2. The 99.txt absence of inbound 30366 is consistent with an early client-side return before `Net.Send`.
3. The two explicit client patch gates are high-priority candidates. `PatchHost.BlockSceneTransfer()` returns false when no patch extension exists, but returns true on extension exception (fail-closed). It may also return true if an installed extension intentionally blocks the transfer.
4. The target-scene-loaded gate and current-scene `isTransfer` gate are additional early-return points. Note the code checks the **current scene's** `SceneConf.isTransfer`, not the target scene's flag.
5. The source for the map selection button only opens `UI-MainMap.prefab`; the exact paid dialog callback likely lives in `UI_MainMap` or its associated map-item/teleporter UI. This file is the next source target to inspect, along with the data/config that chooses consumable-vs-paid prompt.

## Safe next diagnostic

Before changing any code, add narrowly scoped client diagnostics at the actual confirmation callback and at each gate in `GoToTaregtScene` / `OnCSTransfer`: selected target scene SN, transfer client type, current SceneSN, current SceneConf.isTransfer, target ConfScene existence/loaded state, PatchHost result, and whether `Net.Send` is reached. Do not log credentials or arbitrary packet payloads.

No runtime code, APK, currency, inventory, transfer policy, task, or equipment behavior changed in this source audit.
