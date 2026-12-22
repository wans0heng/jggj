# 2026-12-22 — Test line vs normal line audit

## Conclusion

The original scene configuration contains sub-line settings, but the supplied C# server implementation does not implement actual per-line isolation. The current Kotlin server follows the same limitation. Therefore test line and normal line are not independently simulated by line identity today.

## Original configuration evidence

From `源码/ZxGame/data/all_conf/conf_Scene.tsv`:
- Scene 300 (战斗测试场景): `subline=15`, `isSwitchSubline=1`, `autoSubline=1`, `hasPkLine=1`.
- Scene 301 (河阳城): same values: `15,1,1,1`.
- Scene 302 (青云山) and 303 (天音寺): also `15,1,1,1`.
- Scene 307 (焚香谷): `subline=3`, switch and auto enabled, hasPkLine enabled.
- Scenes 312–315 (修罗·怒忍堂/灭魂殿/安土王殿/归蝶王殿): `subline=1`, `isSwitchSubline=1`, `autoSubline=1`, `hasPkLine=1`, `type=1`, `crossScene=0`. These rows are not evidence of dungeon-instance isolation. (This corrects the earlier mistaken statement that these flags were disabled.)
- Dungeon-like scene rows generally have one subline and no auto/switch setting.

The configuration does not label a separate universal "test line" rule. Scene 300 is a test *scene*, and its line configuration matches scene 301.

## Original C# server behavior

- `ZxGame/Scene2.cs` handles CSQuerySceneSubLine (60043) by returning SCQuerySceneSubLine (60044) with fields 1, 3 and 4 set to zero. It does not enumerate configured sub-lines.
- `ZxGame/Program.cs` handles CSQuerySubLineLoad (60099) with an empty 60100 response.
- `ZxGame/Scene.cs` stores scene identity in `Session.SceneSn`. `ScenePeers` filters only by `SceneSn`; there is no line ID in the peer comparison.
- Monster/session state is associated with the scene, not a sub-line identity.
- `ZxGame/WorldBoss.cs` has a line field in the world-boss protocol/accounting, but its stage listing and query default to line 1; comments explicitly note that multi-line runtime behavior has not been proven.

## Current Kotlin server behavior

- `GameTcpProtocolServer.kt` handles 60043 by returning fields 1, 3 and 4 as zero, matching the C# stub.
- 60099 returns an empty 60100 body.
- `OnlinePeerState` contains `sceneSn` but no line ID. `peersInScene` filters by scene only.
- `SceneMonsterRuntime` keys authoritative monster state by scene and spawn, not by line.
- Shared ground drops also carry scene identity, without a line identity.
- Consequently players in the same scene cannot be isolated into separate normal/test sub-lines by this implementation.

## Scope and recommendation

Do not describe the current server as supporting separate test and normal lines. A proper implementation needs a line identity carried through:
1. 60043/60044 line-list query and 60099/60100 line-load flow;
2. session/login/scene transfer state;
3. peer visibility and movement broadcasts;
4. monster HP/death/respawn/AI runtime keys;
5. ground-drop visibility/ownership scope;
6. line-aware persistence and boss state where applicable.

Keep dungeon instances as a separate instance dimension; do not conflate a dungeon map/instance with an ordinary scene sub-line.

No code was changed by this audit. No task or item system was changed. `main` was not modified.


## Passwordless login vs line visibility (追加核对)

The current Kotlin passwordless flow is:
1. On CSLogin (30101), resolve the installation-bound guest account and return SCLogin (30102).
2. On CSCharacterLogin (30207), validate the selected role belongs to that account, bind the online role, restore role state, then send SCCharacterLogin (30208) and the scene-entry/bootstrap messages.

This confirms that passwordless authentication and character entry are separate protocol stages. The current code reaches the character-entry path; the missing line list is not explained merely by the guest-account authentication method.

