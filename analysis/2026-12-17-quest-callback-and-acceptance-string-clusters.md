# 2026-12-17 Quest callback and request string-cluster inspection

## Scope

Inspected the UTF-8 string heap in:
`netmod-analysis/unity-analysis/exports/a9902510919229aa1a20578c3c96d037_ILProject`

The following offsets are byte offsets in the PE file's string data, not metadata tokens or protocol numbers.

## Exact string clusters

### Quest-goal UI/callback cluster

Starting at file offset `0xAADB6A`, consecutive strings include:

- `OnSCUpdateQuestGoal` (`0xAADB6A`)
- `ConfQuestGoal` (`0xAADB7E`)
- `CSFinishQuestGoal` (`0xAADB8C`)
- `DoFinishQuestGoal` (`0xAADB9E`)
- `questGoal` (`0xAADBB0`)
- `nextGoal` (`0xAAD BBA`; exact offset `0xAAD BBA` without the space is `0xAAD BBA`)
- `m_txtGoal` (`0xAADBC3`)
- `get_NowGoal` (`0xAADB CD`; exact offset `0xAADBCD`)
- `set_NowGoal` (`0xAADB D9`; exact offset `0xAADBD9`)
- `isShowGoal` (`0xAADBE5`)

The same cluster is followed by team-goal methods:
`OnSCTeamListByGoal`, `OnCSTeamListByGoal`, and `SendCSSumbitWeeklyGoal`.

This local string ordering is consistent with a quest-goal/UI code region, but string-heap adjacency alone does not establish a declaring type or direct call relationship.

### Quest acceptance request cluster

At `0xAC4D9F`, consecutive strings include:
- `CSAcceptQuestChain`
- `SendAcceptQuestChain`
- `CSQueryQuestChain`
- `PerDayChain`

At `0xB0B0C8`, the next strings include:
- `CSAcceptQuest`
- `startQuest`
- `get_TaskUIOnShowQuest`
- `set_TaskUIOnShowQuest`
- `showQuest`
- `keyQuest`

These names show that the client assembly contains quest acceptance and quest-chain request-related symbols. They do not prove the exact request method body, message IDs, payload schema, or success/error handling.

## Cross-reference with type inventory

The existing type inventory lists:
- `GOEGame.Message.DQuestGoalUpdate`
- `GOEGame.Message.SCUpdateQuestGoal`
- `GOEGame.Message.CSFinishQuestGoal`
- `GOEGame.Message.CSAcceptQuestChain`
- `GOEGame.Message.CSAcceptQuest`

The exact string `OnSCUpdateQuestGoal` is a callback-name clue that aligns by naming with `SCUpdateQuestGoal`. It is not yet proven to be registered as that message's handler.

## Remaining work

To establish the actual protocol, still required:
1. Resolve the string references to metadata rows and identify declaring TypeDef/MethodDef.
2. Recover the method body for `OnSCUpdateQuestGoal` and the send methods for `CSAcceptQuest` / `CSAcceptQuestChain`.
3. Trace message registration to numeric message IDs.
4. Recover protobuf member names, field numbers, and wire types for `DQuestGoalUpdate` and the request messages.

No server implementation or APK was changed. Do not infer field tags or message IDs from these string offsets.
