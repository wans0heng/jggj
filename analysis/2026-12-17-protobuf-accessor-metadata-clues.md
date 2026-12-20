# 2026-12-17 Protobuf accessor metadata clues for character-create and item-use

Branch: `server-0.5.2-client-test-gateway`

## Scope

This is a supplemental static-analysis note based on the two extracted Mono/.NET hot-update assemblies:

- `unity-analysis/exports/a9902510919229aa1a20578c3c96d037_ILProject`
- `unity-analysis/exports/script_lib_ILProject`

It does not replace the client IL evidence in `2026-12-17-client-character-create-and-item-use-protocol-evidence.md`.

## New metadata-string observations

The assembly string heaps contain the following accessor/presence-name pairs:

| Property name | Accessor/presence strings observed |
|---|---|
| `Name` | `set_Name`, `get_HasName`, `hasName` |
| `CharacterSn` | `set_CharacterSn`, `get_HasCharacterSn`, `hasCharacterSn` |
| `CharacterDiy` | `set_CharacterDiy`, `get_HasCharacterDiy`, `hasCharacterDiy` |
| `FaceId` | `set_FaceId`, `get_HasFaceId`, `hasFaceId` |
| `HairId` | `set_HairId`, `get_HasHairId`, `hasHairId` |
| `Id` | `set_Id`, `get_HasId`, `hasId` |
| `Num` | `set_Num`, `get_HasNum`, `hasNum` |

The `CSItemUse` type name and serializer-like method names `MergeFrom` and `WriteTo` are also present in the same assembly string heap. The observations are consistent with generated message classes exposing field-presence accessors.

## What this adds—and what it does not

This narrows the next metadata task: inspect the generated message method/property metadata and the serializer implementation rather than searching only client call sites.

The string observations do **not** establish:
- exact declaring type for every accessor until method/property metadata is mapped;
- protobuf field numbers/tags;
- wire types;
- whether the serializer is standard protobuf or a project-specific compatible implementation;
- required/optional semantics at the protocol-validation level.

In particular, do not infer tag order from the property order in `LoginMod_OnCSCharacterCreate`, and do not infer tags from the order of strings in the PE file.

## Current implementation decision

No Android server parser or database handler was changed on the basis of these strings. Keep the v0.5.16 baseline intact until field tags, wire types, and response semantics are confirmed from serializer metadata or captured traffic.

## Next reverse-engineering step

1. Parse the CLI metadata tables for the hot-update assembly and map the accessor MethodDefs to their declaring TypeDefs and Property rows.
2. Locate the corresponding `MergeFrom`/`WriteTo` implementations and determine how field numbers are encoded.
3. Confirm field tags and wire types for `CSCharacterCreate` and `CSItemUse`.
4. Only then implement typed parsing and transactional persistence.
