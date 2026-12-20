# 2026-12-19 — Quest kill progression state guard

## C# source audit performed this round

Inspected the uploaded `源码.zip` source archive, including:

- `源码/ZxGame/Combat.cs`: `GrantKillRewards` and `QuestKillProgress`.
- `源码/ZxGame/Quest.cs`: `QuestAdvance`, NPC completion, finish-goal handling, submit flow.
- `源码/ZxGame/QuestData.cs`: goal type, kill count, monster key mapping.
- `源码/ZxGame/Equip.cs`: equipment panel-key map, equipped bonuses, HP/MP limit recalculation, equip/unequip.
- `源码/ZxGame/Scene.cs`: monster AI attack, death, respawn.
- `源码/ZxGame/SpawnData.cs`: spawn row scene/creature/level/EXP fields.
- `源码/ZxGame/BoxPrize.cs`: award groups and deterministic maximum-baseWeight row behavior.
- `源码/ZxGame/RoleDb.cs`: role progress persistence.
- `源码/ZxGame/GameConf.cs`: configuration loading and combat configuration access.

## Confirmed behavior and omission

- C# `Combat.cs::QuestKillProgress` advances kill quests only when the current quest state is `QS_UNDERWAY`, goal type is 2, and the configured monster key matches `sceneSn * 100000 + creatureSn` (unless the quest has no specific monster key).
- Kotlin already checked goal type and monster key, but did not require the quest state to be UNDERWAY before calling `advanceQuest`. This could emit redundant progress updates for FINISHED/SUBMITTED quests.
- Kotlin now explicitly checks `questState.state == 1` before advancing kill progress, matching the C# state gate.

## Other verified notes

- C# `Equip.cs` maps equipment base attribute 71→panel 70 (attack), 91→90 (defense), 11→10 (HP cap), and 711→710 (MP cap); equipment bonuses use `baseAttrSectionMin`.
- Kotlin equipment bonus data already includes panel keys 70/90/10 and the prior commit connected key 70 to outgoing damage. Equipment changes already recalculate HP and push attribute updates.
- C# `Combat.cs` explicitly leaves the full monster drop table path as TODO; the current level-tier medicine drop is an intentional compatibility fallback, not a complete weighted drop system.
- C# `Scene.cs` monster-to-player damage is a random 3..7 integer hit after a range recheck. Kotlin currently uses a random 3..7 integer hit with a range recheck; no unverified defense formula was added.

## Kotlin change

- File: `android-test-server/app/src/main/java/net/zxgl/testserver/GameTcpProtocolServer.kt`
- Commit: `6b76302dd6e04afd6e9577648cd59b06784e8058`
- Added the UNDERWAY-state guard around kill-quest progression.

## CI results

Previous commit `ff4b19d3e4ef6791d997de1a11c7f4878107c629` completed successfully:
- Android Test Server CI run 50465607292: success, including protocol regression, web registration regression, full unit test suite, debug APK build and test APK upload.
- Signed Android APK workflow run 50465607288: success, including permanent-signature APK build and private test release publication. The optional Actions artifact upload was skipped due repository quota; the release publication step succeeded.

Current code commit `6b76302dd6e04afd6e9577648cd59b06784e8058` triggered new workflows:
- Android Test Server CI run 50465941726: queued at audit time.
- Signed APK workflow run 50465941707: queued at audit time.
No success is claimed for the new commit until these runs finish.
