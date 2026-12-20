# 2026-12-18 — Equipment take-off bag notification

The 37403 handler now snapshots the equipped items in the requested slots before the SQLite transaction. After successful unequip, it looks up each returned persistent item ID in the updated inventory and emits `SCItemChange` (30001) as an add (`isNew=true`, `from=0`) before the 37401 equipment snapshot. This mirrors the original C# `GiveItem(..., from: 0)` behavior while preserving the database's original bag/page placement.

The notification is only emitted after the transaction succeeds. Missing returned inventory rows are skipped rather than fabricating item data.

Still outstanding: equipment attribute recomputation/push and 60025 model broadcast; 37402 put-on request and source-backed equipment eligibility catalog are not yet implemented.
