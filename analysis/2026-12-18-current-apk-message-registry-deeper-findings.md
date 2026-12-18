# Current APK message registry and parser: deeper ARM64 findings

Date: 2026-12-18
Branch: `server-0.5.17-protocol-repair`
Source: `analysis/client-il2cpp-network-helper-disassembly.txt` (run 50313991626, successful)

## New evidence from complete registration routine window

`GOEGame.TcpClient$$InitAllMsgType` at RVA `0xFAAA9C` accepts a reflected `FieldInfo[]` and an ignore-output-type list.

The visible loop shows:

1. It reads the FieldInfo array length and iterates each entry.
2. It calls through the FieldInfo object's vtable (indirect `blr x9`) to obtain reflected metadata/value information.
3. It compares the reflected field type against a runtime type object.
4. It reads the TcpClient member at offset `+0x10`, which is registry-like storage.
5. It calls an internal helper with the reflected field's integer value and metadata.
6. For accepted entries, it obtains another reflected value/type via an indirect vtable call and calls a second internal helper with the integer key and object value.

This is consistent with building an integer-keyed message registry from reflected fields. The precise helper semantics and exact registry class remain to be symbolically resolved; the disassembly window ends immediately after the second helper call, so no claim is made about later cleanup/return logic.

## New evidence from receive parser

`GOEGame.Message.MsgParser$$Parse` metadata entry at `0x12BF13C` is a tiny zero-return stub; the substantive body begins at `0x12BF144`.

The substantive body:

- retains the incoming `msgid` in a callee-saved register;
- initializes an output slot;
- obtains a global/static object and follows fields to a registry-like object;
- calls an internal helper at `0x229C100`, passing the incoming integer message ID and the output slot;
- checks the helper's boolean result, the coded input stream, and the returned object;
- checks a field at offset `+0x18` on the returned object before proceeding.

The currently extracted body stops at `0x12BF2B8`, before the final class instantiation/parse path and epilogue. The helper at `0x229C100` is therefore a strong candidate for registry lookup by message ID, but that semantic label is not yet independently confirmed from its own method metadata.

## Receive loop confirmation

`TcpClient.DealMessage` at `0xFAC978` extracts the frame's message ID and coded-input object, then calls the substantive parser body at `0x12BF144`. This directly confirms that the parser is fed the received frame message ID.

## Send-side confirmation

- `TcpClient.PushPackage` at `0xFAED1C` takes an explicit `int32 msgid` and object.
- `TcpClient.WriteBuffer` at `0xFACE18` invokes an interface/vtable method on the message object to serialize it, then passes the serialized object/buffer and its length into the send helper.

This supports a split design: outbound code supplies an integer message ID explicitly, while inbound code resolves the ID through a registry before parsing.

## What remains unknown

- Exact reflected FieldInfo[] producer/caller for `InitAllMsgType`.
- Exact key/value shape and runtime type of the registry object.
- The concrete helper identity at `0x229C100` and the final parser path beyond `0x12BF2B8`.
- Concrete current-APK login/character message IDs and schemas.
- Whether a separately loaded assembly/catalog supplies message types not present in the main IL2CPP type dump.

## Consequence for server work

Do not yet change protobuf message IDs or message schemas based on legacy C# source. The current APK evidence confirms message-ID-driven dispatch and a reflection-built registry pattern, but it does not yet reveal the concrete login/role IDs. Next priority is symbolically identifying the internal helpers and finding the registration caller/FieldInfo[] source.
