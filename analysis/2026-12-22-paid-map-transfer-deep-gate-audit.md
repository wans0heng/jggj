# 2026-12-22 — deeper paid map-transfer gate audit

Branch: `server-0.5.17-protocol-repair`

Reviewed directly from the decompiled source files in Actions artifact `original-client-analysis.zip` (artifact ID 17065253225). This is source analysis only; no runtime code or APK changed.

## New concrete findings

### 1. The screenshot's map click is a pathfinding entry, not a direct packet send

`UI_MainMap.OnClickMapBtn` first validates the map click. When the selected scene differs from the current scene, it obtains the target scene's teleporter position and either runs `SpecialFindPath` or `NPCMod.AutoFindPos`. The map button itself does not call `Net.Send(CSTransfer)`.

### 2. Paid prompt and currency gate are explicit

In `NPCMod.Transfer`:
- The prompt is shown with localization key `431000`, formatted using `_moneySn` and `_moneyNum`.
- On the **确定** callback, the client compares `GetCurrencyNum((ECurrency)_moneySn)` with `_moneyNum`.
- If balance is below the required amount, it opens `ShowQuickBuy(_moneySn, _moneyNum)`, shows message `1000005726`, and does not call the transfer sender.
- Only the sufficient-balance branch calls `OnTransfer()` and `TransferMod.GoToTaregtScene(...)`.

The screenshot confirms the UI displays 1 金子, but the decompiled source bundle does not include the live parameter table values needed to independently resolve `PATHFINDING_MAP_MONEY_NUM` into its numeric currency enum and amount. Do not assume the server's currency enum from the Chinese label.

### 3. The next gates are fully enumerated

`TransferMod.GoToTaregtScene`:
- immediately returns if `PatchHost.BlockSceneTransfer()` is true;
- if the player is in a team, is not leader, is followed, and target scene differs, it displays server notification `62058` rather than immediately calling `OnCSTransfer`;
- for a team in a cross-scene current scene, it opens another confirmation (localization `202016`) and only invokes `OnCSTransfer` from that second confirmation;
- otherwise it calls `OnCSTransfer` directly.

`OnCSTransfer`:
- checks `PatchHost.BlockSceneTransfer()` again;
- checks whether the target `ConfScene` exists and is loaded; if not, shows `107192`;
- checks current scene `SceneConf.isTransfer`; if zero, shows `133006`;
- only then creates `CSTransfer`, sets transfer type and target list, and calls `Net.Send`. For `PaidTransfer`, the enum is `PAID_TRANSFER` and target list includes scene SN and target coordinates multiplied by 100.

### 4. PatchHost default behavior

The decompiled `PatchHost.BlockSceneTransfer()` returns `extension?.BlockSceneTransfer() ?? false`; if the extension callback throws, it logs and returns true (fail-closed). Therefore, absent a registered extension, the patch gate defaults to not blocking. Whether a runtime extension is registered in the user's client build is not established by this static source review.

## Strongest inference from this user's capture

The user confirmed pressing the paid prompt's 确定 button. The screenshot's price is 1 金子. Yet 99.txt contains no inbound 30366. The unknown messages 30227 / 61368 / 61369 are now identified as wake-up/background lifecycle messages and are unrelated.

If the balance check succeeded, then the request was stopped at a later client-side gate or a second team/cross-scene confirmation was not completed. If the balance check failed, the expected quick-buy + 1000005726 branch would stop before any 30366. The server capture alone cannot distinguish these branches.

## Next diagnostic without changing gameplay

A client-side diagnostic build should log:
- `_moneySn`, `_moneyNum`, current currency balance and comparison result at the sure callback;
- whether `PatchHost.BlockSceneTransfer()` returns true and whether an extension is registered;
- team membership / leader / follow / crossScene branch selected;
- target scene config lookup and loaded result;
- current `isTransfer` value;
- the exact point immediately before `Net.Send(CSTransfer)`.

The existing server-only patch workflow changes only the server endpoint in client config and cannot add these logs. Do not claim it can produce this diagnostic build. No server-side currency, transfer policy, item, equipment, task, or line/dungeon code should be changed before the client send gate is identified.
