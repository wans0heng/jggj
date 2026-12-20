# 2026-12-17 Quest finish message IDs and SceneManager send path

Source assembly: `netmod-analysis/unity-analysis/exports/a9902510919229aa1a20578c3c96d037_ILProject`.

## 1. Confirmed message IDs from getter IL

The generated message classes' `get_MessageID` methods return integer constants:

| Message | MethodDef RID | IL constant | Decimal |
|---|---:|---:|---:|
| `GOEGame.Message.CSFinishQuestGoal` | 70550 | `0x0000EF12` | 61202 |
| `GOEGame.Message.SCUpdateQuestGoal` | 70217 | `0x00002680` | 9856 |

These values are decoded from the method bodies, not inferred from message names.

## 2. CSFinishQuestGoal data members

TypeDef RID 8607, namespace `GOEGame.Message`.

The generated accessors establish these properties:
- `QuestSn`
- `GoalSn`
- `ObjectId`
- `Progress`

The corresponding backing fields in the Field table are:
- `hasQuestSn`, `questSn_`
- `hasGoalSn`, `goalSn_`
- `hasObjectId`, `objectId_`
- `hasProgress`, `progress_`

`WriteTo` (MethodDef RID 70564) serializes these four optional properties. The complete field-number/wire-type mapping has not yet been decoded here; do not treat property order as protobuf field tags.

## 3. SCUpdateQuestGoal shape

TypeDef RID 8582, namespace `GOEGame.Message`.
- Message ID: 9856.
- It exposes a `GoalList` property.
- The element type is `DQuestGoalUpdate` (TypeDef RID 8581).
- `DQuestGoalUpdate` exposes `QuestSn` and `GoalList`.

This gives a concrete client-facing quest-progress update message family, distinct from the HostingServer-to-upstream `CSFinishQuestGoal` completion request.

## 4. SceneManager.SendMsgToServer behavior

MethodDef RID 1717, RVA `0x25240`, IL body size 118 bytes.

Directly resolved calls show that the method:
- checks `SceneManager.Service` and service/network status;
- checks HostingServer state and initialization state;
- obtains the service and constructs queued task objects;
- calls `AddAfterEnterTask` or `AddTask` depending on the branch.

Therefore the completion message is handed into the scene service's task queue, with conditional scheduling based on current server/scene state. This method does not itself reveal the final remote receiver or prove persistence.

## 5. HostingServer receiver boundary

The previously recovered `QuestMsgHandler.OnSCHostingServerSyncQuestGoal` (MethodDef RID 433) reads:
- `msg.Goal.QuestSn`
- `msg.Goal.GoalSn`
- `msg.Goal.Underway`

It resolves the scene role, obtains that role's `ModQuest`, and calls `SyncQuestGoal(questSn, goalSn, underway)`.

This is the HostingServer-side active-goal registration synchronization path. It is not the receiver for the client-facing `SCUpdateQuestGoal` update and does not establish the upstream receiver of `CSFinishQuestGoal`.

## 6. Still unresolved

- Exact protobuf field numbers and wire types for CSFinishQuestGoal and SCUpdateQuestGoal.
- The upstream handler/validation for message ID 61202.
- The actual producer of SCUpdateQuestGoal and the progress payload semantics.
- Durable quest progress storage implementation.
- Concrete listener for goalType=2 and kill-count accumulation.

No Android test-server source or APK was changed.
