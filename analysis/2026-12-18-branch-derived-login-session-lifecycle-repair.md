# Branch-derived login/session and lifecycle repair pass

Date: 2026-12-18
Target: `zx-android-server-standalone`

This pass applies implementation patterns from `server-0.5.2-client-test-gateway` to the full C# ZxGame core, rather than replacing the core with the branch's explicitly test-only Kotlin stub.

## Applied to the local integration source tree

### 1. TCP account and role state boundaries
- Session starts with role ID 0 and no account/role authorization.
- Messages requiring account login are rejected before CSLogin/reconnect.
- Gameplay messages are rejected until the socket has successfully selected and loaded an owned role.
- Role creation persists the role but does not implicitly activate it; CSCharacterLogin is still required.
- Character login now resolves the requested role ID without first writing it into the session. A missing/foreign role cannot leak into disconnect-save cleanup.
- Reconnect resets stale authorization first and activates the role only after its persisted state has loaded.
- CSLogin token and UID are redacted in diagnostic logs.

### 2. Local gateway ticket validation boundary
- The current in-process GatewayHost issues a short-lived `zxlt2` local-test ticket.
- CSLogin now checks the ticket structure, UID binding, issue/expiry window and local gateway marker before accepting the local test handshake.
- This is deliberately a local test ticket, not a cryptographic production identity provider. Production auth remains unresolved.

### 3. Listener and worker shutdown
- Main TCP client worker tasks are tracked and drained after listener shutdown.
- Gateway tracks active sockets and closes them during stop.
- Admin tracks active TCP clients and closes them during stop.

### 4. Port configuration consistency
- Gateway login and server-list payloads now use the configured TCP port instead of hard-coded 14001.
- Gateway/Admin listener log lines report configured ports.
- Host options validate paths, port ranges and duplicate listener ports before startup.

## Source evidence used
- `server-0.5.2-client-test-gateway/android-test-server/app/src/main/java/net/zxgl/testserver/GameTcpProtocolServer.kt`: per-TCP-connection account/role state and ownership gate.
- `.../ClientGatewayProtocol.kt`: root login response must include the selected server fields and role list is account-scoped.
- `analysis/2026-12-17-account-login-role-persistence-architecture.md`: fixed test ticket is not production auth.
- `server-0.5.1-tcp-diagnostic`: TCP framing/connection diagnostic reference.
- `zx-android-server-standalone/zx-android-server-app`: foreground service and app-private path baseline.

## Verification boundary
Static source assertions and ZIP integrity checks are run for this package. The environment has no .NET SDK/compiler, so no C# compile, Android arm64 build, runtime integration test or device test is claimed.
