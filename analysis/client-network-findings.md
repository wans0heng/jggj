# Original Android client network findings

Scope: static analysis of the private original APK in release asset 885431640. These are client-side findings, not a live packet capture.

## Client identity
- Package: `com.pwrd.zxback.laohu`
- `versionName=0.1.40`, `versionCode=3`
- Unity IL2CPP metadata version 27; native arm64 library successfully dumped and disassembled.

## Login and server-list API
The client contains these URL templates:
- `{0}getVersion?serviceId={1}&version={2}`
- `{0}login?serviceId={1}&uid={2}&version={3}`
- `{0}login?serviceId={1}&uid={2}&version={3}&token={4}`
- `{0}roleList?serviceId={1}&uid={2}&version={3}`
- `{0}recommendServerList?serviceId={1}&uid={2}&version={3}`
- `{0}getARecommendServer?serviceId={1}&uid={2}&version={3}`
- `{0}selectServerList?serviceId={1}&offset={2}&pageSize={3}&uid={4}&version={5}`
- `{0}serverMaintenanceInfo?serviceId={1}&serverId={2}&uid={3}&clientIp={4}`

The base URL placeholder is supplied by `GameConfig.SERVER_LIST_HOST`. The client also has config fields including `SERVICE_ID`, `VERSION_PACKAGE`, `VERSION_CODE`, `SERVER_FOLDER`, `CDN_LIST`, `ZONE`, and `CHANNEL`. The exact runtime value of `SERVER_LIST_HOST` has not yet been recovered.

## Server-list data and game gateway
The IL2CPP `GOEGame.ServerData` type has fields:
- `id`, `name`
- `ip`, `port`
- `recommend`, `status`, `platform`
- `whiteliststatus`, `maintenanceNotice`, `type`, `isDebug`

The client has `ServerDataMgr.ParseServerConfig`, `ParseRecommendConfig`, and `ParseMyServerConfig`. The game network module exposes `NetMod.Connect(string ip, int port)`; the custom `GOEGame.TcpClient.Connect(string ip, int port)` creates the game TCP connection. Thus the API/service layer supplies or selects a server record, then the game client connects to that record's IP and port. Actual returned IP/port values are not yet confirmed.

## Game TCP framing
The custom `GOEGame.TcpClient` defines:
- `MSG_LEN_BIT_COUNT = 4`
- `MSG_ID_BIT_COUNT = 4`
- `MSG_HEAD_BIT_COUNT = 8`
- `ENCRYPT = false`
- receive buffer size 262144 bytes

Native disassembly confirms that `getBufferInt` reads a 32-bit value in big-endian byte order and `setBufferInt` writes it in big-endian byte order. The receive path reads the first 4-byte field as a frame length, the next 4-byte field as the message ID, requires a length from 8 through 262144, then processes the payload after the 8-byte header. The send path writes the two 32-bit header values at offsets 0 and 4. The exact send-side length convention still needs one more check against the complete write routine.

Payload message types use `WriteTo(ICodedOutputStream)` and `MergeFrom(ICodedInputStream)`, with a `MessageBase.MessageID` and `MsgParser`. This is Protocol Buffers-style serialization. The client has an RC4 object, but its custom TCP class declares `ENCRYPT=false`; this does not rule out other security layers outside this class.

## Not yet established
- The actual API base hostname and the current `serviceId`.
- Whether the packaged `Android_laohu_v4.7.31_1314.config` contains the active config; Base64 decoding yields opaque binary, not readable JSON.
- The live server-list response and exact IP/port for the current zone.
- The message ID catalogue, login handshake, and exact send-side frame-length convention.
- No live network capture has been performed. Candidate hostnames found elsewhere in the APK must not be treated as confirmed game endpoints.

## Next analysis steps
1. Trace/decode the configuration-loading path to recover `SERVER_LIST_HOST`, `SERVICE_ID`, and the version values.
2. Confirm the complete TCP send routine and frame-length convention.
3. Recover message ID definitions and trace the login/role-selection handshake.
4. Only then implement a compatible test server; the existing Android mock server is not yet compatible with this game protocol.


## Configuration encryption investigation (2026-12-15)
- `Utils.FileUtil.EncryptTxt` XORs each UTF-16 character with a repeating character array; `DecryptTxt` delegates to the same routine.
- `FileUtil.pw` is initialized by converting the static string literal `Npc1536742893452` to a char array.
- Applying this XOR directly to the packaged `Android_laohu_v4.7.31_1314.config` did not produce readable JSON. Therefore this asset's load path may apply another transform, or the file may not use this helper directly. The config is not yet decrypted and `SERVER_LIST_HOST` / `SERVICE_ID` remain unknown.
- A focused workflow is inspecting the client's custom `GOEGame.Base64Util` and alphabet table to verify whether this asset uses a nonstandard Base64 transform.


