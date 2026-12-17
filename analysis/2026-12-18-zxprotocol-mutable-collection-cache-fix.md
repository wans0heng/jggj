# ZxProtocol mutable collection size-cache follow-up

Date: 2026-12-18
Branch: zx-android-server-standalone

## Finding

A second audit of the patched `AotDataTypes.cs` found two additional cache hazards:

- `DExteriorColor.ColorSnsList` is a mutable `List<int>`.
- `DExterior.ColorDataList` is a mutable `List<DExteriorColor>`, and child objects can change after the parent size was cached.

Invalidating only the list-property setter is insufficient because callers can mutate the returned List in place. A parent cache can also become stale when a nested child changes.

## Correction in the new bundle

For both `DExteriorColor` and `DExterior`:
- Removed the memoized serialized-size field.
- Changed `SerializedSize` to calculate directly on each access.
- Kept `ClearSerializedSize()` as a no-op for API compatibility.

This ensures list replacement, in-place list mutation, and nested child changes are reflected in the next size calculation.

## Regression coverage added

- DExteriorColor list assignment changes serialized size.
- DExteriorColor in-place list addition changes serialized size.
- Emitted bytes equal SerializedSize after both mutations.
- DExterior parent size changes after a nested DExteriorColor mutation.
- Parent emitted bytes equal parent SerializedSize.

## Bundle

- `ZxProtocol-cache-fix-with-tests-v2.zip`
- Size: 1,860,537 bytes
- SHA-256: `1c8aaf1ea22e01e684af754e1b002af1e223eeb9f7f36f93216753f0700f6d99`
- Contains 1,942 message source files, 4 ProtoRuntime source files, project file, MessageBase, AotDataTypes, and the regression test project.
- ZIP integrity check passed.
- Static scan confirms no collection-bearing IMessage type in AotDataTypes retains memoizedSerializedSize.

## Validation boundary

This is source-level validation only. The .NET 8 test project has not been compiled or executed because this environment has no .NET SDK/compiler. The bundle has not yet been imported into the repository source tree. AOT-reconstructed wire tags still require comparison against client/native traces.
