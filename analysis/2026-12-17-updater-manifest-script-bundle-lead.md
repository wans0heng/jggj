# Client continuation: updater manifest and dynamic-script bundle lead

Date: 2026-12-17
Repository: `wans0heng/jggj`
Source artifact: GitHub Actions run `49777018724`, artifact `original-client-resource-update-pipeline` (ID `16987318060`).

## New evidence recovered

The archived updater artifact was downloaded and its contents inspected locally. This adds a stronger route to the dynamic managed layer than repeatedly scanning AOT strings.

### Current version endpoint

The saved probe report records a successful credential-free response from:
`GET https://lb.zxgl.net/game/getVersion?serviceId=4001&version=0.1.251`

Response:
```json
{"ret":0,"ts":false,"updateUrl":"https://4007151206.cdn.123clouddisk.com/4007151206/ZZ","version":"0.1.270"}
```

This is a dated observation from the artifact's 2026-12-16 probe, not a guarantee of the current response.

### CDN manifest observations

The probe found:
- `version.json`: HTTP 200, same update URL and version `0.1.270`.
- `recommend.json`: HTTP 200 and a one-entry `serverLists` object.
- `filelist.txt`, `insidelist.txt`, and `update.txt` at the guessed CDN root: HTTP 403 with CDN body `{"code":1023,"message":"文件不存在"}`. This is evidence that those exact object paths were not found, not evidence that the CDN host is invalid.

The saved `recommend.json` response contains:
```json
{"ret":0,"serverLists":[{"sid":1,"name":"诛仙归来首区","ip":"127.0.0.1","port":18086,"recommend":1,"serverStatus":1,"serverLoadStatus":1,"areaCode":"","whitelistStatus":0,"maintenanceNotice":"","type":0,"debug":false}]}
```

The advertised address is loopback, so it is a local/test placeholder and is not a usable remote gateway address from the analysis runner. Do not treat it as the actual production gateway.

### Packaged update manifest reveals the likely managed-script bundle

The original APK's packaged update list (`packaged-update.txt`) contains 24 file records and explicitly lists:
- `script_lib.bundle` — MD5 `3e1cdc0169aff45a213df2397efa057e`, size 5,339,146 bytes.
- `config.bundle` — MD5 `20aa4f985a98b200cd9af13982fd8c14`, size 7,116,099 bytes.
- `bundlemap.map.txt` — size 1,378,355 bytes.
- `filelist.txt` and `insidelist.txt` as packaged manifest copies.

The APK's packaged `filelist.txt` and `insidelist.txt` each contain 2,293/2,294 four-field records. The APK entry inventory also independently contains `assets/script_lib.bundle` at exactly 5,339,146 bytes, matching the size in the update manifest. This is not merely a remote-update filename: the full original APK itself embeds the candidate bundle. The manifest does not contain a literal `ILProject.bytes` filename; the managed payload may be packed inside `script_lib.bundle` or another bundle. Its internal contents have not yet been verified.

### Focused retrieval probe added

Added workflow:
`.github/workflows/probe-script-library-bundle.yml`

It probes the manifest-listed `script_lib.bundle` at the known CDN root and a small set of explicit path variants, requests only an initial byte range, records HTTP status/headers/hash/prefix, and uploads a short-lived evidence artifact. It does not modify any remote service.

The gateway-protocol extraction workflow was also updated in commit `af36ae23ea5ea3c3f28fc445c83cc1d6086bb241` to preserve `assets/script_lib.bundle`, `assets/config.bundle`, and `assets/bundlemap.map.txt` from the original APK alongside the opaque Unity runtime candidates. The resulting run is `49940255538`; it has downloaded the original release package and completed the transport disassembly, and is currently processing the APK asset inventory before the payload-preservation/upload steps. This is the direct path to inspecting the bundle without depending on CDN object access.

## Next steps

1. Obtain the focused bundle-probe result.
2. If the CDN serves the bundle, download it and identify its Unity AssetBundle/container format; extract managed assemblies or `ILProject.bytes` if present.
3. If the object is absent at those paths, trace the updater's exact remote path construction and inspect `bundlemap.map.txt` plus the original APK's bundled script assets before probing further.
4. Once the dynamic layer is recovered, resolve `CSLogin`, `OnSCLogin`, `CSAccountReconnect`, concrete static message IDs, and protobuf schemas.
5. Keep the loopback recommendation record separate from the actual game gateway; a valid authorized server-list response or local test-server config is needed for a reachable IP/port.

## Evidence boundary

No new game TCP message ID, login protobuf field number, or reachable gateway address has been recovered in this pass. The manifest proves the existence and size/hash of a script library bundle, not its internal contents.
