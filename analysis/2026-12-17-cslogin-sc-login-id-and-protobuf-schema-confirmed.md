# 2026-12-17 — CSLogin message ID and protobuf schema confirmed from client IL

Branch: `server-0.5.2-client-test-gateway`

## Direct message-ID evidence

In the repaired ILProject assembly `a9902510919229aa1a20578c3c96d037_ILProject`:

- `GOEGame.Message.CSLogin.get_MessageID()`, MethodDef `0x0600BFDF`, RVA `0x360288`, returns IL constant `0x7595` = **30101**.
- `GOEGame.Message.SCLogin.get_MessageID()`, RVA `0x3612C8`, returns IL constant `0x7596` = **30102**.
- `GOEGame.Message.CSAccountReconnect.get_MessageID()`, RVA `0x361808`, returns `0x7597` = **30103**.
- `GOEGame.Message.SCAccountReconnectResult.get_MessageID()`, RVA `0x3628B4`, returns `0x7598` = **30104**.
- `GOEGame.Message.SCSendQueueInfo.get_MessageID()`, RVA `0x362DB8`, returns `0x7599` = **30105**.
- `GOEGame.Message.CSCancelLoginLineUp.get_MessageID()`, RVA `0x3630C0`, returns `0x759A` = **30106**.

These are method-body constants, not names inferred from the class or server implementation.

## CSLogin protobuf fields

The `CSLogin.WriteTo()` method at RVA `0x36088C` writes these field numbers:

| Field | Property | Protobuf writer |
|---:|---|---|
| 1 | SnId | string |
| 2 | ServerId | string |
| 3 | Uid | string |
| 4 | Token | string |
| 5 | Version | string |
| 6 | Os | string |
| 7 | ServiceCode | string |
| 8 | Mac | string |
| 9 | Seed | int64 |
| 10 | DeviceId | string |
| 11 | ServiceId | string |
| 12 | Ip | string |
| 13 | ChannelUid | string |
| 14 | DeviceUuid | string |
| 15 | Platform | string |
| 16 | Mediaid | string |
| 17 | Language | string |
| 18 | Udid | string |
| 19 | DeviceModel | string |
| 20 | DeviceSys | string |
| 21 | DeviceRam | string |
| 22 | PlatformOS | int32 |
| 23 | LOGIN_VIDEO_PATH | string (static optional field) |

The `MergeFrom()` parser uses matching protobuf tags. For example, field 3 is tag 26 (length-delimited string), field 9 is tag 72 (varint int64), and field 22 is tag 176 (varint int32).

## SCLogin response schema

The `SCLogin.WriteTo()` method at RVA `0x361448` confirms:

| Field | Property | Protobuf writer |
|---:|---|---|
| 1 | ResultCode | int32 |
| 2 | ResultReason | string |
| 3 | BanEndTime | int64 |
| 4 | ServerTime | int64 |
| 5 | TimeZone | int32 |

Its message ID is independently confirmed as 30102.

The ILRuntime `LoginMod.OnSCLogin()` handler at RVA `0x1BA6D4` checks `ResultCode == 0` for success, then passes `ServerTime` and `TimeZone` into the login-time handler and immediately invokes `OnCSCharacterQuery()`. It also has explicit branches for other result codes, including maintenance/ban handling.

## Test server compatibility audit

The current `GameTcpProtocolServer.kt` implementation uses:
- `CS_LOGIN = 30101`, reads Uid from protobuf field 3.
- `SC_LOGIN = 30102`, responds with fields 1–5 in the exact types above:
  - resultCode=0
  - resultReason=""
  - banEndTime=0
  - serverTime=current Unix seconds
  - timeZone=0

Therefore, the test server's first login request ID, UID extraction field, response ID, response field numbers, and wire types now match the client IL schema. This is a static protocol-compatibility result, not a runtime proof that the client accepts the reply.

## Next protocol boundary

On successful SCLogin, the client immediately calls `OnCSCharacterQuery()`. The current test server still handles `CS_CHARACTER_QUERY = 30201` / `SC_CHARACTER_QUERY = 30202`, but these message IDs and message schemas have not yet been independently verified from this exact ILProject assembly in this pass. Continue by locating the character-query/create/login message classes or their runtime registration in the matching client build.
