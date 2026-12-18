# 2026-12-18 uploaded server source vs Android test-server audit

## Scope and source identity

The uploaded `源码.zip` was extracted in the container to `/tmp/zx_source_review/#U6e90#U7801`. It contains a C#/.NET solution (`ZxServer.sln`) with `ZxGame`, `ZxProtocol`, `ZxGateway`, `ZxUiShell`, and `ZxTools`; approximately 6,730 files / 548 MB were extracted. The ZIP central-directory names are encoded as `#U6e90#U7801` and unzip reported local-vs-central filename mismatches, but the source files used below were present and readable.

This is a Windows/.NET server source tree, not the Android Kotlin server project and not the original game client. Treat it as a protocol/business-logic reference. Do not copy its listener ports or public IP assumptions into the Android app without an explicit deployment decision.

## Key source evidence from the uploaded C# project

### Listener and HTTP gateway

- `ZxGame/Program.cs`: game TCP listener defaults to **14001**.
- `ZxGame/GatewayHost.cs`: embedded HTTP gateway listens on **38880**.
- Gateway login/recommend-server response advertises the selected game endpoint as `_publicIp:14001`.
- Gateway routes implemented in this source are `/getVersion`, `/login`, `/recommendServerList`, `/roleList`, and `/serverMaintenanceInfo`. It does not implement the Android app's `/getARecommendServer` or `/selectServerList` routes.
- This C# gateway's `/roleList` always returns an empty `roleList`; it does not query `RoleDb`. Its login response creates a synthetic ticket and returns server details at the root JSON level.
- The Android app in the current GitHub branch instead exposes port **8787** for HTTP resources/gateway routing and **19012** for game TCP; its gateway also has **19011** as the short-path gateway entry described in `ClientGatewayProtocol.kt`. It supports seven routes including `getARecommendServer` and `selectServerList`, and its `/roleList` reads persisted account roles.
- Therefore the C# ports/route coverage are not interchangeable with the Android app's current ports/routes.

### TCP framing

- `ZxGame/Net.cs` writes an 8-byte header: big-endian 32-bit total frame length (header + payload), followed by big-endian 32-bit message ID, then protobuf payload.
- The Android `GameTcpProtocolServer.kt` uses the same 8-byte header shape and big-endian 32-bit reads; the message IDs below also match.
- The C# game listener is 14001; Android app listener is 19012. Port mismatch is deployment configuration, not a protocol-ID mismatch.

### Login and character message definitions

Files inspected: `ZxGame/Login.cs`, `ZxGame/RoleDb.cs`, `ZxProtocol/Messages/CSLogin.cs`, `SCLogin.cs`, `CSCharacterQuery.cs`, `SCCharacterQuery.cs`, `CSCharacterCreate.cs`, `SCCharacterCreate.cs`, `CSCharacterLogin.cs`, `SCCharacterLogin.cs`, and `DCharacter.cs`.

- **30101 CSLogin**: message class defines fields 1-22. Important fields are field 3 `uid`, field 4 `token`; other fields include server/version/device/platform metadata. The C# handler manually parses protobuf wire types so newer/unknown fields are skipped safely, extracts only UID and token, and returns **30102 SCLogin** with `resultCode=0`, current server time in milliseconds, and timezone 8.
- Android TCP handler for 30101 likewise reads field 3 UID, creates/loads a local account, and returns 30102. It does not validate the platform token; this is local test-server authentication, not production account authentication.
- **30201 CSCharacterQuery** has an empty request body. **30202 SCCharacterQuery** contains repeated message field 1, each item a `DCharacter`.
- C# `HandleCharQuery` purges expired deletions and returns `RoleDb.ListByUid(sess.Uid)`; it does **not** auto-create a role.
- Android `CS_CHARACTER_QUERY` handler calls `database.ensureDefaultRole(accountId)` before listing roles. This is a real behavior difference: a new account gets an automatically-created default role on TCP query in Android, while the uploaded C# source would return an empty character list until an explicit create operation.
- **30203 CSCharacterCreate** fields: 1 name (string), 2 characterSn (int32), 3 characterDiy (message), 4 faceId (int32), 5 hairId (int32). **30204 SCCharacterCreate** fields: 1 result, 2 character (DCharacter).
- C# create handler persists the role using `RoleDb.Create`; duplicate name returns result 1, success returns result 0 and the created DCharacter. Android parses the same request field numbers and responds with 30204.
- **30207 CSCharacterLogin** field 1 is role ID (int64). **30208 SCCharacterLogin** fields are 1 result, 2 banEndTime (int64), 3 serverTimeZone (int32).
- C# login validates role existence and ownership against session UID, rejects nonexistent role with 35006 and foreign-owned role with 35005, then loads role state. Android also uses account ownership checks, but its current failure result mapping should be compared against the C# error-code semantics before changing it.

