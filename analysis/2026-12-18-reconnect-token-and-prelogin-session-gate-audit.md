# Login authentication follow-up: reconnect token and pre-login exposure

Date: 2026-12-18
Branch: zx-android-server-standalone
Source: original `源码.zip`; static inspection of `ZxGame/Login.cs`, `ZxGame/Program.cs`, `ZxGame/GatewayHost.cs`, `ZxGateway/Program.cs`, and `ZxProtocol/Messages/CSAccountReconnect.cs`.

## Correction and refinement to the previous audit

The previous report correctly identified that TCP `CSLogin` trusts caller-supplied UID and does not validate the field-4 token. This pass adds two important details:

1. The reconnect handler is not token-authenticated either.
2. HTTP gateway request logging can record the full query string, potentially including a token if a client supplies one in the URL.

## CSAccountReconnect (30103) actual behavior

The generated `CSAccountReconnect` message explicitly defines a `Token` property (in addition to `Uid`, `HumanId`, `SnId`, `ServerId`, and device/platform fields). However, `Login.HandleAccountReconnect` reads only:
- `HumanId`
- `Uid`

It never reads `req.Token` despite the field being present in the generated protocol class.

It then checks:
- UID is non-empty.
- The role identified by HumanId exists.
- The role is not inside the delete-protection period.
- `row.Uid == uid`.

It does not read or validate the reconnect token, its expiry, signature, or binding. Thus this is role-ownership validation against a caller-supplied UID, not proof of account authentication.

On success it binds `sess.Uid` and `sess.RoleId`, restores role state, registers the online session, and returns 30104 success. On failure it returns 35005 or 35006.

## Pre-login message exposure

A newly accepted TCP connection creates a Session with:
- `Uid = ""`
- `RoleId = 500`

The main dispatcher routes 30101, 30103, 30311, 30201, 30203, and 30207, but there is no global authenticated-state gate before dispatch. In particular:
- 30201 queries roles using the current session UID (empty before login).
- 30203 can call `RoleDb.Create(sess.Uid, ...)` with the empty UID before login.
- 30207 has an ownership check, but it compares the stored owner to the session UID; it does not establish identity.
- Gameplay and other domain handlers are also reachable before an explicit login-state check.

The source sets `RoleId = 500` as a Session default. This is not an authenticated role binding and should not be used as a substitute for an explicit `HasSelectedRole` state.

## Gateway query logging

Both gateway implementations log request paths with query strings:
- In-process GatewayHost builds the logged path from the request line.
- Standalone ZxGateway uses `ctx.Request.Path + ctx.Request.QueryString`.

The standalone gateway reads a `token` query parameter but the inspected login response path does not use it. If clients or future integrations put credentials/tokens in query parameters, these log lines can persist them. The CSLogin handler also logs the complete token value.

## Safe remediation sequence

Do not invent an account/password system or claim the existing fake token is verifiable. First introduce structural session gates that preserve the current protocol sequence:

1. Add explicit `IsAccountBound` and `HasSelectedRole` state; initialize false.
2. Allow only the protocol messages required before account binding (at minimum CSLogin or CSAccountReconnect, and ping only if confirmed necessary).
3. After CSLogin, set account-bound state only under a clearly named development/compatibility mode until real credential verification exists. Do not label this authenticated.
4. Require account-bound state for character query/create/login; require selected-role state for gameplay handlers.
5. For reconnect, do not treat UID+HumanId equality as authentication. Require a server-verifiable reconnect credential before binding in production mode.
6. Remove raw token logging and redact query parameters from gateway logs.
7. Preserve exact client-facing result codes and verify the client handling path with captured traffic before changing failure responses.

## Test matrix to add

- 30201 / 30203 / 30207 before account binding are rejected and do not touch the DB.
- Gameplay messages before role selection do not mutate state.
- 30103 with missing, altered, expired, wrong-UID, or replayed token is rejected in production mode.
- 30103 with valid token and owned HumanId binds the correct session.
- Query-string token and CSLogin token never appear in logs.
- Legacy development mode is explicitly isolated and cannot be enabled accidentally in a public build.

## Validation boundary

All findings above are static source observations. No code was changed in the original source archive in this pass; no .NET build, integration test, or live client login was executed. The original source archive remains separate from the GitHub repository tree.
