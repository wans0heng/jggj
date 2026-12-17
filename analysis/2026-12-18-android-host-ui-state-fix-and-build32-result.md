# Android Host service-state UI fix and CI follow-up (2026-12-18)

## Source change

Updated `zx-android-server-app/MainActivity.cs` so the existing one-second UI tick calls `RefreshServiceState()`. Starting/stopping the Android foreground service is asynchronous relative to the Activity button callback; refreshing only immediately after `StartForegroundService` / `StopService` could leave the status label and buttons stale until the Activity is recreated. The periodic refresh now reflects the service's `IsActive` state on the next tick while the Activity is resumed.

This is a UI lifecycle consistency fix only. It does not add game-core functionality.

Also corrected the duplicate checklist numbering in `zx-android-server-app/README.md`.

## CI result for this change

The changes were pushed to branch `zx-android-server-standalone`:
- Commit: `6730efbe8b0f78f51b7c20fb782abf45a7ff9385`
- Workflow run: `50102090735` (Build #32)
- Result: failure
- Job ID: `154476105563`
- Started: `2026-12-17T16:32:03Z`
- Completed: `2026-12-17T16:32:05Z`
- Steps: empty
- Runner ID: `0`, runner name empty
- Check-run annotation count: 1

This reproduces the same pre-runner failure signature as Build #30. No build step ran, so this result does not validate or invalidate the C# source change. The check annotation endpoint remains unavailable through the current GitHub connector allowlist; inspect the job page in GitHub Actions for the service-side annotation.

## Current limitation

The Android app is still a Host shell. No `ZxProtocol` or `ZxGame` source tree exists on this branch, so the next core-integration step requires the original audited source files to be accessible again. Do not claim a game login or character flow is implemented.
