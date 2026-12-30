# 2026-12-30 Automatic server selection patch build

## Client patch

Source: original APK `assets/script_lib.bundle`, TextAsset `ILProject`.
Final safe build workflow run: `52663089451` (success).
Artifact: `auto-server-selection-client-patch`, ID `18204885648`.

Patched ILProject SHA-256: `933589d94fde3058cf9ac05344202cc61ffbb856fe715ebba541d631ba804a69`.
Rebuilt script_lib bundle size: `12,776,339` bytes.
Bundle MD5 (resource filename): `35d4701acb2fe6b6305e86896d108771`.
Bundle SHA-256: `c97cb81366241a2f2626213b07f904893c85799c9dba99adc9aeef438eb9f8b8`.

UnityPy reloaded the rebuilt bundle and confirmed the ILProject TextAsset bytes exactly match the patched assembly hash.

## Injected selection behavior

- Selection logic is injected at the beginning of `UI_LoginServer.OnClickEnterBtn`, not in `OnRefreshSelectServer`.
- This placement is deliberate: the original gateway callback can call `OnSelectMyServer`, which calls `OnRefreshSelectServer` and may continue into the original enter path. Keeping the selector out of `OnRefreshSelectServer` prevents the patch from turning a gateway callback into an unintended auto-enter.
- On an explicit Enter-button tap, inspect the current selection first. Preserve it when status is nonzero and IP/port are valid.
- Otherwise inspect `ServerDataMgr.MyServerDatas` in its original client-provided order and choose the first nested ServerData with status != 0, nonempty IP, and positive port.
- If no recent server is usable, iterate `ServerDataMgr.Recommends` as integer IDs, resolve each through `GetServerData(id)`, and choose the first usable ServerData.
- Use original `SetSelectServerData(ServerData)`, then call original `UI_LoginServer.OnRefreshSelectServer` to synchronize the UI fields before the original enter guard and connection flow.
- No auto-connect is initiated independently of the user's tap. Existing original behavior for an already-selected recent server is unchanged.
- No server status values other than the known unavailable value 0 are inferred.

## Server integration

The server resource catalog and release workflow were updated to embed this exact bundle under its new MD5 name and publish it as logical `script_lib.bundle`.
Server app version target: 0.5.88 (versionCode 140).
Build workflow uses the successful client patch artifact run 52663089451 and verifies byte size, MD5, and SHA-256 before packaging.

## Validation boundary

Verified: ILProject rewrite completed, bundle save/reload completed, patched resource hash verified, and the server build workflow is configured to embed this exact resource.
Not yet verified: actual device runtime behavior, multi-server selection on a live account, manual server switching, and end-to-end download of the new bundle by the installed client. Do not describe this as device-tested until the user has used the final server build and client update completes.

No login protocol, ticket flow, account data, role data, or bundlemap mapping was changed.