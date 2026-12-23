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
| Magic treasure blood refine | conf_MagicTreasureBloodRef, conf_MagicTreasure, CSBloodRefine 39205 / SCBloodRefine 39206 | MagicWeaponBloodRefineCatalog | Nine material-to-attribute mappings, costs, success rate, count bands, and min/max increments are now checked row-by-row against the pinned original client SQLite at test time (`matchesOriginalClientSource`). Per-item persistence/readback and ownership checks have regression coverage. **Not active yet**: server-side random-roll semantics, per-item persistence, complete DItem field 8 update, and combat refresh still required |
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


### Random equipment affix: original client SQLite and runtime contract

The original client decompile confirms the random-affix data is not a list of direct
EProp values. `ItemMod.GetSuperBaseAttrs` uses each `DIntKeyIntValue.Key` as an
index into the selected `conf_EquipmentAttribute.AttributeID` array, then uses
`Value` as a tier index (0..4) to select `AttributeValue1..AttributeValue5`.
The selected AttributeID is the source attribute key; its meaning must then be
resolved through `conf_Attribute.valueId` or `percentId`.

The original client SQLite contains 72 `conf_EquipmentAttribute` rows and 17
distinct AttributeID values. The keys actually present are:

| Source AttributeID | conf_Attribute row | Meaning |
|---:|---|---|
| 11 | sn=10, valueId=11 | HP fixed |
| 12 | sn=10, percentId=12 | HP percentage |
| 71 | sn=70, valueId=71 | Attack fixed |
| 72 | sn=70, percentId=72 | Attack percentage |
| 91 | sn=90, valueId=91 | Defense fixed |
| 92 | sn=90, percentId=92 | Defense percentage |
| 111 | sn=110, valueId=111 | Hit fixed |
| 121 | sn=120, valueId=121 | Dodge fixed |
| 741 | sn=740, valueId=741 | Wugong attack fixed |
| 742 | sn=740, percentId=742 | Wugong attack percentage |
| 751 | sn=750, valueId=751 | Wugong defense fixed |
| 752 | sn=750, percentId=752 | Wugong defense percentage |
| 761 | sn=760, valueId=761 | Injury relief fixed |
| 771 | sn=770, valueId=771 | Damage addition fixed |
| 781 | sn=780, valueId=781 | Qigong grade fixed |
| 1162 | sn=1160, percentId=1162 | Wugong hit percentage |
| 1172 | sn=1170, percentId=1172 | Wugong dodge percentage |

Client random-affix message contract:
- CSQueryResettingEquipmentRandomAttr 37426 has no fields.
- SCQueryResettingEquipmentRandomAttr 37427: field 1 itemId (int64), field 2 repeated DIntKeyIntValue.
- CSEquipmentRandomAttrInit 37428: field 1 itemId (int64).
- CSEquipmentRandomAttrReset 37429: field 1 itemId (int64).
- SCEquipmentRandomAttrReset 37430: field 1 itemId, field 2 result, field 3 repeated DIntKeyIntValue.
- CSEquipmentRandomAttrConfirm 37431: field 1 itemId, field 2 save (bool).
- SCEquipmentRandomAttrConfirm 37432: field 1 itemId, field 2 result.

Client enables random affixes only when equipment level meets
`EQUIPMENTATTRIBUTE_TIGGER_LEVEL` and quality >= 7. The selected set is chosen by
equipment position and quality; the attribute row is chosen by equipment level
range. The client panel translates tier index into the configured
`AttributeValue1..AttributeValue5` amount. This is distinct from the key's
fixed/percentage semantic.

**Server parity gap:** the current `EquipmentAttributeCatalog.bonusFromLedger`
projects only the fixed `valueId` map. It intentionally drops the seven
percentage source keys above. It also treats ledger keys as already-resolved source
IDs; this must be checked against the server's persisted `Keys` representation
before enabling percent effects. Do not simply map percentage IDs to EProp and add
them as flat numbers. Their effective base-stat formula/scale and order relative to
title percentage and Aura modifiers still need to be traced from original client
runtime. Until that is verified, these percent affixes must remain excluded from
combat stats rather than being misapplied.

