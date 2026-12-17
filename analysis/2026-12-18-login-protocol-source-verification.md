# Login protocol source verification (second pass)

Date: 2026-12-18
Branch: zx-android-server-standalone
Archive: uploaded `源码.zip`

## Corrected clean-source inventory

The previous audit's count of 1,954 selected project files was imprecise. A second pass excluded `bin/`, `obj/`, `publish/`, `Excluded/`, and `Class1.cs`, following the project compile exclusions.

- 1,948 selected C# source files, 5,565,180 bytes.
- 1,942 message classes under `Messages/`, 5,511,190 bytes.
- 4 custom protobuf runtime source files under `ProtoRuntime/`, 23,374 bytes.
- 2 top-level C# files: `MessageBase.cs` and `AotDataTypes.cs`.
- Aggregate SHA-256 over sorted relative paths + file bytes: `8f5a8a969df40f116c47f7b79ca3b1e62ad9d4e9ff149ba4e03b23a6bb236d28`.
- The project also contains its csproj; total clean project file count including csproj is 1,949.
- `Excluded/` contains 36 files / 197,607 bytes and must remain excluded as declared by the project file.

## Verified login and character message declarations

The following were read directly from their message source files:

| Class | MessageID | Verified source details |
|---|---:|---|
| CSLogin | 30101 | Login request class; includes account/server/token/device/channel fields; uses custom protobuf output/input interfaces. |
| SCLogin | 30102 | ResultCode, ResultReason, BanEndTime, ServerTime, TimeZone. |
| CSCharacterQuery | 30201 | Empty request payload. |
| SCCharacterQuery | 30202 | Repeated nested DCharacter field 1. |
| CSCharacterCreate | 30203 | Name field 1, CharacterSn field 2, nested DCharacterDiy field 3, FaceId field 4, HairId field 5. |
| CSCharacterLogin | 30207 | Required int64 Id field 1; IsInitialized is false until Id is set. |
| SCCharacterLogin | 30208 | Required Result field 1, BanEndTime field 2, ServerTimeZone field 3. |

## Import dependency requirements

Do not import only the seven message classes above:
- `SCCharacterQuery` constructs and serializes `DCharacter`.
- `CSCharacterCreate` constructs and serializes `DCharacterDiy`.
- The messages use `GOEGame.Message.MessageBase` and the custom `Google.ProtocolBuffers` interfaces.
- Therefore the initial source import must include all 1,942 Messages/*.cs files, `MessageBase.cs`, `AotDataTypes.cs`, and all four `ProtoRuntime/*.cs` files, with the original compile exclusions retained.

## Important correctness caveat

`AotDataTypes.cs` contains a source comment saying the AOT data types were manually reconstructed and that field numbers were inferred from dump field declaration order and should be verified during integration. This is not the same evidentiary status as the generated-looking message classes. In particular, do not declare DVector3 serialization validated from this file alone; compare it with the client's native trace / known-good wire bytes before relying on it for scene movement.

## Login flow implications

- Keep MessageID separate from the protobuf payload bytes.
- Preserve the source framing contract separately: 8-byte header, big-endian total frame length followed by big-endian message ID, then payload.
- Golden-byte tests should first cover empty CSCharacterQuery, required CSCharacterLogin.Id, SCLogin fields, and CSLogin fields; then nested DCharacter/DCharacterDiy and scene types.
- For CSCharacterLogin, add a negative test proving serialization fails when required Id is unset.
- For nested repeated character results, test both one and multiple DCharacter entries and round-trip parsing.

## Status

- Source files and message declarations were inspected from the uploaded archive.
- No protocol source files have been committed to GitHub yet.
- No compiler or Android runtime validation has been performed.
