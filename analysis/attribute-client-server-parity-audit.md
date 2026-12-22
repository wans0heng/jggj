# Client/server attribute parity audit

This is a standing acceptance rule for every attribute-bearing item or progression system.
Do not implement an attribute effect from an item name, UI label, numeric proximity, or
assumed convention. Trace the original client configuration and runtime protocol first.

## Mandatory audit contract

For each new or modified attribute-bearing source (equipment, costume/fashion, title,
Aura/buff consumable, recovery item, magic treasure, refinement, random affix, quest reward,
or other item effect), record and verify:

1. Original client source table/file and exact row IDs.
2. Source attribute ID semantics: `conf_Attribute.sn`, `valueId`, and `percentId`;
   do not confuse a fixed-value ID with a percentage ID.
3. Client runtime property key (`EProp`) and exact display/combat meaning.
4. Value type, units, percentage scale, array order, and whether values are fixed,
   percent, per-level, random, temporary, or persistent.
5. Client request/response message IDs and fields, including bag/equipment location.
6. Server persistence key and lifecycle: activation, equip/unequip, relog, expiry,
   death/offline behavior, and item consumption.
7. Both client-visible attribute packets and server combat calculation consume the
   same effective value, without double application.
8. Regression tests for source-ID mapping, formula, aggregation, invalid/unknown IDs,
   persistence, and relevant packet refresh.
9. CI green before APK distribution; in-game validation remains a separate status.

Unknown or ambiguous source IDs must fail closed and must never be mapped by numeric
proximity. Preserve original client source data and cite the exact table/row in code
comments or an audit note.

## Current audit inventory

| Source | Client source of truth | Server implementation | Status |
|---|---|---|---|
| Ordinary equipment base attributes | `conf_Equipment`, `conf_Attribute`, `EProp` | `EquipmentCatalog`, `EquipmentAttributeCatalog` | Mapping and base aggregation implemented; continue exhaustive source parity validation |
| Equipment random affixes | `conf_EquipmentAttribute`, client random-affix protocol | `equip_random` confirmed ledger | Confirmed values applied; pending rerolls excluded; continue item-by-item source audit |
| Character level growth | `conf_LevelAttribute` | `LevelAttributeCatalog` | Source arrays projected; validate all character archetypes/levels and combat parity |
| Titles | `conf_TitleContent`, `conf_Attribute` | `TitleAttributeCatalog`, `TitleAttributeMath` | Fixed and percent IDs resolved from original table; validate all title rows and stack semantics |
| Aura consumables | `conf_Item`, `conf_Aura`, `conf_AuraEffect`, `conf_Attribute` | `AuraConsumableCatalog`, `AuraAttributeMath` | Effect attribute IDs now resolved through original `conf_Attribute`; validate every aura item and stacking/expiry |
| Magic treasure base/level | `conf_MagicTreasure`, `conf_MagicTreasureLevel`, `conf_Attribute` | `MagicWeaponAttributeCatalog` | Level-growth array matched by attribute ID; base/level applied to role stats; validate full source rows |
| Magic treasure blood refine | Original blood-refine config and enchant/refine protocol | Existing DMagicWeaponInfo field 8 placeholder | **Not complete**: generation, persistence, and packet/combat parity required |
| Other recovery/use-effect items | `conf_Item.useEffect`, referenced Aura/effect tables | `ItemRecoveryCatalog`, `ItemEffectCatalog` | Only source-confirmed recovery/award effects; each newly enabled effect needs the full contract above |

## Current known constraints

- `DMagicWeaponInfo` fields 6, 7, and 8 are base attributes, level attributes, and
  blood-refine attributes respectively. Field 8 is not complete until actual refine
  values are generated, stored, restored, and reflected in combat.
- The magic treasure level config includes attribute ID 91 (defense) in addition to
  the nine IDs in the magic treasure base-attribute vector. Match by ID, not array index;
  the defense-only entry is not inserted into the nine-element vector.
- Aura effect IDs are fixed/percent IDs from `conf_Attribute`, not direct EProp keys.
  Runtime Aura mapping must use the original table rather than hardcoded numeric guesses.
- A successful compile or unit-test run does not establish real-client correctness.
