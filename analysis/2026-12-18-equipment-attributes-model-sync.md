# 2026-12-18 Equipment bonuses and live model sync

## Changes
- Corrected the starter equipment TSV from the exact client `ZxGame/data/equipment.tsv` rows for all 192 level-1 entries. The earlier generated placeholder slot data is no longer present.
- Added `equipment_attributes.tsv` with mapped `conf_Equipment.baseAttr` and `baseAttrSectionMin` values for starter equipment. Only source-confirmed mappings are included: 11→10 HP limit, 711→710 MP limit, 71→70 attack, 91→90 defense, 111→110 hit, 121→120 dodge.
- Added EquipmentAttributeCatalog to aggregate bonuses from persisted role_equipment rows.
- SCQueryAttributes(61351) and SCUpdateSceneObjectAttr(60013) now include the equipped-item bonuses.
- On successful 37402 equip, recompute max HP, clamp current HP, send updated 61351/60013 and 61306 HP state, then send 60025 SCSceneRoleUpdate with DHumanModel slot state.
- Uses the configured minimum values, not random rolls or guessed values.

## Limits
- The equipment catalog is still a level-1 starter subset (192/6108 simplified equipment rows). Items outside it are rejected by the current equip handler.
- The model broadcast currently sends 60025 to the active connection; scene-peer fan-out remains a follow-up.
- Attribute catalog includes only starter equipment SNs and six confirmed combat attribute mappings. Refinement, random secondary attributes, set bonuses and other unknown mappings are not implemented.
- A successful Android build must be verified from the Actions run for the latest commit before distributing a new APK.
