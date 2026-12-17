# Whole-project readiness audit: Android server integration blockers

Date: 2026-12-18
Source basis: direct inspection of the supplied `源码.zip` (7,044 ZIP entries), plus the existing Android host design notes in this project.
Scope: ZxGame, ZxGateway, ZxProtocol, ZxTools, ZxUiShell, data/config and Android integration.

## Executive result

The source contains a substantial .NET 8 game server implementation and data set, but it is not yet safe to host by directly invoking `Program.RunServerCore()` from the Android foreground service. The primary blocker is lifecycle ownership: the game TCP accept loop, AI loop, autosave loop, and in-process gateway are effectively process-lifetime loops with no coordinated cancellation/stop contract. Android service stop/restart and graceful backup therefore cannot be made reliable by a thin wrapper alone.

The existing Android app skeleton's `ServerRuntime` remains a placeholder and is not yet connected to these projects. The six-file session gate patch generated earlier is a separate patch bundle and is not merged into the supplied source tree.

## Project inventory

| Project | Target | Role | Android status |
|---|---|---|---|
| ZxProtocol | net8.0 | protobuf messages/runtime | portable in principle; must compile/test on target toolchain |
| ZxGame | net8.0 | TCP game server, DB, game logic | no Windows-only APIs found in scanned core, but lifecycle/path/network/native SQLite remain blockers |
| ZxGateway | net8.0 ASP.NET Core Web SDK | standalone HTTP gateway | separate process model; not the same as in-process raw TCP HTTP gateway |
| ZxTools | net8.0 | data/config tools | desktop/CLI utility, not part of Android runtime path |
| ZxUiShell | net8.0-windows WinForms | Windows admin UI | Windows-only; must not be referenced by Android runtime |

## Confirmed runtime topology

From `ZxGame/Program.cs`:
1. Optional self-test mode exits before server startup.
2. Runtime writes `zxgame_console.log` under `AppContext.BaseDirectory`.
3. Reads `s2c_template.txt` from `AppContext.BaseDirectory`.
4. Opens TCP listener on port 14001.
5. Initializes SQLite role DB and gift-code table.
6. Starts autosave, loads spawn/quest/protocol/game configuration, warms raw config index.
7. Starts local AdminTool on 127.0.0.1:14002.
8. Starts in-process GatewayHost on port 38880.
9. Starts AI loop on a background task.
10. Enters an infinite blocking `AcceptSocket()` loop; each client runs on a detached Task.

From `GatewayHost.cs`: gateway starts a detached task, creates a TcpListener on 0.0.0.0:38880, then loops forever in blocking `AcceptSocket()`. No public Stop/Dispose/cancellation API is present in the inspected source.

From `AutoSave.cs`: autosave starts a detached task and loops forever using `Task.Delay(ms)`, with no cancellation token or stop handle.

From `Scene.cs` and `Program.cs`: AI/background loops use recurring delays and are not connected to a shared host cancellation token. Delayed combat continuations can also outlive the session/service lifecycle.

## Android integration blockers (ordered)

### P0 — coordinated graceful shutdown is absent

- TCP listener accept loop has no cancellation token or retained listener handle for Stop.
- GatewayHost has no Stop API and owns a detached accept loop.
- AutoSaveLoop has no cancellation token; it can continue after service stop.
- AI loop has no shared cancellation token.
- Detached client tasks and delayed combat continuations need a bounded drain/close strategy.
- Current Android service's synchronous `OnDestroy -> StopAsync().GetAwaiter().GetResult()` would be unsafe if it directly wraps blocking runtime shutdown; shutdown must be asynchronous and idempotent.

Required design: introduce an explicit `GameServerHost`/runtime owner with `StartAsync(CancellationToken)` and `StopAsync(CancellationToken)`; retain listener references; stop accepting first; cancel loops; close active sockets; await client tasks with timeout; flush role state and SQLite; stop gateway/admin listeners; then dispose DB resources. Avoid running the desktop `Main` entrypoint on Android UI/service callbacks.

### P0 — writable data path is incorrectly coupled to application base directory

