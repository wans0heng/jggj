# ZX Android Server App (standalone)

This is a new Android application, independent from the legacy v0.5.16 app.

## Identity and isolation

- Application ID: `net.zxgl.gameserver`
- Initial app version: `0.1.0` (versionCode 1)
- Initial ABI target: `arm64-v8a`
- Private writable root: `files/zx-server/`
- Database filename reserved for the new app: `zx_game_server.db`

The legacy app, its package ID, data, database, signing identity, releases and source branch are not reused or modified by this project.

## Storage layout

- Private runtime database: `files/zx-server/data/zx_game_server.db`
- Private daily UTF-8 logs: `files/zx-server/logs/yyyyMMdd.log` (live UI shows the latest 200 lines)
- Private backup staging: `files/zx-server/backups/`
- Update and migration records: `files/zx-server/updates/migration-records/`
- Temporary work files: `files/zx-server/temp/`
- User-visible backup destination: public `Download/备份/`

On Android 10+, `DownloadBackupStore` writes through MediaStore into `Download/备份/` without broad storage permission. Backup scheduling, SQLite-consistent snapshotting, restore UI and pre-Android-10 export fallback remain to be implemented. A live SQLite database must be snapshotted with SQLite's backup API (or while safely stopped), not copied blindly during writes.

## Architecture

- **Android Host**: native Android Activity and user-started foreground Service.
- **Runtime boundary**: `IHostRuntime`, `ServerRuntime` and `ServerPaths`; Android lifecycle code depends on the interface, while the placeholder implementation remains separate from the future game core.
- **TCP frame envelope**: `Protocol/TcpFrameCodec.cs` implements the source-confirmed 8-byte big-endian length/message-ID header and 8..262144-byte frame bounds. It is not yet wired to sockets or protobuf message handlers.
- **Recovered protocol inventory**: `Protocol/KnownMessageIds.cs` contains the verified login/character subset. The original `script_lib_ILProject.dll` metadata yielded 1,559 unique `GOEGame.Message` IDs; see `../analysis/2026-12-18-ilproject-message-id-registry-recovered.md`. A partial proto2 schema for login and character-login messages is in `../analysis/protocol/login-flow.proto`; field tags/types for CSLogin, SCLogin and character login were recovered from generated `WriteTo` IL. This schema is analysis-only and is not yet wired to production handlers.
- **Game core**: planned integration of the supplied C# `ZxGame` and `ZxProtocol` sources after platform/API compatibility work.
- **Gateway**: separately hosted component; not started by this skeleton.
- **Persistence**: app-private storage only; never share the old app's database.

The Android runtime now stages bundled server data into its private content directory and calls the imported V8 `ZxGame.Program.StartServerAsync` / `StopServerAsync` lifecycle. The APK build alone does not prove device runtime compatibility or successful client login; ARM64 SQLite and real-device network/login smoke tests are still required. The existing WinForms UI and developer tools are not Android runtime dependencies.

## Build

The GitHub Actions workflow installs the .NET 10 Android workload and builds a Release APK for arm64-v8a. The local machine does not need the Android SDK if the workflow is used.

## Lifecycle and platform policy

The foreground service is normally started by an explicit tap while the Activity is visible. The service is not exported. A notification channel is created on Android 8+. The manifest declares the `specialUse` foreground-service type with a narrow description because a user-started, persistent TCP game-server process does not fit the time-limited `dataSync` category. Distribution-policy eligibility must be reviewed separately before Play Store publication.

A user can explicitly enable **“手机重启后自动启动服务”**. This preference is off by default and is stored in app-private preferences. The boot receiver starts the foreground service only when this option is enabled. An explicit stop action clears the persisted desired-running flag, so an Android `START_STICKY` recreation with a null intent will not resurrect a service the user stopped. When the option is enabled, the boot receiver attempts to start the service after reboot. The service also monitors Android network availability changes and records available/lost events; this is diagnostic only and does not yet rebind game TCP listeners because the real game runtime has not been integrated. A null-intent system recreation can restore the service only while the persisted desired-running flag remains true. Android may still block boot/background launches or terminate the process due to platform and manufacturer policies; this is best-effort lifecycle recovery, not guaranteed keep-alive. The Activity provides a button that opens Android's battery-optimization settings; it does not silently request an exemption or change system policy. Service startup failures clear the persisted running intent to avoid an automatic crash/restart loop, and shutdown exceptions are logged. Force-stop, notification permission, battery management and Android foreground-service restrictions remain in effect. The runtime uses the `IHostRuntime` boundary and delegates listener/database/game-loop startup and shutdown to the imported V8 game core. Device-side validation remains pending.

## Integration gates

1. Import only audited C# source and non-sensitive game data. Never commit PFX/private keys, production databases, user data, logs, build output, or generated binaries.
2. Introduce a single path abstraction for every former `AppContext.BaseDirectory` read/write.
3. Validate the imported server loops and socket acceptors for cancellation and deterministic shutdown on Android.
4. Verify SQLite native provider loading on Android arm64 before adopting the current SQLite dependency.
5. Implement consistent backup snapshots, automatic/manual backup triggers, restore validation and older-Android export fallback.
6. Expand runtime logs with HTTP/TCP/login/database categories, filtering, search, export to `Download/ZX日志/`, retention limits and credential redaction.
7. Test service lifecycle on a real device: screen off, app background, process reclamation, reboot with the opt-in enabled/disabled, explicit stop, force-stop, Doze and manufacturer battery management.
8. Build, install alongside the legacy app, then test HTTP login, TCP login, zone/character selection, scene entry and persistence on a real device.

A successful CI build proves packaging only; it does not prove game-server compatibility or gameplay.