## Base64/config asset follow-up (2026-12-15)
- `GOEGame.Base64Table` uses the standard Base64 alphabet `ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/`; the custom decoder is not a nonstandard alphabet.
- The packaged config asset is 640 Base64 characters and decodes to 480 bytes of high-entropy binary data. Direct application of the FileUtil repeating-XOR helper does not yield readable text, so the exact config decryption/loading chain remains unresolved.
- Do not assume the FileUtil XOR helper is the transform used by this particular config asset. The next target is the code path that loads the named asset and calls `GameConfig.ParseConfig`.


## Startup configuration call-chain follow-up (2026-12-16)
- The IL2CPP method map identifies `Main.startInit()` at RVA `0x10CBA00`.
- The generated callback `Main.<startInit>b__63_0(string data)` begins at RVA `0x10CD29C`; a direct call to `GameConfig.ParseConfig(data)` at RVA `0xF49B74` appears in this callback.
- This establishes the startup callback-to-parser relationship, but not the origin/transform of the callback string. The current direct-call scan did not find a direct call to `FileUtil.DecryptTxt` or `Base64Util.Decode`; this may mean the transform occurs in a different loader, is invoked indirectly, or this config path uses another method.
- A follow-up private workflow is disassembling `Main.startInit`, its callback, the full GameConfig parser, and FileUtil methods to identify the source of the callback string.


## Confirmed runtime config asset and endpoint base (2026-12-16)
- `GameConfig.CONFIG_FILE` is initialized as `Application.streamingAssetsPath + "/config.txt"`. The pointer loaded at IL2CPP address `0x3260CC8` resolves to the string literal `/config.txt`; the static field offset is `0x18`.
- `Main.startInit()` passes `GameConfig.CONFIG_FILE` to `AssetUtils.LoadText(url, callback)`; the callback `Main.<startInit>b__63_0` passes returned text to `GameConfig.ParseConfig`.
- `AssetUtils.LoadText` starts the `LoadFile` coroutine. `AssetUtils.<LoadFile>d__3.MoveNext` calls `UnityWebRequest.Get(url)`, `SendWebRequest()`, and reads `DownloadHandler.text`, then invokes the supplied callback. For this config path the URL is the local Unity StreamingAssets path, not the game login API.
- Extracted from the original APK: `assets/config.txt` (342 bytes, SHA256 `6e3035e07529e26a6126cff2b9476f118529409520e7b9c207605cc84624fe6d`) is readable plain text:
  - `SERVER_LIST_HOST = https://lb.zxgl.net/game/`
  - `SERVER_FOLDER = test`
  - `VERSION_CODE = 0.1.251`
  - `ZONE = 1`
  - `CHANNEL = intl`
  - `PlatformPath = android`
  - `CDN_LIST = https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ`
  - `SERVICE_ID = 4001`
  - `GM = true`
- Also extracted `assets/config.txt-e` (332 bytes, SHA256 `9375bde7a739547b47de26943abc6ec685e360de48b71035ad2df50ea92986ed`); it is also readable plain text and has the same endpoint, service ID, zone, channel, and CDN values, but `VERSION_CODE = 0.1.40` and no `GM` line. The current call chain explicitly constructs `/config.txt`; whether another code path chooses `config.txt-e` is not yet confirmed.
- The separate 640-byte `assets/Android_laohu_v4.7.31_1314.config` is not the file selected by the confirmed `GameConfig.CONFIG_FILE` startup path. Do not treat it as the primary runtime config.
- This confirms the configured server-list base host and service ID. The client string templates include `getVersion`, `login`, `roleList`, `recommendServerList`, `getARecommendServer`, `selectServerList`, and `serverMaintenanceInfo`; these are constructed from `SERVER_LIST_HOST` and `SERVICE_ID`. It still does not reveal a confirmed live game-gateway IP/port or the current live responses.


## Live endpoint probe (2026-12-16)
- A credential-free GET to `https://lb.zxgl.net/game/getVersion?serviceId=4001&version=0.1.251` succeeded and returned:
  `{"ret":0,"ts":false,"updateUrl":"https://4007151206.cdn.123clouddisk.com/4007151206/ZZ","version":"0.1.269"}`
