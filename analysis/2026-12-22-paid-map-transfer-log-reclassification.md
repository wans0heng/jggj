# 2026-12-22 — map-transfer log reclassification after user clarification

Branch: `server-0.5.17-protocol-repair`

## User clarification and screenshot

The user explicitly clarified that the 99.txt session tested **map teleport only**; no item-use or equipment-wear tests were performed.

The accompanying screenshot shows the world-map confirmation dialog:

`您的传送符不足，是否消耗1金子直接传送至目标点？`

This establishes that the client reached a paid-map-transfer confirmation prompt and that the displayed price is **1 金子**. It does not establish that the user pressed the dialog's confirm button, that a transfer request was sent, or that currency was charged.

## Reclassification of 99.txt

The 99.txt log contains no inbound `30366` (known world-map transfer request) or `30367` (its known response) in the captured window. It does contain unknown client messages:

- `30227`, payload 6 bytes, observed twice (first at 13:52:56.989; again at 13:53:29.627).
- `61368`, payload 0 bytes, observed at 13:52:56.991.
- `61369`, payload 0 bytes, observed more than once, including 13:52:57.570 and 13:53:32.743.

Because the user says this session contained only a map-teleport attempt, these IDs should now be investigated as possible traffic associated with the map UI / paid-transfer flow. Their timing makes them candidates, not confirmed transfer messages: the log does not prove which UI action emitted each message, and no protocol definition has yet been established for these IDs.

The previous interpretation that absence of `30002` and `37402` indicates missing item/equipment test traffic is not relevant to this capture. Those actions were not tested.

## Current conclusions

1. The screenshot confirms the client-side paid-transfer prompt and its displayed cost of 1 金子.
2. The server log still does not show a `30366` request, so the known Kotlin transfer handler was not reached through that protocol in this capture.
3. Do not change the server transfer handler, currency debit, transfer allowlist, or generic protocol map based only on temporal proximity.
4. Next source investigation should identify the declarations, client callers, and payload contracts for `30227`, `61368`, and `61369`, then compare them with the map selection and confirmation callbacks.
5. A decisive runtime capture should distinguish opening/selecting the destination from pressing **确定** in the paid-transfer dialog. If the user has not yet pressed 确定, the existing log may only cover the prompt stage. If they have, capture the exact tap time and all subsequent inbound/outbound traffic.

No runtime code, currency, inventory, transfer policy, task logic, or release asset was changed by this clarification review.
