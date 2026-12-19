# 2026-12-19 — Reconcile stock-client login path with current gateway implementation

## Current implementation verified

The current branch no longer returns 405 for the stock client's legacy GET `/game/login` request. `ClientGatewayProtocol.endpoint()` maps `/game/login` to `/login`, and `serve()` handles GET by validating the legacy query shape, creating/reusing the installation-bound guest account, and returning `loginResponse(account.uid)`.

The corresponding role-list path accepts GET/HEAD, validates the legacy query shape, and resolves the same installation-bound guest account. It intentionally does not use the SDK-provided UID as account identity.

The TCP `CS_LOGIN (30101)` handler also resolves the same `GuestDeviceIdentity` and returns `SC_LOGIN`; it parses but does not trust client UID/token fields. `CS_ACCOUNT_RECONNECT (30103)` remains UID + owned role ID based in this explicitly ticket-disabled local test mode.

## Compatibility implication

This forms a coherent local test chain:

1. Legacy HTTP GET login -> server-assigned guest UID response.
2. Legacy HTTP roleList -> roles for the same server-app installation guest account.
3. TCP CSLogin -> same guest account, without treating opaque SDK token as trusted authentication.

The earlier observation that GET /game/login returned 405 is stale relative to the current branch. The server-side compatibility route is now present. This does not prove the original client reaches this local gateway, parses the returned JSON as expected, or selects/connects to the advertised TCP endpoint; those still require client logs/device testing.

## Security and deployment boundary

This is a protocol-test guest mode, not production authentication. All clients reaching one server-app installation share its guest account; client-supplied SDK UID/token are accepted only as legacy request-shape data and are not verified. Do not expose this mode as a public multi-user server or restore it as an identity/authentication design.

## Evidence files

- `ClientGatewayProtocol.kt`
- `GameTcpProtocolServer.kt`
- `ClientGatewayLoginParametersTest.kt`
- `CSLoginIdentity.kt`

## Validation

The latest Android CI for commit `a411e997a1e88fcd23ce84647b9a5731b0754390` completed successfully, including protocol regression, web registration regression, full unit tests, and debug APK build. The signed APK workflow also completed successfully. No original-client device login test is claimed.
