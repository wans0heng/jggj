# Current APK message-layer findings (2026-12-18)

Source branch: `server-0.5.17-protocol-repair`
Source artifacts:
- `analysis/client-message-hierarchy.txt`
- `analysis/client-protocol-message-schemas.txt`
- `analysis/client-il2cpp-network-helper-index.txt`
- `analysis/client-il2cpp-network-helper-disassembly.txt`
- `analysis/client-message-registration-xrefs.txt`

## Confirmed metadata findings

The current ARM64 APK IL2CPP dump contains the namespace `GOEGame.Message` and these message-related declarations:
- Data/value messages: `DVector2`, `DVector3`, `DIntKeyIntValue`, `DIntKeyLongValue`, `DLongKeyIntValue`, `DIntKeyFloatValue`, `DIntKeyStringValue`, `DLongKeyLongValue`, `DWearShowPriority`, `DExterior`, `DExteriorColor`, `DMonthCard`.
- Framework types: `MessageBase`, `IMessage`, `MsgDef`, `MsgParser`.

The current dump did **not** contain concrete declarations named `CSLogin`, `SCLogin`, `CSCharacterQuery`, `SCCharacterQuery`, `CSCharacterLogin`, `SCCharacterLogin`, `SCInitRoleBaseData`, or `SCInitRoleDetailData`. The `SCInitRoleBaseData` string appears as a callback/event name in application code, not as proof of a protobuf message class.

The `MsgDef` declaration has no fields in the generated dump. `MsgParser` exposes `Parse(int msgid, ICodedInputStream ci)`. `MessageBase.get_MessageID` at RVA `0x10d6b0c` is a two-instruction zero-return stub. This does not establish that all runtime message IDs are zero: the parser has a separate body beginning at RVA `0x12bf144`, and registration may be populated by runtime reflection/metadata paths.

## Native networking evidence

- `TcpClient.InitAllMsgType`: RVA `0xfaaa9c`; accepts a `FieldInfo[]` and an ignore-type list, consistent with reflection-driven message registration.
- `MsgParser.Parse`: metadata RVA `0x12bf13c`; the first two instructions at that address return null, while a substantive body begins at `0x12bf144`. The initial stub must not be mistaken for the full parser.
- `TcpClient.DealMessage`: RVA `0xfac978`.
- `TcpClient.PushPackage`: RVA `0xfaed1c`; receives an explicit integer message ID and an object.
- `TcpClient.WriteBuffer`: RVA `0xface18`; accepts `IMessage` and builds the outgoing byte buffer.
- Direct BL-reference scan reported zero direct callers for the target methods. This is not proof of non-use; virtual dispatch, delegates, reflection, metadata registration, and indirect function-pointer calls remain possible.

## Implication for server implementation

Do not promote legacy C# message IDs (30101/30102, 30201/30202, 30207/30208, etc.) to current-APK protocol facts. The present APK dump has not yet tied those IDs or schemas to the concrete network messages used at runtime. Keep the server's login/role protocol changes evidence-gated.

The next analysis must inspect the complete `MsgParser.Parse` body, the complete `InitAllMsgType` body, and the origin of the `FieldInfo[]` passed into registration. It should also check whether message definitions are in Unity AssetBundles or other runtime-loaded payloads rather than the main IL2CPP type dump.

## Current task state

Workflow run `50313508964` completed successfully and committed the network helper index, disassembly, login/server-flow disassembly, protocol schema extraction, and message hierarchy reports. The follow-up workflow now extends the disassembly windows for `MsgParser.Parse`, `InitAllMsgType`, `DealMessage`, `WriteBuffer`, and `PushPackage`, and corrects the hierarchy implementer count logic.
