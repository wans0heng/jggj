# 2026-12-17 — Current scene-entry path audit and DVector3 trace kickoff

Branch: `server-0.5.2-client-test-gateway`
Audited source tip before this report: `1f253cb46c05770231f642a273bfd561e04c04f6`

## 1. Corrected current implementation status

A direct re-read of the current `GameTcpProtocolServer.kt` shows that scene-entry support is already present in this branch. Older notes describing 0.5.5/0.5.6 as lacking 60001 must not be applied to the current source.

On a successful `CSCharacterLogin(30207)` ownership check, the current server sends in order:
1. `SCCharacterLogin(30208)`
2. `SCInitRoleBaseData(30209)`
3. `SCInitRoleDetailData(30210)`
4. `SCRoleEnterScene(60001)`

The current `scRoleEnterScene(roleData)` builds:
- DStage field 2 = scene SN 301; field 3 = spawn position; field 4 = direction; field 5 = line number 1.
- DSceneRole field 5 = serialized DSceneRoleStruct bytes.
- DSceneRoleStruct field 1 = DSceneObject Base.
- DSceneObject Base includes role ID, name, direction, position, level, HUMAN type, HP/MP and speed values. Its SN is omitted intentionally because the client ActorHero path fills it from `HeroMod.CharacterSn`.
- DSceneRoleStruct field 16 = profession SN from the persisted role record.
- SCRoleEnterScene field 4 = LOGIN (1), field 6 = false.

The current source also handles:
- `CSSceneObjectsInView(60002)` -> empty `SCSceneObjectEnterView(60003)` and empty `SCAfterRoleEnter(60026)`;
- `CSQuerySceneSubLine(60043)` -> `SCQuerySceneSubLine(60044)`;
- `CSQuerySubLineLoad(60099)` -> `SCRefreshSubLineLoad(60100)`;
- `CSClientPatchTest(65001)` -> `SCClientPatchTest(65002)`.

This is a static source inventory, not evidence that a client actually sent these requests or accepted these responses.

## 2. Client scene-entry semantics already established

The matching client IL analysis establishes:
- `SceneMod.OnSCRoleEnterScene` stores the message and starts scene loading.
- The client resolves `StageInfo.Sn` through local scene configuration. SN 301 maps to `Scene_01_HYC_Final`; its confirmed enter point is (1188.5, 51.3000488, 1155.0).
- The main hero is created from the `Roles` object embedded in 60001, via `ActorMgr.OnEnterScene`; the empty 60003 response does not itself create the main hero and does not remove it.
- 60003 is for additional visible roles/units.
- 60026 marks after-role-enter, triggers sub-line loading and calls the ClientPatch RoleReady hook.
- ClientPatch sends diagnostic 65001 only when GameState=5, IsAfterRoleEnter=true, HumanID>0, TCP status=4 and Net.Send is available.

Therefore, receiving a 65001 request in server logs would be strong evidence that the client passed several scene-entry gates. It still would not by itself prove that all gameplay systems are functional.

## 3. Highest-confidence unresolved wire-format issue

The current server encodes DVector3 X/Y/Z as protobuf fields 1/2/3 using fixed32 float wire type. Existing evidence supports the three float properties and their order, but the field tags have not yet been confirmed from the exact ARM64 machine code.

The matching client build identity recorded by the previous native audit is Build ID:
`bae1389691c47de697b63f1f1108ba7e33892ecc`

A new exact-build GitHub Actions workflow has been added:
`.github/workflows/trace-dvector3-protobuf.yml`

It downloads the original client release asset, checks the Build ID before interpreting the RVA, and disassembles:
- DVector3.WriteTo at RVA `0x1487EF8`
- DVector3.MergeFrom at RVA `0x1488250`

The workflow run was created:
- Run ID: `50065216153`
- Commit: `1f253cb46c05770231f642a273bfd561e04c04f6`
- Initial state at report time: queued

If the Build ID differs, the workflow intentionally fails rather than applying an RVA from another binary.

## 4. Additional implementation risks retained

- TCP session currently tracks `activeAccountId` but not `activeRoleId`. The 60002 handler reads role ID only for logging and does not bind the request to the role authenticated by 30207. This is a session-isolation gap to close after verifying client request order.
- The 60002 handler sends 60003 and 60026 immediately. The static code confirms this server order, but no live client trace proves the client reached 60002 or consumed both responses.
- The 30210 response is a small test inventory fixture, not a full restored role snapshot; other 30210 subscribers may still have missing semantic state.
- `CSCharacterCreate(30203)` still ensures a default role and ignores the client's Name/CharacterSn/CharacterDiy/FaceId/HairId fields.
- DVector3 direction values are still test values; the scene's enterDirection config is 0, but conversion into the client's direction vector has not been proven.

## 5. Next steps

1. Wait for run `50065216153` and inspect its disassembly artifact.
2. Confirm DVector3 protobuf field tags/wire types; only then decide whether the current scene position/direction encoding is correct.
3. Trace the client receive dispatch and scene callbacks to determine whether 30210 subscribers complete before 60001 is consumed.
4. Require device logs for 30207/30210/60001/60002/65001 and a visible scene before claiming successful game entry.
5. After client message order is confirmed, add activeRoleId binding to all role-scoped scene requests without breaking the current test sequence.

No server APK source was changed in this audit; no APK was rebuilt; no real-device test was performed.
