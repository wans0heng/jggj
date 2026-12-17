# Build 87 runtime boundary and next integration gate

Date: 2026-12-18
Branch: zx-android-server-standalone
Build: [GitHub Actions run 87](https://github.com/wans0heng/jggj/actions/runs/50172189331)
Release: [ZX Android Server 0.1.0 build 87](https://github.com/wans0heng/jggj/releases/tag/zx-android-server-0.1.0-build-87)

## Verified build result

- ARM64 Android APK publish completed successfully.
- The workflow restored and compiled both `ZxProtocol` (net8.0) and `ZxGame` (net8.0) from the v8 integration archive, then packaged the Android app for `android-arm64`.
- TCP frame codec test step completed successfully.
- APK: `net.zxgl.gameserver.apk`, 11,831,228 bytes.
- SHA-256: `879140c6bfea3a460652c4d0c65a82bedd3235e0cbcbeaa10131e082896a9097`.

This proves source compilation and APK packaging, not server startup or game-client compatibility.

## Runtime boundary confirmed from committed host source

The committed `zx-android-server-app/ServerRuntime.cs` still only:
- creates the private storage directory structure;
- changes an in-memory lifecycle state;
- logs that the game core is not integrated.

It does not open the SQLite database, start a TCP listener, start the HTTP gateway, dispatch protobuf messages, or run the game loop. The Android service's network callback is diagnostic only.

The build workflow adds project references to `ZxGame` and `ZxProtocol` after extracting the v8 archive. This causes both assemblies to compile/package, but does not itself invoke their runtime entry points.

## Important build warning

The build emitted NU1903 for `SQLitePCLRaw.lib.e_sqlite3.android 2.1.10`, advisory GHSA-2m69-gcr7-jv3q / CVE-2025-6965. The advisory lists versions through 2.1.11 as affected and recommends SQLite 3.50.2 or later. Do not blindly bump this dependency: first inspect the complete resolved package graph and confirm a compatible Android arm64 provider, then validate database open/read/write/reopen on-device.

## Client address conclusion

Do not change the game client's IP yet. Build 87 does not start either client-facing listener, so there is no functioning server endpoint to point the client at. Once the runtime host starts the gateway and game TCP listener, make bind address, advertised address, and ports explicit. For a second device on the same LAN, advertise the server phone's LAN IPv4 address, never 127.0.0.1.

Earlier client analysis identified distinct HTTP routes using 19011 and 8787, while the game TCP test implementation on the separate test branch uses 19012. These are not interchangeable; the actual integrated runtime must choose and expose the correct routes/ports.

## Next implementation order

1. Introduce an asynchronous host owner that starts the existing ZxGame core and gateway, and stops listeners/workers cleanly. Do not call the desktop `Main` entry point from Android lifecycle callbacks.
2. Inject Android private data/config paths and package or stream the required server templates and TSV/JSON assets.
3. Add explicit account-bound and role-selected session gates before character/gameplay handlers.
4. Redact bearer tokens from TCP and HTTP logs. The current source audit found that the development login handlers trust caller-supplied UID and do not verify the ticket; do not label this production authentication.
5. Validate SQLite provider loading and persistence on ARM64.
6. Test HTTP login/selection, TCP login, character query/create/login, then scene bootstrap as separate milestones.

## Evidence limits

No physical-device test, HTTP integration test, TCP client login, scene-entry test, or Android SQLite smoke test is established by build 87. The separate Kotlin test server branch is a protocol fixture only; its fixed local ticket and canned responses must not be copied as production authentication or treated as the integrated ZxGame runtime.
