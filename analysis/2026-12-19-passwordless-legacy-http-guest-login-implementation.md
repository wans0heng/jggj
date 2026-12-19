# 2026-12-19 — Passwordless legacy HTTP guest login implementation

## User-requested behavior

The user selected the old-server-style passwordless flow: the original client should continue using HTTP GET gateway login, without asking for a username or password. The test server assigns and persists a six-digit UID, then the client continues through server selection, role list, and TCP login.

## Source ZIP findings

Inspected the uploaded `源码.zip` files:

- `源码/ZxGame/GatewayHost.cs`: GET `/login` reads `uid` (legacy fallback `a12580`) and `version`, then returns `ret=0`, UID, a generated token, and the game-server address. The source gateway does not implement a username/password POST login.
- The old implementation's token is a simulated legacy string and is not a strong authentication credential.
- The old TCP server accepts the UID/token identity fields in `CSLogin`; the old test implementation did not perform meaningful token validation.

## Implemented changes

Branch: `server-0.5.17-protocol-repair`

1. `GameDatabase.kt`
   - Database version advanced from 14 to 15.
   - Added nullable unique `guest_device_hash` to accounts, with an upgrade migration that preserves existing accounts and roles.
   - Added `findOrCreateGuestAccount(deviceIdentity)`: hashes the installation identity with SHA-256, reuses the existing active guest account, or atomically creates an account with a random six-digit UID.
   - Only the digest is stored; the raw Android installation ID is not persisted in the account row.

2. New `GuestDeviceIdentity.kt`
   - Uses Android `Settings.Secure.ANDROID_ID` as the stable local server-app installation identity.
   - Falls back to a persisted random installation UUID if Android ID is unavailable.

3. `ClientGatewayProtocol.kt`
   - GET `/login` and `/game/login` accept the legacy query shape (serviceId, version, optional UID/token) but do not trust the client-supplied UID or SDK token.
   - The gateway resolves the installation-bound guest account and returns the assigned UID in the existing login JSON response.
   - The no-Bearer `/roleList` path uses the same installation-bound guest account, so an SDK UID mismatch does not select another account. A valid Bearer ticket path remains account-bound.
   - The password POST endpoint remains available separately; this change does not send or require a password for the selected test flow.

4. `GameTcpProtocolServer.kt`
   - Test-mode `CSLogin` resolves the same installation-bound guest account instead of trusting CSLogin field 3 or field 4.
   - This preserves the original TCP message exchange while removing SDK UID/token dependency for the local passwordless test path.

5. Added parser regression tests for legacy GET login and role-list query shapes, including arbitrary platform UID values, duplicate parameters, and unknown parameters.

## Commits

- Database guest-account schema/method: `6b270bde378bbe8932cca93d341ec3cd8b3f6936`
- Gateway GET guest login: `8d2287e4f83dac227347ec912c50d8d1133d43c4`
- Gateway/role-list guest binding and helper/TCP bridge: `46d6dea0688aaf423da1d5758190d098cddb2cd7`, `7e576c65fc7a1ed0644792b41ea7ccc075015e23`, `38ea4fd8acf2ddff88a6296d751e9ef62976e324`
- Regression tests: `34acfa76faadc61e16e8bdf3e66971208a0d2448`, `3d87be438f5e757131a4c4b6306629eaf9664e3d`
- Final gateway comment cleanup: `2545fb44c049a932fe90362f8aebbd164db3b72f`

## Security and scope boundary

- This is deliberately a **device-local test mode**, matching the current localhost gateway/TCP configuration. The guest identity belongs to the Android device running the test-server app, not to an arbitrary remote client. Do not expose this mode as a public multi-user production service.
- The UID is generated server-side and persisted, avoiding the old fixed `a12580` shared-account behavior.
- The client-supplied SDK UID/token are not treated as credentials.
- TCP CSLogin ticket validation remains disabled in this explicit test mode; this is not a production authentication design.

## Validation status

- Android CI and signed APK workflows were triggered on final source commit `2545fb44c049a932fe90362f8aebbd164db3b72f`.
- At report creation, CI run `50461079599` and APK build run `50461079603` were queued/pending. Final pass/fail and APK asset verification must be recorded after the runs complete.
- No device install, live HTTP login, TCP login, role-list response, or in-game entry has been verified yet.
- This change updates the server app only. It does not claim that a new client APK has been built or that the original client has been tested end-to-end.


## Final CI / release result

- Android Test Server CI run `50461079599`: **success**. Protocol contract regression, web registration regression, full unit test suite, debug APK build and artifact upload all completed successfully.
- Signed APK workflow run `50461079603`: **success**. Permanent signing key step, signed APK build and private test release asset upload completed successfully.
- The existing prerelease `testserver-v0.5.21` was updated in place. APK asset: `zx.server0.5.21.apk`, 1,224,011 bytes.
- Download: https://github.com/wans0heng/jggj/releases/download/testserver-v0.5.21/zx.server0.5.21.apk
- Release page: https://github.com/wans0heng/jggj/releases/tag/testserver-v0.5.21
- CI artifact `zx-server-0.5.21-ci-251`, archive SHA-256: `2b27e98072a1e79e99fd61f9e51096ffe3fd095d96e73cc9347c75f78fc126d3`.
- Build success validates compilation and automated tests only. It does not establish that the original game client has been patched to call the GET login path, nor that HTTP → roleList → TCP → world entry works on a device.

## Next integration boundary

The current server guest account is one persistent identity for the Android installation running the server app. It is not a per-remote-game-client identity. This is suitable for a single-user isolated test setup; multiple remote clients connecting to the same server app would share the same guest UID and should not be treated as separate players.

The original client still needs its login entry bridged to the server's GET `/game/login` and must consume the returned UID before its normal directory/role/TCP flow. Existing DiagnosticPatch evidence only confirms gateway-response UID caching and role-directory URL UID rewriting; it does not prove an automatic HTTP login request is installed. No client APK was modified in these server-side commits.
