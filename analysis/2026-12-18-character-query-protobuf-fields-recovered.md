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

The metadata field list also contains these non-primitive members, whose nested element/message types still need to be recovered:

- tag 7: `diy_`
- tag 9: repeated `equips_`
- tag 10: repeated `exteriors_`
- tag 11: repeated `exteriorPrioritys_`
- tag 12: `dressSelect_`
- tag 19: `wearShowPriority_`
- tag 27: repeated `equipInfos_`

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
