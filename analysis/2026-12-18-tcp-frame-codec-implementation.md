# Confirmed TCP frame codec implementation

Date: 2026-12-18
Branch: zx-android-server-standalone

## Source evidence

The original ARM64 client send/receive analysis confirms the following frame format:

| Offset | Size | Meaning |
|---:|---:|---|
| 0 | 4 | Total frame length, unsigned 32-bit big-endian, including the 8-byte header |
| 4 | 4 | Message ID, unsigned 32-bit big-endian |
| 8 | remaining | Protobuf payload |

The client receive path accepts frame lengths from 8 through 262144 bytes. The send path serializes the message body using `MessageBase.WriteTo`, obtains `MessageBase.MessageID`, then writes the total frame length and ID.

Primary evidence: `analysis/arm64-tcp-send-frame-confirmed.md` and `analysis/arm64-client-protocol-symbols-and-tcp-dispatch.md`.

## Implementation added

`zx-android-server-app/Protocol/TcpFrameCodec.cs` now provides:

- `Encode(messageId, payload)`: writes the total frame length and message ID in big-endian order, followed by the payload.
- `TryDecode(buffer, ...)`: returns false for an incomplete header/frame, throws for invalid lengths, and reports the exact consumed byte count so a caller can process coalesced TCP frames.
- Strict frame bounds: 8..262144 bytes.

## Explicit limits

This is only the transport frame envelope. It does not implement protobuf serialization, the message-ID registry, login handlers, authentication, database access, or socket accept/read loops. The codec must be covered by automated boundary/round-trip tests and integrated with the original imported `ZxProtocol` message models before it is considered a functioning game protocol server.

No protocol success responses are fabricated.
