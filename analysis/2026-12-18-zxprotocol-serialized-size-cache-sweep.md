# ZxProtocol serialized-size cache sweep and patched bundle

Date: 2026-12-18
Branch: zx-android-server-standalone
Source: `ZxProtocol-source-only.zip` reopened and edited locally.

## Findings

A full setter/cache scan of `ZxProtocol/AotDataTypes.cs` found 12 generated data types with properties that mark fields present but did not invalidate `memoizedSerializedSize`:

- DVector2
- DVector3
- DIntKeyIntValue
- DIntKeyLongValue
- DLongKeyIntValue
- DLongKeyLongValue
- DIntKeyFloatValue
- DIntKeyStringValue
- DMonthCard
- DWearShowPriority
- DExteriorColor
- DExterior

The scan found 29 affected property setters in these types (some types have multiple setters). A size read followed by a property mutation could return a stale serialized length.

## Local patch applied to the sanitized bundle

1. DVector3: removed the memoized size field entirely; `SerializedSize` now calculates from current presence flags each time. `ClearSerializedSize()` is a no-op. This handles the struct's default-zero initialization safely.
2. All 29 affected setters: call `ClearSerializedSize()` after updating the field/presence flag.
3. No protobuf field numbers, wire types, presence flags, or WriteTo field order were changed.

A repeat static scan found zero remaining memoized-size property setters missing cache invalidation.

## Patched archive

- File: `ZxProtocol-source-cache-fix.zip`
- Size: 1,856,079 bytes
- SHA-256: `55af22fdbceebd335bf73f113acc7e0ae643d7a96cacb9858c260c496f31b6f5`

The archive is source-only and retains the original sanitized file selection.

## Validation status and remaining work

- Static source transformation and post-patch scan completed.
- No .NET SDK is installed in this environment; compilation and executable unit tests have not run.
- Required executable tests remain: DVector3 default/one-field/three-field sizes; DVector2 read-mutate-read; each affected map/data type read-mutate-read; nested length agreement for CSStartMove, DMotion, and DStage.
- This patched archive is not yet imported into the GitHub source tree. No source integration commit or build success is claimed.

## Important correction

The prior audit called out DVector2 and DVector3, but the broader scan found additional cached message/data classes. The complete list above supersedes the narrower earlier list.
