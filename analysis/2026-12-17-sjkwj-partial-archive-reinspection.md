# 2026-12-17 sjkwj.zip partial client reinspection

## Source and scope
- Source: user-provided `sjkwj.zip`
- Archive entries: 143
- This is a partial extraction, not a complete APK. It contains AndroidManifest.xml, classes.dex/classes2.dex, IL2CPP metadata and native libraries, but no `assets/` tree, Unity `assets/bin/Data`, `script_lib.bundle`, `config.bundle`, `bundlemap.map.txt`, or `ILProject.bytes`.
- Therefore this archive supports config/SDK/string-level analysis but cannot by itself recover ILRuntime script bodies or full message definitions.

## Key files and fingerprints
- `sjkwj/config.txt`: 321 bytes; SHA-256 `ca626aee14ca7f2508e032ecfe566fcb4a4e768b0b7aa195c705d0788db2ad0e`
- `sjkwj/Metadata/global-metadata.dat`: 9,068,280 bytes; SHA-256 `4f12715da172220099cec072cea98a36b8ba869b4c8af5d2a7d3dea2a64e88fd`
- `sjkwj/lib/arm64-v8a/libil2cpp.so`: 55,188,186 bytes; SHA-256 `62f81e117a3c2c8389170ed0af3e5a88d4d42e60bc1abbdc3b9bfd4430bae5dc`
- `sjkwj/classes.dex`: 1,793,908 bytes; SHA-256 `b0162d2c6b117bf1060321632642183d539bcf6b8956c188867a17a3373a9614`
- `sjkwj/classes2.dex`: 2,327,532 bytes; SHA-256 `d7800c0ce859cc0075abff2e7607ce96c003d653c3ef071f45f0d95e73d13364`

## Confirmed local client configuration
The included `config.txt` reads:
```ini
SERVER_LIST_HOST = http://127.0.0.1:8787/game/
SERVER_FOLDER = test
PHOTOURL = http://127.0.0.1:8787/game/uploadFile?
VERSION_CODE = 0.1.251
DEF_LOG = true
LOW = false
SERVER_LIST_FROM_LOCAL = false
ZONE = 1
CHANNEL = intl
PlatformPath = android
CDN_LIST = http://127.0.0.1:8787/test/
SERVICE_ID = 4001
GM = true
```
This is a local/test endpoint configuration: loopback 127.0.0.1 port 8787, folder `test`, service ID 4001, version 0.1.251, channel `intl`, GM true. It is not a remotely reachable public server address. The client must have the service listening on the device's own loopback or the config must be changed to a reachable host for remote-device testing.

## Protocol/API string anchors in global-metadata.dat
The metadata contains these concrete format strings:
- `getVersion?serviceId={1}&version={2}`
- `login?serviceId={1}&uid={2}&version={3}`
- `login?serviceId={1}&uid={2}&version={3}&token={4}`
- `getARecommendServer?serviceId={1}&uid={2}&version={3}`
- `roleList?serviceId={1}&uid={2}&version={3}`
- `https://vip.123yx.com/4007151206/ZZ/recommend.json`
- `https://vip.123yx.com/4007151206/ZZ/servers-{2}.json`
- adjacent string `serverMaintenanceInfo?serv...` (truncated by neighbouring metadata strings; exact full template not confirmed here)

Protocol/event identifiers also occur:
- `CSLogin`
- `CSAccountReconnect`
- `CSPing`
- `CSClientWakeUp`
- `OnSCLogin`
- `OnConnectWebFailed`
- `OnNetworkReconnect`
- `MsgHandler`, `msgid`, `RegIL`, `Un...` (the surrounding text is a merged metadata string pool; don't infer missing names)

SDK login callback string confirms logged values:
`OnSDKLoginFinish:result={0},code={1},MSG={2},UID={3},token={4},userName={5}`
This confirms the callback surfaces result, code, message, UID, token, and userName. It does not disclose the exact SDK JSON input keys or prove how the server validates the token.

## Interpretation and next work
1. The partial ZIP confirms the test bootstrap config and API template names, plus message class-name anchors.
2. It does not contain the dynamic script bundle or Unity Data payload required to recover concrete ILRuntime message class bodies and Protobuf field numbers.
3. Continue with the full APK extraction workflow already configured to preserve `script_lib.bundle`, `config.bundle`, and `bundlemap.map.txt`; then parse the UnityFS bundle and inspect extracted assemblies/scripts.
4. Do not treat the `127.0.0.1:8787` endpoint as the live gateway. The game TCP gateway configuration is separate from the HTTP bootstrap API and must be traced from the complete runtime resources.
