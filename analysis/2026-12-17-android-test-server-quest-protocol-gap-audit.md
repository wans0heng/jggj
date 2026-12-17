# 2026-12-17 Android test server quest-protocol implementation gap audit

Branch: `server-0.5.2-client-test-gateway`

Files inspected:
- `android-test-server/app/src/main/java/net/zxgl/testserver/GameTcpProtocolServer.kt`
- `android-test-server/app/src/main/java/net/zxgl/testserver/ClientGatewayProtocol.kt`
- Existing HostingServer quest IL reports:
  - `analysis/2026-12-17-quest-finish-message-and-attackmonster-il-recheck.md`
  - `analysis/2026-12-17-quest-event-path-and-export-boundary.md`

## Direct findings in the current Android TCP test server

1. The TCP message dispatch currently handles login, character query/create/login, scene view, sub-line queries, a magic-info request, and a diagnostic patch test.
2. There is no dispatch case for `CSFinishQuestGoal` or the quest message families identified in the client type inventory (`CSQueryQuestList`, `CSAcceptQuest`, `CSSubmitQuest`, `CSFinishQuestGoal`).
3. Unknown message IDs fall through to a log entry: `暂未实现客户端消息 msgId=...`; no quest response is generated.
4. The current `GameDatabase` use visible from the TCP handler is account/role-oriented. The code shown does not connect quest progress to durable SQLite state.
5. The HTTP gateway's `/roleList` returns account role records only; it does not expose a quest state endpoint.

## Cross-check against the HostingServer IL evidence

The existing IL report establishes that:
- `SceneQuestGoalBase.SyncQuestGoalToServer` constructs `GOEGame.Message.CSFinishQuestGoal`, sets `QuestSn` and `GoalSn`, then calls `SceneManager.SendMsgToServer`.
- The HostingServer receiver path for `SCHostingServerSyncQuestGoal` invokes `ModQuest.SyncQuestGoal` to register/unregister active goal listeners.
- Monster kill events dispatch `KILL_MONSTER` with a spawn-group identifier to the per-role quest module.

These are HostingServer/upstream integration facts. They do not reveal the Android test server's missing client message IDs, protobuf tags, response payloads, or authoritative quest-completion receiver semantics.

## Safe implementation boundary

Do not add a speculative `CSFinishQuestGoal` handler to the Android TCP test server yet. Before implementing quest acceptance/progress/completion, recover and verify:
1. Client request message IDs and protobuf field tags/wire types.
2. The actual upstream receiver for `CSFinishQuestGoal` and its validation/idempotency behavior.
3. The client-facing quest-list/progress update messages and response order.
4. The durable role quest data shape and save/load path.

Once those are known, quest state should be role-scoped and committed transactionally in SQLite. A repeated completion request must not duplicate rewards or advance the same goal twice.

## Scope and confidence

This is a static source audit of the current Android test-server branch and a cross-check against existing IL reports. It is not a runtime client test. No Android server source or APK was modified.
