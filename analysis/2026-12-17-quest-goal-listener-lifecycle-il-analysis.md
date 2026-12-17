# 2026-12-17 Quest goal listener lifecycle IL analysis

Source assembly: `netmod-analysis/unity-analysis/exports/a9902510919229aa1a20578c3c96d037_ILProject`

This report records direct method-body evidence recovered from CLI metadata and IL. MethodDef RID values are metadata row identifiers, not network message IDs.

## Confirmed fields in HostingServer.ModQuest

Field table lookup confirms:
- Field RID 908: `GoalManager`
- Field RID 909: `GoalMap`

## ModQuest.OnQuestGoalEvent (MethodDef RID 1226)

RVA `0x1CE70`, IL body size 43 bytes.

The method:
1. Loads `GoalManager`.
2. Calls a delegate-like `FireEvent` member on a TypeSpec receiver, passing the event arguments.
3. Its exception path obtains a static `Quest` member, constructs/logs an exception using the string at user-string token `0x7000A7DE`, then rethrows.

The exact delegate generic signature and the semantic meaning of each forwarded argument are not resolved in this pass. The IL does establish that ModQuest forwards the event into GoalManager rather than incrementing a progress field directly in this method.

## ModQuest.Register (MethodDef RID 1228)

RVA `0x1CEE4`, IL body size 139 bytes.

Directly decoded behavior:
1. Looks up `GoalMap[questSn]`.
2. If absent, creates a nested map and stores it under the quest key.
3. Checks whether the nested map already contains the requested `goalSn`; if so, exits without creating a duplicate listener.
4. Loads the goal configuration through `GOEGame.ConfQuestGoal.Get(goalSn)`.
5. Reads the configuration's `goalType` field (Field RID 12664).
6. Resolves an `EQuestSceneGoalType` using `EQuestSceneGoalType.Get(goalType)`.
7. Obtains the module's `SceneRole`.
8. Calls `EQuestSceneGoalType.CreateListener(sceneRole, questSn, confQuestGoal)`.
9. If a listener is returned, stores it under `GoalMap[questSn][goalSn]`, then calls `SceneQuestGoalBase.Register(GoalManager)` and `Start()`.

This directly proves that goal tracking is represented by per-quest/per-goal listener objects selected from the configured goal type.

## ModQuest.UnRegister (MethodDef RID 1229)

RVA `0x1CF7C`, IL body size 104 bytes.

Directly decoded behavior:
1. Looks up the quest map by `questSn`; returns if absent.
2. Looks up the listener by `goalSn`; returns if absent.
3. Removes the goal entry.
4. Calls `SceneQuestGoalBase.Unregister(GoalManager)`.
5. Calls `Cancel()` on the listener.
6. If the nested goal map is now empty, removes the quest entry from `GoalMap`.

This is listener lifecycle management. The decoded method does not itself write persistent quest progress.

## QuestManager.EventHandlerForRole (MethodDef RID 1248)

RVA `0x1D440`, IL body size 63 bytes.

Directly decoded behavior:
- Calls `UnitObject.GetOwnerOrSelf()` on the supplied unit and casts the result to `HostingServer.SceneRole`.
- Checks that a role exists.
- Checks that the supplied creature has a non-null `SpawnMethodConf`.
- If present, passes the event callback, resolved role, and `SpawnMethodConf.groupId` to the supplied delegate.

Together with the earlier recovered QuestManager.FireEvent method, this establishes role-owner resolution and monster spawn-group filtering before the per-role ModQuest event path. It does not reveal the delegate's full signature or prove how every event type uses the group ID.

## QuestManager.EventHandlerForAll (MethodDef RID 1249)

RVA `0x1D48C`, IL body size 99 bytes.

The method obtains the creature's `SpawnMethodConf`, then iterates the scene's `HumanObjects` collection and invokes the supplied callback for each human role with the spawn group ID. The exact callback implementation is supplied by the caller; this method itself is an all-human dispatch path.

## Additional listener-related methods located

- `EQuestSceneGoalType..cctor` RID 1192, RVA `0x1C314`, body size 226 bytes. It initializes a series of static type instances with numeric values. The numeric values are visible in IL, but the complete enum-to-listener mapping has not yet been decoded.
- `EQuestSceneGoalType.Check` RID 1194, RVA `0x1C428`, body size 503 bytes. Large validation/dispatch method; not fully decoded in this report.
- `EQuestSceneGoalType.CreateListener` RID 1195, RVA `0x1C63C`, body size 106 bytes. Contains a switch-like dispatch to three listener constructors and a null/default branch. Constructor names and exact case mapping remain to be resolved.
- `SceneQuestGoalBase.OnEvent` RID 1206, RVA `0x1C810`, body size 33 bytes.
- `SceneQuestGoalBase.OnEvent` RID 1207, RVA `0x1C840`, body size 7 bytes.
- `SceneQuestGoalBase.SyncQuestGoalToServer` RID 1210, RVA `0x1C91A`, body size 44 bytes. This method constructs/calls further objects, but the full message type and persistence meaning are not yet resolved.

## Implications and limits

Confirmed:
- Quest goals are represented by listener instances indexed by quest and goal.
- Goal listener type selection depends on `ConfQuestGoal.goalType`.
- Listener registration and cancellation are explicit lifecycle operations.
- Role-scoped event dispatch can filter monster events using `SpawnMethodConf.groupId`.
- ModQuest.OnQuestGoalEvent forwards events into GoalManager.

Not confirmed:
- Exact kill-count accumulation logic and threshold comparison.
- Exact mapping from goalType numeric values to listener classes.
- Whether SyncQuestGoalToServer sends a client-facing message, a hosting-server message, or another internal message without decoding its tokens/signatures.
- Whether quest progress is persisted to durable storage.
- Client request IDs, protobuf field tags, and response semantics.

No Android test-server source or APK was changed.