The random-affix tier generation/commit lifecycle must additionally retain the
client's position/quality/level selection and the pending-vs-confirmed distinction.
CI/unit tests do not substitute for the client runtime comparison.


Further client runtime evidence for percentage display:
- `GOEGame.Item.AttrItem.SetSpecialAttr2Data` reads the live hero property using
  `ConfAttribute.percentId` and displays `property * 100` with one decimal place.
  Therefore the client-visible percent property is a ratio (e.g. 0.02 displays 2.0%),
  not a flat EProp bonus.
- Existing server title/Aura calculations use raw source percent values divided by
  10,000. This is consistent with the client's display convention for a source
  value of 200 (0.02 -> 2.0%).
- Random-affix source values in `AttributeValue1..5` are tier amounts and the
  random ledger stores the selected amount. The percent keys must be converted using
  the same source scale and applied to their base property; they must not be added
  directly to the percent property as whole integers or to the fixed property as
  flat values.
- Still to verify before enabling them: the original client/server's exact aggregation
  order when multiple equipment, title, and Aura percentage modifiers coexist.
  Keep random percent affixes excluded from effective combat stats until that order
  is proven, then add tests for the combined calculation and live refresh.


### Random-affix selection contract: exact client-side gating and row lookup

Additional decompiled client evidence from `GOEGame/ItemMod.cs`:
- `GetConfEquipmentAttributeSet(item)` looks up `conf_EquipmentAttributeSet` by
  exact `positionSn == item.TargetPos`, then exact `quality == item.Quality`.
- Random affixes are enabled only when
  `item.EquipLevel >= ParamUtils.IntParse("EQUIPMENTATTRIBUTE_TIGGER_LEVEL")`
  and `item.Quality >= 7`. The threshold value is a server/client parameter and
  must be read from the original parameter config, not guessed.
- `GetConfEquipmentAttribute(item)` uses the selected set's
  `attributeGroupSn`, then selects the `conf_EquipmentAttribute` row whose
  `levelDn <= item.EquipLevel <= levelUp`.
- It does not select the first row in a position group. Different qualities can
  have different attribute groups, and different equipment levels select different
  attribute rows.
- `GetSuperBaseAttrs` interprets each wire `DIntKeyIntValue` as:
  `Key = zero-based index into selected AttributeID[]`;
  `Value = tier index 0..4`, which selects AttributeValue1..AttributeValue5.
  The client resolves the actual source attribute ID and numeric amount locally.
- `GetConfEquipScore` also interprets Value as a tier index into
  `qualityMark[]`; it is not a numeric attribute amount.
- `PartRandomAttr.SetCostItem` reads resetItem[0/1] and resetItemNum[0/1] from
  the exact selected `conf_EquipmentAttribute` row, so reroll costs must be row-
  specific, not taken from the first global attribute row.

**Current-branch implementation status (rechecked 2026-12-23):**
- The server does not currently expose the legacy ledger as client wire data:
  37427 query replies with the requested current item ID and zero repeated
  attributes (legacyWireDisabled=true).
- 37428 initialization is explicitly disabled (ok=false).
- 37429 reroll is explicitly fail-closed (success=false); it sends errorCode=1
  and does not deduct material or currency.
- 37431 confirm-save is explicitly rejected; discard is delegated to the database
  pending-state cleanup. The combat projection bonusFromLedger returns an empty
  map, so legacy source-ID/value entries do not affect stats.
- Consequently, the earlier incorrect generation/serialization behavior described
  below is not currently active as a successful feature. The underlying generation
  and client wire contract remain unimplemented; the feature must stay disabled.
- Before enabling it, implement exact position + quality set selection, levelDn /
  levelUp row selection, authoritative weighted generation, Key=array index and
  Value=tier index, row-specific reset costs, and confirmed-vs-pending lifecycle.
  Do not infer generation from config names or reuse legacy ledger values as
  client wire entries or combat bonuses.

