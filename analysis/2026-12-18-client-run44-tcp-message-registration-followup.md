# Run44 follow-up: TCP message registration mechanics

- Source run: 50298291084
- Branch: `server-0.5.17-protocol-repair`
- Prior Run44 review: `analysis/2026-12-18-client-run44-reflection-and-endpoint-review.md`

## Additional verified static evidence

### 1. The registration routine receives a caller-supplied FieldInfo array

The native method index identifies:

- `GOEGame.TcpClient.InitAllMsgType(TcpClient, FieldInfo[] fields, List<string> ignoreOutputType)`
- RVA: `0xfaaa9c`

The ARM64 body iterates the supplied array using its length at array offset +24 and loads each element from the array's element storage. For each non-null entry, it performs reflection-related virtual calls, compares a returned runtime type pointer against a cached type pointer, obtains a value from the field, and passes the resulting object/value into subsequent registration logic.

This confirms registration is driven by a concrete FieldInfo array supplied by the caller. The array contents and caller have not yet been recovered, so this does not identify the registered message classes or IDs.

### 2. Receive dispatch uses the parser with the frame message ID

The `TcpClient.DealMessage` disassembly at RVA `0xfac978` reads a message ID and payload from the receive buffer, then calls `GOEGame.Message.MsgParser.Parse` at RVA `0x12bf144` with the ID and payload. This supports the existing framing analysis: the message ID selects the parser entry, while the payload is parsed by the registered message type.

### 3. Send path exposes a separate ID source

The method index identifies:

- `TcpClient.Send(MessageBase)` RVA `0xfad044`
- `TcpClient.PushPackage(int msgid, object msg)` RVA `0xfaed1c`
- `TcpClient.WriteBuffer(IMessage)`

The Send method obtains message metadata and constructs the outbound frame; PushPackage accepts an explicit integer message ID plus an object. This suggests the outbound ID is passed through a package-building layer rather than inferred from the protobuf class name alone. Exact call-site mapping from each message class to its numeric ID still needs to be recovered.

### 4. Message base class is not enough to enumerate protocol IDs

The extracted declaration for `GOEGame.Message.MessageBase` (TypeDefIndex 10754) exposes a virtual `MessageID` property and protobuf serialization methods. Its getter RVA is `0x10d6b0c`. The existence of this base property does not reveal the concrete IDs of derived messages. Previous short-stub observations must not be interpreted as evidence that every message ID is zero.

## Next steps

1. Locate all native callers of `TcpClient.InitAllMsgType` and identify the concrete static `FieldInfo[]` initializer.
2. Recover the fields included in that array, their declaring classes, and their runtime values.
3. Trace the concrete `MessageID` getter implementations or registration mapping to obtain verified numeric IDs.
4. Correlate those IDs with the client send call sites and server response dispatch.
5. Continue endpoint tracing from selected `ServerData` into `NetMod.Connect`; endpoint JSON keys remain unconfirmed.

## Limits

This is static analysis of the original APK's IL2CPP native code and extracted metadata. It does not prove the runtime values of a dynamically populated array, and it does not constitute a device login or in-game test. No server protocol handlers or gateway response schemas were changed.
