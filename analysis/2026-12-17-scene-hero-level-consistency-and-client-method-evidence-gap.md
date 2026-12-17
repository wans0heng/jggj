# 2026-12-17 — Keep scene hero level consistent with persisted role data

Branch: `server-0.5.2-client-test-gateway`

Commit: `bb28b46d8002e0bfdab57402f38f95218cc1faef`

## Finding

The current 60001 scene-role payload used `roleData.level` indirectly for role-list and base-role initialization responses, but hard-coded `1` in `DSceneObject.Base.Level` (field 6).

This matched the default test role, whose level is currently 1, but would create an inconsistent payload if a persisted role later had another level.

## Change

The 60001 DSceneObject field 6 now serializes `roleData.level`, keeping the scene object level aligned with the same persisted role data used in 30202, 30204 and 30209.

No protobuf field number, wire type, or message ordering changed.

## Client-analysis boundary

The available repository protocol-schema text does not contain the raw `ActorHero.InitHeroData`, `ActorFactory.ParseSceneRoleStruct`, or downstream model-creation method bodies. Existing reports record the previously recovered Base.Sn fallback, but this pass cannot independently re-extract the full actor/model field-consumption path. I have not inferred additional required fields without method-body evidence.

The next useful client-side evidence remains a raw method-body dump for:
- ActorFactory scene-role parsing and actor creation;
- ActorHero.InitHeroData;
- the DSceneObject fields consumed by the Human actor/model setup;
- SceneMod's scene-load failure branches and their logging/state transitions.

## Build

The version collision was corrected separately by bumping the Android test-server app to versionCode 50 / versionName 0.5.17 in commit `9919dc63886bfbee0647fca13cf98b042cc29ef6`.

The source commit in this report is expected to trigger the build workflow using 0.5.17. Build status must be checked independently; no device test is claimed.
