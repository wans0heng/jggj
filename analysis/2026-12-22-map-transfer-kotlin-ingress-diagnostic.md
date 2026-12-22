# 2026-12-22 — Map transfer diagnosis without relying on original game source

Branch: `server-0.5.17-protocol-repair`

## User direction

The user has decided the recovered original game source is unreliable and should not be used for now. Do not base further fixes on it. The user also clarified there is no free-transfer allowance and the backpack has no teleport talisman.

## Fresh Kotlin server inspection

Inspected `GameTcpProtocolServer.kt` receive loop (around lines 1040–1055):
- Every inbound TCP frame is logged before dispatch as `TCP 收到 msgId=<id>, payload=<n> bytes`.
- The log is not limited to recognized messages. Therefore, if a different message ID is sent by the map UI during the captured session, it should still appear in the server log.
- The `CS_TRANSFER=30366` handler only runs when inbound message ID 30366 is received.
- Existing handler has no paid-currency check/deduction, but adding that now would not address the observed no-30366 case.

## Existing 0.5.49 live log evidence

The reviewed `888.txt` covers the user's reported attempt:
- role 1 was in scene 301, line 1;
- the TCP session was active and other inbound messages continued;
- there were zero inbound 30366 frames and zero 30367 responses.

This establishes only that the server did not receive the known transfer request during that capture. It does not establish the exact client-side cause.

## Next diagnostic, independent of the recovered source

Do not modify the transfer handler or currency balances yet. Obtain a fresh server log that begins immediately before the user taps the map destination and ends immediately after the prompt appears. Compare the inbound message IDs around that exact moment:
- If a new/unexpected message ID appears, inspect its payload and protocol handling.
- If no inbound frame appears at all, the block is before the TCP send path or the UI action is local-only.
- If 30366 appears, record transfer type and target list, then inspect the correlated server result.

For the client side, capture the exact clicked UI entry point and a screen recording of the prompt. No user-facing source-code assumptions are required.

No runtime code, currency values, inventory, or task logic changed in this diagnostic review.
