# 2026-12-17 — User-reported movement test and server persistence gap

Branch: `server-0.5.2-client-test-gateway`

## New real-device observation

The user confirms:
1. The client entered the game.
2. The main character model is visible.
3. The character responds normally to joystick movement.

This is user-reported evidence of functional local player control in the current test environment. It materially advances the milestone beyond scene rendering.

It does NOT by itself establish that the Android test server receives movement updates, validates them, persists coordinates, or restores the last position after reconnect.

## Source inspection

Inspected current branch files:
- `android-test-server/app/src/main/java/net/zxgl/testserver/GameTcpProtocolServer.kt`
- `android-test-server/app/src/main/java/net/zxgl/testserver/GameDatabase.kt`

### TCP behavior

The current dispatch table has handlers for 30101, 30201, 30203, 30207, 60002, 60043, 60099, 32901 and 65001. It has no identified movement/position-update handler. Unknown message IDs are only logged as `暂未实现客户端消息 msgId=...`.

Therefore, joystick movement may currently be handled locally by the Unity/client movement controller. We have not captured evidence that movement is synchronized to this test server.

### Persistence behavior

SQLite schema contains `role_state.payload BLOB`, but current code does not read or write a player transform/position there. The current scene-entry response still initializes the character at the configured fixed spawn position. No position save/restore path is present in the inspected code.

## Current milestone assessment

- Scene entry and visible character: user-confirmed.
- Local joystick movement: user-confirmed.
- Server-authoritative movement: not established.
- Position synchronization to server: not established.
- Position persistence and reconnect restoration: not implemented in inspected code.

## Next safe engineering steps

1. Inspect runtime server logs after a short movement test for unknown message IDs. This will tell us whether the client emits a movement-related TCP message on this connection.
2. If an unknown message appears, recover its exact client request/response schema from matching-build metadata/method bodies or packet evidence. Do not guess IDs or protobuf fields.
3. Add a role-bound movement handler only after message semantics are confirmed.
4. Add validated position persistence and scene re-entry restoration with an explicit SQLite migration.
5. Test moving, disconnecting, and re-entering to distinguish local movement from server persistence.

No APK source change is made in this audit; it records the newly confirmed user observation and the remaining code-level gap.
