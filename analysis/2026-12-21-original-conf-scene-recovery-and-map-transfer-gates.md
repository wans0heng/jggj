# 2026-12-21 — Recover original conf_Scene from UnityFS config bundle

Branch: `server-0.5.17-protocol-repair`

## Recovery source and validation

Recovered the original runtime configuration from GitHub Actions artifact:

- Artifact: `original-client-runtime-config-assets`
- Artifact ID: `17339729142`
- Bundle: `config.bundle`
- UnityFS: format 8, Unity 2020.3.40f1
- Bundle entry: `CAB-c773f94b9583e49975047005b857b545`
- Reconstructed SQLite file begins at byte offset 2784 in the decompressed CAB stream.
- Recovered SQLite size: 37,871,616 bytes
- SHA-256: `beb71af2fc40ce7a349567740abc30b589da4842d622831d1ad5a0784c342092`
- SQLite `PRAGMA integrity_check`: `ok`

This is a successful recovery from the original UnityFS runtime bundle. It is not the previously malformed `config_ConfData` file; the malformed file was not modified or treated as valid.

## Authoritative conf_Scene values

The recovered `conf_Scene` table has 43 rows. Relevant rows:

| SN | Scene | type | gameplayType | subline | isSwitchSubline | isTransfer | enterDungeon |
|---:|---|---:|---:|---:|---:|---:|---:|
| 300 | 战斗测试场景 | 1 | 0 | 15 | 1 | 1 | 1 |
| 301 | 河阳城 | 1 | 0 | 15 | 1 | 1 | 1 |
| 302 | 青云山 | 1 | 0 | 15 | 1 | 1 | 1 |
| 303 | 天音寺 | 1 | 0 | 15 | 1 | 1 | 1 |
| 304 | 流波山 | 1 | 0 | 15 | 1 | 1 | 1 |
| 305 | 死亡沼泽 | 1 | 0 | 15 | 1 | 1 | 1 |
| 306 | 蛮荒神殿 | 1 | 0 | 15 | 1 | 1 | 1 |
| 307 | 焚香 | 1 | 0 | 15 | 1 | 1 | 1 |
| 308 | 南疆 | 1 | 0 | 15 | 1 | 1 | 1 |
| 310 | 昆仑 | 1 | 0 | 15 | 1 | 1 | 1 |
| 311 | 修罗 | 1 | 0 | 15 | 1 | 1 | 1 |
| 312–315 | 修罗子场景 | 1 | 0 | 1 | 1 | 1 | 1 |
| 1003, 1004, 1005, 1006, 1010, 1011, 1012, 1014, 1015 | 首领挑战场景 | 2 | 6 | 1 | 0 | 0 | 0 |
| 2001–2004, 2011–2016 | 恶人谷/八荒城/封魔洞场景 | 2 | 7 | 1 | 0 | 0 | 0 |
| 8013 | 凌霄城 | 2 | 48 | 1 | 0 | 0 | 0 |
| 8014 | 凌霄城战 | 1 | 0 | 1 | 0 | 1 | 0 |
| 8020–8025 | 六大地图副本 | 2 | 48 | 0 | 0 | 0 | 0 |

The exact asset names and entryPoint blobs are retained in the recovered database; this report intentionally avoids decoding binary entryPoint blobs into guessed coordinates.

## Map-transfer diagnosis update

The supplied server log shows the test role entered scene `301` (河阳城). For that exact current scene, original `conf_Scene` says:

- `type = 1`
- `gameplayType = 0` (`NORMAL`)
- `isTransfer = 1`

Therefore the original client's `GetIsTransfer(currentSceneSn)` gate should **pass** in scene 301. The earlier hypothesis that scene 301 is locally blocked by `isTransfer=0` is disproven.

The target scenes 301–306 also have `type=1`, `gameplayType=0`, and `isTransfer=1`. The six dungeon copies 8020–8025 are separately marked `type=2`, `gameplayType=48`, and `isTransfer=0`. This directly confirms that ordinary maps and dungeon copies must remain separate; do not infer dungeon status from the spawn index.

## Remaining transfer fault boundary

For an attempted world-map transfer from scene 301 to one of the ordinary scenes 301–306:

1. The recovered current-scene `isTransfer` gate is open.
2. The target scenes exist in the recovered original `conf_Scene` table.
3. The server currently accepts only 301–306 when a corresponding spawn index exists.
4. The older 2026-12-18 server log contains no received `30366`, but it is not correlated to the user's failed tap.
5. The installed extension's `BlockSceneTransfer()` override is still unverified; the base declaration alone does not prove that the hook blocks.

The next decisive observation is whether a failed map click emits message 30366. If it does not, inspect the installed extension's override and client target-list selection. If it does, log transferType, targetSceneSn, currentSceneSn, and the server's 30367 decision together.

## Scope

This is an evidence/report commit only. No transfer allowlist was widened, no scene rules were guessed, and no APK or server runtime code was changed. No real-device reproduction was performed.