## Important unresolved client-flow question

The uploaded C# gateway's HTTP `/roleList` is hard-coded empty, and its TCP query returns only persisted roles. The Android gateway `/roleList` reads database roles but does not create one; its TCP query auto-creates a default role. This can produce a mismatch if the original client decides whether to show the character-creation UI based on HTTP roleList before opening TCP. The uploaded server source does not prove the original client's actual request order. Do not change the Android bootstrap behavior until the original client call order or a real device trace is established.

## GitHub Actions client extraction run review

Workflow run **50222618783** completed with conclusion **failure**:
- APK download, config/metadata extraction, JADX, IL2CPP dump, and protocol-schema extraction all completed successfully.
- Step `Commit protocol schema report to branch` failed.
- Private analysis artifact upload is disabled in the workflow (`if: false`), so the full dump/JADX output is not retained as an Actions artifact.
- The saved schema report is not reliable: the workflow's Python regex is written with doubled backslashes inside raw strings (for example `r"(?m)^...\\b(?:class|struct)..."` and `r"\\s+"`), so it searches for literal backslash sequences instead of regex word/whitespace boundaries. This explains why its type-declaration extraction can report false `TYPE DECLARATION NOT FOUND` results despite a successful IL2CPP dump.
- The exact reason for the Git push failure is not established from the available job summary; the job logs endpoint was unavailable in this review. Do not assume it was a permissions or branch-protection failure without the step log.

## Recommended next work

1. Repair the Actions extraction script using single regex escapes in raw strings, and write a compact machine-readable symbol index from `script.json` plus exact class declaration ranges from `dump.cs`. Do not rely on substring snippets alone.
2. Preserve analysis outputs in the repository (or a supported artifact destination) and make the report-commit step fail with a clear diagnostic; do not leave the only full analysis in an ephemeral runner.
3. Compare the Android Kotlin implementation against the uploaded C# protocol classes, starting with 30101/30102, 30201/30202, 30203/30204, and 30207/30208.
4. Resolve the HTTP roleList vs TCP character-query ordering from original-client method/call evidence before changing default-role creation.
5. Keep Android deployment ports 8787/19011/19012 separate from the C# source ports 38880/14001 unless a deliberate network migration is made.

## Security handling note

The uploaded archive includes a file named `gateway.pfx`. It was not opened, copied into the repository, or otherwise used in this analysis. Treat it as a potentially sensitive private-key/certificate file; do not commit it or publish it. The archive also includes build outputs and `bin/obj` trees; only selected source and protocol files should be used for ongoing analysis.


## Follow-up: two confirmed login-response field corrections

A direct comparison of the uploaded C# handlers and the current Kotlin response builders found two concrete mismatches:

- C# `Login.cs` sets `SCLogin.ServerTime = DateTimeOffset.UtcNow.ToUnixTimeMilliseconds()` and `TimeZone = 8`. Kotlin `scLogin()` previously sent seconds (`currentTimeMillis()/1000`) and timezone 0.
- C# `HandleCharLogin` sends `SCCharacterLogin.Result = 0` and `ServerTimeZone = 8` on success. Kotlin `scCharacterLogin()` previously sent timezone 0.

These two Kotlin fields were corrected in commit `f90eb4c837ea522419a16d49d0369c28bd85f988`:
- 30102 field 4 now uses Unix milliseconds; field 5 is 8.
- 30208 field 3 is now 8.

Android build workflow run **50224341793** was created for this source change and was queued at the time of this note. This is a code change, not yet a verified APK build or device test.

The client-analysis workflow was also corrected in commit `ebbf4ad6ceecfa1c2f07cc7826f82c28429ae3d5` to use actual regex escapes in the type declaration extraction patterns. Its run is **50224293455**; it was still downloading the source APK when last checked.


## Merged findings from the preceding client-analysis conversations

This section consolidates the earlier client-side findings already recorded in the repository. These findings come from static inspection of the original APK / IL2CPP exports and workflow outputs; they are not live packet-capture evidence unless explicitly stated.

### Original client identity and runtime configuration

