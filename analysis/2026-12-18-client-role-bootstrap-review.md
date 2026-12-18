# Client gateway and role bootstrap consistency review (2026-12-18)

## Scope
Reviewed:
- `ClientGatewayProtocol.kt`
- `GameDatabase.kt`
- `GameTcpProtocolServer.kt`
- `TestServerService.kt`

This is a source-level review. No client traffic capture or device test was available.

## Confirmed behavior
1. HTTP `/login` creates or retrieves an account with `loginOrCreateAccount(uid)`. It returns a fixed local test ticket and embeds the selected test-server entry in the response. This is explicitly a local test gateway, not platform-account authentication.
2. HTTP `/roleList` only calls `findAccount(uid)` and `listRoles(account.id, TEST_SERVER_ID)`. It does not create a role. A newly created account therefore receives an empty `roleList` until a role exists.
3. TCP `CSCharacterQuery` (30201) calls `ensureDefaultRole(accountId)` before listing roles. This creates the compatibility default role named `测试角色` if one is not already present.
4. TCP `CSCharacterCreate` (30203) separately supports explicit character creation for the configured creatable character types (SN 1 and 2).

## Compatibility risk
The HTTP and TCP role-query paths have different side effects. If the client uses HTTP `/roleList` to decide whether to show character creation, it will see an empty list for a new account. If it later sends TCP `CSCharacterQuery`, the server will silently create a default role. Depending on the actual client flow, this could bypass the intended character-creation UI or produce inconsistent role-list state.

This is a conditional risk, not a confirmed client defect: the exact order and purpose of these client requests have not yet been established from client source or a captured session.

## Decision
No behavior was changed. Do not add automatic role creation to HTTP `/roleList` or remove the TCP compatibility bootstrap until the client call sequence is confirmed. Either change could alter first-login behavior and existing test data.

## Next verification
Capture one clean first-login session and record, in order:
- HTTP request paths and query parameter names for `/login` and `/roleList`;
- returned `roleList` JSON and the client's resulting screen;
- TCP message IDs around 30101, 30201, 30203, and 30207;
- whether an explicit character-create request is sent before role login.

Then align both endpoints with the observed client contract and add a repeat-login test to ensure role IDs remain stable.

## Build status
The gateway exception-handling code commit `6a4568dbbbf325069d37bbcc0e2c66986b4a7ac3` was built successfully in Actions run `50220838897`. The workflow published the existing `0.5.17-r19` Release asset; it did not create a new version. Actions artifact upload was skipped because repository artifact quota was exhausted.

## Separate security item
The signing-secret exposure described in `2026-12-18-gateway-and-signing-security-audit.md` remains unresolved pending repository-owner approval of a signing-key migration plan.
