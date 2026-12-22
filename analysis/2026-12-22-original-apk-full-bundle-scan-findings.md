# 2026-12-22 — Full original APK UnityFS scan findings

Branch: `server-0.5.17-protocol-repair`
Source: Release asset ID `885431640`, original APK version 0.1.251.
Actions run: `50999335805` (success), artifact `17522232240`.

## Scan coverage

- APK ZIP entries: 3,970.
- UnityFS/UnityWeb/UnityRaw containers discovered under APK assets: 2,248.
- `assets/config.bundle` and `assets/config.bundle.bak` were both scanned.
- `assets/patch_lib.bundle` was found and successfully parsed as a Unity AssetBundle.

## Direct ClientPatch evidence

The `assets/patch_lib.bundle` contains a TextAsset named `ClientPatch`:
- TextAsset size: 395,264 bytes.
- SHA-256: `dfb2c240e3627fc91c9a0464a4ad8b52b39c361804a08798212f6c781bae75bb`.
- The binary has a managed-assembly metadata signature (`BSJB`) and strings identifying `PatchEntry`, `PatchExtension`, `BlockSceneTransfer`, and `DungeonTravelGuard`.
- It also contains `SceneMod`, `DungeonMod`, and transfer-related method names.

The same assembly identity and content hash were found in both `assets/patch_lib.bundle` and a hash-named bundle `assets/5d6a376f57d42c8f0c156de04665f858.bundle`. Other hash-named patch bundles contain older/different ClientPatch payloads with different hashes and sizes.

This proves the exact APK packages a ClientPatch assembly with a dungeon-travel guard and a transfer-block callback. It does **not** yet prove the guard actually returns true for scene 301, or that the extension loaded successfully in the user's live session.

## Scene database findings

- The active `assets/config.bundle` contains a TextAsset named `ConfData`, size 37,871,616 bytes.
- The backup `assets/config.bundle.bak` contains a different ConfData payload, size 29,241,344 bytes.
- The active config payload includes schema text for `conf_Scene`, `conf_MapTeleporter`, and `conf_Teleporter`, including `gameplayType`, `enterDungeon`, and `isTransfer` columns.
- Python SQLite reports `database disk image is malformed` for these payloads; the actual scene-301 row values remain unavailable. The presence of the schema does not establish the row values.

## Next decisive checks

1. Parse the managed metadata of the exact active `ClientPatch` TextAsset and list the methods belonging to `DungeonTravelGuard`, `PatchEntry`, and `PatchExtension`.
2. Inspect the extension's initialization and `BlockSceneTransfer` callback implementation.
3. Compare the exact scene SN and local `SceneConf.isTransfer` value at the moment the user opens the map. Do not change server transfer policy or dungeon rules before these checks.

No gameplay code, transfer price, item grants, or server scene allowlists were changed by this scan.
