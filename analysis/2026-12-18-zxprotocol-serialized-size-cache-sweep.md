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

1. DVector3: removed the memoized size field entirely; `SerializedSize` now calculates from current presence flags each time. `ClearSerializedSize()` is a no-op. This handles the struct's default-zero initialization safely. The final archive was checked to ensure this change is applied to DVector3 itself (not another similarly shaped type).
2. All 29 affected setters: call `ClearSerializedSize()` after updating the field/presence flag (26 setters in the 11 remaining memoized types, plus the 3 DVector3 setters).
3. No protobuf field numbers, wire types, presence flags, or WriteTo field order were changed.

A repeat static scan found zero remaining memoized-size property setters missing cache invalidation.

## Patched archive

- File: `ZxProtocol-source-cache-fix.zip`
- Size: 1,856,029 bytes
- SHA-256: `b9b59e9ab41601fee2d5014ef9400e2b589dec39434c2a6721281e885cbc40ce`
- This final archive supersedes the first draft of the same filename; use only the SHA-256 above.

The archive is source-only and retains the original sanitized file selection.

## Validation status and remaining work

- Static source transformation and post-patch scan completed.
- No .NET SDK is installed in this environment; compilation and executable unit tests have not run.
- Required executable tests remain: DVector3 default/one-field/three-field sizes; DVector2 read-mutate-read; each affected map/data type read-mutate-read; nested length agreement for CSStartMove, DMotion, and DStage.
- This patched archive is not yet imported into the GitHub source tree. No source integration commit or build success is claimed.

## Important correction

The prior audit called out DVector2 and DVector3, but the broader scan found additional cached message/data classes. The complete list above supersedes the narrower earlier list.


## Final archive verification

The final archive was regenerated from the original sanitized source archive using per-type edits, avoiding stale source offsets. The DVector3 type itself was re-opened and checked: it has no `memoizedSerializedSize` field and its `SerializedSize` is a direct `CalcSerializedSize()` expression. DVector2 retains its class cache and its X/Y setters invalidate it. A repeat scan found no remaining presence-setting property setter in a memoized type that omits `ClearSerializedSize()`.
