# 2026-12-22 — paid map transfer confirmation callback traced

Branch: `server-0.5.17-protocol-repair`

Source reviewed from the original-client decompilation artifact `original-client-analysis.zip` (Actions artifact 17065253225). No runtime source was changed.

## Confirmed call chain

1. The world-map UI `UI_WorldMap` only selects a destination and opens `UI_MainMap`; it does not itself send a transfer packet.
2. `UI_MainMap.OnClickMapBtn` handles a click on a destination point. For another scene it finds a route to the teleporter / calls `NPCMod.AutoFindPos`.
3. `NPCMod.Transfer(..., PaidTransfer)` is the paid direct-transfer path. If `CanFreeFly()` is true, it skips the paid confirmation and calls `TransferMod.GoToTaregtScene`. Otherwise it may show a quick-buy UI when `JinDingFly()` is true; if not, it opens the paid confirmation dialog using localization string 431000 and the formatted configured currency price.
4. The paid confirmation's **确定** callback checks:
   `ItemMod.Inst.GetCurrencyNum((ECurrency)_moneySn) < _moneyNum`.
   If insufficient, it opens quick-buy and shows message 1000005726, and does **not** call the transfer sender.
   If sufficient, it calls `OnTransfer()`, sets `onFinding` for PaidTransfer, then calls `TransferMod.Inst.GoToTaregtScene(...)`.
5. `TransferMod.GoToTaregtScene` returns immediately if `PatchHost.BlockSceneTransfer()` is true. It may also defer through a team/cross-scene confirmation. Otherwise `OnCSTransfer` checks `PatchHost.BlockSceneTransfer()` again, target `ConfScene` loaded state, and current-scene `GetIsTransfer(sceneSn)`.
6. Only after these gates does it construct `CSTransfer` with type `PAID_TRANSFER` (enum 11) and target scene/position data and call `Net.Send(msg)`, producing protocol 30366.

## Important distinction

The screenshot's prompt says `消耗1金子`. That is the formatted price shown by the client; the decompiled callback checks the configured `_moneySn` and `_moneyNum`. The source does not establish which server-side currency enum the current server uses, nor does it prove that the client-side balance check passed.

The user's confirmation that they pressed **确定**, together with the absence of 30366 in 99.txt, narrows the failure to one of these client-side branches before `Net.Send(CSTransfer)`:
- currency check failed (would lead to quick-buy + message 1000005726);
- `PatchHost.BlockSceneTransfer()` blocked;
- cross-scene/team confirmation path was not completed;
- target scene config/resource was not loaded (message 107192);
- current scene's `isTransfer` check failed (message 133006);
- or another runtime exception / missing callback prevented the send.

No 30227/61368/61369 traffic is relevant to the transfer send path: they are wake-up/background lifecycle messages.

## Next decisive diagnostic

Do not change server currency handling yet. Obtain client-side logcat around the exact 确定 tap, or add temporary client diagnostic logging at:
- entry to the paid Alert sure callback;
- result of the configured currency comparison (log enum ID, required amount, current amount; no account secrets);
- entry/return reason from both `PatchHost.BlockSceneTransfer` checks;
- `ConfScene.Get(sceneSn)`, `IsSceneLoaded`, current `SceneConf.isTransfer`;
- immediately before `Net.Send(msg)`, logging transfer type, target scene and message ID 30366.

If client source/build is unavailable, a new server log cannot expose a request that the client never sends. The user can also report whether pressing 确定 shows the insufficient-currency / quick-buy prompt, a team/cross-scene confirmation, the scene-not-loaded prompt, or no further prompt.

No APK was built. No runtime code, server currency, item inventory, transfer rules, task logic, or line/dungeon behavior was changed.
