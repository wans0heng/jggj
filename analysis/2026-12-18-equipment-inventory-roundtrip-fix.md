# 2026-12-18 — Equipment inventory round-trip integrity follow-up

## Corrections made after reviewing the first persistence implementation
The first schema/transaction commit did not preserve the original bag coordinates of an equipped item. It also initially had an unequip row projection that did not include those coordinates. Both are corrected in the follow-up commits.

## Current schema behavior
- Database version is now 8.
- Fresh databases create `role_equipment` with `bag_type` and `page_id`.
- Upgrade from v6 to v7 creates the equipment table without those two columns, then v8 migration adds them. This avoids duplicate-column errors on a direct v6 -> v8 upgrade.
- Existing equipped rows receive safe defaults (bag_type=1, page_id=0) because the previous v7 schema did not store original coordinates.
- New equipment transfers store original bag_type/page_id alongside item identity.
- Replacing an occupied slot returns the old item to its own original bag coordinates.
- Unequipping restores the stored original bag coordinates and item identity.

## Source contract context
The uploaded `ZxGame/Equip.cs` handler uses `GiveItem(..., from: 0)` to return replaced or removed equipment to the bag, and `TakeItemById` to consume the new item. The Kotlin database implementation uses a transactional inventory/equipment transfer and retains persistent item IDs.

## Remaining limitations
This is still a database foundation, not a complete 37402/37403 TCP implementation. It does not yet apply `conf_Equipment` level/profession/slot validation or serialize 37401 and the 61351/60013/60025 refresh packets. Those must be ported from the supplied source and client protocol definitions before claiming end-to-end equipment support.

## Build verification
The earlier schema-v7 commit `fbeeebf` built successfully in Actions run 50205354331. This follow-up is being built separately; see the branch Actions history for the current commit.
