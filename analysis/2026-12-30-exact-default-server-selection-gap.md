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

## Additional status semantics recovered from original enter-button CIL

The complete `UI_LoginServer.OnClickEnterBtn` body (RVA `0x52EEF8`) shows:
- It rejects a null UI `serverData`.
- It checks the agreement flag.
- It requests maintenance information using the selected `ServerData.id`.
- It then compares `ServerData.status == 0`; that branch logs the server-unavailable message and exits. Therefore **status 0 is explicitly unavailable** in this path. A nonzero status passes this one local status check, but may still be rejected by the maintenance response or other server-side gates.
- `OnRefreshSelectServer` indexes `ServerStateSprite[serverData.status]`; a patch must not feed arbitrary status values outside the original sprite array bounds.

This is enough to exclude status 0 from automatic candidates. It is not enough to claim every nonzero status is connectable; maintenance and whitelist checks remain authoritative.

## Exact current patch-framework limitation

The recovered `PatchExtension` public abstract/virtual method table has no dedicated server-list-loaded, server-selected, or login-enter callback. The currently installed `DiagnosticPatch` overrides only gateway/directory/character and generic message parsing hooks. `PatchHost.Install` method-body extraction previously failed RVA/body validation, so its dispatch mechanism is not proven.

The existing `.github/workflows/build-local-client-patch.yml` only changes `SERVER_LIST_HOST` in `assets/config.txt`, re-signs the APK, and does not rebuild `script_lib.bundle` or `patch_lib.bundle`. It cannot produce an automatic-selection fix as written.

Consequently, the currently available patch interface is insufficiently evidenced for a safe selection hook. Do not add a speculative override or ship the config-only APK as the requested fix. A real patch needs either:
1. a verified extension hook that can run after recommendation parsing and call the original manager/UI methods; or
2. a validated IL rewrite of the original login UI methods in `script_lib.bundle`, followed by bundle hash/manifest regeneration and APK validation.

## Updated candidate policy

- First inspect `MyServerDatas` in original order and choose the first entry with `status != 0` (recently used servers).
- Otherwise inspect `Recommends` and choose the first entry with `status != 0`.
- Never choose `status == 0`; additionally validate ID/IP/port and respect maintenance response.
- Set manager selection with the original `SetSelectServerData(ServerData)`, then call `OnRefreshSelectServer()` only to synchronize the UI.
- Do not auto-call `OnSelectMyServer` or `OnClickEnterBtn`; wait for the user's Enter click.
- Manual selection remains authoritative and must not be overwritten by later list refreshes.

No runtime files were changed in this follow-up. This is a source-evidence update only.

## 2026-12-30 exact current ClientPatch binary extraction

The corrected audit workflow completed successfully (run `52652248124`, artifact `18200541601`). It extracted the actual `ClientPatch` TextAsset from the original APK's `assets/patch_lib.bundle` without UnityPy crashing.

- Extracted assembly size: 395,264 bytes.
- SHA-256: `17b1635fb6faf655ec9fc9bda1b4c44fbdc4e84724b639c3624336d4a35bb19b`.
- `PatchEntry.Initialize` IL constructs `DiagnosticPatch` and calls the external `PatchHost.Install` entry.
- The actual binary contains `ClientPatch.DiagnosticPatch`, `ClientPatch.Skills.SkillCultivateTip`, and `ClientPatch.Dungeon.DungeonTravelGuard`; no login-server or server-selection implementation type was found in this assembly.
- The audited current ClientPatch therefore confirms the already-known boundary: it installs the gameplay/role/directory extension, not a dedicated server-selection callback. This is not evidence that the external host cannot expose a generic message hook; it is evidence that the current shipped patch does not implement auto-selection.
- The current DLL was extracted successfully, but this workflow's additional treasure-related analysis steps are unrelated to login selection and do not establish an automatic-selection patch.

No runtime code or APK was changed. No client patch ZIP was produced.

## 2026-12-30 exact ClientPatch entry and override audit

A second corrected run completed successfully: run `52652647835`, artifact `18199038730`. The artifact contains `output/clientpatch-entry-contract.txt`, decoded from the exact extracted DLL.

Exact IL evidence:
- `ClientPatch.PatchEntry.Initialize()` constructs `ClientPatch.DiagnosticPatch` and calls `GOEGame.Patching.PatchHost.Install(PatchExtension)` (MemberRef token `0x0A000007`, signature blob `0001011219`).
- `DiagnosticPatch` extends external `GOEGame.Patching.PatchExtension`; the base type itself is not defined in ClientPatch.
- The derived class overrides `Initialize`, `Dispose`, `OnGatewayLogin`, `ResetGatewayLogin`, `RewriteDirectoryUrl`, `PrepareCharacterQuery`, `ResolveCharacterSelection`, `Parse`, `OnRoleReady`, gameplay/treasure/auto-battle callbacks, item/equipment/chat callbacks, camera/scene callbacks, and navigation/transfer gates.
- `DiagnosticPatch.Initialize` registers its own reply handler and initializes its modules. No UI_LoginServer, ServerDataMgr, ServerData, select-server, or enter-server method is called from this initialization method.
- `Parse` is a generic message-parser override and therefore may provide an inbound-message extension point; it is not, by itself, evidence of a login UI lifecycle callback or a safe place to set a selected server.
- The actual `PatchHost.Install` implementation remains external to this DLL. We must still resolve its dispatch implementation from the original ILProject before deciding whether Parse can run early enough or whether a runtime reflection bridge is viable.

This narrows the safe implementation options: do not invent a server-selection override; either prove a usable generic host lifecycle path and exact timing, or patch the original login UI methods. No client patch was built in this audit.
