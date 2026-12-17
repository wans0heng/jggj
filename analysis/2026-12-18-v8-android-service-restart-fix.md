# v8 Android service restart shutdown fix

Date: 2026-12-18

## Defect found

`ServerForegroundService.StopRuntimeAsync()` cached `_shutdownTask` forever using `_shutdownTask ??= StopRuntimeCoreAsync()`. After one stop, a later start could bring the game core up again, but the next stop would return the already-completed old task and leave the restarted core running.

## Fix

The service now reuses a shutdown task only while it is still in progress. Once it has completed, a later stop creates a fresh shutdown operation. Concurrent `OnDestroy` and stop-command calls still share the same in-flight task.

## Validation

`python tests/branch_integration_static_checks.py` — **32/32 static checks passed**. Added a regression assertion for a second stop after a later restart.

## Build status

No .NET SDK, Android SDK, Gradle, or ADB is installed in the current execution environment. This change has not been C#-compiled, packaged into an APK, or device-tested.
