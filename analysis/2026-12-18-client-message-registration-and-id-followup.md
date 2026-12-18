# Client protocol registration and outbound message-ID follow-up

Date: 2026-12-18  
Repository: `wans0heng/jggj`  
Branch: `server-0.5.17-protocol-repair`

## Scope

Follow-up static review of the existing ARM64 IL2CPP disassembly and metadata exports. This is analysis only; no server protocol behavior or APK was changed.

## Findings

### 1. Message type registration is reflection-driven

The client method index and disassembly identify:

- `GOEGame.TcpClient.InitAllMsgType(FieldInfo[] fields, List<string> ignoreOutputType)`, RVA `0xfaaa9c`.
- The method iterates the supplied `FieldInfo[]`, obtains each field's value/type through reflection calls, filters using the supplied ignore list, and adds accepted entries to an internal registry through helper calls.
- This confirms the message registry is populated dynamically from a caller-supplied static field array rather than by a simple sequence of hard-coded message IDs inside `InitAllMsgType`.

The current extracted disassembly does not include the method that constructs and passes this `FieldInfo[]`. Therefore the actual message-class field names and their numeric IDs remain unproven.

### 2. Outbound message IDs are obtained at the message-object layer

The client has:

- `GOEGame.TcpClient.Send(MessageBase msg)`, RVA `0xfad044`.
- `GOEGame.TcpClient.PushPackage(int msgid, object msg)`, RVA `0xfaed1c`.
- `GOEGame.TcpClient.WriteBuffer(IMessage)` and the serialization helpers in the same transport path.
- `GOEGame.Message.IMessageBase` (TypeDefIndex 8335), declaring virtual `uint MessageID { get; }`.
- The protobuf `GOEGame.Message.MessageBase` type family is distinct from unrelated `Mono.Security.Protocol.Ntlm.MessageBase` (TypeDefIndex 1724). Avoid confusing these same-named classes.

The Send disassembly dispatches through the message object's virtual methods and passes an integer message ID into the package-writing layer. This is consistent with the message object's `MessageID` contract, but the reviewed excerpts do not establish the concrete override/value for any specific request class.

### 3. Receive dispatch uses the same dynamic registry

Previously reviewed methods remain consistent with this model:

- `TcpClient.DealMessage` extracts the frame's message ID and payload, then calls `GOEGame.Message.MsgParser.Parse`.
- `MsgParser.Parse` resolves the ID through the registered message-type mapping before protobuf parsing.
- The exact registration caller and concrete ID-to-type pairs are still missing from the current exported evidence.

### 4. Login/role protocol IDs remain unresolved

The metadata and method-name scan still does not provide verified concrete declarations for:

- `CSCharacterQuery` / `SCCharacterQuery`
- `CSCharacterCreate` / `SCCharacterCreate`
- `CSCharacterLogin` / `SCCharacterLogin`

Server-side candidate IDs previously used for implementation must not be treated as client-confirmed IDs. No client-side evidence currently validates those IDs or payload schemas.

## What is needed next

1. Identify the caller of `InitAllMsgType` and trace the static `FieldInfo[]` initializer.
2. Extract all concrete message classes implementing/overriding `MessageID`, including their constant values or constructor-supplied IDs.
3. Correlate those IDs with the message-type registry and `MsgParser.Parse`.
4. Only then map login, role-query, role-create, and role-login messages to server handlers.

## Impact on server readiness

This review strengthens the understanding of the client's dynamic message-registration architecture, but does not yet provide enough evidence to safely change the server's role protocol. The server can be considered structurally prepared for the previously documented frame format, but client-compatible login/role message IDs and schemas are not yet verified. No real-device login, server selection, role creation, or game-entry test is claimed.
