# ZxProtocol v7 unknown-field and tag-validation audit

Date: 2026-12-18
Branch: zx-android-server-standalone
Reviewed archive: ZxProtocol-cache-fix-with-tests-v7.zip

## Verified findings

A static scan of all 1,942 files under `ZxProtocol/Messages` found:
- 1,872 generated message classes implement a `while (input.ReadTag(ref ...))` parser loop.
- All 1,872 have no `default:` branch in the tag switch.
- No generated message or ProtoRuntime source contains `SkipField` or `SkipUnknown`.

Example: `CSAcceptQuest.MergeFrom` switches only on known tag 8. An unknown tag is not consumed. The next loop iteration then interprets the unknown field's payload bytes as another tag. This is a forward-compatibility and malformed-input parsing defect.

The current `CodedInputStream.ReadTag` also returns false when the decoded tag is zero. Protobuf tag zero is invalid; silently treating it as end-of-message can hide malformed input.

## Implications

The parser can handle the known fields used by current reconstructed messages, but it is not a complete protobuf message parser for unknown fields. Client/server version skew or newly added optional fields can desynchronize parsing.

## Recommended correction

1. Add `SkipField(uint tag)` to `ICodedInputStream` and implement wire types 0, 1, 2, 3/4 (groups if required by the target runtime), and 5 with active-limit enforcement.
2. Add a default branch to every generated `MergeFrom` switch that skips the unknown field and stops only on a valid matching end-group condition.
3. Make tag zero throw a malformed-protobuf exception rather than returning end-of-message.
4. Add tests where an unknown varint, fixed32, fixed64, and length-delimited field precedes a known field; verify the known field is still parsed.
5. Add malformed tag-zero, invalid wire type 6/7, truncated unknown field, and nested group/limit tests as appropriate.

## Validation boundary

This is a static source audit of the v7 archive. The environment has no `dotnet`, `csc`, or `mcs` executable, so no build or test execution was possible. No source fix is claimed in this report. The v7 source bundle remains a candidate working archive, not a validated production protocol runtime.
