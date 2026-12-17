# 2026-12-17 — Scene-ready diagnostic gate and post-60002 verification boundary

Branch: `server-0.5.2-client-test-gateway`

## Confirmed client-side sequence

The recovered client handlers establish the following chain:

1. `SCRoleEnterScene(60001)` is stored by SceneMod; `OnLoadScene()` validates the role base data and scene config, including StageInfo.Sn.
2. After the scene has loaded, SceneMod schedules `CSSceneObjectsInView(60002)`.
3. `OnCSSceneObjectsInView()` writes `Hero.HumanID` into request field 1. The generated request's initialization check requires that field.
4. `SCSceneObjectEnterView(60003)` is parsed by ActorMgr. Empty role/unit lists are permitted; the handler still runs its actor setup path but creates no additional visible actors from the empty lists.
5. `SCAfterRoleEnter(60026)` triggers `SceneMod.AfterRoleEnter()`. This marks role entry complete, can issue `CSQuerySubLineLoad(60099)`, and calls RoleReady().
6. The client-side diagnostic patch sends `CSClientPatchTest(65001)` only when all recovered conditions hold: GameState == 5, IsAfterRoleEnter == true, HumanID > 0, TCP status == 4, and Net.Send is usable.

## Meaning of 65001

Receipt of 65001 is a strong diagnostic signal that the client passed the specific scene/role/network readiness checks listed above. It is not proof of complete gameplay, successful NPC population, movement synchronization, or combat.

The current server has a 65001 handler returning 65002 with the sequence value. This handler is a diagnostic echo, not a native game protocol prerequisite.

## Current server-side change

Commit `52e7070ceba9efb5345e22ca85618954d85dab33` now binds 60002 to the role successfully authenticated by 30207:
- activeRoleId is recorded only after role ownership validation;
- it is cleared on a new account login or failed role login;
- 60002 must include the exact active role ID;
- mismatched or missing IDs do not receive 60003/60026.

This removes the old TEST_ROLE_ID fallback from the scene-view handshake.

## Remaining unverified runtime facts

Static analysis cannot establish:
- whether the client accepts the actual nested 60001 DSceneRole / StageHumanData payload;
- whether the local scene finishes loading on the target device;
- whether the client emits 60002 with the expected HumanID;
- whether it processes 60003 and 60026 without exceptions;
- whether the diagnostic patch actually emits 65001 under a live session.

No device trace or live packet capture was available for this pass. No claim of entering a playable game is made.

## Build status

The Android build workflow triggered by commit `52e7070ceba9efb5345e22ca85618954d85dab33` is run `50069033357`:
https://github.com/wans0heng/jggj/actions/runs/50069033357

At the time of this report, the job had completed checkout, Java setup, Gradle setup and signing-key restore, and was still running the APK build step. APK build and release publication are not yet confirmed.

No change was made to v0.5.16 in this analysis pass.
