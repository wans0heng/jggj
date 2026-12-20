# 2026-12-18 — Equipment persistence foundation (Kotlin)

## Source-backed contract
The uploaded source archive confirms:
- `CSPutOnEquipment` request 37402: field 1 repeated int64 item IDs, field 2 repeated int32 suggested slot positions, field 3 optional EEquipSlot.
- `CSTakeOffEquipment` request 37403: field 1 repeated int32 slot positions, field 2 optional EEquipSlot.
- `SCPutOnOrTakeOffEquipment` response 37401: field 1 nested DEquipCommon.
- `DEquipSlotInfo`: field 1 slotId, 2 stateBits, 3 itemId, 4 itemSn, 5 refineLv, 6 slotSettingType.
- Original C# `Equip.cs` uses `conf_Equipment.pos` as authoritative slot, checks useLevel/profession, returns replaced equipment to bag, consumes the newly equipped item, explicitly includes cleared slots, and refreshes attributes/model.

## Kotlin implementation in this commit
- SQLite schema version advanced from 6 to 7.
- Added `role_equipment` with item identity, role ownership, slot, item SN, quality and refine level.
- Added explicit migration without dropping existing account, role, inventory, currency, quest or position data.
- Added transactional APIs to move one non-stackable inventory instance into a slot, return a replaced item to inventory, list equipped state, and unequip multiple slots back to inventory.
- Item IDs remain stable across the inventory/equipment boundary.
- Operations reject stack counts other than one; no stack splitting or item identity fabrication.

## Deliberate scope boundary
This commit is the persistence foundation only. It does not yet register TCP dispatch for 37402/37403, serialize 37401, load the full `conf_Equipment` catalog, or refresh derived attributes/model. Those are separate follow-up steps; no claim of working in-game equipment is made yet.

## Build
GitHub Actions run 50205354331 was triggered for commit `fbeeebf`. Build result is pending at the time this note is written.
