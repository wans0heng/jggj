# 2026-12-17 Quest 26002 target monster and required kill count decoded

## Sources inspected

Local SQLite database:
`netmod-analysis/unity-analysis/exports/config_ConfData`

Tables:
- `conf_Quest`
- `conf_QuestGoal`
- `conf_CreatureSpawnMethod`
- `conf_Creature`

Server source:
`ilproject-decompiled/77eb65ae9af4eecc.HostingServer.QuestEventHandler.cs`

## 1. Quest goal parameter decoded

For `conf_Quest.sn = 26002` (天界榜文):

- `goals` BLOB: `01 00 00 00 B4 F7 03 00`
- Count prefix = 1
- Following little-endian Int32 = 260020

Thus quest 26002 references one goal, 260020.

For `conf_QuestGoal.sn = 260020`:

- `goalNum = 1`
- `goalType = 2`
- `goalParam` BLOB: `02 00 00 00 C0 76 DB 01 12 00 00 00`

Decoded as a count-prefixed array of two little-endian Int32 values:
1. `31160000`
2. `18`

The earlier apparent mismatch is resolved: `goalNum = 1` is the number of goal entries referenced by the quest, while the goal's parameter array carries the target group and required count.

## 2. Target group resolves to 修罗云游天将

In `conf_CreatureSpawnMethod`, records with `groupId = 31160000` exist. All eight inspected spawn records are in scene 311 and their `creatureSns` array points to creature 31301.

In `conf_Creature`:

- `sn = 31301`
- `name = 修罗云游天将`
- `desc = 天界榜文目标`
- `level = 147`

Therefore the quest goal parameter resolves to:
- target monster spawn group: 31160000
- target creature: 31301 (修罗云游天将)
- required count: 18

This agrees with item 203981's description, which says the item starts the 天界榜文 quest and asks the player to kill 18 修罗云游天将.

## 3. Server event path cross-reference

The HostingServer `QuestEventHandler.OnMonsterBeKilledBefore` obtains `monsterObj.SpawnMethodConf`, derives each participating role, and invokes:

- `QuestManager.Inst().FireEvent(role, EQuestSceneGoalType.KILL_MONSTER, monsterGroupId)`
- `QuestManager.Inst().FireEvent(role, EQuestSceneGoalType.KILL_MONSTER_COLLECT, monsterGroupId)`

For the quest's spawn group 31160000, the server event path therefore supplies the same group ID found in the goal parameter.

This is a strong configuration-to-event correlation. The exact numeric enum value for `goalType = 2` and the internal progress increment implementation are not yet recovered because `QuestManager` implementation is outside the currently exported HostingServer source set.

## 4. Persistence and implementation boundary

The evidence now identifies the quest's target and count, but does not reveal the persisted quest progress payload or the exact outbound client update protocol. The exported HostingServer source includes `SCUpdateQuestGoal` and `CSFinishQuestGoal` in the message type inventory, but no normal quest message handler registration has been established from this evidence.

Do not yet implement a quest progress database schema based on guessed protobuf fields. Next recover:
- `QuestManager.FireEvent` and goal progress update behavior;
- the mapping for `goalType = 2`;
- `SCUpdateQuestGoal` payload and message ID;
- quest state serialization/reload path.

No Android server code or APK was changed.
