# Login-flow Protobuf field tags recovered from WriteTo IL

Date: 2026-12-18

## Method

For each target message type, read its MethodDef row for `WriteTo`, map the method RVA through the PE `.text` section, parse the CLI method header, and inspect the CIL body. The generated body contains explicit field-number constants immediately before calls to the protobuf output methods.

MemberRef metadata resolves the output calls:

- token `0x0a00471e` -> `WriteString`
- token `0x0a00471f` -> `WriteInt64`
- token `0x0a004720` -> `WriteInt32`

The field backing-field token immediately preceding each call identifies the serialized member. This is stronger evidence than inferring tags from member declaration order.

## CSLogin (TCP ID 30101)

| Protobuf tag | Field | Writer | Type |
|---:|---|---|---|
| 1 | snId | WriteString | string |
| 2 | serverId | WriteString | string |
| 3 | uid | WriteString | string |
| 4 | token | WriteString | string |
| 5 | version | WriteString | string |
| 6 | os | WriteString | string |
| 7 | serviceCode | WriteString | string |
| 8 | mac | WriteString | string |
| 9 | seed | WriteInt64 | int64 |
| 10 | deviceId | WriteString | string |
| 11 | serviceId | WriteString | string |
| 12 | ip | WriteString | string |
| 13 | channelUid | WriteString | string |
| 14 | deviceUuid | WriteString | string |
| 15 | platform | WriteString | string |
| 16 | mediaid | WriteString | string |
| 17 | language | WriteString | string |
| 18 | udid | WriteString | string |
| 19 | deviceModel | WriteString | string |
| 20 | deviceSys | WriteString | string |
| 21 | deviceRam | WriteString | string |
| 22 | platformOS | WriteInt32 | int32 |
| 23 | LOGIN_VIDEO_PATH | WriteString | string |

Important correction to the earlier 22-field inventory: the first 22 values are instance backing fields, but the `WriteTo` method emits a 23rd string from static field token `0x04006154`, resolved to `GOEGame.ILConst.LOGIN_VIDEO_PATH`. The static field is loaded directly and serialized as field 23. Its runtime string value has not been reliably recovered from the obfuscated user-string heap, so the partial .proto labels it `loginVideoPath` and leaves its value unspecified.

## SCLogin (TCP ID 30102)

| Protobuf tag | Field | Writer | Type |
|---:|---|---|---|
| 1 | resultCode | WriteInt32 | int32 |
| 2 | resultReason | WriteString | string |
| 3 | banEndTime | WriteInt64 | int64 |
| 4 | serverTime | WriteInt64 | int64 |
| 5 | timeZone | WriteInt32 | int32 |

## Character login messages

| TCP ID | Type | Protobuf tag | Field | Writer | Type |
|---:|---|---:|---|---|---|
| 30201 | CSCharacterQuery | — | empty | — | — |
| 30207 | CSCharacterLogin | 1 | id | WriteInt64 | int64 |
| 30208 | SCCharacterLogin | 1 | result | WriteInt32 | int32 |
| 30208 | SCCharacterLogin | 2 | banEndTime | WriteInt64 | int64 |
| 30208 | SCCharacterLogin | 3 | serverTimeZone | WriteInt32 | int32 |

The 30202 response has a `characters_` repeated field in metadata. Its nested `DCharacter` type and exact writer method remain to be recovered, so it is intentionally omitted from the partial .proto schema for now.

## Artifacts updated

- `analysis/protocol/login-flow.proto`: partial proto2 schema for the verified login and character-login messages.
- `zx-android-server-app/Protocol/KnownMessageIds.cs`: verified message ID subset.
- `analysis/2026-12-18-ilproject-message-id-registry-recovered.md`: 1,559-message inventory summary.

## Remaining work

1. Recover the exact static `LOGIN_VIDEO_PATH` string and determine whether server compatibility requires the field.
2. Decode `SCCharacterQuery.characters` and nested `DCharacter` field tags/types.
3. Parse `MergeFrom` to cross-check the field tags and wire types.
4. Build golden-byte tests from actual client captures before introducing production serializers or login handlers.
