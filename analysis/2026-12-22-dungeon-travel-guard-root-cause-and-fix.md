# 2026-12-22 — DungeonTravelGuard root cause and DStage identity fix

Branch: `server-0.5.17-protocol-repair`
Client: original APK 0.1.251, active `assets/patch_lib.bundle` / `ClientPatch` TextAsset.
ClientPatch SHA-256 (byte-preserving extraction): `17b1635fb6faf655ec9fc9bda1b4c44fbdc4e84724b639c3624336d4a35bb19b`.

## Direct client IL evidence

The exact packaged `ClientPatch.Dungeon.DungeonTravelGuard` contains:
- `IsProtectedScene`
- `BlockSceneTransfer`
- `BlockNavigation`
- `StopNavigation`
- `ClearRoute`
- `ClearTransfer`
- `NotifyBlocked`

The user-string token used by `NotifyBlocked` resolves to the exact screenshot text:
`副本内无法跨地图寻路、切线或传送`.

The IL for `IsProtectedScene` establishes this check:
1. If `SceneMod.MapType == 2`, return protected.
2. Otherwise obtain `SceneMod.SceneRole.StageInfo`.
3. If StageInfo is absent or either `StageInfo.Id` or `StageInfo.Sn` is non-positive, return not protected.
4. Otherwise return protected when integer division `StageInfo.Id / 1000` is not equal to `StageInfo.Sn`.

`BlockSceneTransfer` calls `IsProtectedScene`; when true it calls `StopNavigation`, `ClearRoute`, `NotifyBlocked`, then returns true to the PatchHost. This exactly matches the screenshot's combined navigation/transfer warning.

## Original scene configuration cross-check

The recovered original APK `config.bundle` database passes SQLite `PRAGMA integrity_check = ok`. Its `conf_Scene` row for scene 301 (河阳城) is:
- `type=1`
- `gameplayType=0`
- `isTransfer=1`
- `isSwitchSubline=1`

Thus scene 301 is not configured as a dungeon and the built-in transfer flag permits transfer. The screenshot is produced by the separate ClientPatch guard.

## Exact server mismatch

Before the fix, Kotlin `scRoleEnterScene()` wrote:
`DStage.Id = (1L shl 32) or sceneSn`
and `DStage.Sn = sceneSn`.

For scene 301:
- Id = 4,294,967,597
- Id / 1000 = 4,294,967
- Sn = 301

The client's guard therefore classified a normal login scene as protected immediately when `SC_ROLE_ENTER_SCENE` was processed. This explains why the problem occurs as soon as the character enters the game and why the server log can still show scene 301 / line 1.

## Fix applied

Added `SceneStageIdentity`:
- `encode(sceneSn, instanceSuffix) = sceneSn * 1000 + instanceSuffix`
- validates positive scene SN and suffix 1..999.
- includes a `matchesScene` predicate mirroring the client check.

Updated `scRoleEnterScene()` to encode DStage.Id with the scene SN and current line ID, and to send that same line ID in DStage field 5.

For scene 301 / line 1, the new ID is 301001 and `301001 / 1000 = 301`, so the client's identity check no longer marks the ordinary scene protected.

Commits:
- helper: `bf32f8d375cacb57722ddf1342c1f5c32b54ec51`
- regression test: `66c4700f6e035cc612eae7ee81bcd4a8fa232b15`
- server change: `b0ca5964ebcb53aed1b334bff5d994a50b33ad82`
- CI trigger commit: `bed969800e3904da5775fd15f58105e8f6086d2a`

## Verification status

The code-level root cause and client guard condition are verified from the original APK's managed IL. Unit test covers the new identity, rejects the previous high-bit identity, and verifies scene separation. GitHub Actions CI, validation, and APK build are running on the final trigger commit; do not call the gameplay issue fixed until those jobs pass and the new APK is installed and tested in-game.

No transfer price, item grant, dungeon allowlist, or scene spawn data was changed.
