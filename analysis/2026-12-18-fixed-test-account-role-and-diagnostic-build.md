# 2026-12-18 — Fixed test-account/role state and diagnostic APK build

Branch: `server-0.5.17-protocol-repair`
Reviewed commit: `cbed8da5694ece4b21bbb01b5d5bc81b2a10440c`
Workflow run: `50319396075`

## Build result

- Android test-server build workflow run 50319396075 completed successfully.
- The build job's APK build and private test release publication steps both succeeded.
- Actions artifact upload is disabled because repository artifact quota is exhausted; the APK is published as the release asset instead.
- Release asset: `zx-test-server-app-0.5.17-r19.apk`
- SHA-256: `e140acb161a77d3ae10405e4b55784da19cb5dd500851249febd163766913f7b`
- This build contains bounded hex preview logging for unknown client TCP messages (up to 32 payload bytes). It does not implement the unknown messages or fix the role-list stall.

## Current account and role persistence

Source review of `GameDatabase.kt` confirms the current branch now has a device-local SQLite model:

- `accounts`: unique `client_uid`, account ID, create/login timestamps and status.
- `roles`: account and server foreign keys, stable role ID, name, character config, profession, level and appearance data.
- Role-associated state tables include inventory, equipment, position, currency, magic, generic role data and quest state.
- `loginOrCreateAccount(uid)` creates or retrieves a local account and updates its login timestamp.
- `createRole(...)` writes a role and its initial `role_state` row transactionally.
- `ensureDefaultRole(accountId)` creates one compatibility role named `测试角色` per account/server if absent, then reads the stable role ID back from SQLite.
- `findOwnedRole(accountId, roleId, serverId)` enforces account/server ownership when resolving a role.

This is local test identity and persistence, not platform-account authentication. The HTTP login path uses a local test ticket; no verified upstream credential authentication is established by this implementation.

## Important first-login asymmetry

The current source and the existing client role bootstrap review establish two different role-list behaviors:

1. HTTP `/roleList` calls `findAccount(uid)` and `listRoles(account.id, serverId)`. It does not create a role. A newly created account can therefore receive an empty HTTP role list.
2. TCP `30201` character query calls `ensureDefaultRole(accountId)` before listing roles. It can create the default role as a side effect.

This difference may affect whether the client shows character creation, how it refreshes the list, and which role the client believes is selected. It is a compatibility risk, not yet a proven cause of the current stall. Do not remove the default-role bootstrap or add role creation to HTTP `/roleList` without a clean captured client sequence.

## Relation to the latest device log

The latest supplied log had a successful `30201 -> 30202` exchange but no `30207` role-login request. The account/role database itself cannot explain the missing request without knowing which account UID and role ID the client selected and whether the UI accepted the returned role list.

The diagnostic APK now records up to 32 bytes of hex for unknown inbound payloads, allowing the next capture to identify payload structure for messages such as `30227` and `61368`. It does not reveal why the client did not send `30207` by itself.

## Next engineering steps

1. Preserve one fixed test account UID and one stable role ID; record only non-secret identifiers needed to correlate sessions.
2. Trace the client-side decision after HTTP `/roleList` and TCP `30202`: whether it shows an empty list, auto-selects a role, waits for a user tap, or sends a follow-up request.
3. Capture a clean first-login session and a repeat-login session separately. Compare HTTP `/roleList` JSON with TCP `30202` contents and the selected role ID.
4. Use the diagnostic APK log to inspect the payload hex of `30219`, `30227`, and `61368`; do not assign semantics or implement handlers until the client send sites/schema are confirmed.
5. Only claim role entry when the same session shows `30207` and a valid `30208` response; only claim later initialization after observing the corresponding client/server messages.

## Security note

The workflow source currently contains signing material configuration in repository-tracked workflow text and the signing keystore is stored in the repository. Treat this as a signing-secret exposure risk. Repository owner approval is required before rotating the key or changing signing/release continuity; do not publish credentials in logs or reports.
