# 2026-12-18 — Equipment inventory identity validation

## Issue found
The transactional equipment storage API accepted both a persistent `itemId` and a caller-provided `itemSn`, but its inventory lookup previously did not compare the stored item's SN with the supplied SN. A malformed or hostile request could therefore bind an owned inventory instance to a different item configuration.

## Fix
- Inventory lookup now also reads the authoritative `item_sn` from the owned `role_inventory` row.
- `equipInventoryItem` rejects the operation unless the stored item SN exactly matches the supplied item SN.
- Existing role ownership, single-instance count, transaction, stable item ID and slot uniqueness checks remain in place.

## Scope
This is a database-layer integrity fix. It does not add TCP dispatch for 37402/37403 or the 37401 response, and it does not replace source-backed level/profession/slot checks from `conf_Equipment`.

## Build
GitHub Actions should be checked for commit `a92d4b7f7e9c0e78848eda5b1f53bcf24309a31b`; no build success is claimed until that run completes.
