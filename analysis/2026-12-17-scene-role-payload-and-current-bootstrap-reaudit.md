# 2026-12-17 — 60001 nested scene-role payload and current server implementation re-audit

Branch: `server-0.5.2-client-test-gateway`

## 1. Exact DVector3 result is now reflected in source comments

The current ARM64 trace for the exact client binary confirms DVector3 fields X/Y/Z = protobuf fields 1/2/3, wire type 5 (fixed32). The stale comment in `GameTcpProtocolServer.kt` claiming these tags were only inferred has been corrected.

Machine-code evidence and hashes are recorded in:
`analysis/2026-12-17-dvector3-protobuf-fields-confirmed-from-arm64.md`

This is a comment-only source change; no protocol behavior or APK was changed.

## 2. Current 60001 payload shape

Direct inspection of `GameTcpProtocolServer.kt` confirms `scRoleEnterScene(roleData)` currently constructs:

- SCRoleEnterScene field 1: DStage
  - field 1 Id = 1
  - field 2 Sn = 301
  - field 3 Position = spawn DVector3
  - field 4 Direction = direction DVector3
  - field 5 LineNum = 1
- SCRoleEnterScene field 2: DSceneRole
  - field 1 HP = 100
  - field 2 XP = 0
  - field 4 Position = spawn
  - field 5 StageHumanData = serialized DSceneRoleStruct
  - fields 8–13 recovery/speed/MP/mount-speed values
- DSceneRoleStruct is nested inside DSceneRole field 5:
  - field 1 Base = serialized DSceneObject
  - field 13 PK mode = 0
  - field 16 ProfessionSn = persisted role profession
  - field 25 IsServerHosting = false
- DSceneObject Base:
  - field 1 Id = role ID
  - field 3 Name
  - field 4 Direction
  - field 5 Position
  - field 6 Level = 1
  - field 8 SceneObjectType = HUMAN (1)
  - fields 10/11 HP/maxHP
  - fields 14/15 XP/maxXP
  - field 16 Speed
  - fields 22/23 MP/maxMP
  - field 2 Sn is omitted intentionally; existing client ActorHero path is documented to fill it from HeroMod.CharacterSn.

The spawn position is currently (1188.5, 51.3000488, 1155.0). Direction is currently (0,0,1). DVector3 encoding for both vectors is now confirmed, but the semantic correctness of this direction value has not been validated against a live client.

## 3. 30210 payload status correction

Older reports describe the server sending an empty 30210 payload. That is no longer true of the current source. Current `scInitRoleDetail()` emits:

- one main bag (DItemBag.Type=1);
- one page (PageId=0, GridNum=30, UnlockCount=1);
- one configured item SN 203480, quantity 1, BagType=1, PageId=0;
- one DItemUseInfo for SN 203480 with Used=0.

The candidate item exists in the bundled `conf_Item` configuration, and the 30-slot capacity is sourced from `conf_Stash.sn=1`. The generated-message minimum structure and the 29 subscriber fan-out were recorded in the prior `sc-init-role-detail-*` reports.

There is a documentation conflict: `scene-entry-protocol-findings.md` contains an older statement that SCInitRoleDetailData.IsInitialized always returns true and that empty 30210 is protobuf-valid, while `sc-init-role-detail-required-fields.md` reports a generated IsInitialized check requiring non-empty BagList and UseInfoList. Regardless, the current non-empty fixture satisfies the stricter documented contract and is safer than an empty response. Do not revert it to empty based on the older note.

## 4. Scene request response sequence in current code

After successful 30207 ownership validation, current code writes 30208, 30209, 30210, then 60001.

When the client sends 60002, the server writes:
- 60003 with an empty payload;
- 60026 with an empty payload.

Prior client IL analysis says empty 60003/60026 are structurally accepted for the minimal local-scene path. The client then sends 60099 after after-role-enter and receives 60100. 60043/60044 supports line-list query. The current handler does not validate the requested role ID against a per-socket active role; the activeRoleId session gap remains.

## 5. What is now known vs not known

Known statically:
- DVector3 field tags and fixed32 wire type are machine-code confirmed.
- Current 30210 is a non-empty minimal inventory fixture.
- Current 60001 contains a nested DSceneRoleStruct and DSceneObject Base, not just a StageInfo.
- Current server handlers exist for the documented scene handshake request family.

Not proven:
- client actually receives and accepts the full 60001 nested payload;
- scene 301 loads on a real device and creates the local hero;
- client sends 60002 and processes 60003/60026;
- client reaches the ClientPatch 65001 ready gate;
- direction vector (0,0,1) is the correct in-game orientation;
- inventory fixture causes no unexpected side effects across all 29 detail-data subscribers.

## 6. Next investigation

The highest-value next static target is the exact client-side `ActorHero.InitHeroData` / `ActorFactory.ParseSceneRoleStruct` field consumption and the scene-object initialization path, cross-checked against the current Base fields. Then inspect scene 301's configured enter direction and any spawn validation. Runtime logcat/server logs remain necessary before claiming successful entry.

No APK was rebuilt or device test performed.
