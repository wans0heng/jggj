# 2026-12-17 Quest goal type mapping and completion sync path

Source: original HostingServer ILProject assembly at `netmod-analysis/unity-analysis/exports/a9902510919229aa1a20578c3c96d037_ILProject`.

## 1. Exact goalType mapping for quest 260020

The static constructor of `HostingServer.EQuestSceneGoalType` is MethodDef RID 1192, RVA `0x1C314`. Its IL initializes static fields with numeric constructor arguments.

Field table names and corresponding constructor arguments:

| Static field | Numeric key | Secondary constructor argument |
|---|---:|---:|
| KILL_MONSTER | 2 | 1 |
| KILL_MONSTER_COLLECT | 3 | 0 |
| ATTACK_BOSS | 4 | 0 |
| ESCORT | 5 | 0 |
| GATHER | 6 | 0 |
| ENTER_AREA | 7 | 0 |
| ARRIVE_SITE | 8 | 0 |
| HUMAN_DEAD | 9 | 0 |
| PROTECT_MONSTER | 10 | 0 |
| TIME_OUT | 11 | 0 |
| SUBMIT_ITEM | 13 | 0 |
| SUBMIT_EQUIP | 14 | 0 |
| PLAY_BUBBLE | 15 | 0 |
| GET_ON_RIDE | 27 | 0 |
| ENUM_MAP | 28 | 0 |
| PLAY_LETTER | 35 | 0 |
| PLAY_VOICE_OVER | 45 | 0 |

The `conf_QuestGoal.sn=260020` record has `goalType=2`, so its listener type key maps to `KILL_MONSTER`. This is a direct match between the previously decoded configuration and the HostingServer static initializer. The meaning of the secondary constructor argument is not yet resolved.

## 2. CreateListener dispatch

`EQuestSceneGoalType.CreateListener`, MethodDef RID 1195, RVA `0x1C63C`, contains a switch-like dispatch. The decoded constructor calls include:
- `SceneQuestGoalBase`
- `AttackMonsterGoal`
- `EscortCharacterGoal`
- a null/default branch.

The full mapping from each switch case to constructor is not fully established in this pass because the switch target offsets and branch conditions require a more complete control-flow decoder. The static type-key mapping above is independently confirmed.

## 3. SceneQuestGoalBase.OnEvent and completion request

MethodDef RID 1206, `SceneQuestGoalBase.OnEvent`, RVA `0x1C810`, invokes the overload RID 1207 and compares its return value with zero. When that comparison indicates the completion path, it calls `SyncQuestGoalToServer` (RID 1210).

MethodDef RID 1207 is a seven-byte body that returns constant true. This appears to be a base/default implementation; derived goal classes may override the virtual event method, so this alone does not establish kill-count behavior.

## 4. SyncQuestGoalToServer message evidence

MethodDef RID 1210, RVA `0x1C91A`, constructs `GOEGame.Message.CSFinishQuestGoal`, sets:
- `QuestSn` from the listener's QuestSn
- `GoalSn` from the listener's GoalSn

It then calls `HostingServer.SceneManager.SendMsgToServer`.

This is strong evidence that the HostingServer goal-completion path emits a `CSFinishQuestGoal` message through the scene manager's server-send method. It is not evidence that the message is sent directly to the player client. The transport destination and receiver semantics require inspecting `SceneManager.SendMsgToServer` and the receiving server handler.

## 5. ModQuest initialization and restoration

`ModQuest.InitData`, RID 1212, clears `ServerInitGoalList`, then copies `DHostingSceneRole.GoalList` into it when the list is non-null.

`ModQuest.EnterWorld`, RID 1213, calls the base `HumanModule.EnterWorld`, iterates the saved `ServerInitGoalList`, and calls `SyncQuestGoal(questSn, goalSn, true)` for every `DSceneQuestGoal`. It then clears the initialization list.

This establishes that the module restores active goal registrations from `DHostingSceneRole.GoalList` when entering the world. It is a restoration of active goal listeners from the role data object; it does not by itself prove the underlying durable database/storage implementation.

## 6. Important unresolved questions

- `AttackMonsterGoal` event matching and kill-count accumulation are not yet decoded.
- The second constructor argument of `EQuestSceneGoalType` is not yet interpreted.
- `CSFinishQuestGoal` receiver and server-side validation are not yet inspected.
- The actual persistence layer that fills `DHostingSceneRole.GoalList` is not yet traced.
- Client-facing quest progress notifications and protobuf field tags remain unresolved.

No Android test-server code or APK was changed.