- Original package: `com.pwrd.zxback.laohu`; package metadata previously extracted as `versionName=0.1.40`, `versionCode=3`.
- Unity IL2CPP metadata version 27; arm64 native library was available for dump/disassembly.
- The startup path identified in the prior analysis is `Main.startInit()` (RVA `0x10CBA00`) -> `AssetUtils.LoadText(GameConfig.CONFIG_FILE, callback)` -> `UnityWebRequest.Get` / `DownloadHandler.text` -> `Main.<startInit>b__63_0` -> `GameConfig.ParseConfig(data)`.
- `GameConfig.CONFIG_FILE` resolves to `Application.streamingAssetsPath + "/config.txt"`; the APK's readable `assets/config.txt` was extracted with SHA256 `6e3035e07529e26a6126cff2b9476f118529409520e7b9c207605cc84624fe6d`.
- Values in that file: `SERVER_LIST_HOST=https://lb.zxgl.net/game/`, `SERVER_FOLDER=test`, `VERSION_CODE=0.1.251`, `ZONE=1`, `CHANNEL=intl`, `PlatformPath=android`, CDN `https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ`, `SERVICE_ID=4001`, `GM=true`.
- A second file `assets/config.txt-e` was also readable and had the same host/service/zone/channel/CDN, but `VERSION_CODE=0.1.40` and no GM line. The active startup path explicitly names `config.txt`; selection of `config.txt-e` by another path remains unconfirmed.
- A separate `Android_laohu_v4.7.31_1314.config` asset is not the file selected by the confirmed startup path. Its 640 Base64 characters decode to 480 bytes of opaque binary; the custom Base64 alphabet is standard, and the repeating-XOR helper using `Npc1536742893452` did not produce readable text. Do not assume that helper decrypts this asset.

### HTTP server-list request family

The original client contains URL templates based on `SERVER_LIST_HOST`:
- `getVersion?serviceId=...`
- `login?serviceId=...&uid=...&version=...` (with and without token)
- `roleList?serviceId=...&uid=...&version=...`
- `recommendServerList?serviceId=...&uid=...&version=...`
- `getARecommendServer?serviceId=...&uid=...&version=...`
- `selectServerList?serviceId=...&offset=...&pageSize=...&uid=...&version=...`
- `serverMaintenanceInfo?serviceId=...&serverId=...&uid=...&clientIp=...`

Additional previously recovered details:
- `GameConfig.GetServerListUrl(offset,pageSize,uid,serviceId)` formats `selectServerList` with `VERSION_PACKAGE`; `VERSION_PACKAGE` was separately initialized to string `"0"` and is not the same as `VERSION_CODE`.
- `Main.LoadWebFile` -> `GOEGame.WebTask.nextRequest` -> `AssetUtils.Get` -> `UnityWebRequest.Get` was identified as the request path; no custom authorization/header setup was found in that inspected path.
- A credential-free request to `getVersion?serviceId=4001&version=0.1.251` returned `ret=0`, `version=0.1.269`, and a CDN update URL. Empty-UID probes to `selectServerList` and `recommendServerList` returned 403; `getARecommendServer` returned 404. Those probes do not establish that the endpoints are invalid or unavailable to a valid client session.
- The actual live server-list response, selected game gateway IP/port, and exact runtime request sequence remain unconfirmed.

### Client server data and TCP protocol evidence

- The IL2CPP `GOEGame.ServerData` fields recovered earlier are `id`, `name`, `ip`, `port`, `recommend`, `status`, `platform`, `whiteliststatus`, `maintenanceNotice`, `type`, and `isDebug`.
- `ServerDataMgr` exposes parsing paths named `ParseServerConfig`, `ParseRecommendConfig`, and `ParseMyServerConfig`.
- The client network layer exposes `NetMod.Connect(string ip,int port)` and custom `GOEGame.TcpClient.Connect(string ip,int port)`; the service layer supplies/selects a server record and the game TCP layer connects to that record. The actual selected endpoint is not yet confirmed.
- TCP framing constants recovered from the client: 4-byte length, 4-byte message ID, 8-byte header, `ENCRYPT=false`, 262144-byte receive buffer. Both header integers are big-endian; receive logic treats the first integer as total frame length and accepts values 8..262144. The complete send-side length convention still requires verification.
- Payloads use protobuf-style `WriteTo(ICodedOutputStream)` / `MergeFrom(ICodedInputStream)`, `MessageBase.MessageID`, and `MsgParser`. The existence of an RC4 class elsewhere does not override the custom TCP class's explicit `ENCRYPT=false` declaration.

