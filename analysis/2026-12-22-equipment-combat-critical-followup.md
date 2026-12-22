# 2026-12-22 — Equipment combat and critical-hit follow-up

Branch: `server-0.5.17-protocol-repair`

## Current implementation evidence

Inspected:
- `android-test-server/app/src/main/java/net/zxgl/testserver/EquipmentAttributeCatalog.kt`
- `android-test-server/app/src/main/java/net/zxgl/testserver/CombatDamageFormula.kt`
- `android-test-server/app/src/main/java/net/zxgl/testserver/GameTcpProtocolServer.kt`

Findings:
- `equipmentBonuses(roleId)` reads persisted equipped items and merges base equipment attributes with confirmed random affixes.
- The combat cast handler obtains that map for each resolved hit.
- Attack attribute 70, attack range 130/140, fixed damage 770, and multiplier inputs 1180/1200 are passed into the damage calculation.
- Basic attack motion IDs 101..115 select the basic-attack multiplier branch; other configured casts use the skill branch.
- The current combat handler does not read `combatBonus[150]` or `combatBonus[170]`. The equipment catalog maps those properties for synchronization, but no critical roll or critical damage stage is connected in the inspected runtime path.
- The current `SCMagicEffect` payload sets effect fields 1, 2, 3, 4, optional 5 for kill flag, 6 for target HP, and 9 for source ID. The inspected handler does not set a critical-hit flag.
- This proves a missing critical stage in the inspected Kotlin combat path; it does not prove that the original C# client/server algorithm has no outer critical stage.

## Uploaded device log 66.txt

The log shows role ID 1 created and logged in, the complete 20,068-row equipment catalog passed runtime validation, and two put-on requests were accepted:
- itemId 1001, itemSn 10000001, slot 11
- itemId 1002, itemSn 10000002, slot 21

Both requests returned message 37401 and were followed by attribute/scene synchronization messages 61351, 60013, 61306 and 60025.

The log does not show a take-off request, relogin restoration, a monster hit, or a damage popup. Therefore it does not verify client-side model display, take-off, relogin persistence, or equipment contribution to actual damage.

## Critical algorithm remains gated

The original source archive `源码.zip` was not present at its prior runtime path during this follow-up inspection, so the original C# combat pipeline could not be re-opened and searched in this session. The existing evidence for formulas 1002/1003 does not specify the critical roll or critical multiplier.

Do not invent a critical chance scale, critical multiplier, random-roll location, or result flag. Before implementing, inspect the original C# combat/hit/damage pipeline and relevant configuration/protocol definitions (excluding the known-problematic `Equipment.cs` business logic), then add deterministic tests and runtime integration.

## Scope

- No task-system changes.
- No item-system changes.
- Do not modify `main`.
- Continue only on the equipment/combat branch.
- Test equipment grants, if needed, must target role ID 1 only.

## Status

- Equipment config packaging: verified by previous APK build validation.
- Server-side put-on acceptance for two items on role 1: observed in uploaded log.
- Attribute synchronization after put-on: observed in uploaded log.
- Combat uses equipment attack-range/fixed-damage inputs: verified by code inspection, not device combat test.
- Critical hit calculation: not implemented; original algorithm still requires source verification.
- Take-off/relogin/client visual/actual combat validation: not present in uploaded log.
