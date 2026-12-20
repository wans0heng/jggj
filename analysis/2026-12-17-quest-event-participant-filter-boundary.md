# 2026-12-17 Quest event participant-filter boundary recheck

## Source re-opened

Directly re-opened:
`ilproject-decompiled/aecc4ac7d9ecc4a0.HostingServer.QuestEventHandler.cs`
and compared it with:
`ilproject-decompiled/77eb65ae9af4eecc.HostingServer.QuestEventHandler.cs`.

The two decompiled variants are identical for this class.

## Confirmed kill-event flow

In `OnMonsterBeKilledBefore(MonsterObject monsterObj, UnitObject caster)`:

1. Reads `monsterObj.SpawnMethodConf`; returns immediately if null.
2. Builds a `HashSet<long>` from `monsterObj.ModThreat.GetThreatList()`, adding each `ThreatInfo.EnemyId`.
3. If `caster?.GetOwnerOrSelf()` is a `SceneRole`, adds that owner's ID.
4. Resolves each ID through `monsterObj.Scene.GetWorldObject<UnitObject>(id)?.GetOwnerOrSelf()`.
5. Keeps only resolved objects that are `SceneRole`, deduplicated in a `HashSet<SceneRole>`.
6. For each candidate role, calls `QuestManager.Inst().EventHandlerForRole(sceneRole, monsterObj, callback)`.
7. Inside that callback, fires `KILL_MONSTER`, `KILL_MONSTER_COLLECT`, and `ATTACK_BOSS`, using the supplied `monsterGroupId`; the boss event includes `Param.MONSTER_KEY`.
8. The callback also sends `CSHostingServerKillCreature` with `SpawnSn = confSpawn.sn`.

A separate dungeon-only branch calls `QuestManager.Inst().EventHandlerForAll(monsterObj, callback)` and fires `PROTECT_MONSTER`.

## Other event paths in the same class

- `OnEscortSuccess`: `ESCORT` with escortSn.
- `OnGather`: resolves `ConfCreatureSpawnMethod`; if present, fires `GATHER` with `groupId`.
- `OnMonsterBeHit`: uses `EventHandlerForRole(caster, monsterObj, callback)` and fires `ATTACK_BOSS` with `MONSTER_KEY`.
- `OnSceneRoleBeKilled`: fires `HUMAN_DEAD` with parameter 0.

## What this proves and what it does not

This source proves the participant-candidate construction and the event calls made after `EventHandlerForRole` invokes the callback. It does **not** reveal the internal filtering performed by `EventHandlerForRole`, nor the matching/progress logic in `QuestManager.FireEvent`.

The available decompiled export contains no standalone `QuestManager.cs` or `ModQuest.cs`; recursive source search finds only call sites, not their implementations. The type inventory confirms those type names exist but does not provide their method bodies.

Therefore it is not yet possible to state whether the manager filters by active quest, scene, team, level, ownership, or other conditions. Those are open questions, not established behavior.

## Implementation boundary

Do not implement kill quest progress by blindly incrementing every online role. Preserve at least the source-confirmed participant candidate filtering and keep the manager's additional filter unknown until its implementation or a verified runtime trace is available.

No Android server source or APK was changed.
