# Android host to V8 game-core integration gate

Date: 2026-12-18
Branch: `zx-android-server-standalone`
Evidence: Build 91 lifecycle audit artifact, extracted V8 source files, and current Android host sources.

## Confirmed integration gap

The Android app project references `ZxGame.csproj` and `ZxProtocol.csproj`, and CI successfully compiles/publishes both assemblies. However, `zx-android-server-app/ServerRuntime.cs` remains a placeholder:

- `StartAsync` creates the app-private directory structure and changes a state integer.
- It does not construct `ZxGame.ServerHostOptions`.
- It does not call `ZxGame.Program.StartServerAsync`.
- `StopAsync` only changes state/logs and does not call `ZxGame.Program.StopServerAsync`.

Therefore a successful APK build is not a running game server.

## V8 core lifecycle already present

The Build 91 artifact contains the following APIs in `ZxGame/Program.cs`:

- `Program.StartServerAsync(ServerHostOptions, CancellationToken)`
- `Program.StopServerAsync()`
- `Program.StopServerCoreAsync()`

The core owns a TCP listener (default 14001), tracks active sockets and client workers, starts AutoSave, AI, Admin and Gateway, and attempts to drain workers during stop. `GatewayHost.Start()` binds synchronously (default 38880), and `GatewayHost.Stop()` closes its listener and active sockets. AutoSave and AI loops accept cancellation tokens. Admin binds only to loopback (default 14002).

`ServerHostOptions` exposes ContentRoot, DataRoot, LogRoot, ports, and EnableGateway/EnableAdmin.

## Android integration blockers before calling StartServerAsync

1. **Content deployment is not defined.** The current Android csproj has no AndroidAsset/AndroidResource item group. The workflow extracts the integration ZIP into the CI workspace but does not copy game data/config files into the APK.
2. **Content inventory is not yet recorded.** Build 91 source audit included code files only. A follow-up CI step now records all non-code files under ZxGame, including relative paths and sizes, to a downloadable artifact.
3. **Path semantics need validation.** `ServerEnvironment` reads `ZX_CONTENT_DIR`, `ZX_DATA_DIR`, and `ZX_LOG_DIR`. `Program.StartServerAsync` sets these before starting core. The Android app must stage immutable content under a private read-only-by-convention directory and use separate writable data/log directories.
4. **Gateway advertised address.** Gateway currently uses `ZX_PUBLIC_IP` or desktop interface heuristics, with `10.0.2.2` as fallback. Android LAN clients require an explicit reachable address; the app should not guess one silently.
5. **Startup/shutdown concurrency.** Android service cancellation and repeated start/stop need an owned runtime task and a serialized state transition. Do not dispose the lifetime CTS while the startup task is still observing it.
6. **Database provider runtime test.** CI has a high-severity SQLitePCLRaw advisory warning; Android ARM64 SQLite open/write/close must be smoke-tested on device before production use.

## Safe next implementation sequence

1. Complete the content inventory and identify the exact minimal required runtime data/config files from source references.
2. Add those verified files as Android assets (or implement a deterministic first-run staging/download flow); fail startup with a clear missing-file report rather than launching with incomplete content.
3. Implement `ServerRuntime` as the sole owner of a `Program.StartServerAsync` task, with explicit paths, explicit LAN-advertised IP configuration, and a serialized/cancellable Stop path calling `Program.StopServerAsync`.
4. Add static regression checks for start/stop wiring and path separation.
5. Build ARM64 APK, then perform device smoke tests for DB initialization, TCP 14001, Gateway 38880, clean stop/restart, and LAN reachability.
6. Only after these gates, test HTTP login, TCP CSLogin, character query/create/login, and scene entry using captured client-compatible frames.

## Important limitations

- No claim is made that the current APK accepts clients.
- No production account authentication is present; the local gateway ticket is explicitly a development compatibility ticket.
- A successful Android publish is a packaging/compile result, not an Android runtime test.
