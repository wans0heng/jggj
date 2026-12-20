# 2026-12-17 Quest handler source reinspection

## Files directly inspected

- `ilproject-decompiled/aecc4ac7d9ecc4a0.HostingServer.QuestMsgHandler.cs`
- `ilproject-decompiled/aecc4ac7d9ecc4a0.HostingServer.MsgReceiver.cs`
- `ilproject-decompiled/77eb65ae9af4eecc.types.txt`

## Direct source findings

`QuestMsgHandler.OnSCHostingServerSyncQuestGoal(ClientMsgParam param)`:
1. Deserializes `SCHostingServerSyncQuestGoal`.
2. Resolves the `SceneRole` from the client message parameter.
3. If a scene role exists, obtains `ModQuest`.
4. Calls `SyncQuestGoal(msg.Goal.QuestSn, msg.Goal.GoalSn, msg.Underway)`.

`QuestMsgHandler.OnSCHostingServerQuestAction(ClientMsgParam param)`:
1. Resolves the `SceneRole`.
2. Deserializes `SCHostingServerQuestAction`.
3. Builds an action calling `ModQuest.DoAction(sceneRole, msg.ActionType, msg.ParamList, msg.ExParam)`.
4. Executes immediately if `sceneRole.InWorld`; otherwise schedules it through `InvokeAfterEnterScene`.

`MsgReceiver.Init()` directly registers:
- `Reg(35021, QuestMsgHandler.OnSCHostingServerQuestAction)`
- `Reg(35020, QuestMsgHandler.OnSCHostingServerSyncQuestGoal)`

These registrations are proven by the source. They belong to the HostingServer receiver table.

## Client message type inventory cross-check

The client type inventory contains:
- `GOEGame.Message.DQuestGoalUpdate`
- `GOEGame.Message.SCUpdateQuestGoal`
- `GOEGame.Message.SCUpdateQuest`
- `GOEGame.Message.SCTriggerQuest`
- `GOEGame.Message.CSAcceptQuestChain`
- `GOEGame.Message.CSFinishQuestGoal`
- `GOEGame.Message.CSAcceptQuest`

A recursive search of the available decompiled C# source did not find implementations or registrations for `CSAcceptQuest` or `OnSCUpdateQuestGoal`. This is a limitation of the current source export, not proof that those methods do not exist in the original assembly.

## Consequence for server implementation

Do not wire client `CSAcceptQuest` to message 35020 or 35021. The latter are HostingServer-internal receiver IDs with different message classes and semantics.

The client-facing quest protocol remains incomplete until the original assembly metadata and method bodies (or a verified network trace) provide:
- client request message ID;
- protobuf field numbers and wire types;
- handler and response mapping;
- acceptance/progress state mutation semantics.

No Android server source or APK was changed in this inspection.
