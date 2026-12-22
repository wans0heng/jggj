# 2026-12-22 — Test line vs normal line audit

## Conclusion

The original scene configuration contains sub-line settings, but the supplied C# server implementation does not implement actual per-line isolation. The current Kotlin server follows the same limitation. Therefore test line and normal line are not independently simulated by line identity today.

## Original configuration evidence

From `源码/ZxGame/data/all_conf/conf_Scene.tsv`:
- Scene 300 (战斗测试场景): `subline=15`, `isSwitchSubline=1`, `autoSubline=1`, `hasPkLine=1`.
- Scene 301 (河阳城): same values: `15,1,1,1`.
- Scene 302 (青云山) and 303 (天音寺): also `15,1,1,1`.
- Scene 307 (焚香谷): `subline=3`, switch and auto enabled, hasPkLine enabled.
- Scenes 312–315 (修罗 instance maps): `subline=1`, switch and auto disabled, hasPkLine disabled.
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
