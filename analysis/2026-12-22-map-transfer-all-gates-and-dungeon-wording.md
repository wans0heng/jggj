# 2026-12-22 — Follow-up: all recovered client transfer gates and dungeon wording

Branch: `server-0.5.17-protocol-repair`

## Sources directly inspected

- `/mnt/data/源码.zip`, both `源码/ZxGame/data/all_conf/conf_Localize.tsv` copies.
- `/mnt/data/original-client-analysis.zip`, including:
  - `decompiled/GOEGame/TransferMod.cs`
  - `decompiled/GOEGame/ChatMod.cs`
  - `decompiled/HostingServer/TransferManager.cs`
  - `decompiled/GOEGame/ConfScene.cs`

## Localization result

The recovered `conf_Localize.tsv` has:
- 133006: `当前场景不可以传送`
- 121146: `当前场景不能传送`
- 3003: `游泳状态下不能传送`
- 3038: `组队跟随状态下不能传送`

A full scan of the recovered localization rows for transfer-related text did not find the literal phrase `副本内不能传送` or `副本内不可以传送`.

One related explanatory item exists:
- 1000007085: `在仇敌界面追踪在线仇敌，每次消耗1个。双方均须位于允许传送的普通地图，不能追踪进入或离开副本。`

This is explanatory item text about enemy tracking, not the world-map transfer popup. It must not be mistaken for the popup source.

## Additional client gate: chat position links

`GOEGame.ChatMod.HandlePos` checks:
`sceneSn != SceneMod.Inst.SceneSN && SceneMod.Inst.SceneConf.isTransfer == 0`

When true, it displays local message 133006 and aborts position-link navigation. This is a second caller of the same current-scene transfer restriction, specifically for chat position links.

## Server behavior for world-map transfer

The recovered original server `HostingServer.TransferManager.WorldMapTransfer` checks:
- at least one parameter;
- target `ConfScene` exists;
- target is included in `WorldMap`;
- target `confScene.isTransfer == 1`.

Only then does it call `GotoScene(..., EChangeSceneType.WORLD_MAP, line)`. If those checks fail, this method simply does not execute the transfer; this excerpt does not show a “dungeon cannot teleport” notification.

## Diagnostic conclusion

The recovered original client localization and the recovered transfer code do not support attributing the exact phrase “副本内不能传送” to the `TransferMod.GetIsTransfer` gate. That gate emits key 133006, whose source text is “当前场景不可以传送”.

The exact popup reported by the user is therefore still unlocated. Plausible remaining sources include another client UI/resource build, another transfer entry point (such as item use), or a server notification from a different handler. These are hypotheses, not confirmed findings.

## Safe next step

Do not loosen the server world-map allowlist and do not relabel normal scene 301 as a dungeon. Capture the exact failed action and correlate whether 30366 is emitted. If it is absent, identify the calling UI/item path and its local message. If it is present, decode the transfer type and inspect the matching server handler/notification.

No application code, transfer policy, tasks, items, or main branch was changed.
