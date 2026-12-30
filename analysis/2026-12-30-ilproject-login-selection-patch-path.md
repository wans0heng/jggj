# 2026-12-30 — ILProject login selection patch path recovered

## New decisive evidence

The original APK contains `assets/script_lib.bundle`. Its TextAsset named `ILProject` is extracted by the inspection workflow as `work/ILProject-<path_id>.dll`. This is the actual managed/hot-update assembly that contains the login and server-selection code. The source workflow extracts this exact asset, not a guessed standalone APK DLL.

The metadata/IL audit directly recovered these methods in that assembly:

- `GOEGame.Login.UI_LoginServer.OnClickEnterBtn` RVA `0x52eef8`
- `GOEGame.Login.UI_LoginServer.OnSelectMyServer` RVA `0x52f040`
- `GOEGame.Login.UI_LoginServer.OnRefreshSelectServer` RVA `0x52f080`
- `GOEGame.Login.UI_LoginServer.OnSCLoginGateway` RVA `0x52f14c`
- `GOEGame.Login.UI_LoginServerList.LoadMyServerCallback` RVA `0x52f750`
- `LoadMyServer2Callback` RVA `0x52f844`
- `LoadRecommendCallback` RVA `0x52f938`
- `updateServerListData` RVA `0x52f9a4`
- `updateMyServerData` RVA `0x52fa38`
- `updateServerData` RVA `0x52fa90`
- `RefreshMenu` RVA `0x52fae8`
- `ShowMyServerList` RVA `0x52fc04`
- `ShowRecommendList` RVA `0x52fc68`

This corrects the earlier assumption that these login UI methods were not recoverable from ILProject metadata. Their method bodies and call tokens are now available.

## PatchHost boundary confirmed

The recovered `PatchExtension` abstract/virtual method set includes gateway, directory, character selection, message parsing, role ready, camera, scene transfer, item and gameplay callbacks, but no server-list-loaded, server-selected, or login-enter callback.

`PatchHost.Install(PatchExtension)` checks API version 18, calls Initialize, and stores the extension. Its wrapper dispatch surface does not supply the missing server selection lifecycle callback.

Therefore, the practical patch target is the existing ILProject TextAsset inside `script_lib.bundle`, not an invented ClientPatch override. The existing ClientPatch can remain untouched.

## Proposed safe insertion point

`UI_LoginServer.OnRefreshSelectServer` first obtains `ServerDataMgr.GetSelectServerData()` and writes the result to its `serverData` field, then refreshes name/state UI. A small prelude can be added before this read:

1. If a current selection already exists, preserve it (this preserves manual user selection).
2. If null, inspect `MyServerDatas` and choose the first entry whose nested `ServerData` has status != 0 and valid IP/port.
3. If none, inspect recommended server IDs and resolve each through the original ServerDataMgr map/API; do not cast IDs to ServerData.
4. Use the original `SetSelectServerData(ServerData)`.
5. Continue the original `OnRefreshSelectServer` body so the original UI fields/sprite refresh remains intact.
6. Never auto-call the enter/login method; the user still taps Enter and the original maintenance/whitelist/state gates remain active.

Caution: before writing the IL patch, confirm field and method metadata signatures/tokens from the extracted original assembly. Also confirm the `MyServerDatas` sort order rather than assuming LastLoginTime alone.

## Next build gate

The workflow is being extended to include the original `ILProject-*.dll` and `script_lib.bundle` in its artifact, and to test a UnityPy save/reload round-trip that preserves the ILProject TextAsset bytes. Only after the original asset can be safely rewritten and reloaded should a dnlib IL body patch be attempted.

No runtime client/server code has been changed yet. No installable patch has been built.