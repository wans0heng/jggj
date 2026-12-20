# 2026-12-17 Quest event path audit: manager types exist but implementations are not exported

## Reopened source files

Compared both local HostingServer exports:

- `77eb65ae9af4eecc.HostingServer.QuestEventHandler.cs`
- `77eb65ae9af4eecc.HostingServer.QuestMsgHandler.cs`
- `aecc4ac7d9ecc4a0.HostingServer.QuestEventHandler.cs`
- `aecc4ac7d9ecc4a0.HostingServer.QuestMsgHandler.cs`

Both export variants contain the same relevant quest event and message-handler logic.

## Confirmed event call path

### Monster kill

`QuestEventHandler.OnMonsterBeKilledBefore(monsterObj, caster)`:

1. Reads `monsterObj.SpawnMethodConf`; returns if null.
2. Collects enemy IDs from the monster threat list and includes the caster owner/self when it is a SceneRole.
3. Resolves those IDs to SceneRole instances.
4. Calls `QuestManager.EventHandlerForRole` for each role.
5. In the callback, calls:
   - `QuestManager.FireEvent(role, KILL_MONSTER, monsterGroupId)`
   - `QuestManager.FireEvent(role, KILL_MONSTER_COLLECT, monsterGroupId)`
   - `QuestManager.FireEvent(role, ATTACK_BOSS, monsterGroupId, param)`
6. Sends `CSHostingServerKillCreature { SpawnSn = confSpawn.sn }` to the server.

This proves the event types and group ID passed into the manager. It does not expose the manager's matching, increment, completion, persistence, or outbound notification implementation.

### Other observed event sources

- `OnGather` resolves `ConfCreatureSpawnMethod.groupId` and fires `GATHER`.
- `OnEscortSuccess` fires `ESCORT`.
- `OnSceneRoleBeKilled` fires `HUMAN_DEAD`.
- `OnMonsterBeHit` fires `ATTACK_BOSS`.

## Quest synchronization/action receiver

`QuestMsgHandler.OnSCHostingServerSyncQuestGoal` reads `SCHostingServerSyncQuestGoal`, resolves the SceneRole, and calls:

`sceneRole.HumanModules.GetModQuest().SyncQuestGoal(msg.Goal.QuestSn, msg.Goal.GoalSn, msg.Underway)`

`OnSCHostingServerQuestAction` reads `SCHostingServerQuestAction` and calls `ModQuest.DoAction(sceneRole, msg.ActionType, msg.ParamList, msg.ExParam)`, immediately if the role is already in-world, otherwise after scene entry.

These are confirmed HostingServer integration paths, not the normal client quest acceptance or progress-update protocol.

## Important export limitation

The type inventories do contain:
- `HostingServer.EQuestSceneGoalType`
- `HostingServer.ModQuest`
- `HostingServer.QuestManager`
- `HostingServer.SceneQuestGoalBase`

However, neither export contains decompiled source files for `QuestManager`, `ModQuest`, or `EQuestSceneGoalType`. Searching the exported source directory finds only the event/receiver files and compiler-generated closures. Thus the current exports cannot establish:
- numeric enum values (including whether config `goalType=2` maps to KILL_MONSTER);
- exact progress increment and completion behavior;
- save/load format;
- client-facing `SCUpdateQuestGoal` message ID or payload.

The mere presence of the types in a type-name inventory is not enough to reconstruct their methods or fields.

## Next extraction target

The next useful input is a full metadata/IL dump for `HostingServer.QuestManager`, `HostingServer.ModQuest`, and `HostingServer.EQuestSceneGoalType`, or the original assembly from which those types can be extracted. Do not invent a quest progress schema or wire fields from the event call sites alone.

No Android server code or APK was changed.
