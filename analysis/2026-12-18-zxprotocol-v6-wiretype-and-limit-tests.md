# ZxProtocol v6 wire-type validation and boundary-test correction

Date: 2026-12-18
Branch: zx-android-server-standalone

## v5 test flaw corrected

The v5 nested-limit test consumed the only byte inside the nested limit and then called ReadTag. ReadTag correctly returned false at the limit, so the test did not actually attempt an out-of-bound read. v6 now attempts a second scalar read after consuming the nested byte and expects the decoder to throw.

## Wire-type validation added

The repeated-field decoder now validates the wire type before consuming a value:
- bool/int32/int64/enum: unpacked wire type 0; packed wire type 2 accepted.
- double: unpacked wire type 1; packed wire type 2 accepted.
- float: unpacked wire type 5; packed wire type 2 accepted.
- repeated string/bytes: wire type 2 only.

Previously, the generic repeated reader treated every non-packed wire type as a valid unpacked value. The new checks reject mismatched wire types instead of misreading subsequent bytes.

## New negative tests

- Actual second read across a nested PushLimit boundary must throw.
- Repeated float rejects wire type 0.
- Repeated bytes rejects wire type 0.

## Bundle

- `ZxProtocol-cache-fix-with-tests-v6.zip`
- Size: 2,037,310 bytes
- SHA-256: `ab147d3ad08fac6b14c6014c02a2f7f070979ede63a5032bdc31ec43cd327a64`
- 1,953 ZIP entries; archive integrity check passed.

## Validation boundary

Source-level changes and ZIP integrity were verified. This environment still has no `dotnet`, `csc`, or `mcs` executable, so no compilation or test execution is claimed. The v6 test harness must run under .NET 8 before integration. Native-client wire trace comparison remains a separate compatibility gate.
