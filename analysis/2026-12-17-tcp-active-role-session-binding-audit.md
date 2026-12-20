# 2026-12-17 — TCP authenticated-role session binding audit

## Scope

Reviewed `GameTcpProtocolServer.kt` and `GameDatabase.kt` on branch `server-0.5.2-client-test-gateway`. This is a source audit only; no APK/device runtime test was performed and no server code was changed.

## Confirmed behavior

- Each TCP socket keeps only `activeAccountId: Long?`.
- `CS_LOGIN (30101)` sets that account ID after reading UID from protobuf field 3.
- `CS_CHARACTER_LOGIN (30207)` reads role ID from field 1 and checks ownership using `findOwnedRole(accountId, roleId)`.
- On success it updates `last_login_at` and emits `SC_CHARACTER_LOGIN`, `SC_INIT_ROLE_BASE`, `SC_INIT_ROLE_DETAIL`, and `SC_ROLE_ENTER_SCENE`.
- The successful role ID is **not** stored in a per-socket active-role/session field.
- `CS_SCENE_OBJECTS_IN_VIEW`, `CS_QUERY_SCENE_SUB_LINE`, `CS_QUERY_SUB_LINE_LOAD`, and `CS_GET_MAGIC_INFO` are handled without checking that character login succeeded.
- Scene-object request reads a role ID from the payload but only logs it; response is an empty scene-object list plus after-enter notification.
- Scene-line and magic-info handlers return fixed test data, not state belonging to a verified active role.
- `GameDatabase` persists account and role rows, but has no session table; session state is in-memory per TCP socket.

## Consequences

1. The server currently enforces account ownership at the character-login message, but does not carry that verified role identity into subsequent gameplay messages.
2. A client can issue the later scene/line/magic requests after account login but before character login, and the handlers still answer.
3. Requests naming a different role are not checked against the role selected on that socket (the current scene-object handler does not use the supplied ID to fetch role data, so this is a state-integrity gap rather than evidence of a data disclosure).
4. Reconnects naturally lose the in-memory account session and require CS_LOGIN again; this is expected for the current test protocol.

## Recommended next implementation boundary

Before adding quest, inventory, or other role-scoped handlers:

- Add `activeRoleId: Long?` alongside `activeAccountId` in each socket handler.
- Set it only after `findOwnedRole` succeeds in CS_CHARACTER_LOGIN.
- Clear it when a new account login occurs and when the socket closes.
- Require both account and active role for role-scoped gameplay messages.
- For requests carrying a role/object ID, validate it against the active role or the appropriate scene ownership model rather than trusting a payload default.
- Keep account-level operations distinct from role-level operations.

Do not apply this as a blind patch until the exact client message ordering and whether the client can legitimately issue scene-line queries before character login are checked. The current code evidence proves the missing binding, not the client's precise timing.

## Priority

High before implementing persistent quest/inventory handlers, because those handlers must know which role owns the state being read or changed.
