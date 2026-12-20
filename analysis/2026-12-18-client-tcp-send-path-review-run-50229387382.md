# Original client TCP send-path evidence review

Date: 2026-12-18
Source: original Android client ARM64 IL2CPP disassembly, workflow Run 26 (50229387382).
Branch: `server-0.5.17-protocol-repair`

## Run result

Run 26 completed successfully. APK acquisition, DEX decompilation, IL2CPP dump, protocol-schema extraction, targeted disassembly, and TCP/Protobuf helper indexing all completed. Private artifact upload was skipped by workflow configuration; generated analysis files were committed to the branch.

## Send-path observations

### `GOEGame.TcpClient.Send` at RVA `0x0fad044`

The disassembly shows the following sequence in the normal send branch:

1. Obtain a send buffer through an internal helper.
2. Read the serialized message/buffer metadata, including a 32-bit size-like value from the serialized object.
3. Copy message bytes into the send buffer beginning at offset 8. The copy call is passed source buffer, destination buffer, offset 8, and a length derived from the serialized buffer size minus 8.
4. Obtain the message ID through a virtual/interface call.
5. Call `setBufferInt` once with the send buffer, a 32-bit value, and offset 0.
6. Call `setBufferInt` again with the send buffer, the message ID value, and offset 4.
7. Pass the completed buffer and its send range to `BeginWrite`.

The first value written at offset 0 is held in register `w23` at the call site; the message ID is held in `w24`. The disassembly supports interpreting the first value as the frame-length field, but the exact upstream computation of `w23` should be followed through its helper before treating the length convention as fully proven. The payload copy at offset 8 and the message ID write at offset 4 strongly corroborate the receive-side frame layout.

### `GOEGame.TcpClient.WriteBuffer` at RVA `0x0face18`

This routine obtains a byte buffer and invokes the message's serialization implementation through an interface/virtual dispatch path. It therefore belongs to the Protobuf message serialization stage; it is not itself the final socket write.

### `GOEGame.TcpClient.PushPackage` at RVA `0x0faed1c`

The method receives an integer message ID and a message object, builds a small stack argument structure, and forwards it to a queue/package-related helper associated with the client's send path. This supports the call-chain interpretation that message ID and message object are queued before serialization/transmission. The downstream helper has not yet been fully identified.

### `GOEGame.TcpClient.BeginWrite` at RVA `0x0fad540`

The first instruction is an unconditional branch to `0x969060`; the displayed address is therefore a thunk, not the full implementation. The surrounding Send call passes the prepared byte buffer and range to this method. The actual asynchronous write implementation still needs a dedicated disassembly window at the branch target.

## Current framing conclusion

Combining this send-path evidence with the earlier receive-path analysis:

- Bytes 0..3: 32-bit big-endian frame-length field.
- Bytes 4..7: 32-bit big-endian message ID.
- Bytes 8 onward: serialized message payload.
- The send routine copies payload at offset 8 and writes the message ID at offset 4.
- The receive routine interprets the first field as total frame length and consumes `frameLength - 8` payload bytes.

This makes the client's outbound frame layout consistent with the server's existing 8-byte header and big-endian field encoding. The exact total-length calculation should still be confirmed by tracing the `w23` producer/helper; do not change the server based on an unverified alternate length convention.

## Protocol/schema findings and limits

The generated message inventory contains 18 `GOEGame.Message` types, 193 message methods, and 118 network/parser infrastructure methods. The searched current dump/index still does not expose the expected names `CSCharacterQuery`, `SCCharacterQuery`, `CSCharacterCreate`, `SCCharacterCreate`, `CSCharacterLogin`, `SCCharacterLogin`, `DHuman`, or `DCharacter`.

This is not proof those messages are absent from the APK. They may be in a hot-update assembly, dynamically registered through another path, or use different names/namespaces. Legacy ILProject IDs and fields must not be attributed to this APK without direct evidence.

## Next reverse-engineering targets

1. Trace the producer of `w23` in `Send` and the helper that returns the serialized buffer length.
2. Follow `BeginWrite`'s branch target at `0x969060` to confirm exact buffer range and asynchronous socket write behavior.
3. Follow the helper called by `PushPackage` to understand queue ordering and whether the message ID is retained separately.
4. Expand registration and metadata searches for character/login message classes, including hot-update or dynamically loaded assemblies.
5. Keep server protocol changes on hold until the frame-length calculation and current-APK role schemas are proven.
