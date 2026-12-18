# Outbound frame length confirmation — Run 27 follow-up

Date: 2026-12-18
Source: original client ARM64 IL2CPP disassembly from Run 27 (50230060539).

## Conclusion

The outbound Send path uses the first 32-bit header field as the total frame length, and passes the same value as the end offset for the asynchronous socket write. This closes the prior uncertainty about whether the field was payload-only.

## Evidence chain

1. `GOEGame.TcpClient$$Send` at `0x0fad044` builds a buffer view whose payload begins at offset 8. The payload copy length is the serialized byte-array length minus 8.
2. The Send routine obtains `w23` from the send-buffer view helper at `0x1e00914`.
3. It writes `w23` to buffer offset 0 and the message ID `w24` to offset 4 via `setBufferInt`.
4. It calls `BeginWrite(this, buffer, 0, w23)`.
5. `BeginWrite` entry `0x0fad540` is a thunk to `0x969060`, which branches to the body at `0x0fad550`.
6. The body retains the supplied end argument in `w21`. The final asynchronous stream write dispatch at `0x0fad770` passes start offset 0 and `w21` as the write end/count argument to the stream's BeginWrite implementation.
7. Therefore the number of bytes submitted for the socket write is the same `w23` value stored in the frame-length field. The first field is the total outbound frame length, not just the Protobuf payload length.

## Frame layout now confirmed in both directions

- Offset 0: 4-byte big-endian total frame length, including the 8-byte header.
- Offset 4: 4-byte big-endian message ID.
- Offset 8: Protobuf payload.
- Outbound payload is copied at offset 8; outbound write range ends at the total frame length stored at offset 0.
- Inbound parser reads the same total-length field, waits for that many bytes, consumes 8 header bytes, then parses `frameLength - 8` payload bytes.

The sender also checks `w23 + 8` against `0x40000` before proceeding. This is a separate conservative/capacity guard; it does not change the fact that the header value and socket write end are both `w23`.

## Server impact

The existing server receive framing (4-byte big-endian total length, 4-byte big-endian message ID, payload after byte 8) matches the original client. No server framing change is needed based on this evidence.

## Remaining unknowns

- The exact purpose of the extra `+8` in the sender's maximum-size guard.
- Complete semantic naming of the buffer-view helper's object fields.
- Current APK character query/create/login message IDs and schemas. The current extracted namespace inventory still does not expose the expected role protocol type names.
