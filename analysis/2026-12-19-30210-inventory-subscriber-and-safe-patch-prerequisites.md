# 2026-12-19 — 30210 inventory fan-out: implementation constraints before patching

## New evidence consolidated

The repository's earlier IL scan report `analysis/2026-12-17-sc-init-role-detail-subscriber-fanout.md` establishes that message 30210 is consumed by 29 registered handlers, not just LoginMod. The most consequential subscriber is ItemMod:

- `ItemMod.InitBagItems()` iterates BagList.
- For each DItemBag it iterates ItemsList and maps DItem.BagType/PageId into a BagInfo.
- For Type == 1 it reads the first DBagPage to initialize main-bag capacity (GridNum/UnlockCount).
- It then initializes UseInfoList by mapping DItemUseInfo.Sn to a daily-use counter and applying Used.

The generated schema audit in `analysis/2026-12-17-sc-init-role-detail-required-fields.md` says DItemBag requires non-empty ItemsList; DItem requires Sn(field 2) and Num(field 3); DItemUseInfo requires Sn(field 2) and Used(field 3). Thus the current server's four empty bag descriptors and UseInfo without Sn are not merely incomplete optional metadata under that analyzed assembly.

## Candidate item and why a blind patch is still unsafe

The exact bundled client config has `conf_Item.sn=203480` ("粗制小黄丹", type=8/typeChild=1). Existing fixture analysis shows this SN is recognized by ItemInfo.UpdateData and is a candidate for a valid consumable DItem. Suggested minimal shape for a single main-bag fixture is:
- one DItemBag Type=1;
- one DBagPage (PageId=0, GridNum/UnlockCount values still require source evidence);
- one DItem with Sn=203480, Num=1, BagType=1, PageId=0;
- one DItemUseInfo with Sn=203480, Used=0.

However, this does not justify copying that same item into every empty bag descriptor. The current server emits bag types 1, 2, 10 and 3. Inventing duplicate stacks or putting an item in an unverified bag category can corrupt client inventory state. The login sequence also sends persistent inventory and equipped-item snapshots after 30210. Any item included in 30210 should use the same persistent ItemId as its later SC_ITEM_CHANGE so BagInfo.AddOrUpdateItem updates the existing entry instead of creating a second item.

## Patch prerequisites

1. Resolve the exact ILProject archive used by the target APK/runtime; the two archived assemblies differ and the C# Build60001.cs source comment in current Kotlin code conflicts with one archived generated IsInitialized contract.
2. Recover the original Build60001.cs bag construction and the actual bag-type/page rules; do not infer the values from the comment.
3. Trace ResetBagType and ItemMod's per-type bag creation to learn which DItemBag types must be present and which may be omitted when empty.
4. Decide whether 30210 should carry database.listInventory rows, equipped items, or only system bag metadata. Avoid duplicate IDs across the following SC_ITEM_CHANGE packets.
5. Only then change the encoder and add tests that decode the outgoing protobuf, assert all generated required fields, and verify stable ItemId de-duplication.

## Current status

No protocol code was changed in this follow-up. No new server APK was built and no device test was run. The existing static finding remains: current server output has no ItemsList on its four DItemBag entries and omits UseInfo.Sn; compatibility with the exact runtime must be proven before claiming a fix.
