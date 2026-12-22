# 2026-12-22 — Inbound TCP diagnostic coverage audit

Branch: `server-0.5.17-protocol-repair`

## Files inspected

- `android-test-server/app/src/main/java/net/zxgl/testserver/GameTcpProtocolServer.kt`
- `android-test-server/app/src/main/java/net/zxgl/testserver/ServerLog.kt`

## Verified receive-path behavior

In `GameTcpProtocolServer.kt`, each complete inbound frame is decoded into:
- message ID from the 4-byte header;
- payload bytes using the frame length.

Before the message dispatch `when (messageId)`, the server calls:
`ServerLog.add(context, "TCP 收到 msgId=$messageId，payload=${payload.size} bytes")`.

Thus the receive log is not restricted to recognized application messages. A previously unknown message ID arriving during the map click should still be visible.

## Log filtering and retention

`ServerLog.shouldRecord` suppresses only:
- inbound movement input `60102`;
- outbound movement sync `60103`;
- the matching character movement input diagnostic line.

It does not suppress arbitrary inbound message IDs.

The log implementation keeps at most 500 in-memory lines, rotates/truncates a daily file above 256 KiB, caps aggregate retained log files at 2 MiB, and expires old files after seven days. Export the log immediately after a reproduction to reduce the chance that the relevant window is displaced by later activity.

## Important limitation

The generic receive line records the message ID and payload length, not the payload bytes. This is intentional safer default behavior: indiscriminately logging all payloads could expose authentication or account data.

If a fresh reproduction shows a new message ID at the click timestamp, add a narrowly scoped decoder or redacted payload diagnostic for that exact message only. Do not log all TCP payloads.

## Consequence for the current transfer symptom

The reviewed 0.5.49 capture showed no inbound 30366 and no 30367. With the receive-path behavior above, that means no known CSTransfer frame reached the server in that captured window. It does not identify the exact client-side gate. If the next capture shows no inbound frame at the prompt timestamp, server-side transfer handler changes remain unjustified.

## Change boundary

Documentation only. No runtime code, log behavior, client patch, APK, transfer policy, currency, inventory, task, or release asset changed. No main-branch change.
