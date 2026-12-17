# 2026-12-17 Client quest-progress callback string cross-references

## Source inspected

Hot-update assembly:
`netmod-analysis/unity-analysis/exports/a9902510919229aa1a20578c3c96d037_ILProject`

The assembly's UTF-8 string heap contains the following exact strings (file offsets from `strings -a -t x`):

| String | File offset |
|---|---:|
| `DQuestGoalUpdate` | `0xA95A28` |
| `OnSCUpdateQuestGoal` | `0xAADB6A` |
| `CSFinishQuestGoal` | `0xAADB8C` |
| `CSAcceptQuestChain` | `0xAC4D9F` |
| `CSAcceptQuest` | `0xB0B0C8` |

The message type inventory independently lists:
- `GOEGame.Message.DQuestGoalUpdate`
- `GOEGame.Message.SCUpdateQuestGoal`
- `GOEGame.Message.CSFinishQuestGoal`
- `GOEGame.Message.CSAcceptQuestChain`
- `GOEGame.Message.CSAcceptQuest`

## What this adds

The string `OnSCUpdateQuestGoal` is a client callback-name clue associated by name with the `SCUpdateQuestGoal` message type. `DQuestGoalUpdate` is a separate quest-goal update data type candidate. The client also contains named request message types for accepting a quest and accepting a quest chain.

This is stronger than type-name inventory alone, but it is still string-heap evidence. These file offsets are not MethodDef tokens, message IDs, protobuf field numbers, or proof of the callback's declaring type.

## What remains unproven

The current exports do not yet provide:
- the `OnSCUpdateQuestGoal` method body;
- the callback's declaring type and registration site;
- numeric message IDs for `SCUpdateQuestGoal`, `CSAcceptQuest`, `CSAcceptQuestChain`, or `CSFinishQuestGoal`;
- `DQuestGoalUpdate` member layout and protobuf tags;
- the exact client UI/state mutation or persistence format.

The quest event source still only proves that the server-side event caller invokes `QuestManager.FireEvent` with event enum values and a monster group ID. It does not expose the manager implementation.

## Next extraction target

Map these strings through the CLI metadata tables to concrete TypeDef, MethodDef, Property, and accessor rows. Then recover `OnSCUpdateQuestGoal` IL and the message registration path. Do not invent progress payload fields or numeric message IDs from the string offsets.

No Android server code or APK was changed.
