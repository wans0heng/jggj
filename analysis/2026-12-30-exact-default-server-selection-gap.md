# 2026-12-30 — Exact IL confirmation of default server selection gap

Source: original client ILProject extracted from `script_lib.bundle`, artifact from Actions run `52650959499` (commit `ceeab75103b86e0cc94f472f086058b310b81b1c`). Assembly SHA256: `aecc4ac7d9ecc4a0855f0a12bc170d1b1a8a74918e96c6f60a4ade1d9f2e556f`.

## Confirmed CIL facts

### Recommended-server callback
`UI_LoginServerList.LoadRecommendCallback` (RVA `0x52F938`):
1. Parses response JSON.
2. Reads `serverLists`.
3. Calls `ServerDataMgr.ParseRecommendConfig(serverLists)`.
4. Calls `ShowRecommendList()`.

### Recommended-list display
`UI_LoginServerList.ShowRecommendList` (RVA `0x52FC68`):
- Binds `ServerDataMgr.Recommends` to `serverList`.
- Sets the recommendation list visible and updates the wrapper count.
- Does not call `SetSelectServerData`.

### Default visual selection
`UI_LoginServerList.updateServerListData` (RVA `0x52F9A4`):
- When the page/group equals `defaultGroupId`, stores `lastServerList` and calls list-item `SetSelected(true, refreshServerList)`.
- Otherwise calls `SetSelected(false, false)`.
- The method body does not call `ServerDataMgr.SetSelectServerData`.

`UIItem_ServerList.OnClickServerBtn` (RVA `0x52B217`) only calls `SetSelected(true, true)`.
`UIItem_ServerList.SetSelected` (RVA `0x52B1EC`) only changes selection indicator visibility and optionally calls `OnRefreshServerList`.

### Actual server selection path
`UIItem_MyServer.OnClickServerBtn` (RVA `0x52AE0D`):
- Calls `ServerDataMgr.SetSelectServerData(serverData)`.
- Hides the server-selection UI.
- Invokes `OnSelectMyServer(roleId)`.

`UI_LoginServer.OnRefreshSelectServer` (RVA `0x52F080`):
- Calls `ServerDataMgr.GetSelectServerData()`.
- Writes the result to UI field `serverData`.
- If null, logs an error; otherwise updates server name and status sprite.

`UI_LoginServer.OnSelectMyServer` (RVA `0x52F040`):
- Calls `OnRefreshSelectServer()`.
- If UI `serverData` is null, logs an error.
- Otherwise calls `OnClickEnterBtn()`.

`UI_LoginServer.OnClickEnterBtn` (RVA `0x52EEF8`) checks selected server and agreement state, requests maintenance information for the selected server ID, and checks server status before continuing.

## Safe implementation implication

The minimal default-selection behavior should not call `OnSelectMyServer` immediately after auto-select, because that callback proceeds into the enter path. Instead, after selecting a valid default `ServerData` through the manager's actual `SetSelectServerData(serverData)`, synchronize the login UI by calling `OnRefreshSelectServer()`. Then leave the actual `OnClickEnterBtn` to the user's button press. Preserve the original manual-selection path.

Selection policy still requires exact status semantics to be verified before filtering unavailable servers. Do not assume every nonzero status means available without correlating status sprites and maintenance handling.

## Account persistence boundary
Earlier IL evidence remains unchanged: `login.user` is loaded into the account input field and is written from the account argument; `login.ticket` stores the gateway token used by TCP authorization. Do not delete either key as part of server-selection work. The observed account-ID display issue is not yet traced to an input-field assignment.

## Delivery status
This is a source-analysis confirmation only. No client binary, APK, patch archive, or server source was changed by this report. A buildable client patch still requires a verified PatchHost hook/invocation surface and a safe way to obtain the actual default `ServerData` object from the original manager/list data.
