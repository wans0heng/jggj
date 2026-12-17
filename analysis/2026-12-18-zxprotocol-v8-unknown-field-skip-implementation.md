# ZxProtocol v8 unknown-field skipping implementation

Date: 2026-12-18
Branch: zx-android-server-standalone

## Implementation

Based on the v7 audit, v8 adds unknown-field handling to the protocol runtime and all generated message parsers.

### Runtime changes

- Added `SkipField(uint tag)` to `ICodedInputStream` and `CodedInputStream`.
- Wire type 0: consume a bounded varint64.
- Wire type 1: skip 8 bytes within the active limit.
- Wire type 2: validate length and skip the bounded payload.
- Wire type 3: recursively skip a group until its matching end-group tag.
- Wire type 4: reject as an unexpected end-group outside a matching group.
- Wire type 5: skip 4 bytes within the active limit.
- Invalid wire types, field number zero, mismatched/unterminated groups, and truncated fields are rejected.
- `ReadTag` now rejects tag zero instead of treating malformed data as normal end-of-message.

### Generated parser changes

- All 1,872 generated message parsing loops now call `input.SkipField(num)` for unknown tags.
- 1,668 switch-based parsers gained a default branch.
- 204 empty-message parsers previously continued without consuming any nonzero tag; they now skip the field before continuing. This also fixes a potential infinite loop on any nonempty payload sent to those message classes.
- Static scan confirms 1,872/1,872 parser loops contain an unknown-field skip call.

### Regression cases added

- Unknown varint, fixed64, length-delimited, and fixed32 fields before a known field.
- Matching unknown group before a known field.
- Unknown field handling in an empty message.
- Tag zero and reserved wire type rejection.
- Truncated unknown length-delimited field rejection.
- Mismatched and unterminated group rejection.

## Bundle

- `ZxProtocol-cache-fix-with-tests-v8.zip`
- Size: 2,049,431 bytes
- SHA-256: `9e057754c771ba541468e04f7cf3971e5d31d6ff1475caaa5e1ec6005f4c8a1e`
- 1,953 ZIP entries.
- ZIP integrity check passed.

## Validation boundary

Static source scan confirms all 1,872 message parser loops now contain SkipField handling; archive integrity check passed. No .NET SDK/compiler is installed in this environment, so no build or runtime test execution is claimed. The source bundle is not yet imported into the repository's normal project tree, and client/native wire compatibility still requires trace comparison.
