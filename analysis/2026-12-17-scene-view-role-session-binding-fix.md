# 2026-12-17 — Bind scene-view handshake to the authenticated role session

Branch: `server-0.5.2-client-test-gateway`

Commit: `52e7070ceba9efb5345e22ca85618954d85dab33`

## Change

The TCP connection now tracks `activeRoleId` in addition to `activeAccountId`.

- A new successful 30101 account login clears any prior active role on that socket.
- A failed 30207 role login clears the active role.
- A successful 30207 ownership check sets `activeRoleId` to the verified database role ID before the initialization and scene-entry responses are sent.
- 60002 no longer substitutes the global test role ID when field 1 is missing.
- 60002 now sends 60003 and 60026 only when field 1 is present and exactly matches the role authenticated on this TCP connection.
- Missing role session or mismatched/missing HumanID is logged and receives no scene-ready replies.

## Why

The client-side analysis identifies 60002 field 1 as the local hero HumanID. That ID should match both 30209 DHuman.Id and 60001 DSceneObject.Base.Id. Previously the handler trusted the request value and defaulted absent values to TEST_ROLE_ID, so it could acknowledge a scene-view request for a role that had not authenticated on that socket.

This change makes the scene handshake consistent with the role that passed the existing account-ownership check.

## Scope and limitations

- This is a narrow session-integrity fix for the 60002 handshake.
- 60043/60099 are scene/line queries and were not changed here.
- 32901 skill bootstrap and 65001 diagnostic handling are not yet role-session-gated; their exact request order and identity semantics should be confirmed before changing them.
- The 30207 invalid-role behavior remains the existing SCCharacterLogin error response.
- No protocol field numbers or response payload schemas were changed.

## Build verification

GitHub Actions build workflow was triggered by the source commit:
- Run: `50069033357`
- URL: https://github.com/wans0heng/jggj/actions/runs/50069033357

At the time of this report, the run was still in progress; APK build success is not yet confirmed. No device-side test was performed.
