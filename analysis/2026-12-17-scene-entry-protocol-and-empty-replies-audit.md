# 2026-12-17 — Scene-entry protocol IDs, handlers and empty-response validation

Branch: `server-0.5.2-client-test-gateway`

## Verified message IDs

Client IL `get_MessageID()` constants confirm:

| Message | ID |
|---|---:|
| SCRoleEnterScene | 60001 |
| CSSceneObjectsInView | 60002 |
| SCSceneObjectEnterView | 60003 |
| SCAfterRoleEnter | 60026 |
| CSQuerySceneSubLine | 60043 |
| SCQuerySceneSubLine | 60044 |
| CSQuerySubLineLoad | 60099 |
| SCRefreshSubLineLoad | 60100 |

These match the IDs currently used by `GameTcpProtocolServer.kt`.

## Scene-entry handler chain

- `SceneMod.OnSCRoleEnterScene()` stores the received SCRoleEnterScene as `SceneRole` and calls `OnLoadScene()`.
- `SceneMod.OnLoadScene()` checks that the player's base data is initialized and SceneRole is non-null. It reads `SceneRole.StageInfo.LineNum`, optional StageInfo.Id, and crucially `StageInfo.Sn`; it looks up the matching client scene config. If the scene SN has no config, it logs an invalid scene SN and does not proceed.
- The current test server uses StageInfo field 2 = scene SN 301. The extracted client config previously identified scene 301 as the local test scene, so this is a grounded scene target.
- On successful setup, SceneMod marks that it must send CSSceneObjectsInView after scene loading.
- `SceneMod.OnCSSceneObjectsInView()` creates CSSceneObjectsInView and sets field 1 Id from `Hero.HumanID`. Its generated `get_IsInitialized()` requires this field. The server correctly reads field 1 as the role ID.
- After receiving SCAfterRoleEnter (60026), `SceneMod.AfterRoleEnter()` marks role-enter complete, may call OnSceneInToView, sends CSQuerySubLineLoad (60099), and invokes RoleReady().
- `SceneMod.OnSceneInToView()` checks that the loaded scene config SN matches StageInfo.Sn and then fires the scene-in-view event.

## Empty response validity

- `SCSceneObjectEnterView` (60003) has `get_IsInitialized() => true`. Its fields are repeated RolesList (field 1) and UnitsList (field 2). The ActorMgr handler iterates these lists only when present; with an empty payload it creates no additional actors and still calls its actor-setting routine. Thus the current empty 60003 response is protobuf-initialization-valid, but it does not populate any additional NPCs/units.
- `SCAfterRoleEnter` (60026) has `get_IsInitialized() => true`. Its optional fields are InBoss (field 2 bool), UnionWar (field 3 nested message), and DisableNavBlocks (field 4 int32 array). NavMod checks DisableNavBlocksList only if present. An empty 60026 payload is therefore valid for the minimal local-scene test and still triggers SceneMod.AfterRoleEnter.
- `CSQuerySubLineLoad` (60099) has no required fields; an empty request is valid.
- `SCRefreshSubLineLoad` (60100) optionally carries DSceneSummary in field 1. DSceneSummary fields are field 1 LineNum int32, field 2 Load enum, field 3 IsPkLine bool. The current server sends field 1 with a DSceneSummary containing LineNum=1 and Load=1, matching the client schema.
- `CSQuerySceneSubLine` (60043) optionally carries field 1 SceneSn, field 2 Page, field 3 PageSize. `SCQuerySceneSubLine` (60044) has field 1 SceneSn, repeated field 2 DSceneSummary, field 3 LineCount, field 4 Page. The current server's outer response layout matches these fields.

## SCRoleEnterScene shape

Client `SCRoleEnterScene.WriteTo()` uses:
- field 1: DStage
- field 2: DSceneRole
- field 3: destination position
- field 4: change-type enum
- field 5: scene-type int32
- field 6: hosting-server-message bool

DStage field 2 is Scene SN; DStage also supports field 1 Id, field 3 Position, field 4 Direction and field 5 LineNum. The current server sets all of these, with scene SN 301.

The client HostingServerMod checks field 6 `HasHostingServerMsg`; if true it stops the local hosting server. The test server currently writes integer 0 for field 6. This has protobuf wire type 0, compatible with bool parsing, and represents false; a dedicated bool writer would make the intent clearer.

## Verification boundary and remaining risks

The scene-message IDs, message initialization contracts and client handler sequence are now confirmed statically. The current 60003 and 60026 empty replies are valid minimal messages, unlike the empty 30210 role-detail response.

This does not prove that the current nested DSceneRole/DSceneObject values create a functioning local hero, that the scene asset loads successfully on-device, or that the client reaches playable state. The remaining major blocker is a valid 30210 payload with bag/useInfo collections and the other role-detail fields needed by module consumers. Then test the complete 30209 → 30210 → 60001 → 60002 → 60003 → 60026 → 60099/60100 sequence on a device.
