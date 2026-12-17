# Android server source repair bundle — 2026-12-18

A clean source bundle was generated from the user-provided 150 MiB `源码.zip` using the full ZxGame, ZxProtocol, ZxGateway and ZxTools source/data trees. It contains 2,763 files (55,715,222 bytes before ZIP compression). Generated binaries, build outputs, logs, database files, certificates/private keys and publish directories were excluded.

The repair pass applied these source changes:
- Added `ZxGame/ServerEnvironment.cs` to separate content root from writable data/log roots through ZX_CONTENT_DIR and ZX_DATA_DIR.
- Changed `RoleDb.Init()` to use the configurable private database path and added `Init(string dbPath)`.
- Changed ServerConf to load server.json from the content root.
- Made the autosave worker cancellation-aware and added an async stop hook.
- Added a cancellation-aware TCP listener accept loop and `StopServerCoreAsync()`.

The bundle is a source artifact, not a built Android APK. The legacy AI loop, in-process Gateway, Admin listener, active client sockets, remaining AppContext.BaseDirectory consumers, account authentication and SQLite arm64 runtime still require integration and validation. No .NET SDK/compiler was available in the build environment, so no C# compile or Android publish result is claimed.

The integration baseline used all six repository branches selectively: Android standalone host, client-port protocol evidence, 0.5.2 test gateway protocol fixture, 0.5.1 TCP diagnostics, original-resource-update resource handling, and main as historical baseline. Test gateway fixed token remains test-only and was not copied into production authentication.
