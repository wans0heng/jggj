# 2026-12-18 — Equipment snapshot response serializer

## Source contract
The uploaded C# `Equip.cs` builds 37401 as:
- SC field 1: DEquipCommon
- DEquipCommon field 1: repeated DEquipSlotInfo
- DEquipSlotInfo fields: 1 slotId, 2 stateBits, 3 itemId, 4 itemSn, 5 refineLv (6 slotSettingType exists but is not required by the C# builder shown).

An empty touched slot is deliberately emitted with slotId and stateBits=0 so the client clears the removed equipment. If no slots exist, slot 0 is emitted to keep the nested list non-empty.

## Kotlin implementation
Added `scEquipmentSnapshot(roleId, touchedSlots)`, which reads persisted equipment from GameDatabase, sorts slots, includes touched empty slots, and serializes the verified nested 37401 structure.

## Not yet implemented
No 37402/37403 dispatch or equipment configuration validation is included in this commit. Attribute and model refresh (61351, 60013, 60025) also remain pending.
