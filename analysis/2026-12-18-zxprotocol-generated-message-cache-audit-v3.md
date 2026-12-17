# ZxProtocol generated-message cache audit and v3 correction

Date: 2026-12-18
Branch: zx-android-server-standalone

## Critical finding

The previous cache sweep focused on AotDataTypes and did not cover the generated Messages directory. A full scan of the v2 bundle found that all 1,872 generated message classes contain memoized SerializedSize implementations. Their ordinary scalar/property setters do not consistently call ClearSerializedSize; for example, CSCharacterLogin.Id updates its presence flag and backing field without invalidating the cached size. Repeated-field properties expose mutable List<T> instances, so even adding setter invalidation would not detect in-place List mutation or nested child changes.

## v3 correction

All 1,872 generated message classes now force a fresh size calculation whenever SerializedSize is read by resetting memoizedSerializedSize to -1 immediately before CalcSerializedSize(). This is a correctness-first workaround that covers:
- scalar and presence-field setter changes;
- replacing repeated-field lists;
- in-place List<T> additions/removals;
- changes to nested child messages observed by parent size calculation.

This intentionally trades some CPU work for correctness. A later performance optimization should replace public mutable lists with observable/immutable collections or use mutation-aware collection wrappers, then reintroduce safe caching.

## Regression harness expansion

Added tests for:
- CSCharacterLogin.Id mutation after a prior SerializedSize read;
- CSApplyUnion.ProverbsList in-place additions after a prior size read.

Existing tests for DVector2/DVector3, DExteriorColor/DExterior collections, empty CSCharacterQuery, required CSCharacterLogin field, exact Id=300 bytes, and CSStartMove nested length remain.

## Bundle

- `ZxProtocol-cache-fix-with-tests-v3.zip`
- Size: 2,036,357 bytes
- SHA-256: `892b157807346bb1fb2844ca487d5564471a1e9e8c451ad693f607dc56251739`
- ZIP integrity test passed.
- Static verification: all 1,872 message classes with memoizedSerializedSize now contain the forced-recalculation getter.

## Validation boundary

No .NET SDK/compiler is installed here; the project has not been compiled or executed. This is a source-level correction and archive integrity check, not a passing test report. Client/native golden-byte validation remains required, especially for reconstructed AOT data types.
