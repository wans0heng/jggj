# 2026-12-19 — Scene peer facing-state consistency fix

## Finding

In `GameTcpProtocolServer.handle()`, the `CS_SYNC_DIRECTION (61367)` branch updated the connection-local `currentDirX/Y/Z` values but did not refresh the `onlinePeers` snapshot. The snapshot is the source used when another role enters the same scene view. As a result, a role that turned after its initial scene publication could be represented to a later-arriving peer with its previous direction.

## Change

After decoding a valid direction update, the handler now calls `publishPeerState(roleId)`. This refreshes the published peer snapshot with the latest direction while retaining the existing scene, position, stats, and socket data. No wire format, message ordering, authentication behavior, or client payload was changed.

## Validation boundary

- Source change committed to `server-0.5.17-protocol-repair`.
- No dedicated socket-level regression test was added for this local closure state; CI compilation and existing test suite must be used to catch integration/build regressions.
- No claim of real-device same-screen orientation verification is made. A two-client test is still required to prove that a newly entering peer sees the updated facing direction.
