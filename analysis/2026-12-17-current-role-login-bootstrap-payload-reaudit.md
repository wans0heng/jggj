# 2026-12-17 — Current role-login bootstrap payload re-audit (30209/30210/60001)

Branch: `server-0.5.2-client-test-gateway`
Audited branch tip: `75301755c00deecd94c141eecb118e6589eb8394`

## Scope

Re-read the current Android server implementation and compared its role-login response sequence with the client-side schema and subscriber findings already recorded in this repository. This report supersedes older statements that the current server still emits an empty 30210 payload.

## Current server behavior (direct source)

In `GameTcpProtocolServer.handle()`, after a successful owned-role check for `CSCharacterLogin(30207)`, the server sends these messages in order:

1. `SCCharacterLogin(30208)`
2. `SCInitRoleBaseData(30209)`
3. `SCInitRoleDetailData(30210)`
4. `SCRoleEnterScene(60001)`

The current `scInitRoleDetail()` is no longer empty. It emits:
- outer field 1: one `DItemBag`;
- bag field 1: Type=1 (main bag);
- bag field 2: one `DBagPage` with PageId=0, GridNum=30, UnlockCount=1;
- bag field 3: one `DItem` with Sn=203480, Num=1, BagType=1, PageId=0;
- outer field 10: one `DItemUseInfo` with Sn=203480, Used=0.

The source comments identify `conf_Stash.sn=1` as the 30-slot main-bag fixture.

## Client-side compatibility cross-check

Existing generated-message IL analysis establishes:
- 30210 generated `IsInitialized` requires non-empty BagList and UseInfoList.
- Every `DItem` requires Sn and Num.
- Every `DItemUseInfo` requires Sn and Used.
- `DItemBag` field 1 is Type, field 2 is repeated DBagPage, field 3 is repeated DItem.
- `DBagPage` fields 1/2/3 are PageId/GridNum/UnlockCount.
- `ItemMod.InitBagItems()` treats Type=1 as the main bag, reads the first page, then adds each item using its configured SN.
- Exact bundled client config contains item SN 203480 (`粗制小黄丹`); the existing fixture report also identifies it as a configured item. This avoids using an invented item SN.

The current payload therefore satisfies the previously recovered generated-message minimum and follows the known main-bag/item initialization path at the static-schema level.

## Important limits

This does **not** establish that all 29 subscribers of 30210 finish without runtime exceptions. The message fans out to inventory, activity, shop, pet, union, mail, title, function and other modules; the current fixture only supplies the bag and use-info collections plus defaults for omitted optional fields.

The 60001 role-enter-scene response is sent immediately after 30210 on the same TCP output stream. Static source order alone does not prove that asynchronous client event subscribers have completed before the client processes the scene-enter message.

No device log, packet capture, or successful in-game session was available in this audit. The APK build status is not a runtime validation.

## Corrected current status

- Old report `2026-12-17-character-list-create-login-and-role-base-audit.md` describes an empty 30210 response; that statement is stale relative to the current branch source.
- The later `2026-12-17-sc-init-role-detail-required-fields.md` and subscriber-fanout reports describe the schema requirements.
- Current branch source has added a minimal non-empty bag/use-info fixture.
- Role detail initialization is now structurally addressed in source, but full client bootstrap and actual scene entry remain unverified.

## Next client-analysis target

Recover the client handling/registration and ordering for `SCInitRoleDetailData(30210)` relative to `SCRoleEnterScene(60001)`, then inspect the 60001 handler's required scene bootstrap requests. Use runtime logs or a packet capture to confirm whether the client reaches the scene-ready state and emits the existing diagnostic 65001 request. Do not infer game entry merely from the server sending 60001.
