# 2026-12-17 — Movement and position-sync readiness audit

Branch: `server-0.5.2-client-test-gateway`

## New real-device milestone (user-reported)

The user reports that the client has entered the game and can see the player character model. This is meaningful live-device evidence that the login/role/scene bootstrap is functioning far enough to render the main character in the user's current test setup.

This is a user-reported observation, not an independently captured packet trace or a claim that movement synchronization has been tested.

## Current server implementation inspection

Inspected:
- `android-test-server/app/src/main/java/net/zxgl/testserver/GameTcpProtocolServer.kt`
- `analysis/client-network-findings.md`
- `analysis/client-protocol-message-schemas.txt`
- `analysis/2026-12-17-scene-entry-protocol-and-empty-replies-audit.md`

The TCP dispatch table currently handles:
- 30101 account login
- 30201 character query
- 30203 character create
- 30207 character login
- 60002 scene objects in view
- 60043 scene sub-line query
- 60099 sub-line load query
- 32901 magic info query
- 65001 diagnostic patch test

There is no movement/position-update request handler in the current dispatch table. The default branch only logs `暂未实现客户端消息 msgId=$messageId`; it does not decode, acknowledge, persist, or broadcast an unknown message.

The current scene bootstrap constructs a fixed spawn position (1188.5, 51.3000488, 1155.0), direction (0,0,1), and speed 5.0. Those are initial scene values only; they are not a movement synchronization implementation.

## What is established vs. missing

Established:
- User reports seeing the player character in the loaded game scene.
- DVector3 wire schema is confirmed from exact-build ARM64 code: X/Y/Z are fields 1/2/3, fixed32 float.
- Scene bootstrap and scene-ready message path are implemented sufficiently for the user's reported visible-character result.

Not established:
- Client movement request message ID.
- Movement payload schema (position, direction, speed, movement state, timestamps/sequence, etc.).
- Whether movement is client-authoritative or server-authoritative.
- Required response/acknowledgement message and whether other clients/actors need a broadcast.
- Whether the client sends movement packets continuously, on input edges, or through a different sync subsystem.
- Position persistence and reconnect/re-entry restoration.

## Safe next implementation sequence

1. Obtain the actual movement packet ID and field schema from a matching-build client method body, message metadata, or a packet trace from the running test session.
2. Add a narrowly scoped decoder and validation for the confirmed request; bind it to the authenticated active role, not a client-supplied arbitrary role ID.
3. Persist the authoritative position in role state only after confirming coordinate units, scene ID, and movement semantics.
4. Implement only the response/broadcast behavior supported by client evidence.
5. Build a new version and verify movement on-device, including reconnect/re-entry.

Do not guess a message ID or protobuf field layout. The current evidence is insufficient to safely implement a movement handler without risking a client disconnect, frozen movement, or corrupt position state.

## Current conclusion

The project has reached a visible-character in-game milestone, but movement and position synchronization remain unimplemented/unverified in the Android test server. The next blocker is protocol evidence for the client's movement request and its response semantics, not another scene-entry payload change.
