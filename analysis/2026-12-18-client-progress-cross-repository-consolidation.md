# Original Android client progress: cross-repository consolidation

Date: 2026-12-18
Branch: `server-0.5.17-protocol-repair`

## Purpose

Consolidate the existing client APK extraction, uploaded C# source archive, server implementation, historical Actions runs, and current all-bundle scan into one evidence map. This is intended to avoid repeating already completed analysis and to separate confirmed protocol facts from assumptions.

## Evidence already available

### Original APK / native transport

- Original Android package: `com.pwrd.zxback.laohu`, versionName `0.1.40`, versionCode `3`.
- IL2CPP metadata v27 and ARM64 native library have been extracted.
- Client TCP framing is confirmed as an 8-byte outer header: 4-byte big-endian total length (including header), 4-byte big-endian message ID, followed by Protobuf payload.
- Client send and receive paths use the same total-frame-length convention. Current Kotlin server framing is structurally aligned; do not spend more cycles changing the frame header without contrary evidence.
- `GOEGame.TcpClient.InitAllMsgType(FieldInfo[], List<string>)` is reflection-driven, but the source of the FieldInfo array and its concrete contents are not yet recovered.
- `PushPackage(int msgid, object msg)` accepts message ID separately from the serialized message. Concrete ID-to-type mappings are not yet proven from the current APK's native dump.

### Uploaded C# source archive

The existing source/archive audit records direct source evidence for:
- `CSLogin` 30101 and `SCLogin` 30102.
- `CSCharacterLogin` 30207 and `SCCharacterLogin` 30208.
- `SCInitRoleBaseData` 30209 and `SCInitRoleDetailData` 30210.
- The reference `Login.cs` flow sends 30208, 30209, and 30210 after successful character login, followed by scene and other initialization messages.
- `CSLogin` field 3 is UID and field 4 is Token in the uploaded source protocol definition.
- `CSCharacterLogin` field 1 is the role ID.

These are strong facts about the uploaded source archive and its associated protocol definitions. They are not, by themselves, proof that the original APK build loads that exact source assembly. The matching Bundle identifier is suggestive, not proof of runtime loading.

### Gateway / platform login

- APK strings contain both tokenless and token-bearing `login?serviceId=...&uid=...&version=...` URL templates.
- SDK `LoginCallback.onLoginSucceed(userId, token)` is present.
- Current local test gateway reads UID and returns a fixed local test ticket; it does not validate the SDK token. Keep this explicitly in test mode.
- Server-list endpoint strings include paginated `selectServerList` with `offset` and `pageSize`; current endpoint compatibility still needs exact response-field comparison.
- Platform SDK role-info callbacks must not be conflated with the game TCP role-query protocol.

### Existing server implementation

- Kotlin server has handlers for the previously documented login and character protocol IDs, including 30101/30102 and 30207/30208, plus initialization responses.
- Role ownership checks and login initialization have been implemented and repeatedly built.
- This does not establish original-client interoperability until the exact client-side message registration, payload schema, and call sequence are confirmed.

## New all-bundle scan

- APK resource index contains 2,247 `assets/*.bundle` entries.
- Workflow Run 51 (`50304776595`) now statically inspects up to the 250 largest bundles with UnityPy, recording object types, TextAsset metadata, hashes, and protocol/runtime markers. It does not execute embedded code.
- Workflow Run 52 (`50304841261`) was queued after correcting the report newline output.
- Run 51 had completed APK download, extraction, all-bundle static inspection, JADX, and IL2CPP dump steps; at the latest check it was still processing the protocol schema extraction step. The final report had not yet been committed.
- The previously targeted bundle `assets/a9902510919229aa1a20578c3c96d037.bundle` contained an empty anonymous TextAsset in the earlier inspection; that object is not evidence of a DLL. The new scan broadens coverage to other large bundles.

## Priority order to avoid duplicate work

1. Finish and inspect Run 51/52 all-bundle output. Search for non-empty TextAssets, PE/DLL signatures, protocol strings, and candidate runtime assembly containers.
2. If a candidate assembly is found, extract its metadata safely (no execution), enumerate its message classes, IDs, and protobuf fields, then compare hashes/type names against the uploaded legacy source assembly.
3. Establish the runtime loader path from APK DEX/IL2CPP/config/catalog references to that candidate bundle. Only then elevate legacy source protocol IDs to current-APK-confirmed evidence.
4. Trace the current APK login URL construction and SDK token forwarding; record token presence only, never token contents.
5. Trace the HTTP server-list JSON parsing and pagination fields against `ClientGatewayProtocol.kt`.
6. Recover the concrete `FieldInfo[]` passed to `InitAllMsgType`, or find the message classes in the loaded runtime assembly, and map the IDs to schemas.
7. Only after those checks, change Kotlin handlers where a concrete mismatch is demonstrated; build and test the APK, then perform real-device login and game-entry validation.

## Explicitly not claimed

- No current-APK proof yet that the legacy C# assembly is loaded at runtime.
- No complete current-APK message registry or character-query/create/login schema recovered yet.
- No proof of successful original-client login, role creation, character login, or entry into the game world.
- Successful GitHub Actions analysis/build steps are not substitutes for device interoperability testing.


