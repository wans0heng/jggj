# Gateway input handling and build-security audit (2026-12-18)

## Gateway finding and fix
Reviewed `ClientGatewayProtocol.serve` and `GameDatabase.loginOrCreateAccount`.

The database correctly rejects blank, oversized, or control-character UIDs with `IllegalArgumentException`. Before this change, the gateway did not translate that validation failure into a client response; it could escape the endpoint handler and become a generic HTTP 500.

Commit `6a4568dbbbf325069d37bbcc0e2c66986b4a7ac3` wraps gateway dispatch:
- `IllegalArgumentException` becomes HTTP 400 with a generic JSON error envelope and a sanitized diagnostic log.
- Unexpected exceptions become HTTP 500 with a generic message; exception text is not returned to clients.
- Successful endpoint response behavior is unchanged.

This is source-reviewed, not yet device-tested.

## Build and release verification
The TCP connection-limit change at `d289ddd3f224ffd075f0e1b220ad07952b3e992b` was built successfully by Actions run `50220585722` (run 319). The workflow log confirms `BUILD SUCCESSFUL` and upload of `zx-test-server-app-0.5.17-r19.apk` to release tag `testserver-v0.5.17-r19`. The workflow overwrote the existing release asset; it did not create a new version. The Gradle `versionCode`/`versionName` remain 69 / `0.5.17-r19`.

## Critical signing-secret exposure
The checked-in workflow currently embeds signing password values directly in YAML environment declarations. The Actions log also emitted one of those values in clear text in the environment listing. The signing keystore is stored in the repository as a base64 file and decoded during the build.

This is a credential exposure, not merely a best-practice concern. Do not repeat the exposed value in reports. Do not rotate or replace the signing key blindly: doing so can break Android in-place upgrades for installed builds. A safe remediation requires an owner-approved migration plan:
1. Restrict access to the affected Actions run logs and repository history.
2. Create a replacement signing key and store its password/alias values as GitHub Actions secrets.
3. Plan distribution of a separately signed migration APK (or uninstall/reinstall for test devices) because Android package updates require a matching signing identity.
4. Remove plaintext secrets and the base64 keystore from tracked source/history where appropriate, then verify the replacement build and update process.

No credential rotation or signing-key change was made by this audit.

## Validation state
- TCP connection-limit APK build and Release upload: successful.
- Gateway validation code: committed, build pending/not yet confirmed at time of writing.
- Gateway bad-UID HTTP behavior: not exercised on a device.
- Game client login/character entry: not verified on a physical device.
