# 2026-12-22 — Original client scene database forensic findings

Branch: `server-0.5.17-protocol-repair`
Source: exact Release asset `ZZ-Perf227-Dual-test-1.zip` (asset ID 885431640), extracted by Actions run 50997464523.
Artifact: `original-client-runtime-config-evidence` (artifact ID 17520403782).

## Directly verified

- The APK's `assets/config.bundle` contains a UnityFS TextAsset (path ID 318294304277049147), 40,960,216 bytes, SHA-256 `f9bb9e797d3c748485e8f7f349787e743e2e3a108294206defdfe9bb087c3a2e`.
- The TextAsset begins with the SQLite 3 file signature.
- Raw embedded schema text includes `conf_Scene`, `conf_MapTeleporter`, and `conf_Teleporter`.
- The `conf_Scene` schema includes distinct columns `type`, `gameplayType`, `enterDungeon`, and `isTransfer`. These are separate configuration fields; normal/dungeon classification must not be conflated with transfer permission.
- The same binary contains the localizable message “当前场景不可以传送 / Cannot teleport in the current scene.”
- Raw data contains the scene asset identifiers `Scene_01_HYC_Final`, `navmesh_Scene_01_HYC_Final.bytes`, and `Scene_01_HYC_Wall.prefab`, as well as names for 河阳城 and 河阳城副本.

## Important limitation

Python SQLite 3.46.1 rejects this 40,960,216-byte candidate with `database disk image is malformed`. Its header page-count and free-list metadata are inconsistent with the file length, and the ordinary SQLite API cannot currently return the `conf_Scene` rows. Therefore this evidence does NOT establish the actual scene-301 values of `gameplayType`, `enterDungeon`, or `isTransfer`. Do not infer them from nearby raw strings or from the screenshot.

## Why the all-APK scan was added

The earlier extraction workflow only inspected `assets/config.bundle`. It did not enumerate all UnityFS containers in the APK and could miss a separately packaged `ClientPatch.bytes` or alternate scene bundle. Workflow `.github/workflows/inspect-client-patch-and-scene-bundles.yml` now scans UnityFS containers across APK entries, records direct patch-named paths, and exports matching TextAssets containing `ClientPatch`, `BlockSceneTransfer`, or transfer-denial strings.

## Next decision rule

1. If a patch extension is found, inspect its `BlockSceneTransfer` implementation and exception behavior.
2. If no patch extension is found, prioritize recovering the actual `conf_Scene` row for the scene SN received in `SCRoleEnterScene`.
3. Correlate the exact scene SN and local transfer-gate result with the user's popup; only then decide whether the login scene identity or the transfer permission data is wrong.

No gameplay rules, transfer prices, item grants, or scene allowlists were changed by this forensic report.
