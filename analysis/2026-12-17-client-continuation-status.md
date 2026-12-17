# Client analysis continuation status

Date: 2026-12-17

## Work resumed

Repository: `wans0heng/jggj`
Target: original Android client, ARM64 Build ID `bae1389691c47de697b63f1f1108ba7e33892ecc`.

Re-read the existing protocol, login callback, TCP framing, and network findings before continuing. The current conclusions remain:

- HTTP bootstrap uses `https://lb.zxgl.net/game/`, `SERVICE_ID=4001`, with API paths for version, login, role list, recommendations, and paged server selection.
- SDK login callback `OnSDKLoginFinish` is at RVA `0x1897464`; the separate `GameSDKListener.onLoginSuccess` is at RVA `0x18A774C`. The latter writes `PlatformSDK.Uid` (+0x90), `Token` (+0x98), `UserName` (+0x80), `LoginType` (+0x170), and `qkChannelType` (+0xF8), while exact JSON key strings remain unresolved.
- TCP framing is confirmed: 4-byte big-endian total frame length, 4-byte big-endian message ID, then serialized body. Receive accepts 8..262144 bytes.
- `TcpClient.InitAllMsgType` is at RVA `0xFAAA9C`; it builds `Dictionary<int,string>` from reflected static Int32 fields, skipping -1 and duplicate IDs, and applies `ignoreOutputType` by field name.
- The concrete message classes are not in the AOT dump. The active ILRuntime loader loads `ILProject.bytes`; the full APK scan found the strongest protocol-string cluster in `assets/bin/Data/64957174a03a84346ad19ce977aa9572`.

## Artifact verification during this continuation

Downloaded the existing GitHub Actions artifact `original-client-gateway-protocol-flow.zip` (artifact ID `17063281453`) and inspected its contents. It contains seven text reports only; it does not contain the original opaque Unity asset bytes. The string-hit report independently confirms:
- `OnSCLogin` and `CSLogin` share a symbol neighborhood at offset `0x162FD6` in the 1.78 MB opaque Unity data file.
- `CSAccountReconnect` appears near `UI_NetworkReconnect` at offset `0x17259B`.
- `CSPing` appears in a separate symbol neighborhood at offset `0x15BA80`.
These are search anchors only, not recovered message IDs or schemas.

The repository's v1 release identifies the source package as `ZZ-Perf227-Dual-test-1.zip` (release asset ID `885431640`, approximately 2.01 GB). The previously uploaded `sjkwj.zip` is only a 143-entry partial package and omits `assets/bin/Data`; it cannot supply the missing ILRuntime payload.

## Next technical target

Continue from the full-package asset extraction, not by repeating AOT disassembly:
1. Extract only the Unity serialized data needed from release asset `885431640`, prioritizing `assets/bin/Data/64957174a03a84346ad19ce977aa9572` and the relevant `globalgamemanagers.assets.split0` metadata.
2. Recover the object/container structure and embedded `ILProject.bytes` / managed assemblies.
3. Resolve declaring types, method bodies, static integer fields, and protobuf schemas for `CSLogin`, `OnSCLogin`, and `CSAccountReconnect`.
4. Trace the caller that supplies `FieldInfo[]` and `ignoreOutputType` to `InitAllMsgType`; only then enumerate message IDs.
5. Resume the login-to-server-selection-to-TCP-connect chain using the recovered dynamic-layer code.

## Evidence boundary

No new numeric message IDs, login packet fields, or gateway IP/port were recovered in this continuation. Do not invent them or treat nearby strings as protocol definitions.
