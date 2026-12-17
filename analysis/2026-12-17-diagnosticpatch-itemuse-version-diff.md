# 2026-12-17 DiagnosticPatch version comparison: CSItemUse branch is not present in every export

## Files compared

Inspected the decompiled `ClientPatch.DiagnosticPatch.cs` files in the local `clientpatch-decompiled/sources` export:

- `fc9fd32cb10817e2f0410974d1f4576dc44992a9569a068c56af21f8f2eb34ee`
- `55bc628ba1fc7b22d64e5346a83cdfd6b63eba1b95e44f5214d976ba35df254d`
- `37220fb8b0dd15fdba230d16f88d3c9c7dbe3c16d0b88186cf8c9ed06a39ac65`
- `17b1635fb6faf655ec9fc9bda1b4c44fbdc4e84724b639c3624336d4a35bb19b`
- `17893e0dca179e5e27876805f1e8958046ecbc20b6e34b1b000b260e52624559`
- `30655febe9781b7bc0272d8617aa0641ffee2ae1440bd4642b478e74430bce3b`

## Comparison result

All six files have a `HandleItemUse(ItemInfo item)` method.

Five of the six inspected method bodies contain the branch:

- read `item.ItemConfig.useEffect`;
- when the array is non-empty and element zero equals `acceptQuest`, send `CSItemUse { Id = item.Info.ItemId, Num = 1 }` and return true;
- otherwise try `TreasureBoxClient.Open(item)`, then `BottleClient.Open(item)` if the treasure-box handler returns false.

One export, hash prefix `55bc628...`, has no `acceptQuest` branch in its method body; it only delegates to treasure-box and bottle handlers.

This is an observed difference between the exported patch variants. The filenames/hashes alone do not identify their exact game build chronology, so it is not safe to claim which release introduced or removed the branch without matching each export to an APK/build manifest.

## Quest server code boundary

The available `HostingServer.QuestMsgHandler` source handles `SCHostingServerSyncQuestGoal` and `SCHostingServerQuestAction`. It does not contain an `OnSCItemUse` handler or a `CSItemUse` handler. These hosting-server messages are a separate path and cannot be used as evidence for the normal `CSItemUse` response semantics.

## Conclusions

- The accept-quest item route is confirmed in five inspected DiagnosticPatch exports, but not all six.
- This is likely patch/build-dependent behavior; exact build mapping remains unknown.
- The available HostingServer quest handlers do not reveal the normal item-use protocol.
- No numeric message ID, protobuf tag, success response, inventory consumption rule, or quest acceptance validation has been established here.

## Next steps

1. Match each ClientPatch export hash to the source APK/build version.
2. Recover the actual `OnSCItemUse` implementation from the hot-update assembly metadata and IL.
3. Locate normal quest acceptance message handlers and determine how item-use acceptance mutates quest and inventory state.
4. Only then implement a transactional server handler.

No server code or APK was changed.
