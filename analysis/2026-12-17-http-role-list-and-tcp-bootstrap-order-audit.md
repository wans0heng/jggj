# 2026-12-17 — HTTP role-list and TCP role-bootstrap ordering audit

Branch: `server-0.5.2-client-test-gateway`

## Files inspected

- `android-test-server/app/src/main/java/net/zxgl/testserver/ClientGatewayProtocol.kt`
- `android-test-server/app/src/main/java/net/zxgl/testserver/GameTcpProtocolServer.kt`
- `android-test-server/app/src/main/java/net/zxgl/testserver/GameDatabase.kt`
- `android-test-server/app/src/main/java/net/zxgl/testserver/TestServerService.kt`

## Confirmed cross-protocol behavior

1. HTTP `/login` calls `loginOrCreateAccount(uid)`; it creates/updates the account but does not create a role.
2. HTTP `/roleList` calls `findAccount(uid)` and then `listRoles(account.id, TEST_SERVER_ID)`. It is read-only and returns an empty `roleList` when the account has no role.
3. TCP `CS_LOGIN (30101)` independently reads UID from protobuf field 3 and binds the resulting account ID to that TCP socket.
4. TCP `CS_CHARACTER_QUERY (30201)` calls `ensureDefaultRole(accountId)`, creating the default test role if needed, then responds with `SC_CHARACTER_QUERY (30202)`.
5. TCP `CS_CHARACTER_CREATE (30203)` also calls `ensureDefaultRole`; it does not decode or persist the client's Name, CharacterSn, CharacterDiy, FaceId, or HairId fields.
6. The HTTP login response currently uses the fixed string token `zx-local-test-ticket`. The TCP login path does not validate or exchange this token; it independently trusts the UID carried in CSLogin field 3. This is a local test shim, not a secure cross-protocol authentication binding.

## First-login ordering risk

If this client build calls HTTP `/roleList` before it has sent TCP `CS_CHARACTER_QUERY`, a brand-new account receives an empty role list. The default role only appears after the TCP character-query/create path. The repository evidence reviewed here does not prove the client's exact ordering for every build, so this is a confirmed server-side asymmetry and a client-flow compatibility risk, not a claim that the UI definitely fails.

Recommended next verification is to capture the same fresh account's actual request order:
`HTTP /login -> HTTP /roleList -> TCP CSLogin -> TCP CSCharacterQuery`
(or the order emitted by the client). Then decide whether HTTP role-list should remain read-only or share the role-bootstrap policy.

## Restart lifecycle clarification

The apparent TCP executor restart concern does **not** apply to the current service lifecycle: `TestServerService.stopServer()` nulls the `GameTcpProtocolServer` instance, and a later start constructs a new instance with a fresh executor. The executor is shut down only on the discarded instance. No change is warranted for that concern.

## Implementation boundary

No APK or server source was modified. Do not change the HTTP role-list behavior until the actual client request order is captured. The fixed token / UID-only TCP association remains test-only and must not be treated as production authentication.
