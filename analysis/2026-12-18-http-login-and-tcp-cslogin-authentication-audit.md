# HTTP login and TCP CSLogin authentication audit

Date: 2026-12-18
Branch: zx-android-server-standalone
Source: original `源码.zip`, files `源码/ZxGame/GatewayHost.cs`, `源码/ZxGateway/Program.cs`, `源码/ZxGame/Login.cs`, `源码/ZxGame/RoleDb.cs`, and `源码/ZxGame/Program.cs`.

## Confirmed request/response behavior

### HTTP gateway `/login`

Both the in-process `GatewayHost.Respond` and standalone `ZxGateway.Program.Respond`:
- Read `uid` from the query string, defaulting to `a12580`.
- Read `version` from the query string, defaulting to `0.1.29`.
- Construct a token string in the form `zxlt2|uid|timestamp|expiry|...|publicIp|...`, with a 30-minute expiry.
- Return JSON containing `ret:0`, `uid`, and `token`, plus the selected game-server IP and port.

The standalone gateway also reads a query parameter named `token`, but the inspected `Respond` implementation does not use it. Neither inspected login handler verifies a username/password or other credential before issuing the response.

### TCP message `CSLogin` (30101)

`ZxGame.Login.HandleCSLogin`:
- Parses protobuf fields manually to tolerate unknown wire fields.
- Extracts field 3 as UID and field 4 as token.
- Logs the token value.
- Assigns `sess.Uid` from the supplied UID (or `guest` if absent).
- Always sends `SCLogin` (30102) with `ResultCode = 0`, server time, and timezone.
- Does not validate the token, its UID, timestamp/expiry, IP binding, or signature/hash.
- Does not reject missing/empty token or malformed/incomplete login payload before returning success.

### TCP session gate

`Program.HandleClient` constructs a new session with `Uid = ""` and immediately passes received frames to `HandleMessage`. The inspected message dispatcher directly routes 30201 (character query), 30203 (character create), and 30207 (character login); no authenticated-state guard is present in that dispatcher before these handlers run.

Consequences to address:
- A client can issue character-query/create messages before completing CSLogin; those handlers operate using the empty session UID.
- Character ownership checks compare against `sess.Uid`, but do not establish that the UID has been authenticated.
- The initial `RoleId = 500` is a placeholder default; login/session state should be explicit rather than inferred from default field values.

### Role ownership

`RoleDb.ListByUid` filters character rows by UID. `HandleCharLogin` loads the requested role and checks `row.Uid != sess.Uid`, returning result 35005 for a role owned by another UID. This is a useful role-ownership check, but it does not authenticate the UID itself.

## Security and correctness conclusion

The current source implements a development/fake-login flow, not authenticated account login:
1. A caller can choose an arbitrary UID in the HTTP query string and receive a successful fake login response.
2. The TCP login handler trusts the UID supplied in CSLogin and ignores the token.
3. The token is written to logs.
4. Character handlers are reachable before CSLogin has established any identity.
5. Role ownership checks only compare against that caller-supplied UID; they cannot establish account identity.

Therefore, the current token is a compatibility placeholder, not an effective authentication credential. This is a confirmed source-level finding, not a claim about any uninspected external deployment.

## Required remediation before public exposure

- Define the actual account credential source and verification method; do not accept arbitrary caller-supplied UID as identity.
- Issue a cryptographically random or signed, server-verifiable token only after successful credential verification.
- Bind token claims to UID, expiry, audience/server, and any required client/session constraints.
- Validate token on TCP CSLogin; reject missing, expired, malformed, mismatched, or revoked tokens with the client-compatible error response.
- Avoid logging bearer tokens; log a short fingerprint or correlation ID instead.
- Add an explicit `IsAuthenticated` session state and reject character/game messages until CSLogin or a verified reconnect completes.
- Add tests for pre-login message rejection, forged UID, empty token, wrong UID/token pair, expired token, altered token, replay/revocation, and valid login followed by role ownership enforcement.

## Validation boundary

This audit is based on static inspection of the named source files inside the original archive. No HTTP integration test, cryptographic verification test, .NET build, or live client login was executed. The source archive has not been imported into the repository's project tree by this report.
