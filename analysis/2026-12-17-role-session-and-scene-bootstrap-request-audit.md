# 2026-12-17 — Role-session and scene-bootstrap request audit (current branch)

Branch: `server-0.5.2-client-test-gateway`

## Scope

Compared the current `GameTcpProtocolServer.handle()` implementation with the already recovered client bootstrap sequence and role ownership model. This is a source audit only; no Android source or APK was changed.

## Confirmed server-side message order

After a valid `CSCharacterLogin(30207)` and an owned-role lookup, the server currently:

1. marks the role login timestamp;
2. sends `SCCharacterLogin(30208)`;
3. sends `SCInitRoleBaseData(30209)`;
4. sends `SCInitRoleDetailData(30210)`;
5. immediately sends `SCRoleEnterScene(60001)`.

The client-side reports establish that 30210 has 29 registered subscribers, including LoginMod, ItemMod, HeroDataMod, ActivityLobbyMod and many other modules. The current minimal 30210 fixture satisfies the generated-message requirement for non-empty BagList and UseInfoList, but static evidence does not establish that every subscriber has completed initialization before the next scene message is processed.

## New server-side session-binding gap confirmed in current source

The TCP connection state currently stores only:

`activeAccountId: Long?`

It does not store an `activeRoleId` after a successful 30207.

Consequences visible in the current handlers:

- `CS_SCENE_OBJECTS_IN_VIEW(60002)` accepts the role ID from payload field 1 (or a test default), logs it, and sends empty 60003 and 60026 responses without checking account ownership or whether that role was the one just logged in.
- `CS_QUERY_SCENE_SUB_LINE(60043)` and `CS_QUERY_SUB_LINE_LOAD(60099)` do not require a successfully selected active role.
- `CS_GET_MAGIC_INFO(32901)` also responds without checking active role/session state.
- A new `CS_LOGIN(30101)` replaces activeAccountId but there is no role-session value to clear.

This is both a protocol correctness issue and a cross-role session isolation gap. The current behavior is not evidence that the client has sent these messages in the assumed order; it is a direct observation of the server's acceptance rules.

## What can and cannot be concluded about entering the scene

Known:
- Client-side 60001 handling stores the scene-entry message and begins loading the configured scene.
- Scene 301 maps to `Scene_01_HYC_Final`.
- The server sends 60001 after the three role bootstrap messages.
- The client has a diagnostic 65001 send gate requiring GameState=5, after-role-enter=true, HumanID>0, TCP status=4 and a usable send delegate.

Not known:
- Whether the client's 30210 subscriber fan-out is fully complete before 60001 is dispatched.
- The exact complete list/order of ordinary client requests emitted between receiving 60001 and reaching the 65001 gate.
- Whether a live client has reached GameState=5 or emitted 65001 in the current test session.

Therefore 60001 being sent is not proof of successful scene entry. A received 65001 would be much stronger evidence that the client crossed several scene-ready gates, but would still not prove general gameplay correctness.

## Safe implementation plan (not applied)

Before changing the APK source:

1. Add `activeRoleId: Long?` to each socket session.
2. Set it only after 30207 succeeds and `findOwnedRole(accountId, roleId, serverId)` confirms ownership.
3. Clear it on a new 30101 login and on disconnect.
4. Require activeRoleId for role/scene requests; where the request carries a role ID, require equality with activeRoleId.
5. For 60002, validate the request role ID against the active role before replying.
6. Keep the current 30208/30209/30210/60001 order until same-build client evidence establishes a required acknowledgement barrier. Do not add speculative delays or reorder messages.

## Next client evidence target

The next useful same-build extraction is the message receiver/registration and request send path around:

- 60001 `OnSCRoleEnterScene`;
- 60003 `OnSCSceneObjectEnterView`;
- 60026 `OnSCAfterRoleEnter`;
- 60043/60044 scene sub-line query;
- 60099/60100 sub-line load refresh;
- 32901/32902 magic-info initialization.

For each, recover the actual callback registration and send trigger, then compare with the server's current replies. This should distinguish a missing required response from a request that is only optional/background.

## Scope boundary

No client runtime success is claimed. No protobuf tags or wire types were inferred beyond the already documented message IDs/field evidence. No APK was built or modified.
