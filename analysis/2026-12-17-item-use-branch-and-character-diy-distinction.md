# 2026-12-17 Diagnostic item-use branch behavior and CharacterDiy type distinction

Branch: `server-0.5.2-client-test-gateway`

## 1. CSItemUse is conditional, not a universal item-use packet

Compared five available decompiled `ClientPatch.DiagnosticPatch.cs` variants. Four variants contain the same relevant `HandleItemUse(ItemInfo item)` branch (the fifth available source has no matching handler body).

Observed logic:

1. Read `item.ItemConfig.useEffect` when item/config are non-null.
2. If the array is non-empty and `useEffect[0] == "acceptQuest"`, send `CSItemUse` with:
   - `Id = item.Info.ItemId`
   - `Num = 1`
   Then return `true`.
3. Otherwise call `TreasureBoxClient.Instance.Open(item)`.
4. If that returns false, call `BottleClient.Instance.Open(item)`.

This proves only the behavior of this ClientPatch diagnostic override. It does not prove that every normal game item-use route follows the same branch, nor does it establish server-side handling.

### Server implication

Do not route every item action through a generic `CSItemUse` handler. First classify item behavior from configuration and the original client call graph. For the confirmed `acceptQuest` path, the request likely represents quest acceptance via an item, but the server-side semantic effect and response must still be established from the original protocol.

## 2. Distinguish the two CharacterDiy types

The type inventory contains both:

- `GOEGame.CharacterDiy`
- `GOEGame.Message.DCharacterDiy`

These are distinct fully-qualified types in different namespaces. The login hot-update IL sets `CSCharacterCreate.CharacterDiy` using an argument, and the message type inventory separately lists `GOEGame.Message.DCharacterDiy`.

The available evidence does not yet prove whether the gameplay-layer `GOEGame.CharacterDiy` is converted into `GOEGame.Message.DCharacterDiy`, nor does it expose the members/field layout of the message DTO. Avoid treating the two names as interchangeable.

## 3. What remains unavailable in the inspected exports

The current type inventory is a name list, not a field/property dump. The local exports inspected here do not provide readable members for `GOEGame.Message.DCharacterDiy`, nor a decompiled `OnSCItemUse` method body. The earlier string-heap offsets are not metadata tokens and cannot be used as protobuf field tags.

No numeric field tags, wire types, item-use message IDs, or response payload semantics are inferred in this report.

## 4. Implementation status

No Android server code or APK was changed. Keep v0.5.16 as the known build baseline.

Next useful targets:
- extract full TypeDef/Field/Property/Method metadata for `GOEGame.Message.DCharacterDiy`;
- locate the conversion from `GOEGame.CharacterDiy` to the message DTO;
- recover the actual `OnSCItemUse` handler body and its message registration/ID mapping;
- map quest-item acceptance to the corresponding quest state transition before implementing item consumption.
