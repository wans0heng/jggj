# Client message-base and generated-message type distinction follow-up

Date: 2026-12-18
Repository: `wans0heng/jggj`
Branch: `server-0.5.17-protocol-repair`

## Evidence reviewed

- `analysis/client-protocol-message-schemas.txt`
- `analysis/client-login-server-flow-disassembly.txt`
- Prior static reports on reflection registration and TCP construction.

This is static analysis of the original ARM64 IL2CPP client. It is not runtime tracing or a device login test.

## Findings

### 1. Two message abstractions must not be conflated

The extracted declarations distinguish:

- `GOEGame.Message.MessageBase` (TypeDefIndex 10754): an abstract game-owned base class. Its virtual `get_MessageID()` is at RVA `0x10D6B0C`, Slot 7. It also declares abstract `WriteTo`, `MergeFrom`, and `Reset`.
- `GOEGame.Message.IMessage` (TypeDefIndex 10755): a separate game-owned interface declaring `WriteTo`, `MergeFrom`, and `Reset`.
- `Google.ProtocolBuffers.IMessageBase` (TypeDefIndex 8335): a library abstraction with its own virtual `MessageID` getter at RVA `0x17E20D4`.

The identical/similar names do not establish inheritance or identical runtime behavior. The previously observed short stub at the game-owned getter must not be generalized to all message implementations.

### 2. Some extracted GOEGame.Message classes are data messages, not TCP request/response messages

The schema extraction includes generated-style types such as `DVector2` (TypeDefIndex 10742) and `DVector3`, which implement `GOEGame.Message.IMessage` and expose protobuf serialization methods. Their presence in the `GOEGame.Message` namespace alone does not make them login, role, or transport messages.

The currently extracted focused type set also includes data/value types such as `DExterior`, `DExteriorColor`, `DMonthCard`, and `DWearShowPriority`. No verified character query/create/login request/response type or numeric ID was recovered from this focused set.

### 3. The schema output is not a complete message inventory

The focused extraction contains 18 message-related types and 193 methods, but its current search does not locate exact names such as `CSCharacterQuery`, `SCCharacterQuery`, `CSCharacterCreate`, `SCCharacterCreate`, `CSCharacterLogin`, or `SCCharacterLogin`.

This is a limitation of the current extraction/search scope, not proof that the original client contains no equivalent message classes. They may be generated under other names/namespaces, referenced through metadata/vtables, or supplied by another runtime asset path.

### 4. Registration and numeric ID source remain unresolved

`GOEGame.TcpClient.InitAllMsgType(FieldInfo[], List<string>)` still demonstrates a reflection-driven loop over supplied fields. The source of that array and the concrete field contents are not yet identified.

`PushPackage(int msgid, object msg)` accepts the message ID separately from the serialized object. No evidence in this review establishes the numeric ID values or the exact mapping used by login/role traffic.

## Server implementation decision

No server-side protocol change is justified. Keep the currently verified TCP frame format and do not add guessed login/role message IDs or payload schemas.

## Next analysis targets

1. Enumerate all concrete classes implementing `GOEGame.Message.IMessage` and all subclasses of `GOEGame.Message.MessageBase` from the full metadata type table, not just the focused type-name scan.
2. Compare interface/vtable slots and method pointers to identify implementations of `MessageID`, `WriteTo`, and `MergeFrom`.
3. Trace the metadata/static-field references that build the `FieldInfo[]` passed to `InitAllMsgType`.
4. Trace the integer argument into `PushPackage` and the dispatch map used by `MsgParser.Parse`.
5. Only after those steps, map concrete login/role requests and responses to server handlers.

## Status

- Message abstraction distinctions: confirmed from extracted declarations.
- Concrete login/role message classes and IDs: not recovered.
- Reflection registry source and contents: unresolved.
- Server code changed: no.
- APK rebuilt or device-tested: no.
