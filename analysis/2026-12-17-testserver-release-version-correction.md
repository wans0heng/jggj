# 2026-12-17 — Test-server release version correction after 0.5.16 asset replacement

Branch: `server-0.5.2-client-test-gateway`

## What happened

Commit `52e7070ceba9efb5345e22ca85618954d85dab33` added the active-role binding check for the 60002 scene-view handshake. Its push triggered the Android build workflow, which completed successfully as run `50069033357`:

https://github.com/wans0heng/jggj/actions/runs/50069033357

The workflow derives its release tag and APK filename from `android-test-server/app/build.gradle`. That file still declared `versionCode 49` and `versionName '0.5.16'`. The successful workflow therefore replaced the APK asset under the existing `testserver-v0.5.16` release.

The current release asset metadata confirms:
- filename: `zx-test-server-app-0.5.16.apk`
- size: 911,262 bytes
- SHA-256: `f6430dfc40ff8671f238a53f82c962c4c1d128570735f54d89b829c64d5c64b8`
- asset updated: 2026-12-17T13:55:52Z

The previously recorded 0.5.16 APK had SHA-256 `f0a5d126b307ca9982ad8e5f312d4e1004cf1912fb981d7bd4764ef7f609ae35` and size 910,914 bytes. The original binary was not available in the current working session to restore. The two files must not be represented as identical.

## Correction applied

Commit `9919dc63886bfbee0647fca13cf98b042cc29ef6` increments:
- versionCode 49 → 50
- versionName 0.5.16 → 0.5.17

This ensures subsequent workflow output is published under `testserver-v0.5.17`, rather than overwriting the 0.5.16 tag again.

## Build and runtime status

The 0.5.16-tagged build run completed successfully, but this is only CI compilation/signing/release evidence. No device-side test was performed.

The 0.5.17 workflow is expected to trigger from the version-bump commit; its result must be checked separately. No claim is made that the original 0.5.16 binary has been recovered.
