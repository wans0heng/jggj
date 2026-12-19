# 2026-12-19 — Combat source cross-check and equipped attack port

## Source files checked in the uploaded C# archive

- `源码/ZxGame/Combat.cs`: `HandleCast`, damage calculation, `GrantKillRewards`, `AddExp`.
- `源码/ZxGame/Equip.cs`: `EQUIP_PANEL_KEY`, `EquipCombatBonus`, `ApplyEquipLimits`, `PushEquipAttributes`.
- `源码/ZxGame/GameConf.cs`: magic combat config and formula-related configuration comments.
- `源码/ZxGame/BoxPrize.cs`: `GrantConfAward`, `RandBestRow`, award granting.
- `源码/ZxGame/SpawnData.cs`: spawn row fields used by combat reward handling.
- `源码/ZxGame/Scene.cs`: monster AI, attacks, respawn and scene state.
- `源码/ZxGame/QuestChain.cs`: award-chain references.
- `源码/ZxGame/RoleDb.cs`: role and persistent-state schema.

## Verified source/config findings

1. `Equip.cs` maps equipment attribute key 71 to panel key 70 (attack), and `EquipCombatBonus` sums equipped items' `baseAttr` values using `baseAttrSectionMin`. `Combat.cs` then calculates attack as `15 + EquipCombatBonus(sess)[70]`.
2. Kotlin already packages `data/equipment_attributes.tsv` with `panel_key=70` values. The TCP combat handler previously used only base attack 15 and omitted equipped attack.
3. Updated Kotlin damage calculation now adds `EquipmentAttributeCatalog.bonus(context, database.listEquipment(roleId))[70]` to base attack 15 before applying the existing defense, skillAttack, and minDamage terms.
4. The original `conf_Creature.tsv` scene-301 templates point to `conf_CreatureCommonAttr` rows. The referenced `attr1..attr40` arrays contain `[91,value,0]` entries; key 91 corresponds to panel defense 90. All 28 scene-301 creature templates were checked against the referenced rows, and their values match the existing Kotlin map:
   - 21001/21009: 11; 21002/21010/21017: 14; 21003/21004/21005/21011/21013/21016: 21; 21006/21007/21008/21012/21014/21015: 28.
   - 21101/21107: 14; 21102/21108/21111: 21; 21103/21109: 28; 21104: 16; 21105: 23; 21106: 36; 21110: 52.
5. There is a source discrepancy that must remain explicit: `Combat.cs` comments describe the formula as attack minus defense plus skill attack, but the executable line computes `atk + skillAtk` and the comment says defense is treated as zero. The config rows do contain defense values. Kotlin currently uses those config-backed defense values; this is a deliberate data-backed behavior beyond the literal C# executable line, not a claim that the old C# handler already applied defense.
6. `Combat.cs` itself labels the full monster drop path as TODO and still grants level-tier medicine. `BoxPrize.cs` does use `conf_Award` and `conf_AwardRand` for award/box flows, but its `RandBestRow` selects the maximum `baseWeight` row deterministically. It is not a weighted random monster-drop implementation. Do not describe the C# monster drop TODO as a complete drop system.

## Kotlin change

- File: `android-test-server/app/src/main/java/net/zxgl/testserver/GameTcpProtocolServer.kt`
- Added the equipped attack bonus (panel key 70) to the existing monster damage formula.
- Commit: `ff4b19d3e4ef6791d997de1a11c7f4878107c629`

## CI

At the time this note was written, both GitHub Actions workflows for the commit were queued:
- Build Android Test Server App: run 50465607288
- Android Test Server CI: run 50465607292

No build success is claimed until those runs complete.
