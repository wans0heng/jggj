# 2026-12-30 Automatic server selection patch build

## Client patch

Source: original APK `assets/script_lib.bundle`, TextAsset `ILProject`.
Build workflow run: `52661626368` (success).
Artifact: `auto-server-selection-client-patch`, ID `18203359777`.

Patched ILProject SHA-256: `3821733a5b4e5520ce9f363a445ec90021335fb98c673d03543c12f42d538732`.
Rebuilt script_lib bundle size: `12,776,339` bytes.
Bundle MD5 (resource filename): `15675104fd3c1b678ca257b7937dfabf`.
Bundle SHA-256: `88591ad4510270d14ca9ad9147a887bd7879b21b71feda9684cc4b6297b9f397`.

UnityPy reloaded the rebuilt bundle and confirmed the ILProject TextAsset bytes exactly match the patched assembly hash.

## Injected selection behavior

- Before the original `UI_LoginServer.OnRefreshSelectServer` body, ensure a usable current server selection exists.
- Preserve a current selection when status is nonzero and IP/port are valid.
- Otherwise inspect `ServerDataMgr.MyServerDatas` in its original client-provided order and choose the first nested ServerData with status != 0, nonempty IP, and positive port.
- If no recent server is usable, iterate `ServerDataMgr.Recommends` as integer IDs, resolve each through `GetServerData(id)`, and choose the first usable ServerData.
- Use original `SetSelectServerData(ServerData)` and then continue the original UI refresh body.
- At the beginning of `UI_LoginServer.OnClickEnterBtn`, call `OnRefreshSelectServer` so the UI's serverData field is synchronized before the original null-selection guard.
- No auto-connect is initiated; the user still taps Enter. The original maintenance/whitelist and state-machine checks remain in force.
- No server status values other than the known unavailable value 0 are inferred.

## Server integration

The server resource catalog and release workflow were updated to embed this exact bundle under its new MD5 name and publish it as logical `script_lib.bundle`.
Server app version was advanced from 0.5.86 (138) to 0.5.87 (139).
Build workflow uses the successful client patch artifact run 52661626368 and verifies byte size, MD5, and SHA-256 before packaging.

## Validation boundary

Verified: ILProject rewrite completed, bundle save/reload completed, patched resource hash verified, and server workflow successfully embedded the new resource.
Not yet verified: actual device runtime behavior, multi-server selection on a live account, manual server switching, and end-to-end download of the new bundle by the installed client. Do not describe this as device-tested until the user has used the new server build and client update completes.

No login protocol, ticket flow, account data, role data, or bundlemap mapping was changed.