### Original client server-selection callback chain

The earlier CIL analysis resolved actual MethodDef calls (not just string hits):
- `UI_LoginServer.OnSelectMyServer` (RID 83056, RVA `0x0052EA90`) directly calls `OnRefreshSelectServer` (RID 83057), checks instance field token `0x0400CEE9`, and when its condition passes calls `OnClickEnterBtn` (RID 83049).
- `OnClickEnterBtn` (RID 83049, RVA `0x0052E948`) checks field `0x0400CEE9` for null and checks another field `0x0400CEEB`; it has early-return guards. This is evidence that entry is state-gated, not a simple unconditional TCP connect.
- `OnRefreshSelectServer` (RID 83057, RVA `0x0052EAD0`) calls unresolved MemberRef tokens `0x0A002FBC` and `0x0A002FBD`, stores a result in `0x0400CEE9`, then branches on that field. The names/signatures of these MemberRefs and fields have not yet been resolved.
- `OnSCLoginGateway` (RID 83059, RVA `0x0052EB9C`) also calls `OnSelectMyServer`, establishing reuse of the same callback chain after the gateway-login callback.
- Two ILProject exports contain strings for `Request_ServerList/Recv_ServerList`, `Request_MyServerList/Recv_MyServerList`, `Request_RecommendServerList/Recv_RecommendServerList`, `ServerList_SelectServer`, `LoginServer Show`, and `UI-LoginServerList.prefab`. These are symbol/string evidence only; by themselves they do not prove call order or automatic-selection behavior.
- Practical implication recorded earlier: only consider invoking the original callback chain after the one-server data source/list item is initialized and its original guards pass. Preserve manual selection when multiple servers exist. Do not directly force `curServerData` or call Connect without establishing these preconditions.

### Client-analysis workflow result and evidence boundary

- The newer client-analysis run **50224293455** completed with failure. APK download, config/metadata extraction, JADX, IL2CPP dump, and protocol-schema extraction steps all completed; the failure occurred at `Commit protocol schema report to branch`. The compact report step completed afterward. The exact push failure cause is still not established because a usable step log was not obtained.
- The branch currently contains `analysis/client-protocol-message-schemas.txt` (533,279 bytes), but it includes broad substring search excerpts and reports `SCInitRoleDetailData` and `DHuman` as not found in the dump/metadata output. This file must not be treated as a complete or authoritative protocol schema. The workflow's extraction step being green only means the script ran; it does not prove that every requested type declaration was recovered.
- The previous workflow correction commit `ebbf4ad6ceecfa1c2f07cc7826f82c28429ae3d5` corrected the declaration regex escapes. A subsequent workflow run still failed at the report-commit step, so the output retention/push issue remains separate from extraction.
- The Android APK build run **50224341793** for commit `f90eb4c837ea522419a16d49d0369c28bd85f988` is now confirmed completed successfully, including permanent signing and private Release asset publication. The Actions artifact upload step was skipped because the repository artifact quota is exhausted. This verifies a CI build and Release upload, not installation or successful login on a physical device.
- The two response corrections in that commit remain: 30102 server time is Unix milliseconds and timezone 8; 30208 timezone is 8.

### Current integrated investigation order

1. Resolve the unresolved original-client MemberRef/Field tokens in `OnRefreshSelectServer` and `OnClickEnterBtn`; trace when `OnSCLoginGateway` fires.
2. Recover the actual call order and response parsing for `roleList`, `getARecommendServer`, `recommendServerList`, and `selectServerList`; keep empty-UID HTTP probes separate from authenticated behavior.
3. Confirm TCP send-side frame length and recover the original client's message ID/handshake mapping.
4. Compare Android 30209/30210 role initialization fields against the C# source and client IL2CPP types; the current schema dump does not yet contain authoritative `DHuman` / `SCInitRoleDetailData` declarations.
5. Only after client call-order evidence is available, decide whether Android's default-role creation on TCP 30201 should change. The C# source does not auto-create on query, but that alone does not prove the original client expects that behavior.
6. Diagnose the Actions report-commit failure independently; keep the already-built APK and client static-analysis findings clearly distinguished from on-device validation.


## Follow-up: 30209 / 30210 role initialization corrections (2026-12-18)

Direct inspection of the uploaded C# message classes and `ZxGame/Build60001.cs` exposed concrete differences in the Android Kotlin response builders.

