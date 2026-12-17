# V3 source package delivery record

Date: 2026-12-18
Branch: `zx-android-server-standalone`

The V3 integration source package was rebuilt after the branch-derived login/session, gateway response, and shutdown changes.

- Package: `zx-android-game-server-integration-v3.zip`
- ZIP entries: 2,777
- Uncompressed source/content size: 54,764,758 bytes
- ZIP integrity: passed (`testzip() == None`)
- SHA-256: `dc1a4cbb8ae66051badcd2c6f2d14c300b8a3695d5731ad1277424fb7400f22a`
- Static integration checks: 17/17 passed (`tests/branch_integration_static_checks.py`)

Changes represented in this package:
- TCP account and active-role state gates.
- UID-bound, expiring local gateway test-ticket validation on CSLogin and reconnect.
- Rejected role IDs are not assigned to the TCP session before ownership validation.
- Real persisted roles returned by HTTP `/roleList`.
- Native login root response includes selected-server identity fields.
- Configured TCP port used consistently in gateway login and server-list payloads.
- Main TCP workers, gateway sockets and admin clients closed/drained during stop.
- Host path/port validation.
- Android arm64 target and packaged game data/config declaration retained.

This is a source package, not a compiled APK. No .NET SDK/compiler was available, so compile, Android arm64 build, and device runtime tests remain outstanding. The local ticket is test-only and is not production account authentication.
