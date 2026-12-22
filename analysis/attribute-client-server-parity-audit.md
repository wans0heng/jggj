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
| Magic treasure blood refine | conf_MagicTreasureBloodRef, conf_MagicTreasure, CSBloodRefine 39205 / SCBloodRefine 39206 | MagicWeaponBloodRefineCatalog | Nine material-to-attribute mappings, costs, success rate, count bands, and min/max increments captured and tested from original client SQLite. **Not active yet**: server-side random-roll semantics, per-item persistence, complete DItem field 8 update, and combat refresh still required |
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



### Ordinary equipment source-key cross-check (original client SQLite)

A direct scan of every `conf_Equipment.baseAttr` row against `conf_Attribute` confirms
24 distinct source keys are used by ordinary equipment. Eighteen resolve to fixed
`valueId` entries and six are percentage-only/unknown-to-fixed entries and must not
be treated as fixed bonuses:

| Equipment source key | conf_Attribute fixed valueId target | Result |
|---:|---:|---|
| 11 | 10 | HP limit |
| 71 | 70 | Attack |
| 91 | 90 | Defense |
| 111 | 110 | Hit |
| 121 | 120 | Dodge |
| 131 | 130 | Attack minimum |
| 141 | 140 | Attack maximum |
| 151 | 150 | Critical |
| 711 | 710 | MP limit |
| 761 | 760 | Injury relief |
| 1161 | 1160 | Wuxia hit |
| 1171 | 1170 | Wuxia dodge |
| 1261 | 1260 | Stun resistance |
| 1271 | 1270 | Charm resistance |
| 1281 | 1280 | Weaken resistance |
| 1291 | 1290 | Sleep resistance |
| 1301 | 1300 | Immobilize resistance |
| 1321 | 1320 | Attack range |

The six remaining keys observed in equipment rows are `12, 72, 130, 140, 152, 712`;
none resolves as a `conf_Attribute.valueId` fixed-value key. They are intentionally
not projected by the ordinary equipment base-attribute path. This is an exhaustive
cross-check of keys present in `conf_Equipment.baseAttr`, not proof that every
random-affix key in `conf_EquipmentAttribute` has equivalent semantics; random affixes
remain subject to their own source-ID audit.

### Blood refine source facts verified (original client SQLite / decompiled client)

- Request CSBloodRefine is message 39205: field 1 itemId (int64), field 2 bagType enum, field 3 costItemSn (int32). The client selects BAG_TYPE or EQUIPMENT_TYPE based on whether the treasure is worn.
- Response SCBloodRefine is message 39206: field 1 is the updated complete DItem, field 2 is errorCode. The client replaces the item's Info and reads DMagicWeaponInfo.BloodRefineList to show the delta.
- conf_MagicTreasureBloodRef has nine material rows 203826..203834 mapping to source attribute IDs 131, 141, 11, 711, 1261, 1281, 1301, 1271, 1291. Every row costs one material and 10,000 of currency 1103; source successRate is 5000.
- All nine rows share bloodRefCount [1,10,50,100,200] and bloodRefCountAddRate [5000,1000,500,100,0]. Their attributeRateAddMin/Max values are captured in MagicWeaponBloodRefineCatalog.
- The client enforces per-attribute upper limits from conf_MagicTreasure.bloodRefAttrRateMax, indexed by the corresponding baseAttrId. The displayed value is DMagicWeaponInfo.BloodRefineList, not QiGuangSn.
- Important: the source count-band arrays' precise runtime probability semantics are not inferred. Do not consume materials or roll a blood-refine result until that algorithm is verified. The catalog is source data only, not an enabled feature.
