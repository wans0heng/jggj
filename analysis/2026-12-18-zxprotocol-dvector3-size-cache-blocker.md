# ZxProtocol pre-import compatibility and serialization audit

Date: 2026-12-18
Branch: zx-android-server-standalone
Source basis: locally re-opened `ZxProtocol-source-only.zip`; current Android Host files fetched from the branch.

## 1. Target framework compatibility

- Android Host targets `net10.0-android`.
- The supplied ZxProtocol project targets `net8.0`.
- A .NET 10 application can reference a .NET 8 class library; the library does not need to be retargeted to Android merely because its consumer is Android.
- The selected protocol source is pure managed code in the static scan below. It does not reference Android APIs or native libraries.
- Therefore, preserve the protocol library target as `net8.0` initially and add a normal ProjectReference after the source is imported. Do not change the Host TFM or multi-target the protocol project without a concrete build error.

Static scan of 1,948 selected C# files:
- PackageReference entries: 0.
- P/Invoke / LibraryImport: 0.
- unsafe declarations: 0.
- File/Directory/Path filesystem calls: 0.
- AppContext / Environment references: 0.
- Socket/TcpClient/TcpListener references: 0.
- No Android-specific source dependencies detected.
This is source inspection only; no compiler or Android build was available.

## 2. Critical reconstructed AOT data-type defect: DVector3 serialized-size cache

File: `ZxProtocol/AotDataTypes.cs`, `DVector3`.

The type is a struct and declares:
```csharp
private int memoizedSerializedSize;
public int SerializedSize
{
    get
    {
        if (memoizedSerializedSize != -1) return memoizedSerializedSize;
        int s = CalcSerializedSize();
        memoizedSerializedSize = s;
        return s;
    }
}
```

A default-initialized C# struct starts with every field equal to zero. Therefore `default(DVector3).memoizedSerializedSize` is 0, not -1. Its first `SerializedSize` access returns 0 without calculating the X/Y/Z fields.

The X/Y/Z property setters also do not invalidate the cache. A default vector populated through its properties still has a cached size of zero.

This is not theoretical for the supplied message sources:
- `CSStartMove` stores four DVector3 fields and writes a nested-message header using each vector's `SerializedSize`, then calls `WriteTo`.
- `DMotion` stores several DVector3 fields and a repeated DVector3 list; its nested-message lengths also use `SerializedSize`.
- `DStage` stores Position and Direction and writes each vector as a nested message.

Consequently, a populated vector can be emitted with a zero length prefix followed by non-empty float fields, producing malformed protobuf payloads. This blocks trusting any protocol path that serializes DVector3 until fixed and tested.

### Required remediation before protocol integration

Prefer removing memoization from this struct:
- `SerializedSize` should return `CalcSerializedSize()` directly.
- `ClearSerializedSize()` can be a no-op (or remain harmless), since no cached value is used.
- Keep field-presence flags and wire tags unchanged pending native/client trace verification.

Do not silently alter DVector3 field numbers/types as part of this cache fix. Its field-number reconstruction remains a separate wire-compatibility question.

### Mandatory regression tests

1. `default(DVector3)` has size 0.
2. Set X only; size is 5 bytes (tag + fixed32).
3. Set X/Y/Z; size is 15 bytes.
4. Serialize `CSStartMove` with a populated vector; decode the nested length and verify it equals the actual vector payload length.
5. Repeat for `DMotion` repeated PathPoints and `DStage.Position`.
6. Round-trip float values, including negative values and fractional values, against independently constructed protobuf wire bytes.

## 3. Additional cache invalidation review

`DVector2` is a class, initializes its cache to -1, but its X/Y setters do not invalidate a previously computed size. Review this type's mutation lifecycle and either invalidate on every setter or remove its cache as well. The fix should be covered by a test that reads SerializedSize, changes a coordinate, then reads SerializedSize again.

The remaining AOT helper types should receive a similar mutation/cache audit before relying on nested-message sizes.

## 4. Android Host integration boundary

Current Host files were re-read from the branch:
- `Zx.Android.Server.App.csproj` targets `net10.0-android`.
- `IHostRuntime` defines cancellable StartAsync/StopAsync.
- `ServerRuntime` is still a placeholder and does not open SQLite, start the game TCP listener, or start Gateway.
- `ServerForegroundService.OnDestroy` synchronously waits on StopAsync via GetAwaiter().GetResult(); this must be revisited when the real runtime has asynchronous socket/session shutdown to avoid blocking the Android lifecycle thread.

Do not add the protocol ProjectReference until the clean source tree is actually imported. The sanitized ZIP remains the source of truth for that import; no source files are claimed as committed by this report.

## Status

- Source archive reopened and scanned.
- .NET 8 library / .NET 10 Android host compatibility assessed at the TFM level.
- Critical DVector3 serialization-size defect identified.
- No .NET compilation, unit tests, Android packaging, or device tests were run.