## 2026-12-18 follow-up: completed full-bundle scan (Run 51)

GitHub Actions Run 50304776595 completed successfully. All listed analysis steps completed successfully, including APK download, Unity bundle static inspection, JADX, IL2CPP metadata dump, protocol-schema extraction, TCP/protobuf helper disassembly, and client login/server-selection flow analysis.

Important scope/result details:
- The APK index contains 2,247 `.bundle` entries.
- The UnityPy pass inspected at most the 250 largest bundles, not all 2,247. The report aggregates 250 AssetBundle objects.
- The aggregate metadata lists 293 TextAsset objects, but the scan saved **no non-empty TextAsset payloads** for static follow-up. Therefore this pass did not recover a hot-update DLL or a usable embedded protocol schema.
- The scan was metadata/raw-byte inspection only; no embedded code was executed.
- Actions artifacts list for Run 51 is empty. The persistent text reports were committed to the branch instead.
- Reports now present include:
  - [TCP/protobuf method index](client-il2cpp-network-helper-index.txt)
  - [TCP/protobuf ARM64 disassembly](client-il2cpp-network-helper-disassembly.txt)
  - [Login/server-selection IL2CPP disassembly](client-login-server-flow-disassembly.txt)
  - [APK runtime payload index](client-apk-runtime-payload-index.txt)
  - [Unity bundle static inspection](client-runtime-payload-inspection.md)
  - [IL2CPP protocol message schema search](client-protocol-message-schemas.txt)
  - [Targeted IL2CPP disassembly](client-il2cpp-targeted-disassembly.txt)

Interpretation: the scan materially improves coverage of Unity bundle metadata but does not prove the old uploaded C# protocol assembly is loaded by this APK. The next useful step is to narrow the 293 TextAsset records and the 250 inspected bundles by exact object byte lengths/hashes, then inspect client-side server-list JSON parsing and message registration paths. Do not treat the current scan as proof that every bundle was inspected or that the runtime protocol was recovered.


## Protocol-schema extraction result (Run 51)

The saved report `analysis/client-protocol-message-schemas.txt` confirms that the current APK's IL2CPP dump did **not** yield the expected role-message class declarations:
- `SCInitRoleDetailData`: not found in dump or metadata output.
- `SCInitRoleBaseData`: the string appears as an application callback/event name, but the extraction did not identify a corresponding protobuf message class declaration.
- The searched legacy role/domain identifiers such as `DHuman` were not found as expected.
- The dump itself was generated successfully (about 21.3 MB `dump.cs`, 41.9 MB `il2cpp.h`, 57.3 MB `script.json`, 1.3 MB string-literal index).

This reinforces the protocol compatibility boundary: message IDs and schemas recovered from the separate uploaded C# source archive remain useful candidates, but are not yet verified as the protocol types compiled into this exact APK. Next analysis should trace actual message-type registration, registry population and callers (including reflection/delegate paths), rather than assuming the old C# definitions are active.


## 2026-12-18 follow-up: fixed IL2CPP method-name matching

A review of `.github/workflows/analyze-client.yml` found that the targeted-disassembly step compared method names using a single-dollar separator, while the actual Il2CppDumper `script.json` symbols use the double-dollar form (for example, `GOEGame.TcpClient$$InitAllMsgType`). This caused the earlier targeted report to say `Target matches: 0` even though the method index contained those methods.

Fixed the workflow to normalize `$$` to `$` for matching while preserving the original symbol name in report output.
- Fix commit: `8b8884afe22078755f93655e2f19a385bdf33aa6`
- Run 52 (`50304841261`) was started before this fix and therefore cannot validate it; at the time of the check it was still processing the 250-bundle scan.
- A subsequent workflow run on the fix commit is required to confirm that targeted disassembly now finds and emits the registration/parser methods.


A second related normalization fix was applied to the native cross-reference step: its symbol filter now normalizes Il2CppDumper's `$$` separator before matching `MsgParser$Parse`, `InitAllMsgType`, and `get_MessageID`, while preserving original symbols in output. Commit: `0aa686199bfb3ba7942c2edd8a100c54be754c46`. The pending analysis run created from the earlier workflow revision does not include this second fix; a later run must validate both corrections.


## Follow-up correction: normalization expression itself was a no-op

A subsequent review of the committed workflow source found that the earlier two normalization edits were incomplete: both used `raw_name.replace("$","$")`, which leaves the Il2CppDumper `$$` separator unchanged. Therefore the earlier commits did **not** actually normalize the names, and the pending/cancelled run based on that revision cannot validate the intended matching fix. This corrects the prior wording in this report.

Fixed both targeted-disassembly and native-xref filters to use `replace("$$","$")` in commit `db2b627249895d08a62dbbb53e96d865cd59e6dc`. A new workflow run is triggered by this commit; its result must be checked before claiming the IL2CPP targets were matched. Existing Run 52 was still in progress at the time of this correction, and Run 53 had been cancelled while queued.
