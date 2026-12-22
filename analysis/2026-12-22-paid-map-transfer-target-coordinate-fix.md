# 2026-12-22 — paid map transfer target-coordinate fix

Branch: `server-0.5.17-protocol-repair`

## Live-log diagnosis

The 0.5.49 log records two inbound `30366` requests with transfer type 11. The Kotlin handler selected scene 301 but discarded the remaining target-list values and always used `SCENE_ENTRY_POINTS[301]` (1188.5, 51.30005, 1155.0). That exactly matches the spawn position seen in the log. The client paid-transfer protocol trace documents target_list as scene SN followed by X/Y/Z multiplied by 100.

## Fix

- Decode PAID_TRANSFER target_list[1..3] as world X/Y/Z divided by 100.
- Use the client-selected target position for type 11; do not silently substitute the scene entry point.
- Keep scene entry points for transfer types 1 and 2.
- Reject a paid request with missing or out-of-range coordinates instead of falsely logging a successful transfer.
- Log the complete target list, resolved destination, and position source.

Added unit coverage for centimeter scaling, missing coordinates, non-paid types, and out-of-range values.

No currency debit, price, inventory, item grant, equipment, task, dungeon, or line behavior was changed. No main-branch changes.