The old implementation's known defects are retained here as a historical
hazard checklist, not a description of currently successful runtime behavior:
- Position-only set selection ignores quality and levelDn/levelUp.
- It used AttributeID values as wire Keys and numeric AttributeValueN values as
  wire Values, whereas the client requires array indices and tier indices.
- It rotated a tier column by reroll count, although the client uses tier index
  as a quality grade.
- It derived reset cost from a global first row instead of the selected equipment
  row.

### Blood refine source facts verified (original client SQLite / decompiled client)

- Request CSBloodRefine is message 39205: field 1 itemId (int64), field 2 bagType enum, field 3 costItemSn (int32). The client selects BAG_TYPE or EQUIPMENT_TYPE based on whether the treasure is worn.
- Response SCBloodRefine is message 39206: field 1 is the updated complete DItem, field 2 is errorCode. The client replaces the item's Info and reads DMagicWeaponInfo.BloodRefineList to show the delta.
- conf_MagicTreasureBloodRef has nine material rows 203826..203834 mapping to source attribute IDs 131, 141, 11, 711, 1261, 1281, 1301, 1271, 1291. Every row costs one material and 10,000 of currency 1103; source successRate is 5000.
- All nine rows share bloodRefCount [1,10,50,100,200] and bloodRefCountAddRate [5000,1000,500,100,0]. Their attributeRateAddMin/Max values are captured in MagicWeaponBloodRefineCatalog.
- The client enforces per-attribute upper limits from conf_MagicTreasure.bloodRefAttrRateMax, indexed by the corresponding baseAttrId. The displayed value is DMagicWeaponInfo.BloodRefineList, not QiGuangSn.
- Important: the source count-band arrays' precise runtime probability semantics are not inferred. Do not consume materials or roll a blood-refine result until that algorithm is verified. The catalog is source data only, not an enabled feature.


### Magic treasure: display/combat convergence check (2026-12-23)

A current-branch call-site audit confirms that the same roleAttributes(roleId)
result is consumed by:
- SCQueryAttributes (61351) player attribute snapshot;
- SCUpdateSceneObjectAttr (60013) scene-object attribute refresh;
- the attacker's combat attribute map before the basic-attack calculation; and
- roleMaxHp / roleMaxMp resource limits.

The slot-311 magic treasure is excluded from ordinary equipment aggregation and
added once by MagicWeaponAttributeCatalog.bonus. Its nine source IDs are projected
to the same EProp keys used by the role attribute snapshot. This establishes
server-side aggregation-path convergence and prevents slot-311 double counting.

**Still not proven:** MagicWeaponAttributeCatalog now reads and validates all
31 conf_MagicTreasureLevel rows, verifies stable attrId/attrAddmin/attrAddmax
vectors, and projects attrAddmin by source attribute ID. Its combat formula
currently applies baseAttrMin + attrAddmin * current level + persisted
BloodRefineList. Unit tests exercise multiple levels and the complete source
row shape, but they verify the server's projection—not the original client's
runtime interpretation of those fields. The client-side formula and whether
level growth uses minimum, maximum, or a per-instance roll still need runtime
evidence. Blood-refine values remain fail-closed until the 39205 success
algorithm and persisted DItem response are implemented.


### Magic treasure EXP update lifecycle (2026-12-23)

The current 39201 success path has the following verified server behavior:
- It consumes all owned bag-type-1 stacks of 203659 / 203660 in the same
  transaction that updates the target item's Level and Exp ledger.
- The success response 39202 embeds the refreshed DItem with field19
  DMagicWeaponInfo; that detail snapshot includes fields 1=Level, 2=Exp,
  3=Energy, 6=base attributes, 7=level growth, 8=blood refine, 9=ExSkillList,
  10=JobSkillList, 11=QiGuangSn, 12=owner role ID.
- When the requested target is equipped (bagType=3), the handler additionally
  sends 61351 and 60013 refreshed attributes and clamps current HP/MP to the
  newly calculated maxima. When it is in the bag (bagType=1), combat attributes
  are not refreshed, as expected for a non-equipped item.
