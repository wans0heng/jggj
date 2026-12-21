# Equipment bonuses and model sync — superseded status (2026-12-21)

> This file replaces the 2026-12-18 implementation notes below. The earlier six-key equipment-stat mapping is historical research only and is **not an approved server rule**. Do not restore or use it.

## Current branch behavior

Reviewed against branch `server-0.5.17-protocol-repair`, commit `2b19f1314190640db9b0291bd6857bd89385b11c`.

- `EquipmentAttributeCatalog.bonus(...)` returns an empty map.
- `EquipmentAttributeCatalog.bonusFor(...)` also returns an empty map, including when a caller supplies a catalog containing arbitrary keys.
- `roleAttributes(...)` returns the server's base attribute list without adding equipment-derived values.
- Combat damage uses the existing base attack value and skill attack; it does not add equipment attribute bonuses.
- Equipment ownership, bag/equipment slot snapshots, and visual model synchronization remain separate from stat activation.
- Successful put-on/take-off sends the equipment slot snapshot, base attribute refresh, HP refresh, the role's 60025 model update, and a same-scene peer broadcast.
- Scene entry uses the same `scHumanModel(roleId)` builder, so the equipped visual model is also included on login/scene entry.

## Model synchronization currently encoded

- 37402 put-on and 37403 take-off are handled independently of attribute activation.
- 37401 sends the equipment slot snapshot.
- 60025 carries the role ID and role structure containing HumanModel.
- HumanModel emits the 22 configured model slot IDs, including explicit zero-valued empty slots.
- Each populated model slot uses the persisted equipment item ID, item SN and refine level.

## Known items still requiring verification

- The 22-slot serializer is based on the supplied C# source contract; it still needs a real client session to verify that the client accepts the packet and renders the changed model for both self and nearby players.
- The configured equipment table path, completeness guard and profession eligibility need to be verified against the actual resource directory used by the running Android server.
- Equipment-derived stats remain intentionally inactive. Do not infer a key mapping from `baseAttr`, `baseAttrSectionMin`, panel labels, or the old six-key notes. Continue independent analysis of raw config semantics, client display expectations, server-side character-stat storage, and combat consumption before implementing any mapping.

## Verification status

- Unit tests cover the no-equipment-bonus invariant and equipment TSV parsing.
- The latest commit's Android CI, validation, and signed APK workflows were still running when this note was updated. Check their run conclusions before distributing an APK.
- No real-device visual or combat test is claimed by this document.
