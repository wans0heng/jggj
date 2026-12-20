# 2026-12-17 Quest completion message and AttackMonsterGoal IL recheck

Source assembly: `netmod-analysis/unity-analysis/exports/a9902510919229aa1a20578c3c96d037_ILProject`.

## 1. SceneQuestGoalBase.SyncQuestGoalToServer

MethodDef RID 1210, RVA `0x1C91A`, body size 44 bytes.

Resolved call tokens from the IL:
- `0x060006A4` -> `HostingServer.SceneManager.Inst`
- `0x06011395` -> `GOEGame.Message.CSFinishQuestGoal..ctor`
- `0x060004B0` -> `SceneQuestGoalBase.get_QuestSn`
- `0x06011399` -> `CSFinishQuestGoal.set_QuestSn`
- `0x060004B1` -> `SceneQuestGoalBase.get_GoalSn`
- `0x0601139C` -> `CSFinishQuestGoal.set_GoalSn`
- `0x060006B5` -> `HostingServer.SceneManager.SendMsgToServer`

Directly established sequence:
1. Obtain `SceneManager.Inst`.
2. Construct `CSFinishQuestGoal`.
3. Set its QuestSn from the listener.
4. Set its GoalSn from the listener.
5. Call `SceneManager.SendMsgToServer`.

This is a HostingServer-to-upstream-server completion request path. It does not establish a direct client notification or identify the receiving server handler.

## 2. AttackMonsterGoal.OnEvent reinspection

Type: `HostingServer.AttackMonsterGoal`.
- Constructor: MethodDef RID 1190, RVA `0x1C296`, 26-byte body.
- OnEvent: MethodDef RID 1191, RVA `0x1C2B4`, 81-byte body.

Resolved calls/fields in OnEvent:
- `HostingServer.UnitObject.IsDead`
- `HostingServer.UnitObject.get_UnitModules`
- `HostingServer.UnitModules.GetModAttr`
- `HostingServer.ModAttr.GetHp`
- `HostingServer.ModAttr.GetHpMax`
- field `HostingServer.AttackMonsterGoal.HpPercent`

The method checks the unit's death state and reads current/max HP, comparing against the configured HpPercent. This is HP/death-state logic, not evidence of accumulating an ordinary kill count. Therefore this class must not be assumed to implement the `goalType=2 KILL_MONSTER` task without confirming the CreateListener switch mapping.

## 3. CreateListener token references

MethodDef RID 1195, RVA `0x1C63C`, 106-byte body.

Resolved references:
- Field `HostingServer.EQuestSceneGoalType.Type`
- `GOEGame.ConfQuestLetter.GetConfigByCondition`
- `HostingServer.SceneQuestGoalBase..ctor`
- `HostingServer.AttackMonsterGoal..ctor`
- `HostingServer.EscortCharacterGoal..ctor`

This proves CreateListener has construction branches involving the base goal listener, AttackMonsterGoal, and EscortCharacterGoal, plus a ConfQuestLetter lookup path. The exact switch-case-to-constructor mapping has not yet been established and remains a follow-up.

## 4. Corrected interpretation and remaining work

- `CSFinishQuestGoal` is confirmed as the completion request message constructed by the HostingServer goal base class and passed to `SceneManager.SendMsgToServer`.
- `AttackMonsterGoal` performs HP/death-state checks; do not describe it as the ordinary kill-count listener based on its class name.
- `goalType=2` was mapped to `KILL_MONSTER` in the EQuestSceneGoalType static initializer, but its exact CreateListener branch and concrete listener implementation still need resolution.
- The upstream receiver for `CSFinishQuestGoal`, its validation, and durable persistence remain unverified.
- No Android test-server source or APK was changed.
