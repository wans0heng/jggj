# Current client ARM64 protocol-disassembly review — Run 50228066214

Date: 2026-12-18
Branch: server-0.5.17-protocol-repair
Workflow run: https://github.com/wans0heng/jggj/actions/runs/50228066214

## Run result

Run 21 completed successfully. The disassembly report now records:
- Method records scanned: 170,753
- Target matches: 7
- The output contains real AArch64 instructions from `work/libil2cpp.so`, rather than the earlier empty “no exact target methods found” report.

Primary output:
- `analysis/client-il2cpp-targeted-disassembly.txt`
- `analysis/client-protocol-message-schemas.txt`
- `analysis/client-jadx-relevant.txt`

## Confirmed native method targets

| Method | RVA | Signature summary |
|---|---:|---|
| `GOEGame.TcpClient$$InitAllMsgType` | `0x0faaa9c` | instance + FieldInfo[] + ignored output type list |
| `GOEGame.Message.MsgParser$$Parse` | `0x12bf13c` | int32 message ID + coded input stream -> MessageBase |
| `GOEGame.TcpClient$$WriteBuffer` | `0x0face18` | IMessage -> byte[] |
| `GOEGame.TcpClient$$ReceivePayload` | `0x0fae51c` | byte[] + length |
| `GOEGame.TcpClient$$DealMessage` | `0x0fac978` | instance message receive/dispatch loop |
| `GOEGame.Message.MessageBase$$get_MessageID` | `0x10d6b0c` | uint32 getter |
| `GOEGame.NetMod$$Connect` | `0x12ce18c` | IP string + port |

## What the machine code establishes

### 1. Message type registration is reflection-driven

`InitAllMsgType` receives a `System.Reflection.FieldInfo[]` and iterates its entries. For each field it obtains a value through an indirect call, compares type metadata, reads a 32-bit value from the candidate object, and calls a registration/helper routine with that value and type/object references. It also receives a list of ignored output type names.

This is strong evidence that the current client builds its message registry by reflecting over static fields/type metadata, rather than relying only on a simple hard-coded list visible in the extracted method-name index.

Caveat: the helper targets are not yet symbolically resolved, so the exact dictionary layout and whether every reflected field is a message class still need confirmation.

### 2. Receive dispatch extracts a message ID and calls MsgParser.Parse

In `DealMessage`, the native code iterates buffered receive data. It calls a helper to obtain a 32-bit value and an associated input-stream/object reference, then directly calls the parser body at `0x12bf144` with that integer and stream. It increments a loop counter and continues through the available buffered messages.

This links the receive path to `MsgParser.Parse(msgid, codedInput)` and confirms that parsing is selected by a 32-bit message ID.

Caveat: the framing helper and exact byte offsets still need to be resolved against `ReceivePayload` and the stream helper implementations. Do not infer packet header length or endian convention from this excerpt alone.

### 3. Parser performs a registry lookup before decoding

The `MsgParser.Parse` body uses the incoming message ID in a lookup/helper call, checks the lookup result and stream, and returns null on failure paths. The later path uses the resolved object/type metadata and coded input stream to construct/parse the message.

This is consistent with a message-ID-to-message-type registry populated by `InitAllMsgType`. It is not yet enough to reconstruct the complete registry or each message schema.

### 4. Send path serializes IMessage before writing

`WriteBuffer` first obtains a byte-array/buffer object from the message, then invokes serialization-related helpers and performs type/metadata-dependent dispatch before returning a byte array. This confirms an IMessage serialization pipeline, but the complete frame composition (length prefix, message ID placement, and byte order) still requires tracing its callees and the buffer write helpers.

### 5. Message ID getter needs a follow-up before assigning semantics

The disassembly output for `MessageBase.get_MessageID` begins with a short zero-return sequence followed by additional code. This may reflect an IL2CPP thunk/entry layout or a special generated wrapper. Do not interpret the initial stub as proof that all message IDs are zero. Follow direct call sites and the actual method pointer mapping before drawing a value-level conclusion.

## What remains unproven

The current extraction still does not identify exact current-build message class declarations for:
- `CSCharacterQuery` / `SCCharacterQuery`
- `CSCharacterCreate` / `SCCharacterCreate`
- `CSCharacterLogin` / `SCCharacterLogin`
- `SCInitRoleDetailData`
- `DHuman` / `DCharacter`

The `SCInitRoleBaseData` string hit remains an application callback name, not proof of a generated protobuf message class.

The JADX output primarily exposes the LongTu/Laohu Android SDK login callback bridge. It does not reveal the Unity IL2CPP game protocol flow.

Older ILProject role message IDs and field layouts must not be attributed to this current APK until independently matched.

## Next analysis tasks

1. Trace the indirect helper calls inside `InitAllMsgType` and identify the actual static FieldInfo[] source and registry insertion routine.
2. Trace `MsgParser.Parse` lookup helper and recover the mapping from numeric message IDs to concrete message TypeInfo.
3. Trace `ReceivePayload` and its buffer helpers to establish exact frame boundaries and byte order.
4. Trace `WriteBuffer` and the integer/length write helpers to establish the send-side framing convention.
5. Search the complete metadata for the static fields passed to `InitAllMsgType`, then map their referenced TypeInfo entries to concrete protobuf classes.
6. Only after the current APK's message registry is recovered should the server's role-message IDs and payload schemas be compared or changed.

## Bottom line

Run 21 is the first successful targeted native disassembly pass. It establishes the current APK's reflection-driven message registration, 32-bit message-ID parsing, receive dispatch loop, and IMessage serialization path. It does not yet recover the role-message IDs or payload schemas, and it does not establish the client's exact HTTP/TCP login-to-role call order.