The immediate line-UI blocker is the line protocol response:
- CSQuerySceneSubLine (60043) currently gets a response with fields 1/3/4 set to zero and no repeated field-2 DSceneSummary entries. The response builder also does not echo the requested sceneSn.
- CSQuerySubLineLoad (60099) currently gets an empty SCRefreshSubLineLoad (60100) body, despite the client protocol defining field 1 as DSceneSummary.
- DSceneSummary fields are lineNum=1, load=2 (enum), isPkLine=3.

Therefore, first repair the line-list/load protocol using verified scene configuration and a single ordinary line where appropriate; do not create a test line. Then implement line identity only if the client protocol/config confirms multiple ordinary sub-lines are needed. Dungeon instance isolation remains a separate requirement and must not be substituted with a test line.

No conclusion that passwordless login itself is broken can be drawn from these findings. We need a complete client log around 30101, 30102, 30207, 30208, scene entry, 60043, 60044, 60099 and 60100 to determine whether any stage is missing or rejected.


## Implementation progress (2026-12-22)

The Kotlin server now has the first protocol-level ordinary-line response implementation on `server-0.5.17-protocol-repair`:

- 60043 reads request `sceneSn=1`, `page=2`, and `pageSize=3`; it validates that the requested scene matches the active scene.
- 60044 now echoes the active `sceneSn`, includes one `DSceneSummary` on page 0, returns `lineCount=1`, and echoes the page number.
- 60099 now returns 60100 with `subLineInfo` containing the ordinary line summary (lineNum=1, LIGHT_LOAD=1, isPkLine=false).
- The implementation deliberately exposes only one ordinary line. It does not advertise the configured `subline` capacity as multiple running lines because player visibility, monsters, drops, and persistence are not yet partitioned by line identity.
- No test line was added. Dungeon instance isolation is still a separate unfinished implementation task.
- CI run for commit `76b769fc12196fc56e2653c253459f0f11318187` was queued at the time of this update; compile/unit-test/APK results are not yet confirmed.


## Switch-line request discovery (2026-12-22)

Further inspection of the supplied original protocol/source archive identified the client-side switch-line transfer contract:

- `TransferType.SWITCH_LINE_TRANSFER` is enum value `4`.
- The request is the existing `CSTransfer` message 30366: field 1 is transfer type; field 2 is repeated target integers. The original source comments identify type 4 as line switching, while type 1 uses target[0] as a world-map scene SN. These target layouts must not be conflated.
- `EChangeSceneType.SWITCH_LINE` is value `10`, the scene-entry change type used to represent a line switch.
- `CSForceSwitchScene` is message 60085 with an empty body; it is not the normal user-selected line-number request.
- `DSwitchSceneParam` contains `lineNum` as field 3, but in the supplied protocol it is nested in `CSHostingServerTransfer` 60058; this does not establish that 60058 is the ordinary user line-switch request.

Kotlin now distinguishes `CSTransfer` type 4 from world-map type 1. It accepts a request for line 1 and responds with `SCRoleEnterScene` 60001 using `changeType=10` without resetting scene state. It explicitly rejects line numbers other than 1 because no additional line runtime is currently isolated. Unit coverage was added for parsing the type-4 target and enforcing the single actually-running line.

This is a protocol-level single-line acknowledgement, **not multi-line isolation**. Multiple lines remain blocked on adding line identity to online peers, monster state, drops, broadcasts, and persistence. Dungeon instance IDs remain a separate pending implementation. No test line, task-system change, item-system change, or `main` branch change was made.


## Correction: type-4 CSTransfer target layout is not established

A second review of the supplied archive found that `TransferType.SWITCH_LINE_TRANSFER=4` and `EChangeSceneType.SWITCH_LINE=10` are valid enum values. However, `CSTransfer` only defines field 1 as the transfer type and field 2 as a repeated integer list; the archive does not include the Unity `TransferMod` caller that would establish the exact field-2 contents for a selected line. The supplied `ZxGame/Scene.cs` handler currently reads the first target integer as a scene SN and does not implement a distinct line-switch branch.

`DSwitchSceneParam` has `sceneSn` field 1, `sceneId` field 2, `lineNum` field 3, and `switchType` field 4, but it is nested in `CSHostingServerTransfer` message 60058. This is not proof that ordinary client line selection sends 60058.

