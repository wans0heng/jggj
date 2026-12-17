# Android game-server integration v2

Date: 2026-12-18

This commit records the second integration pass. The consolidated source package is delivered separately as `zx-android-game-server-integration-v2.zip`.

## Work completed
- Added `ServerHostOptions` and in-process `Program.StartServerAsync/StopServerAsync` entry points for the Android host.
- Added configurable content/data/log roots and TCP/Gateway/Admin ports.
- Redirected game data loaders to the installed immutable content directory.
- Added the missing `s2c_template.txt` resource from the supplied source archive's ZxGame build-content output.
- Added cancellation for the monster AI loop, active game TCP socket tracking/closure, and listener stop paths for Gateway and Admin.
- Updated Android foreground-service stop handling to await the runtime stop asynchronously.

## Source package validation
- ZIP: `zx-android-game-server-integration-v2.zip`
- 2,775 entries; ZIP integrity test passed.
- SHA-256: `fa66982241bd5e276248efb62fff0f4997d42c23bb55f7f7867a8b76bbd87900`

## Not claimed
- The source has not been compiled in this environment (no .NET SDK/compiler available).
- No new APK has been produced or device-tested.
- Production account/token authentication remains unresolved.
- Gateway/Admin per-request worker sockets are not yet centrally tracked and awaited.
- This is a source integration package, not a signed APK.
