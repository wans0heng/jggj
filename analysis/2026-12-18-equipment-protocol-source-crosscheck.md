# 2026-12-18 — Equipment protocol contract cross-check from supplied C# source

## Original request/response contracts

The supplied `ZxProtocol/Messages` classes confirm:
- `CSPutOnEquipment`: MessageID 37402; field 1 repeated int64 `itemId`; field 2 repeated int32 `pos`; field 3 optional enum `curEquipSlot`.
- `CSTakeOffEquipment`: MessageID 37403; field 1 repeated int32 `pos`; field 2 optional enum `curEquipSlot`.
- `SCPutOnOrTakeOffEquipment`: MessageID 37401; field 1 nested `DEquipCommon`.
- `DEquipSlotInfo` fields, as documented in `ZxGame/Equip.cs`: 1 slotId, 2 stateBits, 3 itemId, 4 itemSn, 5 refineLv, 6 slotSettingType.

## Original C# server behavior

`ZxGame/Equip.cs` implements:
- Item ID lookup against the role's inventory; resolve item SN to equipment configuration.
- Reject non-equipment, insufficient use level, profession mismatch, and invalid slot.
- Resolve authoritative equipment position from `conf_Equipment.pos`; request position is only a fallback.
- Replace an occupied slot by returning the previous item to inventory; consume the newly equipped item.
- Persist player state after the operation.
- Return a full equipment slot snapshot in 37401, including explicit empty entries for touched slots so the client clears removed equipment.
- Recalculate and push attribute messages 61351 and 60013 when equipment changes.
- Push 60025 model update after equipment changes.
- On take-off, remove each requested slot and return its item to inventory, then persist and send the same full slot snapshot.

## Current Kotlin branch gap

The Android Kotlin server currently has no 37402/37403 dispatch constants or equipment state table/API in `GameDatabase`. Its SQLite schema persists role inventory but not equipped-slot ownership. A correct port therefore requires a migration and transactional operation that moves an item between `role_inventory` and a new role-equipment table; simply echoing 37401 would risk item duplication/loss and would not survive restart.

The current Kotlin `GameTcpProtocolServer` also builds role attributes from a fixed 33-value response and does not share a configuration-backed equipment attribute pipeline. The original C# server's 61351/60013 and 60025 side effects cannot safely be copied until the corresponding Kotlin serializers and equipment config projection are implemented.

## Next safe implementation sequence

1. Import a minimal, reviewed `conf_Equipment` projection containing SN, pos, useLevel, profession and baseAttr/baseAttrSectionMin.
2. Add a versioned SQLite `role_equipment` table with unique (role_id, slot_id) and unique item_id constraints.
3. Implement transactional put-on/take-off that verifies role ownership, item inventory membership, item config, level/profession, and slot; returns replaced/taken-off items to inventory in the same transaction.
4. Serialize 37401 using exact DEquipCommon/DEquipSlotInfo fields and explicit empty touched slots.
5. Only after verifying the client's exact 60013/61351/60025 response schemas, add attribute/model refresh.
6. Test restart restoration, replacing an occupied slot, invalid item ID, insufficient level, profession mismatch, and taking off multiple slots.

No speculative field numbers or success packet behavior should be added before those serializers are verified.
