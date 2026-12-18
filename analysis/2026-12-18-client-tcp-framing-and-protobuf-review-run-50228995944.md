# Client TCP framing and protobuf evidence review — Run 24

Date: 2026-12-18
Source: original client APK, arm64-v8a `libil2cpp.so`, Il2CppDumper metadata and GNU AArch64 objdump.
Workflow: [Run 24](https://github.com/wans0heng/jggj/actions/runs/50228995944)

## Analysis output

- Scanned 170,753 Il2CppDumper method records.
- Indexed 251 TCP / parser / Protobuf helper methods.
- Disassembled 134 selected methods.
- Generated message namespace inventory: 18 types, 193 message methods; 118 network/parser infrastructure methods.
- The generated message namespace inventory currently contains shared data types and parser infrastructure, but no `CSCharacterQuery`, `SCCharacterQuery`, `CSCharacterCreate`, `SCCharacterCreate`, `CSCharacterLogin`, `SCCharacterLogin`, `DHuman`, or `DCharacter` declarations. This is a limitation of what this dump/index found, not proof that these messages do not exist elsewhere (for example, a hot-update assembly or a different generated namespace).

## Confirmed TCP receive-header structure

The current APK's `GOEGame.TcpClient$$ReceivePayload` entry at RVA `0x0fae51c` is a short branch thunk into the implementation at `0x09690c0`, which in turn branches to the main implementation at `0x0fae52c`.

In the main implementation:

1. The receive path checks that at least 8 bytes are available before trying to parse a header.
2. It invokes `getBufferInt` twice: first at the current read offset, then at that offset plus 4.
3. The first 32-bit value is validated as a frame length: it must be greater than 7 and no greater than `0x40000`.
4. The second 32-bit value is retained separately and used as the message ID for dispatch.
5. The buffer availability is compared against the declared frame length before the parser continues.

Together with the independently confirmed big-endian implementation of `getBufferInt` / `setBufferInt`, this supports the wire header:

```
offset +0: uint32 big-endian frame length
offset +4: uint32 big-endian message ID
offset +8: message payload
```

The minimum accepted frame length of 8 and the comparison against total buffered bytes strongly indicate that the length counts the 8-byte header as part of the frame. The expanded disassembly added in the next workflow run will inspect the continuation after the initial validation to confirm the exact buffer-consumption and payload-length arithmetic.

## Protobuf byte order is separate from TCP header byte order

The indexed client runtime contains `Google.ProtocolBuffers.CodedInputStream` and `CodedOutputStream` helpers, including `ReadRawVarint32`, `ReadRawLittleEndian32`, `WriteRawVarint32`, and `WriteRawLittleEndian32`.

The `WriteRawVarint32` disassembly at RVA `0x1e01d88` emits successive 7-bit groups and sets the continuation bit on non-final bytes. This is standard Protobuf varint encoding. Do not confuse it with the outer TCP header: TCP length/message ID use the client's big-endian 32-bit buffer helpers, while Protobuf fields follow their own wire-type encodings (including little-endian fixed-width values).

## Send path

- `TcpClient.Send` is a distinct entry point for a `MessageBase` object.
- `WriteBuffer` serializes an `IMessage` through the generated Protobuf `WriteTo` / coded-output path into a byte buffer.
- `PushPackage(msgid, msg)` receives the numeric message ID separately from the message object and passes a package object into the client's send queue.
- This separates Protobuf payload serialization from outer packet assembly/queueing. The current 0x180-byte method windows do not yet expose the complete final header-writing sequence, so exact send-side header construction remains a follow-up item.

## Comparison with the current test server

The server's `GameTcpProtocolServer.kt` currently reads:
- 4-byte big-endian frame length,
- 4-byte big-endian message ID,
- `frameLength - 8` bytes of payload.

Its send path writes a big-endian 32-bit `8 + payload.size` value followed by the big-endian message ID and payload.

This layout is consistent with the client's receive-header checks and the independently verified big-endian integer helpers. It is not yet a complete end-to-end proof of send-side framing; that requires the expanded client send-path disassembly and ultimately a packet capture or successful real-client exchange.

## Remaining gaps

1. Inspect the full `ReceivePayload` continuation to confirm how the receive cursor advances and whether payload length is exactly `frameLength - 8`.
2. Extend `WriteBuffer`, `Send`, `PushPackage`, and `BeginWrite` disassembly to identify where the outer length and message ID are written.
3. Find the generated message classes and registration fields for the login / role lifecycle; the current namespace-only inventory did not find the known character message names.
4. Compare confirmed current-APK schemas against server serializers before changing any IDs or field numbers.
5. Verify with a real client session and captured request/response bytes.

## Important boundary

This is static analysis of the supplied APK. It does not establish that the test server has completed a real client login, server selection, role selection, or scene entry.
