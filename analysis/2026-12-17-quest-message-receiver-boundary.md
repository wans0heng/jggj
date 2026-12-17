# 2026-12-17 Quest message receiver boundary and accept-quest type inventory

## Files inspected

- `ilproject-decompiled/aecc4ac7d9ecc4a0.HostingServer.MsgReceiver.cs`
- `ilproject-decompiled/aecc4ac7d9ecc4a0.HostingServer.QuestMsgHandler.cs`
- `ilproject-decompiled/aecc4ac7d9ecc4a0.types.txt`

## Confirmed HostingServer receiver registrations

The decompiled `HostingServer.MsgReceiver.Init()` explicitly registers:

| Message ID | Message type / handler |
|---:|---|
| 35021 | `SCHostingServerQuestAction` -> `QuestMsgHandler.OnSCHostingServerQuestAction` |
| 35020 | `SCHostingServerSyncQuestGoal` -> `QuestMsgHandler.OnSCHostingServerSyncQuestGoal` |

The corresponding handler bodies show:

- `OnSCHostingServerSyncQuestGoal` reads `SCHostingServerSyncQuestGoal`, resolves the current `SceneRole`, and calls `ModQuest.SyncQuestGoal(msg.Goal.QuestSn, msg.Goal.GoalSn, msg.Underway)`.
- `OnSCHostingServerQuestAction` reads `SCHostingServerQuestAction`, then calls `ModQuest.DoAction(sceneRole, msg.ActionType, msg.ParamList, msg.ExParam)`. If the role is not yet in-world, the action is deferred until scene entry.

These are HostingServer-to-game-server/client integration messages in this receiver. They are not evidence that 35020/35021 are normal client quest-acceptance request IDs.

## Quest message types in the type inventory

The type inventory contains:
- `GOEGame.Message.CSAcceptQuest`
- `GOEGame.Message.CSAcceptQuestChain`
- `GOEGame.Message.SCExecuteQuestAction`
- `GOEGame.Message.CSItemUse`
- `GOEGame.Message.SCItemUse`

The inspected `HostingServer.MsgReceiver.Init()` does not register `CSAcceptQuest`, `CSAcceptQuestChain`, or `CSItemUse`. This is only a statement about this receiver/export, not proof that the full game server lacks handlers elsewhere.

## Consequence for item 203981 / quest 26002

The earlier configuration evidence links item 203981's `useEffect` to `acceptQuest` with parameter 26002, and the quest table contains quest 26002 (天界榜文).

The new receiver evidence does not establish:
- the normal game-server message ID for `CSItemUse` or `CSAcceptQuest`;
- whether the item-use handler internally invokes the same quest acceptance logic as `CSAcceptQuest`;
- whether item 203981 is consumed on success;
- the `SCItemUse` response schema or semantics.

## Next steps

Search the full message dispatch registration and client response callback metadata, not just the HostingServer receiver. Recover the actual `OnSCItemUse` body and the normal quest acceptance handler before implementing any server-side quest or inventory mutation.

No Android server code or APK was changed.
