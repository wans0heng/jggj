# Server 0.5.5 consolidated test guide

## Files

- Server app: GitHub private prerelease `testserver-v0.5.5`, asset `zx-test-server-app-0.5.5.apk`.
- Client patch: prerelease tag `client-local-test-v1`; the workflow changes only `assets/config.txt` `SERVER_LIST_HOST` to `http://127.0.0.1:8787/game/`. The client-side login rewrite target is `http://127.0.0.1:19011/login`. The patched APK exceeds GitHub's single-asset size limit, so it is published as numbered parts; join them with `cat zx-client-local-test.apk.part-* > zx-client-local-test.apk`, then verify using `sha256sum -c patched-client-sha256.txt`.
- Server source is maintained in this repository; no source archive is required for the user.

## Same-device requirement

The patched client points to `127.0.0.1`. Install and run the client and server app on the **same Android device**. A second phone cannot reach the first phone's loopback address.

The client patch is re-signed. If Android refuses to install it over the original app, uninstall the original client first, then install the patched test APK. This may remove app-local data.

## Start sequence

1. Install server app 0.5.5 and the patched client APK.
2. Open the server app. If local game resources are needed, configure the restored resource directory in its resource settings.
3. Tap **Start Server**. The app should show running status.
4. Open `http://127.0.0.1:8787/health` on the same device. Expected response is JSON with `ok=true`.
5. Start the patched client and proceed through platform login and server selection.

## Expected server-side endpoints

| Port | Purpose |
|---|---|
| 8787 | Original resource HTTP service and `/game/*` gateway aliases |
| 19011 | Short local gateway paths rewritten by the client, including `/login` |
| 19012 | Game TCP protocol test listener |

## Expected protocol log sequence

When the current client is compatible with the implemented test protocol, the server log should show:
1. Client TCP connection to port 19012.
2. Receive `30101`, send `30102`.
3. Receive `30201`, send `30202`.
4. Receive `30207`, send `30208`, `30209`, and `30210`.

The current implementation uses one fixed in-memory test character. It does not persist accounts or character state.

## Important limits

- A successful HTTP gateway response is not proof of TCP login.
- A successful TCP handshake is not proof of character initialization.
- `SCInitRoleDetailData 30210` is still an empty payload in 0.5.5 and is not validated against the exact client build.
- The current release APK's IL2CPP dump did not contain concrete type names `SCInitRoleDetailData`, `DHuman`, `DCharacter`, `SCLogin`, `SCCharacterQuery`, or `SCCharacterLogin`. The previous protocol map may have come from a different client package/build. Do not treat 0.5.5 as capable of entering the game world.
- Scene/map initialization, gameplay state, inventory, quests, combat and chat are not implemented.

## One-pass evidence to retain

For a consolidated test, retain the server app's full log and Android logcat from client launch through the first failure or transition. That single capture is more useful than repeatedly testing only one screen at a time.
