# v7 Android lifecycle race hardening

Date: 2026-12-18

## Change

`zx-android-server-app/ServerRuntime.cs` now serializes start and stop operations with a `SemaphoreSlim` gate. Previously, a second `StartAsync` call could return immediately while the first start was still running, allowing the foreground service to log a successful start prematurely. Stop could also race an in-progress startup.

The revised runtime:

- Waits for the lifecycle gate before either starting or stopping.
- Treats an already-running runtime as an idempotent start.
- Rolls back partial game-core startup by calling `Program.StopServerAsync` if installation/startup fails.
- Releases the gate in `finally` paths.

## Validation

Command: `python tests/branch_integration_static_checks.py`

Result: **31/31 static checks passed**. The three new checks cover serialized start/stop, waiting for startup before shutdown, and rollback of partial startup.

## Limitations

This is not a build or runtime test. The current environment has Java but does not have the .NET SDK, Android SDK, Gradle, or ADB. No C# compilation, APK packaging, emulator test, or physical-device test has been run. The source integration must not be represented as a verified APK.