### 30209 SCInitRoleBaseData

C# `DHuman.WriteTo` confirms:
- field 1 id, 2 name, 3 characterSn, 4 profession, 5 level
- field 6 nested `DMagicInfo`
- field 8 createTime (int64)
- field 9 nested `DDressSelect`
- fields 11/12/13 are float HP/MP/XP

C# `SCInitRoleBaseData.WriteTo` confirms:
- field 1 human
- fields 2/3 server open/current time (int64)
- field 4 timezone
- fields 5/6 world and center world level
- field 7 downloadAward
- fields 8/9 world creature levels

The previous Android builder omitted DHuman fields 6 and 9, sent time values in seconds, used timezone 0, world levels 1, and HP/MP 100/100. C# `Build60001.Build30209` supplies the initial MagicInfo block, DressSelect bytes `080310001802`, millisecond timestamps, timezone 8, world levels 90/90, creature levels 1/1, and HP/MP 150/120. Android `scInitRoleBase` was aligned to those values and the exact initial nested blocks in commit `0d95bfb7ddc47937cdb598733947aee86d02540a`.

### 30210 SCInitRoleDetailData

A definite field-number bug was found:
- C# `SCInitRoleDetailData.WriteTo` writes repeated `DItemUseInfo` messages on **field 4**.
- C# writes the singular `DUnionLoginInfo` message on **field 10**.
- `DItemUseInfo` itself has field 2 `sn` and field 3 `used`.
- `DUnionLoginInfo` has field 1 `unionId`, field 3 `joinUnionCd`, field 4 `commander`, and field 6 `unionLevel`.

Android had incorrectly put each DItemUseInfo entry on field 10, colliding with the singular union-login structure. It now emits use-info entries on field 4 and a separate default union-login message on field 10 (commit `cd99c4e475335f4300fb8ef86697425330b7e861`).

C# `Build60001.Build30210` also defines four initial bag descriptors:
- type 1, page 1, 48 grids, unlock count 0
- type 2, page 1, 30 grids, unlock count 0
- type 10, no page
- type 3, page 1, 48 grids, unlock count 1

Android previously sent only one type-1 bag and used page id 0 / grid count 30 / unlock count 1. Its initial bag descriptors were aligned to the four C# descriptors in commit `6786f34c44a0d3b91117a5ea501eedeabc701f48`. Inventory item data continues to be restored through the subsequent SC_ITEM_CHANGE messages, so the bag descriptor itself does not duplicate the item records.

The C# `SCInitRoleDetailData.IsInitialized` implementation does **not** require BagList or UseInfoList to be non-empty; it only validates nested entries when lists are present. The previous Kotlin comment claimed non-empty lists were required and was corrected in commit `54fa6109a6791c4181696e9bf737f1f261fe1e27`.

### Build verification state

- The 30209 alignment build (run **50225162872**, commit `0d95bfb...`) completed successfully.
- The 30210 field-mapping build (run **50225206563**, commit `cd99c4e...`) was in progress at the last check.
- The later bag-descriptor build (run **50225271537**, commit `6786f34...`) was in progress at the last check.
- The latest comment-only build (run **50225288331**, commit `54fa610...`) was queued at the last check.
- These are CI builds only. No physical-device login, role creation, scene entry, or live packet verification is claimed.

### Remaining 30210 comparison

The C# reference builder populates additional optional sections in 30210 (equipment slot declarations, qigong, union, pet battle, activity/function-open, cooldown, power, title, payment, dress selection, first-login and other flags). The Android response currently mirrors the bag descriptors, use-info and union-login subset rather than the full C# default-state payload. This is a known remaining compatibility gap to assess against client consumption and the original private-server reference packet; do not infer that all omitted sections are mandatory merely because the C# builder sends them.


### Important caution: character profession semantics are not identical in this C# sample

The uploaded C# `Login.HandleCharCreate` stores the request's `characterSn` directly in `sess.ProfessionSn` and passes that value to `RoleDb.Create`; the Kotlin implementation instead maps creatable character SN 1 or 2 to profession/transfer-job SN 1001 using the bundled `conf_Character` data. The C# `Build60001.Build30209` also hardcodes DHuman field 3 `characterSn=1`, while Kotlin uses the persisted role's character SN. This indicates the uploaded C# server is a useful protocol reference but is not necessarily authoritative for all game configuration/business mappings. Keep the Kotlin mapping pending a check against the original client/config tables and a real role-creation trace; do not blindly copy the C# profession value.
