# 2026-12-18 CSPutOnEquipment 37402 handler

## Implemented

- Added request message ID 37402 and a TCP dispatch handler.
- Reads repeated item IDs from protobuf field 1 and requested positions from field 2. The shared parser accepts packed and unpacked integer encodings.
- Resolves each item ID against the role's persisted inventory row; rejects missing rows, equipped-bag rows, and stacks other than one.
- Resolves item SN through EquipmentCatalog; checks required level and maps the role's trans-job SN to the base profession before applying the equipment restriction.
- Uses the configured equipment position where present, with the request position as fallback.
- Calls GameDatabase.equipInventoryItem, which performs the inventory/equipment swap transactionally and preserves persistent item identity and the replaced item's original bag coordinates.
- Sends inventory deletion/addition notifications and the 37401 equipment snapshot after successful changes.

## Deliberate current limits

- The checked-in equipment.tsv is a starter/test subset copied from the supplied source's equipment.tsv (level-1 rows and selected generic starter entries), not the complete 6,108-row client catalog. Equipment SNs absent from this subset are safely rejected.
- This handler does not yet recalculate equipment-derived HP/MP/attack/defense attributes or broadcast the live 60025 model update. Login model snapshot and 37401 slot state are separate existing paths.
- No APK build result is claimed by this change. The repository workflow is configured to build on pushes affecting android-test-server/app; its run status must be checked independently.

## Source references

- Client source: ZxGame/Equip.cs (HandlePutOnEquipment)
- Client protocol: ZxProtocol/Messages/CSPutOnEquipment.cs
- Equipment position/level/class fields: ZxGame/data/equipment.tsv
- Role profession mapping: conf_TransJob.tsv, represented by data/trans_job_basic.tsv
