# 2026-12-19 — Audit current SCInitRoleDetailData(30210) payload against client initialization requirements

## Current server implementation inspected

File: android-test-server/app/src/main/java/net/zxgl/testserver/GameTcpProtocolServer.kt
Blob: b11712a1e4a3071bb89565b1727825e4260df8de
Function: scInitRoleDetail(roleId), around lines 1515–1608.

The current implementation sends four DItemBag entries (types 1, 2, 10, 3), each with a DBagPage only; none includes field 3 ItemsList. It also sends one DItemUseInfo under outer field 10 with fields 1, 3, 4, and 6, but no field 2 Sn.

The role-login sequence calls ensureStarterInventory(role.id), sends 30210, and then separately sends every database.listInventory(role.id) row as SC_ITEM_CHANGE. Starter inventory currently uses configured item SN 203480. This separate snapshot must be considered when changing 30210 to avoid duplicate item creation.

## Client ILProject requirements already documented

The existing client analysis reports:
- analysis/2026-12-17-sc-init-role-detail-required-fields.md
- analysis/2026-12-17-sc-init-role-detail-subscriber-fanout.md
- analysis/2026-12-17-sc-init-role-detail-valid-item-fixture.md

For the analyzed archived repaired ILProject assembly, generated initialization checks require:
- SCInitRoleDetailData: non-empty BagList and non-empty UseInfoList.
- Each DItemBag: non-empty ItemsList; each DItem initialized.
- DItem: field 2 Sn (int32) and field 3 Num (int32) required.
- DItemUseInfo: field 2 Sn (int32) and field 3 Used (int32) required.

The current server does provide non-empty outer BagList and UseInfoList, but the nested DItemBag entries have no ItemsList and the DItemUseInfo has no Sn field. Under those generated checks, the present 30210 body is not initialized and is expected to fail client-side generated-message validation. This is a static schema comparison, not a reproduced device crash.

## Important version and source conflict

The current Kotlin comment says the response follows the uploaded C# Build60001.cs Build30210() and claims empty BagList/UseInfoList are permitted. That conflicts with the generated IsInitialized behavior documented from the archived ILProject assembly. The repository has two non-identical ILProject archives, so the exact assembly loaded by the target APK/runtime must be identified before treating either schema as universal. The C# source writer alone does not override the target client's generated parser contract.

## Safe next steps — do not patch blindly

1. Establish which ILProject archive is actually loaded by the target APK and compare its SCInitRoleDetailData, DItemBag, DItem and DItemUseInfo generated IsInitialized/WriteTo/MergeFrom methods.
2. Recover the original Build60001.cs DItemBag and DItemUseInfo construction, not only its field layout, and compare exact emitted nested fields.
3. If the target assembly confirms the non-empty nested-list requirements, construct the 30210 inventory data from persistent database inventory rows, preserving itemId/itemSn/count/bagType/pageId. Reconcile it with the following SC_ITEM_CHANGE snapshot so the same item ID updates rather than duplicates.
4. Determine valid UseInfo Sn semantics from the exact client config and ItemMod.InitUseInfo before choosing a value. Do not assume a placeholder Sn is harmless.
5. Add encoder tests that parse the produced nested fields and assert all generated required-field invariants before building a new server APK.

## Scope

Read-only audit and documentation. No Kotlin protocol code was changed, no APK was built, and no real-device login was tested. Authentication remains unchanged: no passwordless UID login; /roleList remains Bearer-short-ticket-only.
