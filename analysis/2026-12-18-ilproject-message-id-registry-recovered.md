# Original ILProject message ID registry recovered

Date: 2026-12-18

## Source artifact

Recovered the historical GitHub Actions artifact:

- Artifact name: `parsed-unity-client-script-bundles`
- Artifact ID: `17066950884`
- Archive size: about 42 MB
- Extracted managed assembly: `exports/script_lib_ILProject.dll`
- DLL size: 12,888,064 bytes
- SHA-256: `2b6247be7659e2b5cb71bec928ed47b684f8327601ea1b08c2d4801912b27802`

The DLL is a PE32 CLI assembly. Its CLI header and metadata root (`BSJB`) are present. A full ILSpy project decompilation attempt fails with `BadImageFormatException: Read out of bounds`, but the PE sections and metadata tables are sufficiently readable for targeted extraction.

## Extraction result

Parsed the CLI metadata tables and method bodies directly:

- TypeDef rows: 12,089
- Field rows: 63,868
- MethodDef rows: 95,673
- Types in namespace `GOEGame.Message` with a `get_MessageID` method: **1,559**
- Extracted IDs: **1,559**
- Unique IDs: **1,559** (no duplicates in this set)
- ID range: 30001–62609

Each getter body contains a standard `ldc.i4` instruction carrying the message ID. The extraction reads the method RVA from MethodDef, maps it through the PE `.text` section, reads the method body header, and extracts the four-byte integer operand. The result is cross-checked against known IDs from earlier ARM64 client analysis.

This is a major improvement over string scanning: the ID values come from the message classes' own getter method bodies.

## Login and character flow confirmed against the assembly

| ID | Type | Extracted field backing names |
|---:|---|---|
| 30101 | CSLogin | snId, serverId, uid, token, version, os, serviceCode, mac, seed, deviceId, serviceId, ip, channelUid, deviceUuid, platform, mediaid, language, udid, deviceModel, deviceSys, deviceRam, platformOS |
| 30102 | SCLogin | resultCode, resultReason, banEndTime, serverTime, timeZone |
| 30103 | CSAccountReconnect | same login identity/device group plus humanId |
| 30104 | SCAccountReconnectResult | resultCode, resultReason, banEndTime, serverTime, timeZone, serverid |
| 30105 | SCSendQueueInfo | order, queueLength, minutes |
| 30106 | CSCancelLoginLineUp | no data fields |
| 30107 | CSHostingLogin | uid, token, serviceId, serviceCode, serverId |
| 30201 | CSCharacterQuery | no data fields |
| 30202 | SCCharacterQuery | characters |
| 30203 | CSCharacterCreate | name, characterSn, characterDiy, faceId, hairId |
| 30204 | SCCharacterCreate | result, character |
| 30205 | CSCharacterDelete | id |
| 30206 | SCCharacterDelete | result, id, surviveTime |
| 30207 | CSCharacterLogin | id |
| 30208 | SCCharacterLogin | result, banEndTime, serverTimeZone |
| 30209 | SCInitRoleBaseData | human, serverOpenTime, serverCurrTime, serverTimeZone, world-level/download fields |
| 30210 | SCInitRoleDetailData | bag, relogin, gameFlag, use/equipment/qigong/union/pet/activities and additional role state |
| 30214 | SCQueryAllHumans | humans |
| 30216 | SCKick | reason, textArgs |

The metadata string heap has malformed/out-of-range entries for some type/field names. For 30201/30202 and the `characterDiy` presence flag, the names are corroborated by the earlier client analysis; their IDs and field counts are still read from the assembly metadata/method bodies. The enum in the app keeps this as a verified login/character subset.

## Code update

Expanded `zx-android-server-app/Protocol/KnownMessageIds.cs` with the additional recovered login/character IDs through 30231. This is not yet the complete 1,559-entry registry and does not imply handlers have been implemented.

## Remaining protocol work

1. Decode field signatures and Protobuf field numbers. The #Blob stream in this assembly has inconsistent/overlapping metadata ranges, so field names alone do not prove wire tags.
2. Parse `WriteTo` and `MergeFrom` method bodies to recover field-number/wire-type behavior and validate against known captured payloads.
3. Recover the exact `InitAllMsgType` caller/registration semantics and determine which message types are registered for TCP dispatch.
4. Generate message schemas and golden-byte tests only after the field tags and types are verified.

No login handler, socket listener, or game-session implementation was added in this pass.
