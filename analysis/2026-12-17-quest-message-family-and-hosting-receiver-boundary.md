# 2026-12-17 Quest message family distinction and receiver boundary

## Evidence inspected

Client type inventory:
`netmod-analysis/ilproject-decompiled/77eb65ae9af4eecc.types.txt`

Server decompiled source:
`netmod-analysis/ilproject-decompiled/aecc4ac7d9ecc4a0.HostingServer.QuestMsgHandler.cs`
`netmod-analysis/ilproject-decompiled/aecc4ac7d9ecc4a0.HostingServer.MsgReceiver.cs`

## Client message types present

The type inventory contains these distinct message types:

- `SCUpdateQuestGoal`
- `DQuestGoalUpdate`
- `SCUpdateQuest`
- `SCUpdateAcceptableQuest`
- `SCTriggerQuest`
- `CSAcceptQuest`
- `CSSubmitQuest`
- `CSFinishQuestGoal`
- `CSQueryQuestList` / `SCQueryQuestList`
- `CSAcceptQuestChain` / `SCUpdateQuestChain`

This establishes distinct client-side message type names, not their numeric IDs or payload schemas.

## Hosting-server receiver boundary

The decompiled `HostingServer.QuestMsgHandler` contains:
- `OnSCHostingServerSyncQuestGoal`: reads `SCHostingServerSyncQuestGoal`, resolves the scene role, and calls `ModQuest.SyncQuestGoal(msg.Goal.QuestSn, msg.Goal.GoalSn, msg.Underway)`.
- `OnSCHostingServerQuestAction`: reads `SCHostingServerQuestAction`, resolves the scene role, and calls `ModQuest.DoAction(...)`, immediately if the role is in-world or deferred until scene entry otherwise.

The hosting-server message receiver registers:
- 35020 -> `QuestMsgHandler.OnSCHostingServerSyncQuestGoal`
- 35021 -> `QuestMsgHandler.OnSCHostingServerQuestAction`

These are HostingServer-to-game-server receiver registrations. They are not evidence that the ordinary client request `CSAcceptQuest` uses either ID, nor do they identify the client-facing `SCUpdateQuestGoal` numeric ID.

## Key interpretation

The type inventory distinguishes goal-level updates (`SCUpdateQuestGoal` with `DQuestGoalUpdate`) from whole-quest updates (`SCUpdateQuest`), acceptable-quest updates, and quest-trigger messages. A future implementation should model these as separate protocol events rather than inventing one generic quest-update packet.

## Still unknown

- Numeric IDs and protobuf field tags/wire types for all client quest messages.
- `OnSCUpdateQuestGoal` method body, declaring type, and registration site.
- The exact relationship between `SCUpdateQuestGoal` and `DQuestGoalUpdate`.
- Ordinary client `CSAcceptQuest` handler and acceptance validation.
- `QuestManager` / `ModQuest` progress mutation and persistence implementation.

No Android server code or APK was changed. Do not treat hosting-server receiver IDs 35020/35021 as client protocol IDs.
