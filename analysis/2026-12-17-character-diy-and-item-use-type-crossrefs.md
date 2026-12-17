# 2026-12-17 Additional message-type cross references: character customization and item use

Branch: `server-0.5.2-client-test-gateway`

## Evidence inspected

- Mono/.NET hot-update assembly string heap:
  `unity-analysis/exports/a9902510919229aa1a20578c3c96d037_ILProject`
- Type inventory:
  `ilproject-decompiled/77eb65ae9af4eecc.types.txt`
- ClientPatch diagnostic source:
  `clientpatch-decompiled/sources/fc9fd32cb10817e2f0410974d1f4576dc44992a9569a068c56af21f8f2eb34ee.ClientPatch.DiagnosticPatch.cs`

## 1. Character customization has a dedicated message data type candidate

The type inventory explicitly lists `GOEGame.Message.DCharacterDiy`.

The hot-update assembly string heap contains:
- `DCharacterDiy`
- `set_CharacterDiy`
- `get_HasCharacterDiy`

Together with the previously confirmed `LoginMod_OnCSCharacterCreate` assignment to `CSCharacterCreate.CharacterDiy`, this is strong cross-reference evidence that character customization is represented by a dedicated message data object rather than a plain string field.

However, this string/type cross-reference does not yet prove the exact declaring message type, nested field layout, or serialized tag. Do not flatten `CharacterDiy` into a guessed scalar or JSON field.

## 2. Item-use response path is now identified by name

The type inventory lists both:
- `GOEGame.Message.CSItemUse`
- `GOEGame.Message.SCItemUse`

The assembly string heap also contains `OnSCItemUse` and `CSItemUse`. This adds evidence that the client has a named response handler for item-use, in addition to the already confirmed diagnostic request construction (`Id=item.Info.ItemId`, `Num=1`).

This still does not establish the numeric request/response message IDs, protobuf field tags, response payload fields, or server-side item-consumption rules.

## 3. Metadata string offsets recorded for follow-up

In the first hot-update assembly, the relevant UTF-8 string offsets include:

| String | File offset |
|---|---:|
| `set_Id` | `0xA4DECA` |
| `get_HasId` | `0xA50895` |
| `set_FaceId` | `0xA4E28A` |
| `set_HairId` | `0xA5078A` |
| `set_Name` | `0xA764C3` |
| `get_HasName` | `0xA78B86` |
| `OnSCItemUse` | `0xA87226` |
| `CSItemUse` | `0xA87232` |
| `set_CharacterSn` | `0xABFE9B` |
| `set_Num` | `0xAB9F1A` |
| `get_HasNum` | `0xABBA81` |
| `DCharacterDiy` | `0xB1F34C` |
| `set_CharacterDiy` | `0xB1F36B` |
| `get_HasCharacterDiy` | `0xB1F38A` |

These are string-heap file offsets, not MethodDef tokens or field numbers.

## 4. Current conclusion and next step

The new cross-references strengthen the type-level map:

- Character creation: `CSCharacterCreate` with a dedicated `DCharacterDiy` customization data type candidate.
- Item use: `CSItemUse` request and `SCItemUse` response, with a named client response handler.

No message IDs, field tags, wire types, or payload schema have been inferred from string offsets. No server code or APK was changed.

Next, the CLI metadata tables must map these strings to concrete TypeDef/MethodDef/Property rows and then trace the generated `MergeFrom`/`WriteTo` implementation.