- The handler currently emits individual 30001 item-change deletion snapshots
  for consumed materials before 39202.

**Remaining protocol/lifecycle gap:** this handler's equipped-item branch sends
the attribute refresh to the acting socket; this audit has not established that
the changed attribute snapshot is broadcast to nearby peers. Also, level-growth
values in DMagicWeaponInfo field7 are now projected from all 31 validated
source rows (the minimum growth vector is stable across those rows) and are
multiplied by the current level in the combat projection. The packet and server
calculations are internally aligned to this current formula, but the client's
runtime interpretation of field7 and the use of minimum versus maximum growth
are not yet proven. Neither issue should be marked client-parity complete.


### Magic treasure 31-level row verification (2026-12-23)

Source: GitHub Actions artifact `original-client-runtime-config-evidence` (run
`51012150243`, artifact `17527032003`), containing the original client APK's
SQLite TextAsset. This is not the user-uploaded `源码.zip`. The extracted SQLite
matches the pinned SHA-256
`beb71af2fc40ce7a349567740abc30b589da4842d622831d1ad5a0784c342092`; SQLite
integrity_check is `ok`.

Direct query of `conf_MagicTreasureLevel` confirms 558 rows: all 18 configured
magic-treasure SNs have exactly levels 1..31. For every SN, the following arrays
remain identical across all 31 level rows:
- `attrId` (10 IDs; includes defense 91, which is not in the nine-element
  `conf_MagicTreasure.baseAttrId` vector).
- `attrAddmin` (per-level minimum growth bounds).
- `attrAddmax` (per-level maximum growth bounds).

For sample SN 70013111, `attrAddmin` is
`[2,5,10,8,3,2,2,2,2,2]`, while `attrAddmax` is
`[3,6,13,10,4,3,3,3,3,3]`. They are not interchangeable. The current server
uses the minimum array in combat growth; this is a conservative lower-bound
projection, **not proof that the original client always uses the minimum or that
random level-growth rolls are absent**.

The same table's `bloodRefAttr` is level-dependent and rises with level (for
70013111, the first values are 6 at level 1, 12 at level 2, 60 at level 10,
and 180 at level 31). It must not be confused with `attrAddmin`/`attrAddmax`
or the per-item persisted BloodRefineList. The separate `conf_MagicTreasure`
table contains `baseAttrMin`/`baseAttrMax` ranges; these also differ for most
treasure types. Current server defaults use the minimum base vector and minimum
level-growth vector. Actual client-side random selection/persistence and the
meaning/consumer of `bloodRefAttr` still require runtime evidence.

Server hardening in commit `558f69e` now reads all 31 rows for a requested
treasure and rejects missing levels, changing attribute IDs, changing min/max
growth bounds, malformed arrays, or inverted bounds. Regression tests cover
these rejection cases. This validates source-table consistency; it does not
resolve the client runtime formula or authorize random rolls.



### Magic treasure base-range parity and runtime cache (2026-12-23)

A second direct scan of the same pinned original-client SQLite compared all 18
`conf_MagicTreasure` rows with `data/magic_weapon_defaults.tsv`:

- Every row uses the same nine `baseAttrId` keys in the client DMagicWeaponInfo order:
  `[131,141,11,711,1261,1281,1301,1271,1291]`.
- All 18 server `baseAttr` vectors match the corresponding client
  `baseAttrMin` vector exactly.
- The client `baseAttrMax` vector is not generally equal to the minimum. For
  example, SN 70093111 has min `[3,11,10,9,2,2,2,2,2]` and max
  `[4,13,13,13,5,5,5,5,5]`; SN 70273111 has min
  `[7,21,35,35,2,2,2,2,2]` and max
  `[10,30,50,50,10,10,10,10,10]`.
- The server now reads and validates the exact original row, verifies attribute
  order and valid min/max bounds, and rejects a defaults vector that differs
  from the client minimum. It does not pretend the minimum is a client random
  roll, and does not silently collapse or discard the maximum bounds.
