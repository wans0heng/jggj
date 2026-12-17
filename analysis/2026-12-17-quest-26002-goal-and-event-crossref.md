# 2026-12-17 Quest 26002 goal record and server quest event cross-reference

## Configuration database evidence

Source: local SQLite database `netmod-analysis/unity-analysis/exports/config_ConfData`.

### Quest row

`conf_Quest.sn = 26002`:

- `name`: 天界榜文
- `goals` BLOB: `01 00 00 00 B4 F7 03`

The first four bytes decode as a little-endian count of 1. The remaining three bytes decode as little-endian integer 260020. This points to one goal record.

### Goal row

`conf_QuestGoal.sn = 260020` exists:

- `goalNum`: 1
- `questGroup`: 260020
- `groupRelation`: 1
- `goalType`: 2
- `goalParam` BLOB: `02 00 00 00 C0 76 DB 01 12 00 00 00`
- `findPath` BLOB: `02 00 00 00 02 00 00 00 C0 76 DB 01`

The goal parameter encoding has not yet been fully decoded. Do not infer the target monster ID or count from these bytes alone.

## Server quest event evidence

Source: `ilproject-decompiled/77eb65ae9af4eecc.HostingServer.QuestEventHandler.cs`.

The inspected code contains:
- `OnMonsterBeKilledBefore`: gathers relevant scene roles and fires `EQuestSceneGoalType.KILL_MONSTER` and `KILL_MONSTER_COLLECT` events for each eligible role.
- It also fires `ATTACK_BOSS` for the monster group and sends `CSHostingServerKillCreature` with the creature spawn configuration ID.
- `OnMonsterBeHit` also fires `ATTACK_BOSS`.
- `OnGather` fires `GATHER`.

This establishes that the HostingServer quest event system processes monster-kill and gather events. It does not yet prove that `conf_QuestGoal.goalType = 2` maps to `KILL_MONSTER`; the enum mapping and `goalParam` schema still need to be recovered.

## Important discrepancy to resolve

The item description for item 203981 says it starts the 天界榜文 task and describes killing 18 修罗云游天将. The quest goal row currently shows `goalNum = 1`. These values may represent different layers (e.g. goal groups versus per-target count), but that is not established. Do not overwrite one with the other or implement a fixed count of 18 based only on this comparison.

## Next steps

1. Recover the enum mapping for `EQuestSceneGoalType` and the quest goal config decoder.
2. Decode `goalParam` for goal 260020 and identify its target group and count semantics.
3. Trace `QuestManager.FireEvent` to the goal progress mutation and outbound quest update messages.
4. Separately recover the normal client request registration for `CSItemUse` and `CSAcceptQuest`.

No server code or APK was changed.