- This proves the configured server-list host is currently reachable for the version endpoint and that its live response reports version `0.1.269` (distinct from the APK's package version `0.1.40` and bundled config value `0.1.251`).
- Credential-free requests to `selectServerList` and `recommendServerList` with an empty `uid` returned HTTP 403; `getARecommendServer` returned HTTP 404 in the same probe. No server/gateway IP or port was returned. Do not infer these endpoints are permanently unavailable; they may require a valid account UID/session or additional client request context.
- The server-list host and service ID are confirmed; the actual per-zone gateway data remains unconfirmed pending an authorized client request/response or a valid non-sensitive server-list response.


## Server API request-path and version parameter follow-up (2026-12-16)
- `Main.LoadWebFile(url, callback, errorCallback)` creates/initializes `GOEGame.WebTask`; `WebTask.nextRequest()` calls `AssetUtils.Get(url, callback)`; `AssetUtils.Get` runs the `HttpGet` coroutine, which uses `UnityWebRequest.Get(url)`, sends the request, and returns `DownloadHandler.text`. No custom authorization/header setup was found in this request path.
- `GameConfig.GetServerListUrl(offset,pageSize,uid,serviceId)` formats the `selectServerList` template using the configured `SERVER_LIST_HOST`, service ID, offset, page size, UID, and `VERSION_PACKAGE`.
- Important distinction: `VERSION_PACKAGE` is a separate static field at offset `0x40`, initialized to string literal `"0"`; the config parser only has a `VERSION_CODE` key, and the supplied `config.txt` does not override `VERSION_PACKAGE`. Thus the server-list/version request parameter in this build is expected to be `version=0`, not `0.1.251`. This matches a successful live `getVersion?serviceId=4001&version=0` response.
- The live `getVersion` endpoint returned the same response for `version=0` and `version=0.1.251`: `ret=0`, update version `0.1.269`, and update CDN `https://4007151206.cdn.123clouddisk.com/4007151206/ZZ`.
- Live `selectServerList` and `recommendServerList` probes with empty UID returned HTTP 403 even when `version=0`. This confirms the empty-UID request is not sufficient; a valid UID/session or additional server-side condition is still needed. No actual gateway IP/port has been recovered yet.


### Correction: VERSION_PACKAGE is populated by VERSION_CODE
- Further inspection of the `GameConfig.ParseConfig` string-switch branch for `VERSION_CODE` shows that it writes the parsed value to static field offset `0x30` (`VERSION_CODE`) and then copies the same string into offset `0x40` (`VERSION_PACKAGE`).
- Therefore the initial static default `VERSION_PACKAGE="0"` is overwritten when `assets/config.txt` is parsed. The actual runtime value in this APK is `0.1.251`, and the client's `getVersion` and `selectServerList` URL templates use `version=0.1.251`. The earlier inference that the runtime query stays at `version=0` was incorrect.


## Resource update/CDN pipeline trace (2026-12-20, run 50563765200)

- Static-analysis workflow run: [50563765200](https://github.com/wans0heng/jggj/actions/runs/50563765200), trace job `156019994589` completed successfully; artifact `original-client-resource-update-pipeline` uploaded (5,311,140 bytes). This is APK static analysis, not a live game login or packet capture.
- The workflow's direct resource probe retrieved `version.json` successfully (HTTP 200, 114 bytes). Its body was `{"ret":0,"ts":false,"updateUrl":"https://4007151206.cdn.123clouddisk.com/4007151206/ZZ","version":"0.1.275"}`. This is the observed remote resource version from the probe, not proof that every client build must update to it.
- `recommend.json` also returned HTTP 200 (219 bytes). Requests for `filelist.txt`, `insidelist.txt`, and `update.txt` returned HTTP 403 (41 bytes) on both the configured `.cn` host and the `.com` host. A 403 only proves the request was denied; it does not establish that the paths are absent or the CDN hostname is invalid. The missing request headers, SDK-generated domain list, or authorization context remain to be resolved.
- Packaged `assets/config.txt` previously identified `CDN_LIST=https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ`, while the live `version.json` probe's `updateUrl` uses `.com`. Keep these values distinct: configured CDN list and returned update base are separate observations.
- Newly recovered updater method map: `GameConfig.GetVersionUrl` RVA `0xF4B220/0xF4B284`; `GameSDK.GetUpdateCDNPath` RVA `0x1891B74`; `Main.SendGetUpdateCDNPath` RVA `0x10CC418`; `Main.OnSDKCDNResult` RVA `0x10CC57C`; `GameSDKListener.GetPathSuccess` RVA `0x18A7FB4`; `OnSDKGetUpdateCDNPathFinish` RVA `0x18A1300`; `OnSDKGetUpdateCDNPathFinish2` RVA `0x1891BE0`; `UpdateManager.CheckRemoteVersion` RVA `0xEB9AE0`; `DownloadRemoteFileList` RVA `0xEBE704`; `ParseRemoteFileList` RVA `0xEBF5D4`; `ParseFileList` RVA `0xEC124C`; `RepairManager.ParseFileList` RVA `0xF98828`.
- `GameConfig` static fields include `UpdateUrl` at offset `0x48`, `CDN_LIST` at `0x58`, and `CDN_URL` at `0x88`. The `PlatformSDK.CDNList` field is at `0x150`; focused disassembly shows the CDN path getter reads that field. The SDK callback path is now narrowed to the exact methods above, but the full domain-list producer/consumer semantics and Java bridge's actual returned payload are not yet proven.
- Next: inspect the downloaded `version.json` and `recommend.json` bodies from the workflow artifact, recover the SDK callback's exact JSON shape and CDN list ordering/fallback, then replay the updater's URL construction with the required headers before attempting a resource-list download. Do not hardcode a speculative CDN URL into the client or server.
