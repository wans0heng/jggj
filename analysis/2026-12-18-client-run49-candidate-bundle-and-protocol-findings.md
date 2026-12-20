# Original APK Candidate Bundle Inspection — Run 49

Date: 2026-12-18
Repository: `wans0heng/jggj`
Branch: `server-0.5.17-protocol-repair`
Workflow run: [50303436793](https://github.com/wans0heng/jggj/actions/runs/50303436793)
Workflow conclusion: success

## Candidate bundle

The APK contains `assets/a9902510919229aa1a20578c3c96d037.bundle`.

- Size: 6,433,532 bytes
- SHA-256: `79beb5e5f71f0fa3820bdb35736a94e9bdf86c101bf065cb49054591853c5f50`
- UnityFS header indicates Unity 2020.3.40f1.

The basename matches the identifier used by the previously examined legacy repair assembly `a9902510919229aa1a20578c3c96d037_ILProject`. This is a candidate association only, not proof of the bundle's contents or runtime loading.

## Run 49 UnityPy result

UnityPy successfully parsed the bundle and reported two serialized objects:

1. `AssetBundle`
2. `TextAsset` with an empty object name.

The first version of the inspection step did not record the TextAsset script byte length, raw bytes, or hash because its extraction condition required a DLL-like name or an MZ header. The report therefore cannot establish whether the TextAsset contains an assembly, compressed data, metadata, or an unrelated payload.

**Conclusion: the bundle is structurally parseable, but its embedded payload identity remains unresolved.** It is incorrect to report either that the ILProject DLL was found or that it is absent.

## Current APK IL2CPP protocol scan

The refreshed protocol schema extraction completed. It still did not find exact declarations for:

- `CSCharacterQuery`
- `SCCharacterQuery`
- `CSCharacterCreate`
- `SCCharacterCreate`
- `CSCharacterLogin`
- `SCCharacterLogin`

This is a scoped metadata scan result, not proof that these messages do not exist in the APK. They may be represented under other names, loaded from a separate runtime payload, or absent from the extracted metadata set.

The current native IL2CPP scan does identify the game's `GOEGame.TcpClient`, `GOEGame.NetMod`, `GOEGame.Message.MessageBase`, and `MsgParser` infrastructure. The platform SDK's `WMOnePlugin.LoginCallback` and `GetRoleInfoListCallback` are AndroidJavaProxy callbacks; they must not be conflated with the game's TCP protobuf role messages.

## Additional native transport evidence

- `GOEGame.TcpClient.InitAllMsgType` at RVA `0xfaaa9c` iterates a supplied `FieldInfo[]` and uses indirect virtual calls to inspect/register fields. The source and contents of that array remain unresolved.
- `GOEGame.TcpClient.PushPackage` at RVA `0xfaed1c` accepts an explicit integer message ID and message object, then passes them into a downstream package/queue helper. This is consistent with message IDs being supplied at the packaging layer; it does not reveal the individual message IDs.
- The previous two-instruction zero-return stub for `GOEGame.Message.MessageBase.get_MessageID` must not be interpreted as every concrete message having ID zero.
- The transport framing evidence remains consistent with the already documented 8-byte big-endian header and protobuf payload.

## Inspection step corrected

Workflow commit `f95aa72e78732030c9ea416d6d1f6fb8d4fd6fa3` updates the UnityPy step to record each TextAsset's byte length, first bytes, SHA-256, protocol marker hits, and save non-empty TextAsset bytes to the ephemeral runner workspace for subsequent static inspection. No embedded code is executed.

The corrected inspection result must be reviewed before making any claim about the ILProject payload. If the TextAsset is compressed or wrapped, the next step is format identification and safe static decoding, not execution.

## Server and test status

No server protocol IDs or handlers were changed by this analysis. No new APK was built. No device login, server selection, role creation, or in-game entry was verified.
