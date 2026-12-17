# 2026-12-17 — Corrected 32901 skill bootstrap and scene request ordering audit

Branch: `server-0.5.2-client-test-gateway`

## Correction to older notes

An older `skillcultivate-cs-get-magic-info-followup` report described 32901 as unhandled. That is stale relative to the current branch. Direct inspection of `GameTcpProtocolServer.kt` confirms:

- `CS_GET_MAGIC_INFO = 32901`
- `SC_GET_MAGIC_INFO = 32902`
- the TCP dispatch has a 32901 handler;
- `scGetMagicInfo()` returns one DMagicInfo containing one DMagicSlot and a nested DMagic.

The current response encodes:

- SCGetMagicInfo field 1: one DMagicInfo
- DMagicInfo field 1: one DMagicSlot
- DMagicSlot field 1 Loc = 1
- DMagicSlot field 2: DMagic
- DMagic field 1 SkillId = 1
- DMagic field 2 Level = 1
- DMagic field 3 Unlock = true

The existing client-side configuration cross-reference identifies `conf_MagicWrapper.sn=101` with `skillId=1`, `level=1`, `isActive=1`, and `isInitUnlock=1`. Thus the fixture is grounded in a bundled client configuration row rather than an arbitrary skill ID.

## Request trigger and ordering

The client-side SkillCultivateMod analysis establishes that `OnSCInitRoleDetailData()` checks `HeroMod.CharacterSn != 0` and then calls `CSGetMagicInfo()`. The request is an empty message; no request payload fields are required.

The server currently sends 30208, 30209, 30210, and 60001 in sequence after 30207. The client may emit 32901 while processing the 30210 subscriber fan-out. Because TCP is a byte stream and the server writes 60001 immediately after 30210, the server's send order does not prove that the client has completed every 30210 subscriber before it receives 60001. A later 32902 response can arrive after 60001 has already been queued/received.

No evidence currently establishes that the skill-info response is a gate for scene loading. It should be treated as module initialization coverage, not as a proven prerequisite for SceneMod.

## Current scene request-response coverage

The current server source contains these handlers:

| Client request | Current response | Static status |
|---|---|---|
| 60002 CSSceneObjectsInView | 60003 empty SCSceneObjectEnterView, then 60026 empty SCAfterRoleEnter | Both empty messages are valid minimal messages; 60003 supplies no other visible actors |
| 60043 CSQuerySceneSubLine | 60044 with scene SN, one DSceneSummary, line count and page | Outer field layout matches recovered client schema |
| 60099 CSQuerySubLineLoad | 60100 with DSceneSummary | Current summary uses lineNum=1 and load=1 |
| 32901 CSGetMagicInfo | 32902 with one initial skill slot | Handler exists in current branch |
| 65001 CSClientPatchTest | 65002 echo | Diagnostic gate only; receipt would be stronger scene-ready evidence |

The 60002 handler currently reads a role ID from payload field 1 but does not compare it to the role successfully logged into on that socket. 60043, 60099, and 32901 likewise have no active-role session check. This is the previously documented activeRoleId gap.

## Important persistence limitation

The 32902 skill fixture is hard-coded in `scGetMagicInfo()`. It is not loaded from a role-specific skill table, and player skill progression is not persisted. It is adequate only as a minimal bootstrap fixture. It must not be represented as full skill-system support.

The 30210 bag/useInfo fixture is likewise a small static fixture rather than a complete persisted role snapshot.

## Current best diagnosis boundary

At source level, the current branch has handlers for the known scene bootstrap requests and for the first skill-info request. The most important remaining unknowns are no longer simply “missing handler for 32901”. They are:

1. whether the client accepts the actual 60001 nested DSceneRole/StageHumanData values and the DVector3 field tags;
2. whether all 30210 subscribers complete cleanly with the current sparse fixture;
3. whether the client actually sends 60002 and subsequently processes 60003/60026;
4. whether the client reaches the diagnostic 65001 gate;
5. whether role-scoped requests are bound to the selected role on the TCP session.

A static source match cannot answer those runtime questions. No real-device success is claimed.

## No source/APK changes

This was an analysis-only correction. No server source or APK was changed. v0.5.16 remains untouched.