- Base bounds and the verified 31-row level-growth projection are cached per
  treasure SN after first validation to avoid repeated SQLite reads on frequent
  role-stat/combat calculations.

Regression coverage now includes non-identical base min/max bounds, wrong
attribute ordering, inverted ranges, all 31 level rows, and malformed/inconsistent
growth rows.

This is source-table parity and server hardening, not proof of the client runtime
random-selection rule. Until the original runtime's selection and per-instance
persistence are established, the current conservative minimum projection remains
explicitly provisional.


### Remote magic-treasure detail and BloodRefineList parity (2026-12-23)

Cross-reference: `analysis/2026-12-23-magic-treasure-remote-view-audit.md`.

The current peer-view path has been traced separately from the owner's inventory path:

- `scHumanModel` includes slot 311 appearance/identity fields, but is a model-slot snapshot, not a `DItem` payload.
- `scRoleEnterScene`, peer `60003` enter-view, and `60025` model refresh all use that appearance snapshot. None appends `dItemBytes` or `dMagicWeaponInfoBytes`.
- Therefore another player can receive the equipped magic-treasure appearance, but this path does not deliver its numerical base/level/blood-refine details.
- No verified current-APK inspect request/response schema or separate detail consumer has been found in the checked extraction. This is an evidence gap, not proof that no inspect feature exists.
- Do not append legacy `DMagicWeaponInfo` to `DHumanModel`, invent a message ID, or use the viewer's role ID to read another owner's per-item BloodRefineList.

Before remote numerical details can be implemented, capture the actual inspect action's outbound and inbound message IDs/bytes or recover its exact runtime message class. Then resolve the item to its owning role and read the stored BloodRefineList under that owner. Appearance refresh and item-detail delivery must remain separate.

**Status:** owner-side magic-treasure attributes are included in server role stats; peer-side numerical item details remain unimplemented and unverified. Blood-refine config rows and persistence primitives are source-checked, but successful roll semantics, DItem field-8 update, combat refresh, and remote inspection delivery are not complete.


### Client-runtime artifact coverage check (2026-12-23)

An additional GitHub Actions artifact was inspected without using the uploaded source archive:
- Workflow run `50563765003`, artifact `17339903003` (`apk-deep-analysis`).
- Its package report identifies Android package `com.pwrd.zxback.laohu`, versionName `0.1.40`.
- The artifact contains DEX files and native relevant-string reports, but not a recoverable managed game assembly or a focused method-body dump for magic treasure.
- Searches of the included native relevant-string reports did not expose `MagicWeapon`, `MagicTreasure`, `BloodRefine`, or `DMagicWeaponInfo` runtime symbols. This is only a limit of this artifact's extracted string/report coverage; it does not prove those systems are absent from the client.

Consequently, this artifact cannot establish whether DMagicWeaponInfo.field7 is a per-level additive value, a final level total, or a random min/max selection. It also cannot establish the 39205 success-roll algorithm. Keep the server's minimum-bound projection and blood-refine fail-closed behavior until a matching runtime method body or actual client request/response trace is available.


### Original-client runtime decompile: confirmed formula and inspect protocol (2026-12-23)

Source artifact: GitHub Actions artifact `original-client-title-protocol-decompile` (artifact
`17540940931`, workflow run `51043518475`). It contains a decompile of
`work/GOEGame.dll`, SHA-256
`3047b30c0db72757d769e3ff533fc3a53d16a90aaec032da3e959d2da5bebbd9`.
This is an Actions artifact, not the user-uploaded `源码.zip`.

**Client attribute formula is now confirmed.** In
`GOEGame/ItemInfo.cs:SetMagicTreasureBaseAttrShows()`, for each of the nine
`ConfMagicTreasure.baseAttrId` positions the client calculates:

`BaseAttrList[i] + LvlAttrList[i] * CurLevel + BloodRefineList[i]`.

Attribute IDs 131 and 141 populate the paired min/max display fields; other
attribute IDs populate equal min/max display values. This proves the server's
additive projection structure and the meaning of the three DMagicWeaponInfo
vectors. It does not prove how the per-instance `LvlAttrList` values are
selected from `attrAddmin`/`attrAddmax`; the server's minimum-bound default
remains provisional until an item-creation/roll path is recovered.

