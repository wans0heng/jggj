# 2026-12-17 — Candidate valid inventory item for minimal SCInitRoleDetailData

Branch: `server-0.5.2-client-test-gateway`

## Exact client config evidence

The extracted client `config_ConfData` SQLite database contains `conf_Item.sn = 203480`:

- SN: `203480`
- Name: `粗制小黄丹`
- `type = 8`, `typeChild = 1`
- `overlapNum = 99999`
- Description: restores HP immediately and over time.
- The item is present in the exact bundled config; this is not an invented SN.

The client `ItemInfo.UpdateData()` looks up `conf_Item` by DItem.SN. `BagInfo.AddOrUpdateItem()` uses the incoming ItemId to find an existing item; if none exists, it creates an ItemInfo from the DItem and updates it. Therefore 203480 is a valid candidate for a test stack, unlike a made-up SN.

## Candidate minimal inventory shape

To satisfy the generated 30210 initialization contract and the inventory handler's observed path:

- Outer SCInitRoleDetailData field 1: one DItemBag.
  - DItemBag field 1 Type = 1 (the main bag; ItemMod explicitly branches on Type == 1).
  - DItemBag field 2: one DBagPage; DBagPage fields are PageId=0, GridNum and UnlockCount. The appropriate GridNum/UnlockCount values should be taken from a real server response/configuration or established by a client test, not guessed.
  - DItemBag field 3: one DItem with:
    - field 2 Sn = 203480
    - field 3 Num = 1
    - field 7 BagType = 1
    - field 10 PageId = 0
- Outer SCInitRoleDetailData field 10: one DItemUseInfo with:
  - field 2 Sn = 203480
  - field 3 Used = 0

DItem ItemId (field 1) is optional according to its generated IsInitialized method. Omitting it leads the client BagInfo code to attempt a new ItemInfo creation from the configured SN.

## Caveat

This is a candidate schema-valid inventory fixture, not a confirmed accepted runtime payload. The page capacity values and the semantics of BagType/PageId still need validation against a real response or a device run. The item is a usable HP consumable, so its client-side medicine handling may run during initialization; monitor for side effects in the test client.
