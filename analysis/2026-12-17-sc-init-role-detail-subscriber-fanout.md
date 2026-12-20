# 2026-12-17 — 30210 subscriber fan-out and inventory initialization path

Branch: `server-0.5.2-client-test-gateway`

## Subscriber fan-out

A metadata/IL scan of the repaired ILProject assembly found **29 methods named `OnSCInitRoleDetailData`**. The registration methods load message ID `0x7602` (30210), create delegates to these handlers, and call `RegIL`. This is not a message consumed only by LoginMod.

Key consumers confirmed by IL:

- `LoginMod`: reads optional RedPoint, UnionLoginInfo, PayInfo, FirstRecharge, Power, FirstLogin, ConnectedCenterServer, CloseFunctionCodeList and PromptEvilBattle; finally sets `IsInitRole = true`.
- `ItemMod`: reads `BagList`, `UseInfoList`, `Currencies`, `WuXun`, `Vigor`, `EquipComm`, `DailyCurrenciesList`, `OpenSettingList` and `ValueSettingList`; initializes inventory and calls `OnBagItemInit`.
- `HeroDataMod`: reads Power, ModulePowerList, optional RelationProtect and PaidTransferFreeTimes.
- `PetMod`: optionally reads PetBattleInfo and BattlePetInfoList.
- `UnionMod`: optionally reads UnionLoginInfo and UWarAttrRecord.
- `ActivityLobbyMod`: reads ActivitysList and ActivityTimesList to build activity state.
- `ShopMod`: reads GoodsBuyRecordList.
- `FundMod`: reads FundBuyList.
- `AuctionAndSaleMod`: reads TransactionUseSellCount.
- `HeadFrameMod`: reads DressSelect.
- `HeadTitleMod`: reads AllTitleInfo.
- `HeroMissionMod`: reads HeroMissionCompleteGroup.
- `MailMod`: calls OnCSRedPointMail.
- `MiscMod`: reads OpenedPushTypeList.
- Other registered consumers include OfflineAwardMod, ActivityPreviewMod, RedEnvelopeRainMod, KillBanditMod, BoothMod, BossPersonalMod, CarnivalMod, ChallengeTowerMod, DemonTowerMod, FactionFightingMod, FunctionMod, GiftShopMod, SkillCultivateMod and URobberMod.

This confirms 30210 is a broad role-state bootstrap message, not merely a LoginMod acknowledgement.

## Inventory minimum structure refined

`ItemMod.InitBagItems()` at RVA `0x1B294C` iterates `SCInitRoleDetailData.BagList`:

- If `DItemBag.Type == 1`, it reads the first `PageList` entry and uses `UnlockCount` and `GridNum` to initialize the main bag capacity.
- It iterates each bag's `ItemsList`; for each DItem it reads `BagType` and `PageId`, maps them through `ResetBagType`, obtains the target bag and calls `BagInfo.AddOrUpdateItem`.
- It then calls `InitUseInfo(UseInfoList)`; each `DItemUseInfo` maps `Sn` to a daily-use counter and assigns `Used`.

Nested schemas confirmed:
- `DItemBag`: field 1 Type (enum), field 2 repeated DBagPage, field 3 repeated DItem.
- `DBagPage`: field 1 PageId int32, field 2 GridNum int32, field 3 UnlockCount int32. DBagPage's generated IsInitialized always returns true.
- `DItem`: field 1 ItemId int64 (optional), field 2 Sn int32 (required), field 3 Num int32 (required), field 7 BagType (enum), field 10 PageId int32; other fields are optional.
- `DItemUseInfo`: field 2 Sn int32 (required), field 3 Used int32 (required).

`BagInfo.AddOrUpdateItem()` looks up an existing ItemInfo by DItem.ItemId; if none exists, it creates one from the DItem and updates it using the configured item SN. Therefore the DItem SN must exist in the client's `conf_Item` table; an arbitrary SN is not a safe test value.

## Implication

An empty 30210 payload fails the generated SCInitRoleDetailData initialization contract. A minimal structurally valid response must include non-empty bag and useInfo lists, but a usable inventory response also needs a semantically valid configured item, a main bag (type 1), a page entry and matching item BagType/PageId. Other modules consume additional optional fields, so a response that passes only the generated IsInitialized check is not equivalent to a fully initialized role.

Next work:
1. choose a valid low-impact item SN from the exact bundled `conf_Item` configuration and verify its bag compatibility;
2. inspect the remaining consumers' assumptions for null/empty nested lists;
3. only then update the test server's 30210 payload and build a new APK;
4. validate that the client sends the next scene/role initialization request and reaches the scene.
