# UID binding blocker and build verification follow-up

Date: 2026-12-19
Branch: `server-0.5.17-protocol-repair`
Current branch head at inspection: `11113d81f8c7886ccb1c61ccb7a56de839cee5de`

## Verified build and test state

- Android Test Server CI run `50454032280`, head `09cfdaf6eaba04fc58cb7bfc245a490d9ace4abd`: completed successfully. Protocol contract regression, web registration regression, full unit test suite, debug APK build, checksum preparation, and artifact upload all succeeded. Artifact: `zx-server-0.5.21-ci-217` (artifact ID `17295597999`).
- Android APK build run `50454042245`, head `8f94de0b5ba531438a026eb3ba2b20b26bf9d35b`: completed successfully. Permanent-signature build and private test release publication succeeded. Actions artifact upload was skipped because repository artifact quota was exhausted.
- CI run `50454042222` for the same `8f94de0...` head was cancelled by workflow concurrency before the test phase. Its job was requeued using the GitHub job rerun action and was queued at the time of this report. Therefore the successful full unit test run above is for the immediately preceding code head `09cfdaf...`; the latest source head's full suite is not yet confirmed.
- Release metadata currently lists `testserver-v0.5.21`, asset `zx.server0.5.21.apk`, size 1,217,171 bytes. This report does not claim the APK was downloaded or installed.

## Account-to-UID binding audit

- `GameDatabase.registerWebAccount()` explicitly stores `client_uid = "web:" + username`.
- `findWebCredentials(username)` retrieves the account's server-stored UID.
- Gateway login verifies PBKDF2 password and then requires exact equality between submitted `uid` and that stored UID.
- `TcpLoginTicket.authenticate()` and the database ticket-consumption query require the CSLogin field-3 UID to match the account bound to the short-lived ticket; the ticket is one-time consumed.
- There is no tracked original C# source file in this branch's Git tree; current comparisons are based on previously recovered protocol/IL2CPP evidence, not a fresh C# source diff.
- `AccountRoleManagerActivity` is read-only. No trusted UID binding/admin mutation workflow exists yet.

## Consequence and next safe implementation

A web-registered account cannot log in using an unrelated real client UID until that UID is bound to the account through a trusted process. Do not loosen equality, allow UID lookup to select the account, or permit a client to overwrite the binding during login. Next work should design and implement an authenticated administrator-side UID binding operation with audit logging and uniqueness enforcement, or obtain a verified account↔UID mapping from a trusted upstream identity provider. Only then should the temporary three-field login be considered usable with real client UIDs.

No real login, device test, APK installation, or deployment was performed.