Accordingly, the previous implementation that treated `CSTransfer` type 4 `TargetList[0]` as a line number and returned a synthetic successful 60001 has been removed. Type 4 is no longer acknowledged as a successful line switch until the actual client request layout is established. This correction avoids falsely claiming that line switching works. The 60043/60044 and 60099/60100 single-line listing/load response remains, while true multi-line runtime isolation is still pending.


## Line-scoped monster runtime foundation (2026-12-22)

The Kotlin `SceneMonsterRuntime` key and indexes are now partitioned by `(sceneSn, lineNum, spawnSn)`. HP, death, respawn deadlines, AI state, scene snapshots, dead-spawn indexes, and respawn-sweep claims therefore have separate storage scopes for different ordinary lines, even when scene and spawn identifiers are identical. Existing call sites still use the default `lineNum=1`; no second ordinary line is advertised or activated yet. The new unit tests exercise independent HP/state and respawn-sweep windows for line 1 versus line 2. This is a runtime foundation only: online peer visibility, per-line spawn subscriptions, drop ownership/storage, and a verified client line-switch request remain to be wired before multiple lines can safely run.

Validation note: workflow run `50964624997` was built from earlier commit `0c9eccddf47c0606e9efc6a51c752e1a2a81d43b`, before the correction that removed the unsupported type-4 payload assumption and before the line-scoped runtime commits. It failed during `compileDebugKotlin`; its result does not validate the current branch head. The current line-scope changes have not yet received a successful CI result.


## Final verification update (2026-12-22, commit 939312a)

This section supersedes the earlier pending-CI validation note above.

- Branch head under validation: `939312aaff8a8e56594b214dcdd4b03ffdde8767`.
- Android test server validation workflow run `50968841228`: completed successfully. Unit tests and debug APK assembly passed.
- Android Test Server CI run `50968841233`: completed successfully. Protocol contract regression, web registration regression, full unit test suite, debug APK build, equipment attribute projection and functional-item subset verification, and APK/checksum preparation passed.
- Signed APK workflow run `50968841276`: completed successfully in the prior verification. However, the repository's latest published Release listing still showed `testserver-v0.5.48`; do not infer a new version or claim that its Release assets were refreshed from the listing alone.
- The currently published v0.5.48 APK asset is 9,949,810 bytes, SHA-256 `6273a4c62d9931eb727428aa05ab30d88b1a24b5e09d1a4f96036eeccdee4aeb`. This asset metadata alone does not prove it contains commit 939312a. Treat it as the published v0.5.48 asset, not as a verified new release for this commit.

### Current protocol behavior confirmed in source

- 60043 validates that the requested scene matches the active scene, bounds page/pageSize, and returns one ordinary-line summary only on page 0. The summary is lineNum=1 and LIGHT_LOAD=1.
- 60099 returns 60100 with the same summary nested in field 1.
- The code does not advertise additional lines. It does not treat dungeon instances as ordinary lines.
- The exact Unity caller-side selected-line payload for CSTransfer type 4 remains unproven. The server does not synthesize a successful switch acknowledgement for an unverified payload.
- Existing client logs previously reviewed did not include a complete 60043/60044 and 60099/60100 exchange with raw payload bytes. Therefore the server-side CI pass is not proof that the client displays the line list or completes a user-selected line switch.

### Remaining work / acceptance evidence

1. Obtain a fresh client log with message IDs and preferably raw hex for 60043, 60044, 60099, and 60100, plus scene-entry messages.
2. Verify the client parses the 60044 repeated DSceneSummary and 60100 field-1 summary, and whether pagination is requested beyond page 0.
3. Keep ordinary line 2 disabled until line identity is carried end-to-end through online peer visibility, movement/broadcasts, monster subscriptions/state, drops, and persistence, and until the actual client switch request payload is proven.
4. Keep dungeon instance identity separate from ordinary line identity.

No task, item, or equipment business logic was changed by this line-protocol verification. The `main` branch was not modified.
