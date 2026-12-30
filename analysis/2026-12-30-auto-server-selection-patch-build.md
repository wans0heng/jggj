# 2026-12-30 Automatic server selection patch build

## Final client patch

Source: original APK `assets/script_lib.bundle`, TextAsset `ILProject`.
Final build workflow run: `52664183235` (success).
Artifact: `auto-server-selection-client-patch`, ID `18205235944`.

Patched ILProject SHA-256: `9b94b024661a4aa8f17d9e91b63a42b0ddf245a0e7e507d194d6e332276fbdf4`.
Rebuilt script_lib bundle size: `12,776,339` bytes.
Bundle MD5 (resource filename): `be273a2d20b4b95385e954b8bfdd07ea`.
Bundle SHA-256: `7aafcd06118e2f2d46979849a3a04c476d290d6e0f3394f6075ce2710d897dac`.

UnityPy reloaded the rebuilt bundle and confirmed the ILProject TextAsset bytes exactly match the patched assembly hash.

## Injected selection behavior

- Selection logic is injected at the beginning of `UI_LoginServer.OnClickEnterBtn`, not in `OnRefreshSelectServer`.
- This placement is deliberate: the original gateway callback can call `OnSelectMyServer`, which calls `OnRefreshSelectServer` and may continue into the original enter path. Keeping the selector out of `OnRefreshSelectServer` prevents the patch from turning a gateway callback into an unintended auto-enter.
- On an explicit Enter-button tap, preserve the current selection only if status is nonzero and IP/port are valid. Clear an unusable stale selection before looking for a default.
- Inspect every `ServerDataMgr.MyServerDatas` entry and select the usable nested ServerData whose `LastLoginTime` is greatest. This avoids relying on the original list sort, whose comparator also considers RoleId and Level.
- If no recent server is usable, iterate `ServerDataMgr.Recommends` as integer IDs, resolve each through `GetServerData(id)`, and choose the first usable ServerData.
- A usable server has status != 0, nonempty IP, and positive port. Status 0 is the only status value explicitly established as unavailable by the original enter method; no other status meanings are invented.
- Use original `SetSelectServerData(ServerData)`, then call original `UI_LoginServer.OnRefreshSelectServer` to synchronize UI fields before the original enter guard and connection flow.
- No auto-connect is initiated independently of the user's tap. Existing original behavior for an already-selected recent server is unchanged.

## Server integration

`ResourceCatalog.kt` and both server build/CI workflows now embed this exact bundle under its new MD5 name and publish it as logical `script_lib.bundle`.
Published server app: 0.5.89 (versionCode 141), release tag `testserver-v0.5.89`.
APK: `zx.server0.5.89.apk`, 12,585,822 bytes.
APK SHA-256: `e665908ae9dcad746232037a9834a0f377d64af0611bc3400d4b93afd394a2c6`.
Release asset URL: `https://github.com/wans0heng/jggj/releases/download/testserver-v0.5.89/zx.server0.5.89.apk`.
Build workflow uses successful client patch artifact run 52664183235 and verifies byte size, MD5, and SHA-256 before packaging. The APK was published both as a versioned release asset and on the `release-assets` branch.

## Validation boundary

Verified: ILProject rewrite completed, bundle save/reload completed, patched resource hash verified, and server CI resource embedding/regression tests passed for the preceding bundle integration. The final 0.5.89 signed APK build and download-branch publish are still being completed.
Not yet verified: actual device runtime behavior, multi-server selection on a live account, manual server switching, and end-to-end download of the new bundle by the installed client. Do not describe this as device-tested until the user has used the final server build and client update completes.

No login protocol, ticket flow, account data, role data, or bundlemap mapping was changed.