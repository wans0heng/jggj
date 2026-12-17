# Account authentication vs security-trade password protocol audit

Date: 2026-12-18
Source: supplied `源码.zip`, inspected directly.

## Finding 1: the repository does contain password-bearing protocol messages, but they are not account login

The generated protocol definitions establish:
- 39105 `CSLockAccount`: field 1 `Password`.
- 39106 `SCLockAccount`: field 1 `ErrorCode`.
- 39107 `CSUnlockAccount`: field 1 `Password`, field 2 `NoPswThisLogin`.
- 39108 `SCUnlockAccount`: field 1 `NoPswThisLogin`, field 2 `ErrorCode`.

The source handler in `ZxGame/SecuritiesTrade.cs` labels 39105 as set/change security-trade password and 39107 as unlock. It stores this password in the per-role security-trade book (`SecBook`) and uses it to gate security trading operations. It is not used by `HandleCSLogin`, `HandleAccountReconnect`, or the HTTP `/login` gateway path.

Therefore, do not reuse the 39105/39107 password as an account credential or reinterpret these message IDs as account login.

## Finding 2: account login and trade password have separate identity scopes

- Account/game login path uses HTTP `/login` token-shaped response and TCP 30101/30103.
- Security-trade password path is role-scoped and only protects security-trade functions.
- The security-trade source comment explicitly states that 39105 sends a new password without the previous password, and the implementation stores it as the role's trade password. It is not suitable as an account password enrollment or recovery flow.
- The security-trade implementation's own comments state the password is stored as plaintext in its JSON-backed book due to the inferred protocol behavior. This is a separate security issue to address (hash at rest and rate-limit unlock attempts) without changing protocol semantics.

## Finding 3: login request routing

`Program.HandleMessage` explicitly routes:
- 30101 -> `HandleCSLogin`
- 30103 -> `HandleAccountReconnect`
- 30201 -> character query
- 30203 -> character create
- 30207 -> character login
- 30221 -> account logout

39105 and 39107 are handled by the security-trade domain path in `SecuritiesTrade.cs`, not the login handler. They should remain behind the role-selected session gate.

## Recommended implementation order

1. Keep account authentication and role-scoped security-trade password as separate services and data models.
2. For account login, first identify the actual client-side credential source / token producer. The supplied server source does not establish one.
3. Add a new account store only after deciding the account identifier and enrollment/recovery mechanism. Do not infer that UID query parameter is a credential.
4. Keep role trade passwords out of account tokens, reconnect tokens, logs, and account credential storage.
5. Separately migrate existing trade passwords from plaintext to a salted password hash with a compatible verification path; add attempt throttling and avoid logging the supplied password. This requires a migration plan for existing SecBook data.
6. No changes were made to source code in this audit. No .NET build, integration test, or device test was run.

## Static evidence

The audit inspected `CSLockAccount.cs`, `CSUnlockAccount.cs`, `SCLockAccount.cs`, `SCUnlockAccount.cs`, `Program.cs`, `Login.cs`, `Bag.cs`, and `SecuritiesTrade.cs` in the supplied archive.