The server writes logs and resolves runtime files beneath `AppContext.BaseDirectory`, including:
- `zxgame_console.log`
- `s2c_template.txt`
- `data/server.json`
- `data/protocol_map.tsv`
- game configuration TSV files
- SQLite database path (RoleDb initialization)

Android APK install/base directories are not the correct mutable location. Introduce separate paths:
- immutable packaged assets (read-only, copied or streamed from Android assets as appropriate)
- app-private mutable data (SQLite, logs, backups, runtime state)
- export/import location (MediaStore/Downloads, via Android host)

Use a single injected `ServerPaths` abstraction rather than scattered `AppContext.BaseDirectory` assumptions. Verify every expected TSV/template is packaged into the Android app and can be opened from the chosen asset provider.

### P1 — SQLite native dependency must be proven on arm64

ZxGame references Microsoft.Data.Sqlite 9.0.0. The source archive does not prove that the Android arm64 native SQLite provider is packaged or loads. Test database create/open, schema migration, transactions, read/write, close/reopen, backup and restore on an arm64 device/emulator.

### P1 — network binding and address advertisement are desktop-oriented

- Game listener binds `IPAddress.Any:14001`.
- In-process Gateway binds `0.0.0.0:38880`.
- GatewayHost chooses a first non-loopback IPv4 interface heuristically and advertises it to clients.
- AdminTool binds loopback:14002.

On Android, Wi-Fi/mobile/VPN interfaces and address changes make the heuristic unreliable. Make advertised address and bind ports explicit runtime configuration; expose local/private address only when appropriate; do not treat the first active NIC as public IP. Verify client device can reach both HTTP gateway and TCP game port on LAN, including after Wi-Fi changes.

### P1 — separate gateway implementation ambiguity

There are two HTTP gateway paths:
- `ZxGame/GatewayHost.cs`: raw TcpListener embedded in game process on port 38880.
- `ZxGateway/Program.cs`: standalone ASP.NET Core Web SDK application.

The Android runtime integration must select one authoritative implementation and avoid port collision/double-start. Existing game core starts the in-process GatewayHost itself.

### P1 — startup failure and partial-start rollback

TCP listener starts before RoleDb and config initialization. Later initialization exceptions can leave a listening socket alive while startup has failed. Refactor startup into staged initialization with rollback/disposal; do not report service Running until DB, required configs, gateway and TCP listener are all in the intended state.

### P2 — logs and diagnostics

Core writes a file log under base directory and mirrors Console.Out. Android should inject an app-private log sink with rotation/size caps and expose a safe UI tail. Avoid writing tokens, credentials, query strings, or full client payloads. Keep verbose wire dumps opt-in and disabled in production.

## Existing patch status

- `zx-session-gate-patch-v1.zip` contains six changed source files and static assertions, but it is not merged into the source project tree and has not been compiled.
- Its session flags must be reconciled with the original `Session` type and all lifecycle loops before integration. In particular, autosave/AI selection guards must be checked in the actual merged files, not inferred from the patch README.
- The original archive baseline's autosave query currently selects `RoleId > 0 && Sock != null`; the baseline Session initializes `RoleId = 500`. Thus placeholder sessions can satisfy that filter unless the selected-role guard is merged and verified.
- The token/account audit findings remain: no source-backed cryptographic token verifier or real account credential store was found.

## Recommended next implementation sequence

1. Add a shared cancellation/lifecycle owner for TCP, gateway, admin, autosave, AI, and client tasks.
2. Add injected ServerPaths and Android asset/data adapters.
3. Validate SQLite provider and configuration asset loading on arm64.
4. Choose one gateway implementation and make bind/advertised IP explicit.
5. Merge the session-gate patch carefully, add executable tests for pre-login/role-selected gating, and run them on .NET 8.
6. Only then connect Android `ServerRuntime` to the host and perform device start/stop/restart/backup tests.
7. Continue separate client protocol/token reverse engineering; do not conflate session gating with real authentication.

## Validation boundary

This is a static source audit. No .NET compilation, unit test, integration test, Android packaging test, network test, or physical-device test was executed. It does not claim that the Android server can currently start or enter the game.
