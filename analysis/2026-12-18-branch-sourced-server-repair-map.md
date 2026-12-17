# Branch-sourced repair plan and evidence map

Date: 2026-12-18
Target branch: `zx-android-server-standalone`

The user requires that remaining server defects be repaired from files already present in this repository's project branches. This note records which branch files are valid sources and which must remain test-only. It is not a claim that every defect is already fixed.

## Branch inventory and intended reuse

| Branch | Reusable project files / evidence | Integration rule |
|---|---|---|
| `zx-android-server-standalone` | `zx-android-server-app/ServerRuntime.cs`, `ServerForegroundService.cs`, `ServerPaths.cs`, `DownloadBackupStore.cs`, `Protocol/TcpFrameCodec.cs`, `Protocol/TcpFrameAccumulator.cs`; analysis and workflow assets | Android host baseline; replace placeholder runtime with the actual ZxGame host and retain the existing app-private storage/backup model. |
| `android-server-port-zx-source` | Android host project and TCP frame codec/test assets | Reuse frame-boundary behavior and its tests; do not replace the full ZxGame core with a diagnostic shell. |
| `server-0.5.2-client-test-gateway` | `android-test-server/.../ClientGatewayProtocol.kt`, `GameTcpProtocolServer.kt`, `GameDatabase.kt`, `OriginalUpdateProtocol.kt`; `analysis/2026-12-17-account-login-role-persistence-architecture.md` | Use as protocol behavior and test fixture reference. It explicitly describes a test-only server and fixed local ticket; never treat it as production authentication or the full game implementation. |
| `server-0.5.1-tcp-diagnostic` | `android-test-server/.../TcpFrameDiagnosticServer.kt` and diagnostics | Use to reproduce/diagnose TCP framing and client connectivity only. |
| `feature/original-resource-update` | `OriginalUpdateProtocol.kt`, `ResourceCatalog.kt`, `ResourceManagerActivity.kt`, `AppFileManager.kt` | Selectively reuse original resource manifest/range-serving behavior. Do not wholesale merge this branch because it omits unrelated server modules. |
| `main` | Repository history/reference | Reference only; no blind merge. |

## Defect-to-source mapping

1. **Android runtime still placeholder in the original host baseline**  
   Source: standalone branch `ServerRuntime.cs` and `ServerForegroundService.cs`; target implementation is the integrated ZxGame `Program.StartServerAsync/StopServerAsync`. The foreground service must await shutdown without synchronously blocking Android lifecycle callbacks.

2. **TCP frame compatibility and stream fragmentation**  
   Source: Android-port branch `Protocol/TcpFrameCodec.cs`, `TcpFrameAccumulator.cs`, and its TCP frame tests; diagnostic branch `TcpFrameDiagnosticServer.kt`. Preserve the game core's 8-byte big-endian frame header and test partial header/body, multiple frames per read, invalid lengths, and disconnects.

3. **Login and session ownership**  
   Source: `server-0.5.2-client-test-gateway` `GameTcpProtocolServer.kt` and `GameDatabase.kt`, plus repository analyses `2026-12-17-account-login-role-persistence-architecture.md`, `2026-12-17-cslogin-token-field-and-tcp-validation-gap.md`, and `2026-12-17-tcp-active-role-session-binding-audit.md`. Adopt per-connection account/role state gates and durable account/role ownership checks. The branch's fixed `zx-local-test-ticket` is explicitly test-only and cannot be promoted as production auth.

4. **Account/role persistence**  
   Source: branch `GameDatabase.kt` and its documented SQLite schema/transaction patterns; adapt to the existing ZxGame `RoleDb` schema rather than running two competing databases. Keep account, server and role ownership consistent across HTTP login, TCP login, role list, create and enter-world.

5. **Original resource update and large-file delivery**  
   Source: `feature/original-resource-update` and `server-0.5.2-client-test-gateway` `OriginalUpdateProtocol.kt` / `ResourceCatalog.kt`. Reuse only verified manifest files and byte-range semantics; do not fabricate opaque client manifests.

6. **Backup and restore**  
   Source: standalone branch `DownloadBackupStore.cs` and resource/backup assets in the project branches. Validate SQLite consistency and restore before exposing it as a complete backup feature.

7. **Gateway/Admin shutdown and worker cleanup**  
   Source: Android service lifecycle pattern in standalone branch and socket tracking pattern in `GameTcpProtocolServer.kt`. All accept loops and active client sockets must close on stop; worker completion must be awaited where possible.

## Authentication boundary

The repository's own 0.5.2 architecture audit explicitly says the observed client protocol does not prove a password-registration request. Its gateway ticket is a fixed local test value. Therefore the safe branch-derived implementation is a clearly labeled local test identity mode with strict TCP session binding. Production authentication requires a verified trusted identity/token issuer and client-compatible validation contract; inventing credentials or accepting arbitrary UID/token would be a false fix.

## Verification required before calling the server repaired

- Compile all C# projects and the Android `net10.0-android` arm64 target.
- Run TCP frame tests and protocol golden tests.
- Exercise HTTP version/login/role-list/resource routes against the same configured server identity.
- Exercise TCP login -> role query/create -> role login -> scene bootstrap, including pre-login rejection and cross-account role rejection.
- Restart the foreground service and verify SQLite role persistence and clean listener/socket shutdown.
- Install and test the generated APK on arm64 Android.

Until those checks run successfully, describe the result as source-integrated, not build-verified or game-ready.
