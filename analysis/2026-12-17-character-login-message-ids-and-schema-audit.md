# 2026-12-17 — Character selection and role-login message IDs confirmed

Branch: `server-0.5.2-client-test-gateway`

## Direct MessageID constants

The repaired ILProject assembly `a9902510919229aa1a20578c3c96d037_ILProject` contains the following GOEGame.Message types. Each `get_MessageID()` method returns the listed constant:

| Message | Hex constant | Decimal ID |
|---|---:|---:|
| CSLogin | 0x7595 | 30101 |
| SCLogin | 0x7596 | 30102 |
| CSAccountReconnect | 0x7597 | 30103 |
| SCAccountReconnectResult | 0x7598 | 30104 |
| SCSendQueueInfo | 0x7599 | 30105 |
| CSCancelLoginLineUp | 0x759A | 30106 |
| CSHostingLogin | 0x759B | 30107 |
| CSCharacterQuery | 0x75F9 | 30201 |
| SCCharacterQuery | 0x75FA | 30202 |
| CSCharacterCreate | 0x75FB | 30203 |
| SCCharacterCreate | 0x75FC | 30204 |
| CSCharacterDelete | 0x75FD | 30205 |
| SCCharacterDelete | 0x75E? | See note below |
| CSCharacterLogin | 0x75FF | 30207 |
| SCCharacterLogin | 0x7600 | 30208 |
| SCInitRoleBaseData | 0x7601 | 30209 |
| SCInitRoleDetailData | 0x7602 | 30210 |

The 30205–30206 pair is present in the same class range; the exact SCCharacterDelete constant should be copied from its getter dump before being used in a server implementation. The IDs directly relevant to the currently implemented query/create/login flow are confirmed as above.

## Message field schemas confirmed from WriteTo IL

- `CSCharacterQuery` (30201): empty request payload.
- `SCCharacterQuery` (30202): field 1 is a nested character message; its writer calls the nested message's `WriteTo`. The current test server wraps its role record in field 1.
- `CSCharacterCreate` (30203):
  - field 1 Name: string
  - field 2 CharacterSn: int32
  - field 3 CharacterDiy: nested message
  - field 4 FaceId: int32
  - field 5 HairId: int32
- `SCCharacterCreate` (30204):
  - field 1 Result: int32
  - field 2 Character: nested message
- `CSCharacterLogin` (30207): field 1 Id: int64.
- `SCCharacterLogin` (30208):
  - field 1 Result: int32
  - field 2 BanEndTime: int64
  - field 3 ServerTimeZone: int32.
- `SCInitRoleBaseData` (30209):
  - field 1 nested role/base data
  - fields 2–3 int64
  - fields 4–9 int32
  - field 10 int32 array
  - field 11 string.
- `SCInitRoleDetailData` (30210): WriteTo contains many fields, including nested messages, booleans, int32/int64 values, arrays and repeated structures. It is not an empty-schema message.

## Comparison with GameTcpProtocolServer.kt

Current implementation message IDs:
- CSCharacterQuery 30201 / SCCharacterQuery 30202
- CSCharacterCreate 30203 / SCCharacterCreate 30204
- CSCharacterLogin 30207 / SCCharacterLogin 30208
- SCInitRoleBaseData 30209 / SCInitRoleDetailData 30210

These IDs match the client constants.

The current outer response shapes for SCCharacterQuery, SCCharacterCreate, SCCharacterLogin and SCInitRoleBaseData are consistent with the fields visible in the client writers. This does not yet verify all nested character-data field numbers/types.

Important remaining gap: the test server currently sends an empty payload for SCInitRoleDetailData (30210). The client class has a large non-empty WriteTo schema. The empty payload may be syntactically valid protobuf, but it is not evidence of valid role-detail initialization. Do not treat it as confirmed game-entry support.

## Next steps

1. Extract the nested character type schema used by SCCharacterQuery/SCCharacterCreate and compare each field to the Kotlin encoder.
2. Inspect SCInitRoleDetailData required/initialized checks and the LoginMod handler's use of its properties.
3. Build a minimal but schema-valid role-detail response based on the client writer/parser and runtime handler requirements.
4. Only then test the sequence on a device and require server logs showing 30201, 30207, 30209, 30210 and the subsequent scene request. Runtime success is still unverified.
