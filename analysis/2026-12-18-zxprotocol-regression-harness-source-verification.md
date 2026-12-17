# ZxProtocol regression harness source verification

Date: 2026-12-18
Branch: zx-android-server-standalone

## Follow-up source correction

A source-level review found that both `Google.ProtocolBuffers` and `GOEGame.Message` define an `IMessage` name. The test helper now explicitly accepts `GOEGame.Message.IMessage`, avoiding an ambiguous type reference. Unused imports were removed.

## Current bundles

- Test-only archive: `ZxProtocol-cache-regression-tests.zip`
- Test archive SHA-256: `2e7a56bb434c50c047e927a0f867decd4b674a9bbfab14894b902ea65b70d78e`
- Combined clean source + tests: `ZxProtocol-cache-fix-with-tests.zip`
- Combined archive SHA-256: `f73236822b5f718d0ceda34cec93760f59478db7e5d342d59ef720fc9b1fbd86`

The combined archive preserves the source-only protocol project layout and the test project's sibling ProjectReference. Extract it and run:
```sh
dotnet run --project zxproto-tests/ZxProtocol.CacheTests.csproj -c Release
```

## Current test scope

- DVector3 default, X-only, XYZ serialized sizes and emitted-size equality.
- DVector2 cache invalidation after a prior size read.
- CSCharacterQuery empty payload and message ID 30201.
- CSCharacterLogin required-field rejection, message ID 30207, and exact Id=300 payload bytes `08 AC 02`.
- CSStartMove nested DVector3 length prefix and total serialized size.

## Validation boundary

The helper type ambiguity was corrected by source inspection. The .NET project has still not been compiled or executed because no `dotnet`, `csc`, or `mcs` executable is installed in this environment. The golden bytes are independently calculated from the current message declaration and protobuf wire rules, not captured from the game client. AOT-reconstructed field tags still require client/native trace comparison.
