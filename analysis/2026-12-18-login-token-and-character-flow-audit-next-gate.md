# Login and character protocol audit: source-backed findings

Date: 2026-12-18
Branch: zx-android-server-standalone

## Method and evidence

This pass used the locally available `ZxProtocol-login-character-tests-v9.zip` and the original `源码.zip` archive already present in the workspace. No advanced Python data-analysis tool was used.

## Protocol findings verified from source

- `CSLogin` is message ID 30101. It has 22 declared fields. UID is string field 3, Token is string field 4, Version is string field 5, and PlatformOS is int32 field 22.
- `SCLogin` is message ID 30102. Its fields are ResultCode int32 field 1, ResultReason string field 2, BanEndTime int64 field 3, ServerTime int64 field 4, and TimeZone int32 field 5.
- `CSCharacterQuery` is message ID 30201 and has an empty payload.
- `SCCharacterQuery` is message ID 30202 with repeated nested DCharacter field 1.
- `CSCharacterCreate` is message ID 30203 with Name field 1, CharacterSn field 2, CharacterDiy field 3, FaceId field 4, HairId field 5.
- `CSCharacterLogin` is message ID 30207 with required int64 Id field 1.
- `SCCharacterLogin` is message ID 30208 with Result field 1, BanEndTime field 2, ServerTimeZone field 3.

## Important distinction

These generated protocol classes establish message layouts and serialization behavior only. They do not establish:
- The HTTP login endpoint's request/response contract.
- How account credentials are validated.
- How a login token is issued, signed, persisted, expired, or revoked.
- Whether UID and Token are obtained from the same HTTP response.
- The required values of the remaining device/channel fields in a real client login.
- Whether the current server implementation validates the same token contract as the client.

Those questions must be answered from the game server source and/or captured client HTTP traffic, not inferred from protobuf field names.

## Next audit gate

Trace the HTTP login route end-to-end in the original source archive:
1. Route registration and request DTO.
2. Credential lookup/password verification.
3. Token generation and expiry.
4. Response JSON shape and UID assignment.
5. TCP `CSLogin` handler's UID/token validation.
6. Account-to-character ownership and active TCP session binding.

## Validation boundary

This is a source-reading/audit report, not a runtime login test. No .NET build, HTTP integration test, or client login was executed in this environment.
