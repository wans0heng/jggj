# 2026-12-22 — Verify ordinary-scene transfer flag against source configuration

## Direct source evidence

Inspected `源码/ZxGame/data/all_conf/conf_Scene.tsv` from the supplied original server source ZIP. The header places `isTransfer` at zero-based column 67, `gameplayType` at column 8, and `type` at column 5.

| Scene SN | Scene | type | gameplayType | isTransfer |
|---:|---|---:|---:|---:|
| 301 | 河阳城 | 1 | 0 | 1 |
| 1003 | 首领挑战1003 | 2 | 6 | 0 |
| 8020 | 河阳城副本 | 2 | 48 | 0 |
| 8021 | 青云山副本 | 2 | 48 | 0 |
| 8022 | 天音寺副本 | 2 | 48 | 0 |
| 8023 | 流波山副本 | 2 | 48 | 0 |
| 8024 | 死泽副本 | 2 | 48 | 0 |
| 8025 | 蛮荒副本 | 2 | 48 | 0 |

This confirms the source configuration intentionally allows transfer in ordinary Heyang scene 301 and disallows it in the listed dungeon scenes. The value is not globally disabled.

## Rechecked client gate

- `PatchExtension.BlockSceneTransfer()` base implementation returns false.
- `PatchHost.BlockSceneTransfer()` returns false when no extension is installed; it only blocks if the installed extension returns true or throws.
- `TransferMod.GetIsTransfer(sceneSn)` tests the currently active `SceneMod.Inst.SceneConf.isTransfer`, not the target scene's flag. A current-scene config value of 0 blocks before the 30366 packet is sent.
- The only built-in transfer rejection string found in the recovered source is key 133006, logged as `当前场景不允许传送`. The exact user-reported wording `副本内不能传送` was not found in the recovered C# source.

## Implication

If the player is actually in scene 301 and its active `SceneConf` matches the supplied source configuration, the built-in `isTransfer` gate should pass. The remaining high-value suspect is the installed `ClientPatch.bytes` extension, or a mismatch between the running client's active scene/config and the expected scene 301 configuration.

The source ZIP's TSV is evidence for the supplied server source configuration; it does not prove which exact configuration bundle is loaded by the user's installed APK.

## No behavior change

This is a source/configuration audit only. No dungeon restriction was weakened, no client binary was changed, and no server runtime code was changed. Work remains on `server-0.5.17-protocol-repair`; main was not modified.

## Decisive next evidence

Capture the user's client log around one failed map-transfer attempt, including ClientPatch load/initialize lines and any `transfer callback failed` line, plus the current scene SN. If no such logs are available, extract `ClientPatch.bytes` and the active `ConfScene` asset from the exact installed APK build before changing behavior.
