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
