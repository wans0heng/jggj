# ZxProtocol parser runtime audit and v5 correction

Date: 2026-12-18
Branch: zx-android-server-standalone

## Parser defects found in source review

1. Varint reads checked the backing buffer end but did not consistently enforce the active nested-message limit. A malformed nested message could consume bytes belonging to the next outer field.
2. Length-delimited byte reads did not validate the declared length against the active limit before copying.
3. ReadRawVarint64 did not correctly validate the tenth byte of a 64-bit varint.
4. ReadEnum used ReadRawVarint32, which could not decode the standard ten-byte varint representation of negative int32 enum values.
5. Packed repeated float/double fields were routed through a single fixed-width read path instead of iterating through the packed length-delimited segment.

## Corrections included in v5

- Enforce currentLimit on every byte of varint32/varint64 reads.
- Bound varint32 to five bytes and validate its fifth byte; bound varint64 to ten bytes and validate the tenth byte.
- Add a checked ReadLength helper for length-delimited fields and packed arrays.
- Validate constructor offset/count and PushLimit bounds.
- Route enum reads through varint64.
- Route repeated float/double reads through packed/unpacked array handling.
- Add regression cases for nested limit crossing, truncated bytes, negative enum varint, packed float and packed double.

## Bundle

- `ZxProtocol-cache-fix-with-tests-v5.zip`
- Size: 2,037,158 bytes
- SHA-256: `ab118987fbda6b8160bd15abfae9c8033ec5b893241acd7049c6cca443e00398`
- ZIP integrity check passed.
- Includes the v3 forced SerializedSize recomputation in all 1,872 generated message classes.

## Validation boundary

The source and tests are authored and archive integrity is verified. No .NET SDK/compiler is available in this environment, so no compile or test execution is claimed. The changes need execution in a .NET 8 runner and then comparison against client/native protobuf traces.
