# ZxProtocol v7 nested-limit regression test correction

Date: 2026-12-18
Branch: zx-android-server-standalone

## v6 test defect

The v6 test called PushLimit(1) for a two-byte protobuf field (one-byte tag plus one-byte value). Consequently, the value read itself was already outside the nested limit. The test did not demonstrate a successful in-limit field read followed by rejection of the next outer field.

## v7 correction

The test now:
1. Sets the nested limit to two bytes.
2. Reads and verifies the field tag (0x08) inside the limit.
3. Reads and verifies the bool value (true) inside the limit.
4. Attempts a further bool read and expects the decoder to throw at the nested boundary.

This makes the negative assertion exercise the intended boundary transition.

## Bundle

- `ZxProtocol-cache-fix-with-tests-v7.zip`
- Size: 2,040,343 bytes
- SHA-256: `9c22616f2ffae62bcd9b86e5059b5c49c102b14432a68f421a79f5e3a5dedcb2`
- 1,953 entries.
- ZIP integrity check passed.

## Validation boundary

The corrected test source was inspected and the ZIP archive passed integrity validation. No `dotnet`, `csc`, or `mcs` executable is available in this environment, so no compile or runtime test result is claimed. The protocol source has not yet been imported into the repository's build graph.
