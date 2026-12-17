# ZxProtocol cache regression test harness prepared

Date: 2026-12-18
Branch: zx-android-server-standalone

## Test project

A package-free .NET 8 console test harness has been authored and packaged separately:

- Archive: `ZxProtocol-cache-regression-tests.zip`
- SHA-256: `f12f84c0eb33699fa1626060005973de55168210da3acc16839310ea9c3ee0bc`
- Project: `zxproto-tests/ZxProtocol.CacheTests.csproj`
- References sibling `../ZxProtocol/ZxProtocol.csproj`
- No NuGet test framework or external package dependency.

## Test cases authored

1. `default(DVector3)` serialized size is zero.
2. DVector3 with X only is 5 bytes.
3. DVector3 with X/Y/Z is 15 bytes.
4. DVector3 emitted byte count equals SerializedSize.
5. DVector2 default size is zero.
6. DVector2 X setter produces 5 bytes; after reading size, setting Y invalidates cache and produces 10 bytes.
7. DVector2 emitted byte count equals SerializedSize.
8. CSCharacterLogin rejects serialization with required Id unset.
9. CSCharacterLogin message ID is 30207 and emitted byte count matches SerializedSize after Id is set.
10. CSStartMove nested DVector3 field length prefix equals actual DVector3 payload length, and the complete message length matches SerializedSize.

Run with .NET 8 SDK:
```sh
dotnet run --project zxproto-tests/ZxProtocol.CacheTests.csproj -c Release
```

## Validation boundary

- Test source and project files were authored and packaged.
- The harness has not been compiled or executed because this environment has no dotnet executable/SDK.
- This is not a claim of passing tests.
- The test project archive is separate from the source-only protocol archive; it must be placed beside the extracted `ZxProtocol` directory to run without editing its ProjectReference.

## Next gate

Execute the harness in a .NET 8-capable runner, fix any compile/runtime failures, then expand tests to SCLogin, CSLogin, character query/create nested data, DMotion repeated vectors and DStage positions. After tests pass, import the patched ZxProtocol source tree and test project into the integration branch.
