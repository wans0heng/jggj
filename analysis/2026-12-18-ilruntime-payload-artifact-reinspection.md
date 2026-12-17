# ILRuntime payload lead: re-inspection of the archived APK scan artifact

Date: 2026-12-18

## Artifact provenance and contents

Retrieved the existing GitHub Actions artifact from run `49936856035`:

- Artifact ID: `17063281453`
- Name: `original-client-gateway-protocol-flow`
- ZIP size: 77,529 bytes
- Contents: seven text reports:
  - `apk-runtime-entry-inventory.txt`
  - `runtime-protocol-string-hits.txt`
  - `protobuf-message-parser.txt`
  - `goegame-tcpclient-connect-send-receive.txt`
  - `gameconfig-api-url-builders.txt`
  - `server-data-manager-selection.txt`
  - `tcp-frame-integer-codec.txt`

The artifact is an analysis/report bundle, not the original APK or raw Unity asset payload. It does not contain the 1.78 MB Unity data file or the ILRuntime DLL bytes, so it cannot by itself be passed to an IL disassembler or used to extract message classes.

## Reconfirmed protocol-bearing Unity data file

The string-scan report identifies:

`assets/bin/Data/64957174a03a84346ad19ce977aa9572` (1,780,752 bytes)

Relevant offsets in that file:

| Offset | Extracted identifiers |
|---|---|
| `0x1571e1` | `InitAllMsgType`, `msgType`, reflection/runtime type names |
| `0x158155` | `MessageBase` |
| `0x15ba80` | `CSPing` |
| `0x162fd6` | `CSLogin`, `OnSCLogin`, login-related names |
| `0x1669cc` | `CSClientWakeUp` |
| `0x166bc9` | `msgTypeMap` |
| `0x16ca54` | `GetFields`, `fields` |
| `0x17259b` | `CSAccountReconnect` |

The scan also records serialized assembly/type strings in `globalgamemanagers.assets.split0`, including `SRJ.ILCode.dll`, `SRJ.Game.dll`, `GOEGame.Message`, `IMessageBase`, and `Google.ProtocolBuffers`.

These are useful extraction anchors, but they are still string hits. They do not reveal the bytes of the managed assembly, static integer values, field declarations, or protobuf schemas. In particular, the strings `CSLogin` and `CSPing` are not proof of numeric message IDs.

## Evidence boundary

Confirmed by the existing report bundle:
1. The target APK's Unity data contains a file with the protocol/runtime identifier cluster.
2. The same cluster includes reflection-related names and the message registry names.
3. Serialized Unity data records refer to the dynamic/game assemblies and protobuf runtime.
4. The original AOT startup path loads and starts ILRuntime, as recorded in `analysis/arm64-client-protocol-symbols-and-tcp-dispatch.md`.

Not obtained in this re-inspection:
- The raw 1,780,752-byte Unity data file.
- The actual `ILProject.bytes` payload or decoded managed DLL.
- A verified Unity serialized-file object map connecting that data file to a specific TextAsset/AssetBundle object.
- Concrete dynamic message classes, static message-ID constants, `FieldInfo[]` caller contents, or complete Protobuf schemas.

## Next extraction sequence

1. Acquire the original full APK or the exact Unity data file from the prior extraction environment. The partial `sjkwj.zip` package is insufficient because it omitted `assets/bin/Data`.
2. Identify the Unity serialized-file/container format and object table for the candidate data file and `globalgamemanagers.assets.split0`.
3. Extract the referenced `ILProject.bytes` TextAsset or bundle payload without altering bytes.
4. Identify whether it contains a managed assembly, encrypted/compressed wrapper, or another loader-specific container; verify signatures and hashes before decoding.
5. Inspect the recovered assembly for `GOEGame.Message` classes, static integer message-ID fields, `InitAllMsgType` caller, and protobuf field descriptors.
6. Only then generate the production message registry and request/response classes.

No guessed message IDs or field schemas were added to the app in this pass.
