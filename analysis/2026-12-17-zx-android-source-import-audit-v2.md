# C# source package import audit — 2026-12-17

## Package inventory

The uploaded `源码.zip` was inspected directly in the current workspace.

- ZIP entries: 7,044
- Uncompressed package size: about 555.2 MB
- `ZxGame`: 2,902 entries including build output; safe source/config selection contains 150 C# files, 615 TSV files, one JSON file and one project file (about 48.9 MB).
- `ZxProtocol`: 2,039 entries including build output; safe source selection contains 1,985 C# files and one project file (about 5.8 MB).
- Selected runtime source/config set: 2,753 files, about 54.7 MB before Git object compression.

The above is a ZIP inventory, not a claim that these files have been imported into GitHub.

## Never import

The package contains `gateway.pfx`, SQLite/database files, `bin/`, `obj/`, executable/library/debug artifacts and developer scripts. These are excluded from source import. In particular:
- Do not commit `gateway.pfx` or any private key/certificate.
- Do not commit live or sample user databases.
- Do not commit DLL/EXE/PDB/APK, logs, bin/obj/publish output, or machine-specific scripts.
- Do not copy the whole ZIP into the repository.

## Project compatibility facts

- `ZxGame.csproj` targets `net8.0`, references `ZxProtocol`, and uses `Microsoft.Data.Sqlite 9.0.0`.
- `ZxProtocol.csproj` targets `net8.0`.
- `ZxGame` is the actual game server core; `ZxProtocol` contains the protobuf message model and protocol support.
- `ZxUiShell` is not an Android UI dependency. `ZxTools` is not part of the Android runtime.
- The separate `ZxGateway` project exists, but the current `ZxGame/GatewayHost.cs` also embeds a raw TCP HTTP gateway on port 38880.

## Android blockers confirmed from source

1. `Program.RunServerCore()` is a synchronous, non-cancellable server entry point. It creates a `TcpListener` on port 14001 and blocks in `AcceptSocket()` inside an infinite loop.
2. The same startup starts autosave, AI and gateway background loops without a unified cancellation token or host-level stop/await contract.
3. `GatewayHost.Start()` starts a background listener on port 38880 with an infinite accept loop.
4. `RoleDb.Init()` currently hardcodes `zx.db` under `AppContext.BaseDirectory`; this must be replaced with the new app-private database path `files/zx-server/data/zx_game_server.db`.
5. Game data and protocol templates are resolved through `AppContext.BaseDirectory` in multiple files. All reads/writes need a centralized `ServerPaths`/resource abstraction before runtime integration.
6. SQLite's Android arm64 native-provider behavior is not yet verified. Do not assume the current `Microsoft.Data.Sqlite` dependency works on device until a real Android smoke test passes.

## Integration sequence

1. Import `ZxProtocol` and `ZxGame` source/config in controlled batches, using a strict allowlist.
2. Establish a shared target framework compatible with the Android host; do not blindly change the existing Windows/server project.
3. Add `ServerPaths` injection and separate read-only packaged assets from private writable data.
4. Refactor game TCP, gateway, autosave and AI loops to accept a shared `CancellationToken`, close listeners/sockets on stop, and await task completion.
5. Validate SQLite on Android arm64 with create/read/write/restart tests.
6. Only then wire the real core into the foreground service and test client login/zone/character/scene entry.

## Build status

The initial Android host CI successfully installed .NET 10 and the Android workload and restored the project. The first publish failed at compile time due an unsupported service attribute property; a follow-up commit removes that property and replaces the deprecated ABI property with `RuntimeIdentifiers=android-arm64`. The corrected workflow is being rerun. No APK or device runtime success is claimed yet.
