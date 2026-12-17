# ZxProtocol login and character-flow golden tests

Date: 2026-12-18
Branch: zx-android-server-standalone
Input: ZxProtocol-cache-fix-with-tests-v8.zip

## Source-verified message contracts

The v8 source defines these message IDs and fields:

- CSLogin (30101): fields 1-22; UID is string field 3, token string field 4, version string field 5, and PlatformOS int32 field 22. The source marks all fields optional (`IsInitialized => true`).
- SCLogin (30102): ResultCode int32 field 1, ResultReason string field 2, BanEndTime int64 field 3, ServerTime int64 field 4, TimeZone int32 field 5. The source marks all fields optional.
- CSCharacterQuery (30201): empty request payload.
- SCCharacterQuery (30202): repeated DCharacter message field 1.
- CSCharacterCreate (30203): Name string field 1, CharacterSn int32 field 2, CharacterDiy message field 3, FaceId int32 field 4, HairId int32 field 5.
- CSCharacterLogin (30207): required int64 Id field 1.
- SCCharacterLogin (30208): Result int32 field 1, BanEndTime int64 field 2, ServerTimeZone int32 field 3. The source enforces required-field initialization.

## Added test coverage

The v9 test harness adds 14 assertions for:
- CSLogin serialization and parsing of UID/token/version/PlatformOS, including expected protobuf tag bytes.
- SCLogin serialization and parsing of all five declared fields, including int64 values.
- SCCharacterLogin serialization/parsing of result, ban-end timestamp, and timezone.
- CSCharacterLogin parsing of the required Id field.
- CSCharacterCreate serialization/parsing, including nested DCharacterDiy.
- SCCharacterQuery parsing of repeated nested DCharacter records.
- Existing empty CSCharacterQuery request contract remains covered.

These tests validate the generated C# message implementation against its own declared wire schema. They do not establish that the client sends these exact values or that HTTP login credentials/token acquisition are correct; that requires captured client traffic or the client implementation.

## Bundle

- `ZxProtocol-login-character-tests-v9.zip`
- Size: 2,051,313 bytes
- SHA-256: `d16805286a3686e3de00525a67e9e5c3e96d659238e847f5252c8ac4ff163a0e`
- 1,953 ZIP entries; ZIP integrity check passed.

## Validation boundary

Static inspection confirms the new test cases are present in `zxproto-tests/Program.cs`. No .NET SDK/compiler is available in this environment, so the C# test harness has not been compiled or executed. Do not interpret authored tests as passing runtime tests. The full protocol source still has not been imported into the repository project tree.
