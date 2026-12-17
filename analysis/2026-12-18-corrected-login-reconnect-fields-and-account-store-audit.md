# Corrected login/reconnect protobuf field map and account-store audit

Date: 2026-12-18
Source inspected directly: supplied `源码.zip`

## Important correction to the prior reconnect field-number note

The generated protocol source is authoritative here. The earlier audit note that described reconnect UID as field 1, Token as field 2, and HumanId as field 9 was incorrect.

`ZxProtocol/Messages/CSAccountReconnect.cs` `WriteTo` and `MergeFrom` show:

| Field number | Property | Wire type |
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
| 12 | HumanId | int64 |
| 13 | Ip | string |
| 14 | ChannelUid | string |
| 15 | DeviceUuid | string |
| 16 | Platform | string |
| 17 | Mediaid | string |
| 18 | Language | string |
| 19 | Udid | string |
| 20 | DeviceModel | string |
| 21 | DeviceSys | string |
| 22 | DeviceRam | string |
| 23 | PlatformOS | int32 |

`CSLogin.cs` uses the same first nine layout, but its fields 12 onward differ:
- 12 Ip
- 13 ChannelUid
- 14 DeviceUuid
- 15 Platform
- 16 Mediaid
- 17 Language
- 18 Udid
- 19 DeviceModel
- 20 DeviceSys
- 21 DeviceRam
- 22 PlatformOS

For both requests, UID is field 3 (tag 26) and Token is field 4 (tag 34). Reconnect HumanId is field 12 (tag 96), not field 9. Field 9 is Seed.

The current handler uses generated properties `req.Uid` and `req.HumanId`, so this field-number error is in the previous audit description, not in the handler's property access.

## Account-store schema

`ZxGame/RoleDb.cs` creates a `roles` table with:
- id
- uid
- name
- profession_sn
- level
- xp
- hp
- mp
- create_time
- last_login

No account/password/credential table or credential hash column is defined in this RoleDb schema. The database stores a caller-supplied UID on role creation and uses it for role listing/ownership checks.

`RoleDb.Create(uid,...)` inserts that UID directly. `ListByUid(uid)` queries roles by the supplied UID. This is role ownership metadata, not an independent account identity proof.

## HTTP gateway endpoints observed in source

Both gateway implementations expose:
- `/getVersion`: echoes/defaults version.
- `/login`: accepts query UID (default `a12580`), returns `ret=0`, UID, server endpoint and a token-shaped string.
- `/recommendserverlist`: returns one server, sid 1001, TCP port 14001.
- `/rolelist`: returns an empty role list.
- `/servermaintenanceinfo`: returns an available/whitelist response.

The `/login` path does not consult an account store or credential verifier. In standalone `ZxGateway/Program.cs`, the query `token` is read into a local variable but is not used to authenticate the request or construct the response.

## TCP handler behavior observed

- `HandleCSLogin` parses UID field 3 and Token field 4, but responds with `SCLogin.ResultCode = 0` without validating the token. The current source logs the token value.
- `HandleAccountReconnect` reads `req.Uid` and `req.HumanId`; it does not read `req.Token`. It checks that the role exists, is not in deletion protection, and that the stored role UID equals the supplied UID.
- The ownership check is useful authorization defense-in-depth, but cannot authenticate a caller who can freely choose a UID.

## Consequence for implementation

Do not implement token validation by parsing the reconnect request using the incorrect field numbers from the previous note. The correct generated properties should be used.

There is still no source-backed signing algorithm or credential backend in this archive. Before adding a production verifier, the client token producer / known-good token semantics and a real account credential source are required.

## Validation boundary

This report is a static inspection of source files in the supplied archive. No C# compilation, HTTP/TCP integration test, or device test was run.
