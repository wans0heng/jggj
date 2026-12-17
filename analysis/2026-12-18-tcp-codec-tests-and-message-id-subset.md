# TCP codec tests and confirmed message ID subset

Date: 2026-12-18

## Automated tests

Added `tests/TcpFrameCodec.Tests`, a plain .NET 10 console test project that links the production codec source directly. It covers:

- Exact big-endian header bytes and empty payload.
- Message ID and payload round-trip.
- Incomplete header/body behavior.
- Coalesced TCP frames and consumed-byte boundaries.
- Invalid minimum/maximum lengths.
- Exact maximum legal frame and one-byte oversized payload.

The Android build workflow now runs this test project immediately after .NET setup, before Android workload installation and APK publishing.

## Confirmed message IDs

Added `Protocol/KnownMessageIds.cs` with only IDs explicitly documented in `analysis/2026-12-17-login-server-selection-protocol.md`:

- Login: 30101–30106 (known named messages).
- Character: 30201–30210 (known named messages) and 30216 (kick).

This is deliberately labelled a verified subset. It is not the complete runtime registry built by `TcpClient.InitAllMsgType`; the full reflected field list and all registrations remain to be extracted from the original client.

## Remaining integration

No generated Protobuf message classes have been imported. No socket listener, login handler, authentication, or game session has been implemented. The next protocol task is to recover the original message definitions/runtime and verify the precise generated serialization behavior, then add a registry that maps IDs to those actual types.
