# Character query and DCharacter Protobuf fields

Date: 2026-12-18

## SCCharacterQuery (TCP ID 30202)

Recovered the message class by its getter constant (the type name string heap entry is malformed in this assembly):

- TypeDef row: 8055
- Instance backing field: `characters_`
- `WriteTo` iterates the collection and emits `WriteMessageHeader` with field number **1** for each element.
- Each element is serialized by the `DCharacter.WriteTo` method (MethodDef token `0x0600e28d`).

Therefore the verified outer schema is:

`message SCCharacterQuery { repeated DCharacter characters = 1; }`

## DCharacter nested message

- TypeDef row: 7840
- Namespace: `GOEGame.Message`
- `WriteTo` RVA: `0x3cd8ac`
- The generated writer emits these primitive fields:

| Tag | Field | Writer | Type |
|---:|---|---|---|
| 1 | id | WriteInt64 | int64 |
| 2 | name | WriteString | string |
| 3 | characterSn | WriteInt32 | int32 |
| 4 | profession | WriteInt32 | int32 |
| 5 | level | WriteInt32 | int32 |
| 6 | surviveTime | WriteInt64 | int64 |
| 8 | combatPoint | WriteInt64 | int64 |
| 14 | lastLoginTime | WriteInt64 | int64 |
| 15 | deleteOverTime | WriteInt64 | int64 |
| 20 | weaponRefineLv | WriteInt32 | int32 |
| 21 | backSkinSn | WriteInt32 | int32 |
| 22 | aureoleSn | WriteInt32 | int32 |
| 23 | magicTitleSn | WriteInt32 | int32 |
| 24 | aureoleWeaponSn | WriteInt32 | int32 |
| 25 | faceId | WriteInt32 | int32 |
| 26 | hairId | WriteInt32 | int32 |
| 28 | fashionVisible | WriteBool | bool |

Additional nested schemas were recovered from the referenced WriteTo methods:

| DCharacter tag | Field | Recovered type |
|---:|---|---|
| 7 | diy | `DCharacterDiy`, with `diyData` string at tag 1 |
| 9 | equips | repeated int32 via `WriteInt32Array` |
| 11 | exteriorPrioritys | repeated `DExteriorPrioriry`, fields pos int32 tag 1 and priority int32 tag 2 |
| 12 | dressSelect | `DDressSelect`, avatar/avatarFrame/chatFrame int32 tags 1/2/3 |
| 27 | equipInfos | repeated `DEquipInfo` |

`DEquipInfo` fields recovered: quality, equipScore, totalScore, refineLv and serialTimes (int32 tags 1–5); rockSnList (repeated int32 tag 6 via `WriteInt32Array`); elementSn and elementLv (int32 tags 7/8); randomAttr (nested repeated message tag 9, type still unresolved); serialElementTimes (int32 tag 10).

Two referenced types are external TypeRefs and their definitions are not present in this ILProject assembly:

- tag 10: repeated `DExterior`
- tag 19: `DIntKeyIntValue`

The .proto file includes the nested types that are fully recovered and leaves the two external types and the DEquipInfo.randomAttr type as comments rather than assigning guessed definitions.

The primitive tag/type mappings above are read from the `WriteTo` IL and resolved MemberRef method names. Unknown nested members are not assigned guessed placeholder types.

## Schema update

Updated `analysis/protocol/login-flow.proto`:

- Added `SCCharacterQuery.characters = 1`.
- Added a deliberately partial `DCharacter` schema with verified primitive fields.
- Left unresolved nested members as comments rather than inventing their message types.

## Remaining work

1. Recover the nested message/element types for tags 7, 9, 10, 11, 12, 19 and 27.
2. Parse `MergeFrom` to cross-check tags and wire types.
3. Build golden-byte tests using captured client payloads before using these schemas in production.
