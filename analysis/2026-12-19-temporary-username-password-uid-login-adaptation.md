# Temporary username + password + UID login adaptation

Date: 2026-12-19
Branch: `server-0.5.17-protocol-repair`

## Scope

Implement the requested temporary three-field login contract in the Android Kotlin gateway without restoring UID-only authentication and without running a live login/device test.

## Code changes

- `ClientGatewayProtocol.kt`: POST `/login` and its `/game/login` alias now require exactly three form fields: `username`, `password`, and `uid`.
- Username remains constrained to 3–16 ASCII letters, digits, or underscore.
- Password remains constrained to 6–32 characters and is verified using the existing PBKDF2-HMAC-SHA256 credential verifier.
- UID syntax is constrained to 1–128 characters from `[A-Za-z0-9._:-]`.
- After password verification, the submitted UID must exactly equal the UID already stored on the matched account record. A supplied UID is never used to look up or create an account.
- Missing, duplicate, unknown, or malformed fields are rejected.
- `/roleList` remains Bearer-ticket-only; the ticket is still issued only after the three-field login succeeds.
- Added `ClientGatewayLoginParametersTest.kt` for valid triplet parsing and missing/duplicate/unknown/malformed input rejection.
- Kept the legacy private body parser's allowlist consistent with the same three-field contract.

## Important account-binding limitation

The current web registration implementation in `GameDatabase.registerWebAccount()` stores new registrations with `client_uid = "web:" + username`. It does not yet bind the real game/SDK UID. Therefore, a normal six-character client UID will not match a newly web-registered account unless a trusted account-to-UID binding has already been provisioned in the database.

This change deliberately fails closed rather than allowing the client to claim an arbitrary UID. The next implementation task is a trusted account-to-game-UID binding workflow (for example, an administrator-controlled mapping backed by source evidence); do not accept self-asserted UID as proof of ownership.

## Original C# comparison boundary

The current GitHub branch contains the Kotlin server and analysis artifacts but no tracked `.cs` source files. Consequently this commit does not claim a fresh line-by-line C# versus Kotlin source comparison. Existing C# protocol findings remain reverse-engineering evidence, not a substitute for the missing original source tree.

## Validation

- Added parser regression tests.
- GitHub Actions triggered by the commits:
  - Android Test Server CI run `50454032280` (queued/pending at report creation).
  - Build Android Test Server App run `50454032355` (queued at report creation).
- No live login test, device test, APK installation, or deployment was performed.
