# ZxProtocol golden-byte follow-up

Date: 2026-12-18
Branch: zx-android-server-standalone

## Additional independent wire assertions prepared

The cache regression harness has been expanded with source-grounded checks:

- Empty `CSCharacterQuery` emits an empty protobuf payload and reports message ID 30201.
- `CSCharacterLogin.Id = 300` emits the exact payload bytes `08 AC 02` (field 1, varint 300), reports message ID 30207, and has matching SerializedSize.
- The test compares exact bytes rather than only comparing output length with the same implementation's size calculator.

These are expected bytes derived from the checked-in message declaration and protobuf wire encoding; they are not captured client traffic and do not validate reconstructed AOT field tags against the native client.

## Test status

Still source-authored only. No .NET 8 SDK is available in the authoring environment, so compilation/execution remains pending.
