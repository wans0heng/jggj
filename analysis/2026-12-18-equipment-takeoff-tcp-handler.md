# 2026-12-18 — TCP 37403 equipment take-off handler

## Implemented
- Registers client request 37403 in the TCP dispatch.
- Reads repeated slot IDs from field 1 using the packed/unpacked protobuf reader.
- Drops invalid non-positive slot IDs, deduplicates and caps the request at 32 slots.
- Calls the transactional SQLite `unequipSlots` operation.
- On success sends 37401 using the persisted full equipment snapshot and includes requested slots so the client clears emptied positions.
- Logs empty requests and database failures.

## Limits
This handler does not yet send bag item delta notifications for returned equipment. It also does not recalculate/push attributes or broadcast 60025 model updates. Those are required before treating equipment removal as fully client-synchronized. Request field 2 (optional current equipment tab) is intentionally ignored because the database currently models one equipment set.
