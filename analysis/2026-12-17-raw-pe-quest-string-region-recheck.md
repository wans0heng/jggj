# 2026-12-17 Raw PE string-region recheck: quest callback and request names

## Input

Raw PE32 Mono/.NET assembly:
`netmod-analysis/unity-analysis/exports/a9902510919229aa1a20578c3c96d037_ILProject`

The offsets below were rechecked by byte-searching the original PE file. They are file offsets to NUL-terminated UTF-8/ASCII string data, not MethodDef tokens, RVAs, protobuf field numbers, or network message IDs.

## Confirmed byte neighborhoods

### Goal update callback region

At file offset `0xAADB6A`, the raw byte sequence contains:

```text
OnSCHostingServerSyncQuestGoal
DSceneQuestGoal
OnSCUpdateQuestGoal
ConfQuestGoal
CSFinishQuestGoal
DoFinishQuestGoal
questGoal
nextGoal
m_txtGoal
get_NowGoal
set_NowGoal
isShowGoal
```

Exact offsets verified:
- `OnSCUpdateQuestGoal`: `0xAADB6A`
- `ConfQuestGoal`: `0xAADB7E`
- `CSFinishQuestGoal`: `0xAADB8C`
- `DoFinishQuestGoal`: `0xAADB9E`

### Quest-chain acceptance region

At file offset `0xAC4D9F`, the raw byte sequence contains:

```text
SendGiveUpQuestChain
GetQuestChain
CSAcceptQuestChain
SendAcceptQuestChain
CSQueryQuestChain
PerDayChain
```

Exact offsets verified:
- `CSAcceptQuestChain`: `0xAC4D9F`
- `SendAcceptQuestChain`: `0xAC4DB2`
- `CSQueryQuestChain`: follows the send method name in the same string region.

### Ordinary quest acceptance region

At file offset `0xB0B0C8`, the raw byte sequence contains:

```text
CSAcceptQuest
startQuest
get_TaskUIOnShowQuest
set_TaskUIOnShowQuest
showQuest
keyQuest
```

Exact offset verified:
- `CSAcceptQuest`: `0xB0B0C8`

### Quest goal update data type

At file offset `0xA95A28`, the raw byte sequence contains `DQuestGoalUpdate`, among nearby unrelated update-handler names. This is a separate string occurrence from the callback region above.

## What is and is not established

Established:
- The raw assembly contains the exact callback/request-related strings at the offsets above.
- The callback and quest-goal completion names share a contiguous string region.
- The quest-chain acceptance name and a correspondingly named send-method string share a contiguous string region.
- The ordinary quest acceptance name occurs near a `startQuest` string.

Not established:
- String adjacency does not prove methods call one another or share a declaring type.
- These offsets do not identify metadata rows, method bodies, message IDs, protobuf field tags, or wire types.
- `OnSCUpdateQuestGoal` has not yet been recovered as IL.
- `SendAcceptQuestChain` has not yet been recovered as IL.
- The ordinary `CSAcceptQuest` send path is not yet confirmed.

## Tooling constraint

At the time of this recheck, `monodis`, `ildasm`, `ilspycmd`, `dotnet`, and `mono` were not available on PATH, and Python modules `dnfile`, `dncil`, `pefile`, and `lief` were not installed. No claim is made that metadata or method bodies were decoded in this pass.

No Android server source or APK was changed.
