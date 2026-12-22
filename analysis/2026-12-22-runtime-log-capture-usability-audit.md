# 2026-12-22 — Runtime log capture usability audit

Branch: `server-0.5.17-protocol-repair`

## Files inspected

- `android-test-server/app/src/main/java/net/zxgl/testserver/MainActivity.kt`
- `android-test-server/app/src/main/java/net/zxgl/testserver/ServerLog.kt`

## Confirmed capture behavior

- The home screen refreshes the visible log every 1.5 seconds while the activity is resumed.
- The “复制日志” action copies `ServerLog.getText()` to the clipboard.
- The copied text is the retained in-memory log window, currently capped at 500 lines; it is not an unlimited export of all historical daily files.
- The “清空” action deletes retained log files, so it must not be pressed before a reproduction is copied.
- The server logger also rotates/truncates daily files and applies aggregate retention limits; the prior inbound TCP audit documents those limits.

## Recommended exact capture sequence

1. Open the server app home screen and confirm the service is running.
2. Do not press “清空” once the session has begun.
3. Reproduce only once: start from before tapping the map destination, tap it, and wait until the “需要金叶子” prompt appears.
4. Return to the server app and immediately tap “复制日志”.
5. Paste the copied text into the conversation without editing out the timestamps or TCP message lines.
6. If the log is long, retain at least the lines from the last successful inbound packet before the tap through the first inbound packet after the prompt.

This sequence uses the current app UI and does not require a new APK or any code changes.

## Diagnostic interpretation

- If the TCP connection remains active and unrelated inbound frames continue around the tap, but no inbound frame appears at the prompt timestamp, the failure is before a complete application frame reaches the server. This narrows the location to client-side UI/gating or pre-send/socket code; it does not identify a particular local condition.
- If a different inbound ID appears, the generic log is enough to identify the ID and payload length, after which a narrow, redacted decoder can be added for that ID.
- If 30366 appears, inspect its type and target values and correlate the server response.

## Change boundary

Documentation only. No runtime code, log retention behavior, client APK, server APK, transfer policy, currency, inventory, task, or release asset changed. No main-branch change.
