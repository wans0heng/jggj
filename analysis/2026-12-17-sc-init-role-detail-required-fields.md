# 2026-12-17 — SCInitRoleDetailData required collections and LoginMod consumer

Branch: `server-0.5.2-client-test-gateway`

## Message ID

`GOEGame.Message.SCInitRoleDetailData.get_MessageID()` at RVA `0x40E1C8` returns `0x7602` = **30210**.

The neighboring `SCCharacterDelete.get_MessageID()` at RVA `0x40C988` returns `0x75FE` = **30206**. This corrects the complete 30205/30206 pair.

## Why an empty 30210 payload is invalid

`SCInitRoleDetailData.get_IsInitialized()` at RVA `0x40ECC0` checks two collections:

- `bag_`: must be non-null and have Count > 0. Every contained `DItem` must itself be initialized.
- `useInfo_`: must be non-null and have Count > 0. Every contained `DItemUseInfo` must itself be initialized.

If either collection is absent/empty, or any nested element is not initialized, the method returns false. `SCInitRoleDetailData.WriteTo()` and `MergeFrom()` enforce this initialization check and throw an uninitialized-fields exception.

## Minimum structural requirements from nested message writers

- `SCInitRoleDetailData` field 1: repeated/nested `DItemBag`.
- `SCInitRoleDetailData` field 10: repeated/nested `DItemUseInfo`.
- `DItemBag` field 3: repeated/nested `DItem`; its `get_IsInitialized()` requires a non-empty `items_` collection and every `DItem` initialized.
- `DItem` required fields:
  - field 2 `sn`: int32
  - field 3 `num`: int32
- `DItemUseInfo` required fields:
  - field 2 `sn`: int32
  - field 3 `used`: int32

Thus a structurally initialized minimal detail message needs at least:
1. one `DItemBag` in outer field 1;
2. at least one `DItem` in that bag's field 3, with both `sn` and `num` encoded;
3. one `DItemUseInfo` in outer field 10, with both `sn` and `used` encoded.

This is only the minimum to satisfy generated-message initialization. It does not establish that arbitrary item SN/quantity values are semantically accepted by all client systems.

## LoginMod consumer of 30210

`GOEGame.LoginMod.OnSCInitRoleDetailData()` at RVA `0x1BB658`:

- hides the loading overlay;
- optionally processes RedPoint data;
- optionally updates UnionId from UnionLoginInfo;
- optionally updates PayTotal/VIP from PayInfo;
- optionally applies FirstRecharge and Power;
- records FirstLogin;
- optionally updates connected-center-server state;
- processes CloseFunctionCodeList;
- applies PromptEvilBattle;
- finally sets `LoginMod.IsInitRole = true`.

The handler does not directly read `bag` or `useInfo`; those are required by the generated message's own initialization contract. Other independent event subscribers may also consume these collections and should be checked before using dummy semantic values.

## Implication for test server

Current `GameTcpProtocolServer.kt` sends `byteArrayOf()` for SCInitRoleDetailData (30210). This cannot satisfy the client class's `IsInitialized` contract and should be replaced before expecting the role-initialization callback to complete.

Next: enumerate all subscribers to the 30210 event and inspect the nested item/bag consumers; then implement a minimal semantically safe non-empty bag/useInfo payload and validate on a real client run.