**The original client has a real other-player detail protocol.** The previous
statement that no inspect request/response schema had been found is corrected:
- `CSQueryHumanDetail` is message 30370; its field 1 is `humanId`.
- `SCQueryHumanDetail` is message 30371.
- `SCQueryHumanDetail.equipInfo` is `DRoleEquipInfo`; its field 1 is a repeated
  `DItem` list (`ItemsList`).
- `DItem` field 19 is `DMagicWeaponInfo`, whose fields 6, 7, and 8 are
  `BaseAttrList`, `LvlAttrList`, and `BloodRefineList`.
- The client `InventoryTagMod` sends 30370 when opening another role's detail
  and consumes 30371. Thus the correct implementation target for peer item
  numerical detail is the existing 30370/30371 route, not a fabricated message
  and not `DHumanModel`/scene appearance messages.

This establishes the client wire schema, but not the current server handler or
its authorization/ownership lookup. The server still needs to build the
requester's authorized view of the target's equipped `DItem` records, including
the actual DMagicWeaponInfo vectors, without leaking the target's bag items or
private inventory. The role's `SCQueryHumanDetail.attrs` is a separate
role-attribute list and should agree with the same authoritative stat pipeline.

**Blood-refine client behavior is now better bounded.** In
`UI_MagicTreasureBloodRefine.OnClickBtnBloodRefineBtn()`, the client:
- requires a selected material, enough jade/material, and enough configured
  currency;
- resolves the selected material's `attrId` list and rejects the operation if
  any corresponding persisted `BloodRefineList` value is already at or above
  `ConfMagicTreasure.bloodRefAttrRateMax`;
- sends only `CSBloodRefine` 39205 fields 1 itemId, 2 bagType, 3 costItemSn.
It does not send a client-computed success roll or proposed attribute result.

The response `SCBloodRefine` 39206 contains field 1 the complete updated
`DItem` and field 2 `ErrorCode`. Client `ItemMod.OnSCBloodRefine` compares
the returned `BloodRefineList` with the prior list, displays each positive
per-attribute delta, displays a failure message if there is no positive delta,
then replaces the local item with the returned DItem. This confirms the
authoritative server must return the complete persisted result. The decompiled
client does not contain the server's success-roll/count-band algorithm; the
config's `successRate`, `bloodRefCount`, `bloodRefCountAddRate`,
`attrRateAddMin`, and `attrRateAddMax` are parsed for UI/module use, but the
client does not execute a blood-refine roll in the inspected code. Keep the
server fail-closed until the server-side roll semantics are recovered or
validated from authoritative server behavior.


### Correction: exact SCQueryHumanDetail nested field path and server coverage

The decompiled wire nesting is:
- `SCQueryHumanDetail` 30371 field 4 = `DRoleEquipInfo`.
- `DRoleEquipInfo` field 1 = repeated `DItem`.
- `DItem` field 19 = `DMagicWeaponInfo`.
- `DMagicWeaponInfo` fields 6/7/8 = base/level-growth/blood-refine float arrays.

The client registers 30371 in `InventoryTagMod`; the other-role inventory UI consumes this response. The UI's model appearance path separately uses `EquipComm.SlotInfosList`, while the detailed equipment payload is carried by `DRoleEquipInfo.ItemsList`. Therefore the 30371 response must include both coherent equipment slot metadata and the permitted equipped-item DItem records; sending only DHumanModel or only role attributes is insufficient.

A targeted scan of the current server branch found no 30370/30371 constants or handler in `GameTcpProtocolServer.kt`, and repository code search found no implementation. The original client contract is now known, but server-side peer-detail handling remains absent. Implementing it requires a role-owned equipped-item query that returns only equipped items (including slot 311), with each item's stored MagicWeaponInfo vectors and no bag leakage. Do not fabricate values from the viewer's role or reuse the owner's bag payload.
