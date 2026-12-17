# 2026-12-17 — Reconnect test confirms spawn-point reset

Branch: `server-0.5.2-client-test-gateway`

## User-reported reconnect result

After moving the character with the joystick and logging in again, the user reports that the character returns to the original spawn point.

This confirms that the current test flow does not restore the last locally observed position after reconnect. It is consistent with the inspected server implementation, which always builds the scene-entry position from the fixed scene spawn coordinate.

## Code evidence rechecked

- `GameTcpProtocolServer.scRoleEnterScene(roleData)` constructs the position vector with fixed values `(1188.5, 51.3000488, 1155.0)` and reuses it in the stage, scene-role, scene-object, and destination fields.
- `GameDatabase` has a `role_state.payload BLOB` column, but no current position read/write methods.
- The TCP dispatch table has no identified movement/position-update handler. Unknown message IDs are logged and otherwise ignored.

## What this proves—and what it does not

- User-confirmed: local joystick movement works.
- User-confirmed: after reconnect, the character is back at spawn.
- Source-confirmed: the server sends a fixed spawn position on scene entry and does not currently restore a saved transform.
- Not yet proven: whether the client sends movement updates at all, and whether any such updates reach this server.

The reconnect result is therefore not evidence of a server-side saved position; it is evidence that position restoration is not working in the current build.

## Next implementation gate

Do not invent a movement message ID or protobuf schema. First obtain the runtime server log after a short movement session and identify any unknown message IDs emitted by the client. Then recover the exact request schema from matching-build client evidence, implement role-bound position updates, add an explicit SQLite migration and transactional position storage, and restore the stored position in `scRoleEnterScene`. Finally verify persistence across both TCP reconnect and Android server-process restart.

No source code or APK was changed in this report-only commit.
