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
- `VERSION_PACKAGE` is a separate static field at offset `0x40`, initially set to `"0"`; however, the `VERSION_CODE` branch in `GameConfig.ParseConfig` copies the parsed config value into both `VERSION_CODE` (offset `0x30`) and `VERSION_PACKAGE` (offset `0x40`). The active `assets/config.txt` therefore makes the runtime request parameter `version=0.1.251`.
- Credential-free diagnostic probes to `getVersion` with both `version=0` and `version=0.1.251` returned the same response: `ret=0`, update version `0.1.269`, and update CDN `https://4007151206.cdn.123clouddisk.com/4007151206/ZZ`. The `version=0` probe is not evidence of the client's active parameter.
- Live `selectServerList` and `recommendServerList` probes with empty UID returned HTTP 403 in the tested variants. This confirms an empty UID is insufficient; a valid UID/session or additional server-side condition is still needed. No actual gateway IP/port has been recovered yet.




## ARM64 TCP send-frame construction — confirmed from source binary (2026-12-17)
Source: `sjkwj/lib/arm64-v8a/libil2cpp.so`, ELF64 AArch64, GNU Build ID `bae1389691c47de697b63f1f1108ba7e33892ecc`.

The outgoing frame construction is now resolved at the call-site level:

1. In the send routine around `0xFAD0F0..0xFAD244`, the message object is held in `x21`; the backing output stream is `x20`, and the stream-view object is stored at `[x19+0xB0]`.
2. At `0xFAD130`, the routine reads the backing stream's length from `[x20+0x18]`, subtracts the 8-byte header, and calls `0x1E006C8` with offset `8` and body length `streamLength-8`.
3. `0x1E006C8` initializes the stream-view layout: backing stream pointer at `+0x10`, total length at `+0x18` (body length + 8), and slice offset at `+0x1C` (8).
4. At `0xFAD154..0xFAD15C`, a virtual method on the message object is called through vtable slot `0x1B8`, with the stream view as its argument. This is the message serialization call corresponding to the client's `WriteTo` pattern.
5. At `0xFAD168..0xFAD16C`, helper `0x1E00914` obtains the underlying stream's current Position and adds the view offset. Since the payload has just been written after the 8-byte reservation, this yields the final frame position/length.
6. At `0xFAD178..0xFAD180`, a second virtual method is called on the same message object through vtable slot `0x1A8`; in this call context it supplies the message identifier, consistent with `MessageBase.MessageID` and the receive parser's ID dispatch.
7. At `0xFAD220..0xFAD23C`, the routine writes the final stream position at frame offset 0 and the message ID at offset 4, using the big-endian 32-bit writer at `0xFAD4E4`.
8. At `0xFAD244`, the assembled buffer and frame length are passed into the network send path.

The big-endian writer at `0xFAD4E4` emits four bytes from most-significant to least-significant. The receive path independently reads the same two big-endian fields at `0xFAE65C` and `0xFAE66C`, validates frame length 8..`0x40000`, then dispatches message ID and payload to `0x12BEE54`.

**Resulting wire format (confirmed):**
- bytes 0–3: total frame length, unsigned 32-bit big-endian (includes the 8-byte header)
- bytes 4–7: message ID, unsigned 32-bit big-endian
- bytes 8 onward: serialized message payload
- receive-side accepted frame-length range: 8 through 262144 bytes

Confidence: high for header layout, byte order, and payload offset; high for the message-ID source based on the virtual call's position in the message serialization path and agreement with receive dispatch. The exact symbolic managed method names for the two vtable slots have not yet been recovered from metadata, so the slot mapping remains documented as call-context identification rather than a fully symbolized vtable map.


### TCP send vtable symbol mapping (2026-12-17)
- Direct metadata v27 parsing identifies `GOEGame.Message.MessageBase.get_MessageID()` as method index `80167`, token `0x06002B2E`, vtable slot 7, and `WriteTo(...)` as method index `80168`, token `0x06002B2F`, vtable slot 8.
- The generated vtable layout places slot 7 at byte offset `0x1A8` and slot 8 at `0x1B8`, exactly matching the send routine's virtual calls. Therefore `0xFAD154..0xFAD15C` is `MessageBase.WriteTo`, and `0xFAD178..0xFAD180` is `MessageBase.get_MessageID`.
- The metadata also identifies `GOEGame.TcpClient.InitAllMsgType` (method index `79552`, token `0x060028C7`) and `GOEGame.Message.MsgParser.Parse` (method index `80175`, token `0x06002B36`). `InitAllMsgType` is the next target for recovering the message-ID registry.

## Client authentication patch feasibility (2026-12-26)

Verified from the original APK's current `assets/patch_lib.bundle`:
- The embedded `ClientPatch` TextAsset is a managed PE assembly (395,264 bytes), SHA-256 `17b1635fb6faf655ec9fc9bda1b4c44fbdc4e84724b639c3624336d4a35bb19b`.
- The matching game assembly exposes `GOEGame.Patching.PatchExtension` API 18 and `PatchHost.DirectoryUrl(string)`.
- API 18 exposes `OnGatewayLogin(string)`, `ResetGatewayLogin()`, and `RewriteDirectoryUrl(string)`, but no HTTP request-header callback. The current ClientPatch API 18 implementation caches only `uid`; it does not cache the gateway `token`.
- The patch host loads the embedded ClientPatch PE from the Unity TextAsset named `ClientPatch` in `assets/patch_lib.bundle`, using `Assembly.Load`; the bundle can be independently rebuilt without replacing the main IL2CPP library.

Authentication constraint:
- The local server's legacy `GET /login` intentionally returns `401 AUTH_REQUIRED`; its password login is `POST /api/auth/login` with username/password.
- `GET /roleList` currently requires `Authorization: Bearer <ticket>` and explicitly rejects URL credentials.
- `TestServerService` restricts `/game/*` gateway requests to loopback and logs only the path before the query, but accepting ticket query parameters would still be a deliberate weakening of the current transport contract.
- Therefore, changing `RewriteDirectoryUrl` to append a ticket alone is insufficient: the current client has no demonstrated way to obtain the local password-login ticket, and the existing extension API cannot set request headers. Do not ship a UID-only or arbitrary-nonempty-token bypass.

Next implementation gate:
1. Find a supported way for the client to collect/use local username/password and call `POST /api/auth/login`, or prove an existing SDK login credential can be validated by this local server.
2. Then bridge the returned ticket into directory requests without exposing it in URLs if a request interceptor can be added; otherwise require explicit loopback-only query-ticket design review, redacted logs, short TTL, and single-use TCP consumption.
3. Only after the auth flow is complete, patch the existing ClientPatch PE in-place and rebuild `assets/patch_lib.bundle` and the APK; preserve all existing ClientPatch features.
