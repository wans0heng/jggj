# Original world-map destination audit (2026-12-21)

## Source archive

- Uploaded source archive: `源码.zip`
- SHA-256: `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`
- Inspected source files:
  - `ZxGame/Scene.cs` (`HandleTransfer`, lines 395-423)
  - `ZxGame/SpawnData.cs` (`Load` / `ForScene`, lines 40-92)
  - `ZxGame/GameConf.cs` (`conf_Scene` index and IEEE754 enterPoint decoding, lines 358-405)
  - `ZxProtocol/Messages/CSTransfer.cs`
  - `ZxProtocol/Messages/TransferType.cs`
  - `ZxGame/data/all_conf/conf_MapTeleporter.tsv`
  - `ZxGame/data/all_conf/conf_Scene.tsv`
  - `ZxGame/data/scene_<sceneSn>.tsv`

The archive also contains a `gateway.pfx` certificate/private-key container. It was not extracted, copied, or committed.

## Authoritative world-map destinations

The source `conf_MapTeleporter.tsv` contains exactly these 14 destination scene IDs, in its configured list order:

`301, 302, 303, 304, 305, 306, 319, 316, 317, 318, 322, 323, 320, 321`.

Cross-check against `conf_Scene.tsv`: all 14 have `type=1` and `isTransfer=1`. The six dungeon scenes `8020-8025` have `type=2` and are not present in `conf_MapTeleporter.tsv`.

Important distinction:
- `307-315` and `8014` are not entries in the world-map teleporter table. Their `type=1` value alone is not sufficient to classify them as world-map destinations.
- `320-323` are listed by the world-map teleporter table and have `type=1`, but their `subline=1` marks them as special sub-scenes. They are not dungeon `type=2` scenes.
- `311` has no corresponding `scene_311.tsv` in the source data directory and therefore fails the C# spawn-data requirement.

## Source spawn-table integrity

Each destination has a matching `ZxGame/data/scene_<SN>.tsv`. The audit filtered rows using the same monster criteria as the Kotlin runtime: `type=2` and `spawnCause != 5`.

| Scene | Name | Scene type | Subline | Source rows | Server monster rows |
|---:|---|---:|---:|---:|---:|
| 301 | 河阳城 | 1 | 15 | 525 | 465 |
| 302 | 青云山 | 1 | 15 | 491 | 458 |
| 303 | 天音寺 | 1 | 15 | 546 | 522 |
| 304 | 流波山 | 1 | 15 | 466 | 435 |
| 305 | 死亡沼泽 | 1 | 15 | 409 | 383 |
| 306 | 蛮荒神殿 | 1 | 15 | 453 | 425 |
| 319 | 修罗 | 1 | 15 | 751 | 749 |
| 316 | 焚香谷 | 1 | 15 | 549 | 546 |
| 317 | 南疆 | 1 | 15 | 760 | 757 |
| 318 | 昆仑 | 1 | 15 | 628 | 625 |
| 322 | 修罗·安土王殿 | 1 | 1 | 20 | 20 |
| 323 | 修罗·归蝶王殿 | 1 | 1 | 20 | 20 |
| 320 | 修罗·怒忍堂 | 1 | 1 | 20 | 20 |
| 321 | 修罗·灭魂殿 | 1 | 1 | 20 | 20 |

Validation results:
- All 14 source TSV files exist.
- All rows have the expected 15-column C# layout.
- No row's scene SN mismatches its file's scene ID.
- No duplicate server-monster spawn IDs were found across these 14 destinations.
- All server-monster rows have unique IDs across the combined set (5,445 rows).
- Every destination has non-empty server-monster data.

## Original C# behavior vs Kotlin

### Original C#

- `CSTransfer.MessageID` is `30366`.
- Field 1 is `TransferType`; field 2 is repeated int32 `TargetList`.
- `TransferType.cs` defines `WORLD_MAP_TRANSFER=1`, `TELEPORTER_TRANSFER=2`, `SWITCH_LINE_TRANSFER=4`, and other transfer modes.
- `Scene.HandleTransfer` reads field 1 and the first field-2 integer, then checks:
  1. target SN is positive;
  2. `GameConf.GetScene(target)` exists and `row.Type == 1`;
  3. `SpawnData.ForScene(target)` is non-empty.
- On acceptance it calls `TransferTo`, sends `60001` with `changeType=9`, and persists scene/position.
- On rejection it sends empty `30367`.
- Notably, the actual C# `HandleTransfer` implementation reads the transfer type but does **not** explicitly reject non-type-1 values. Its comments describe the world-map contract, but the code's actual gate is target scene type plus non-empty spawn data.

### Current Kotlin branch `server-0.5.17-protocol-repair`

- Parses `30366` field 1 and repeated field 2.
- `MapTransferPolicy` only interprets field 2 as a scene SN when transfer type is `1`. This is a deliberate stricter guard against treating teleporter/line-switch target lists as scene IDs.
- The runtime whitelist and packaged spawn assets currently cover only `301-306`.
- `SceneMonsterSpawnManifest` verifies exact full-map monster counts; `sceneMonsterSpawnIndex.hasScene` prevents a missing/empty table from being accepted.
- The current hardcoded entry-point map covers only `301-306`.

## Required next implementation

To align world-map support with the original configuration without accidentally enabling non-world-map type-1 scenes:

1. Use the exact `conf_MapTeleporter.tsv` destination set above as the world-map allowlist.
2. Keep the `TransferType.WORLD_MAP_TRANSFER == 1` gate.
3. For each newly enabled destination, package its complete monster rows in the existing Kotlin 9-column compressed asset format:
   `sceneSn, spawnSn, creatureSn, level, x, y, z, name, exp`.
4. Add exact expected monster counts and decode each destination's `conf_Scene.enterPoint` IEEE754 integer bit-patterns using `Int32BitsToSingle`.
5. Do not enable a destination unless its source row, spawn asset, manifest count, and entry point all pass tests.
6. Keep `8020-8025` excluded as dungeon `type=2` scenes; do not infer ordinary-map eligibility from `type=1` alone.

This audit does not claim that scenes `316-323` have already been packaged into the Kotlin APK. They are verified in the uploaded C# source archive, but the current Kotlin runtime still needs the corresponding asset and entry-point integration plus CI validation.
