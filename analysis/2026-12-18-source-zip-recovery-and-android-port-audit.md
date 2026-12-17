# Source ZIP recovery and Android integration audit

Date: 2026-12-18

## Access method and archive inventory

The uploaded `/mnt/data/源码.zip` was successfully inspected with the container command-line tools. This bypassed the temporary rate limit affecting the Python user-visible execution tool; no re-upload was needed.

- Archive size: approximately 150 MiB
- ZIP entries: 7,044
- Files: 6,730
- Uncompressed file bytes: 555,223,432
- Extensions include 2,176 C# files, 4,131 TSV files, 89 DLLs, 26 PDBs, 17 EXEs, 5 database files, and other runtime/build artifacts.
- Main project directories: ZxGame, ZxProtocol, ZxGateway, ZxUiShell, ZxTools.
- Solution: `源码/ZxServer.sln`

These counts are archive-wide and include generated/build outputs; they are not counts of clean source files.

## Project facts confirmed from project files

- `ZxGame/ZxGame.csproj`: executable, targets .NET 8.0, references ZxProtocol and Microsoft.Data.Sqlite 9.0.0; copies `data/**/*.tsv` to output.
- `ZxProtocol/ZxProtocol.csproj`: targets .NET 8.0; no external PackageReference in the project file; excludes `Excluded/**`.
- `ZxGateway/ZxGateway.csproj`: ASP.NET Core web SDK, targets .NET 8.0, references ZxProtocol.
- `ZxTools/ZxTools.csproj`: executable .NET 8.0 tool and references Microsoft.Data.Sqlite 9.0.0.
- `ZxUiShell` is a separate UI project and should not be treated as the Android UI.

## Runtime entry points and integration implications

Inspection of `ZxGame/Program.cs` confirms:
- `Program.Main` calls `RunServerCore()` outside the ZX_SELFTEST mode.
- The core currently creates a TCP listener on port 14001.
- Startup initializes RoleDb and gift-code tables, starts autosave, loads spawn/quest data, protocol map and game configuration, starts the admin endpoint, then starts the in-process GatewayHost.
- It starts the AI loop and accepts client sockets in a long-running loop.
- The current code is console/process oriented and uses static partial Program state and blocking accept loops. It cannot safely be integrated into Android by simply calling Main on the UI thread.

Inspection of `ZxGame/GatewayHost.cs` confirms:
- GatewayHost starts an asynchronous listener on port 38880.
- It uses raw TcpListener/Socket HTTP handling rather than requiring Kestrel for this in-process gateway.
- It currently selects a public IP using environment/network-interface heuristics and falls back to 10.0.2.2. This is desktop/emulator-oriented behavior and must become configurable for Android/LAN deployment.
- Its accept loop has no exposed cancellation/Stop API in the inspected implementation.

Inspection of `ZxGame/Net.cs` confirms:
- TCP frame format is an 8-byte header: 4-byte big-endian total frame length, then 4-byte big-endian message ID, followed by payload.
- SendFrame loops until the full frame is sent and serializes sends per socket.
- This is useful source evidence for protocol transport integration; Android host must preserve framing and socket lifecycle semantics.

## Android porting risks to resolve before importing/running

1. Replace or abstract process-global paths based on AppContext.BaseDirectory with an Android path provider; all data/config/log/database locations must be private-app writable paths.
2. Replace infinite/blocking listener loops with cancellation-aware lifecycle ownership. The foreground service must be able to stop listeners, accept loops, AI loop, autosave, and active sessions deterministically.
3. Gateway IP selection must be explicit/configurable on Android; do not rely on desktop NIC ordering or emulator-only fallback.
4. Verify Microsoft.Data.Sqlite native assets/runtime identifiers for Android arm64-v8a and perform a real SQLite open/create/read/write smoke test on device.
5. Audit Windows-only APIs and assumptions across ZxGame and dependencies before choosing a compatible Android target framework.
6. Preserve protocol framing and message implementations; add golden-byte tests before refactoring transport.
7. Verify data/config completeness and runtime lookup paths. The ZxGame project copies TSV files, while the archive also contains generated output trees; only authoritative source data should be imported.
8. Do not copy the archive wholesale into Git. It contains a `gateway.pfx`, database files, logs, compiled binaries, PDBs, native libraries, and build output. Exclude private keys/certificates, databases/user data, logs, bin/obj/publish outputs, binaries, and machine-specific scripts unless separately reviewed and explicitly required.

## Current status

- Archive has been read and key project/runtime files inspected.
- This is source inspection only. No ZxGame or ZxProtocol source has yet been imported into the Android branch.
- No Android build or device runtime test has been performed from this archive.
- Recommended next implementation step: create a sanitized source import plan and Android compatibility branch for ZxProtocol first, with protocol serialization golden tests; then port ZxGame behind an explicit cancellable host lifecycle abstraction.
