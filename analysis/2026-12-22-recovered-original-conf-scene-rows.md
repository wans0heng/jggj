# 2026-12-22 — Recovered original APK ConfData and verified scene rows

Branch: `server-0.5.17-protocol-repair`
Source APK: Release asset ID `885431640`, `ZZ-Perf227-Dual-test-1.zip`, client version 0.1.251.
Source bundle: `assets/config.bundle`, TextAsset `ConfData`, path ID `318294304277049147`.

## Extraction corruption and recovery

UnityPy exposed the TextAsset script as a Python string containing surrogate-escaped bytes. Previous extraction encoded that string with `surrogatepass`, expanding each escaped original byte into a three-byte UTF-8 surrogate sequence. A separate scan used replacement encoding, turning invalid bytes into literal `?` and corrupting the SQLite b-tree.

The earlier 40,960,216-byte evidence file was recovered losslessly by mapping UTF-8 surrogate encodings:
- `ED B2 80..BF` back to original byte `80..BF`;
- `ED B3 80..BF` back to original byte `C0..FF`.

Recovery converted 1,544,300 surrogate sequences and produced the expected 37,871,616-byte database. SHA-256: `beb71af2fc40ce7a349567740abc30b589da4842d622831d1ad5a0784c342092`.

SQLite verification: `PRAGMA integrity_check = ok`; 532 schema objects; 43 rows in `conf_Scene`.

All three extraction workflows were corrected to use `blob.encode("utf-8", errors="surrogateescape")` when UnityPy returns a string:
- `.github/workflows/extract-runtime-config-assets.yml`
- `.github/workflows/inspect-client-patch-and-scene-bundles.yml`
- `.github/workflows/inspect-clientpatch-managed-methods.yml`

## Verified original client scene rows

| Scene SN | Name | type | gameplayType | enterDungeon | isTransfer | subline | isSwitchSubline | autoSubline |
|---:|---|---:|---:|---:|---:|---:|---:|---:|
| 301 | 河阳城 | 1 | 0 | 1 | 1 | 15 | 1 | 1 |
| 302 | 青云山 | 1 | 0 | 1 | 1 | 15 | 1 | 1 |
| 303 | 天音寺 | 1 | 0 | 1 | 1 | 15 | 1 | 1 |
| 304 | 流波山 | 1 | 0 | 1 | 1 | 15 | 1 | 1 |
| 305 | 死亡沼泽 | 1 | 0 | 1 | 1 | 15 | 1 | 1 |
| 306 | 蛮荒神殿 | 1 | 0 | 1 | 1 | 15 | 1 | 1 |
| 307 | 焚香 | 1 | 0 | 1 | 1 | 15 | 1 | 1 |
| 308 | 南疆 | 1 | 0 | 1 | 1 | 15 | 1 | 1 |
| 310 | 昆仑 | 1 | 0 | 1 | 1 | 15 | 1 | 1 |
| 311 | 修罗 | 1 | 0 | 1 | 1 | 15 | 1 | 1 |
| 1003 | 首领挑战1003 | 2 | 6 | 0 | 0 | 1 | 0 | 0 |
| 8020 | 河阳城副本 | 2 | 48 | 0 | 0 | 0 | 0 | 0 |
| 8021 | 青云山副本 | 2 | 48 | 0 | 0 | 0 | 0 | 0 |

Scene 301's full row also confirms `invalid=0`, scene asset `Scene_01_HYC_Final`, and its normal-world map configuration.

## Implications

1. The role's server-reported scene 301 is a normal-world scene in the original client config (`type=1`, `gameplayType=0`).
2. The active client config for scene 301 explicitly has `isTransfer=1` and `isSwitchSubline=1`. The built-in current-scene `GetIsTransfer` gate should therefore allow transfer if the game loaded this exact row.
3. Scene 1003 and the 8020+ dungeon scenes are distinctly configured with `isTransfer=0`; they must remain blocked.
4. The screenshot's dungeon-only warning cannot be explained by scene 301's original `isTransfer` row. A stale/wrong client dungeon state or the packaged `DungeonTravelGuard` extension remains the leading suspect.
5. The server's current source allowlist covers only 301–306, whereas original world map rows 307, 308, 310, and 311 also permit transfer. Do not enable those additional targets until their spawn assets are present and verified. Existing server spawn assets currently cover 301–306.

## Next decisive check

Inspect the exact `DungeonTravelGuard` and `PatchEntry.Initialize` methods from the active `assets/patch_lib.bundle` assembly, then correlate the live client's loaded scene SN and patch initialization/callback logs. Do not weaken dungeon restrictions or alter transfer costs.
