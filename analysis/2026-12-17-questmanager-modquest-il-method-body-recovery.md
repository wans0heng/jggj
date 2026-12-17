# 2026-12-17 QuestManager and ModQuest method-body recovery

## Original assembly and parsing

Input:
`netmod-analysis/unity-analysis/exports/a9902510919229aa1a20578c3c96d037_ILProject`

Parsed the PE32 image, CLI metadata root, `#~`, `#Strings`, and `#Blob` streams. The TypeDef and MethodDef tables were read directly; method RVAs were mapped through the PE section table to method headers and IL bytes.

Relevant TypeDefs:
- TypeDef RID 213: `HostingServer.ModQuest`
- TypeDef RID 218: `HostingServer.QuestManager`

## Recovered method ownership and RVAs

| Type | MethodDef RID | Method | RVA | IL code size |
|---|---:|---|---:|---:|
| ModQuest | 1225 | FireEvent | 0x1CE5C | 17 |
| ModQuest | 1226 | OnQuestGoalEvent | 0x1CE70 | 43 |
| ModQuest | 1227 | SyncQuestGoal | 0x1CEB8 | 31 |
| ModQuest | 1228 | Register | 0x1CEE4 | 139 |
| ModQuest | 1229 | UnRegister | 0x1CF7C | 104 |
| ModQuest | 1230 | DoAction | 0x1CFF0 | 142 |
| QuestManager | 1247 | FireEvent | 0x1D427 | 23 |
| QuestManager | 1248 | EventHandlerForRole | 0x1D440 | 63 |
| QuestManager | 1249 | EventHandlerForAll | 0x1D48C | 99 |

## Directly decoded call relationships

### QuestManager.FireEvent

The 23-byte method body decodes to this call sequence:

```il
ldarg.0
ldarg.1
callvirt 0x06000505
callvirt 0x0600043B
ldarg.2
ldarg.3
ldarg.s 4
callvirt 0x060004C9
ret
```

The referenced MethodDef names resolve as:
- `0x06000505` -> `get_HumanModules`
- `0x0600043B` -> `GetModQuest`
- `0x060004C9` -> `ModQuest.FireEvent` (RID 1225)

This directly establishes the routing chain: `QuestManager.FireEvent` obtains the role's `HumanModules`, resolves that role's `ModQuest`, and forwards the event arguments to `ModQuest.FireEvent`. It is not a direct global counter update in this method.

### ModQuest.FireEvent

The 17-byte body decodes to:

```il
nop
ldarg.1
ldarg.2
ldfld 0x04000385
ldarg.3
ldarg.s 4
ldarg.s 5
call 0x060004CA
nop
ret
```

`0x060004CA` resolves to `ModQuest.OnQuestGoalEvent` (RID 1226). This establishes that the module-level event path forwards the event and its associated data into `OnQuestGoalEvent`.

### ModQuest.SyncQuestGoal

The 31-byte body has this control flow:

```il
nop
ldarg.2
stloc.0
ldloc.0
brfalse.s UNREGISTER
nop
ldarg.0
ldarg.1
ldarg.2
call 0x060004CC
br.s RETURN
UNREGISTER:
nop
ldarg.0
ldarg.1
ldarg.2
call 0x060004CD
nop
nop
ret
```

The method tokens resolve to:
- `0x060004CC` -> `ModQuest.Register` (RID 1228)
- `0x060004CD` -> `ModQuest.UnRegister` (RID 1229)

Therefore the boolean argument controls whether the method delegates to `Register` or `UnRegister`. In the already inspected HostingServer receiver, the call is `SyncQuestGoal(msg.Goal.QuestSn, msg.Goal.GoalSn, msg.Underway)`; this connects the incoming `Underway` flag to the Register/UnRegister branch. The precise state semantics inside those two methods still need decoding.

## What remains open

- Full IL interpretation of `OnQuestGoalEvent`, `Register`, `UnRegister`, and `EventHandlerForRole`.
- Exact method signatures and parameter types for these methods.
- Whether Register/UnRegister mutate only in-memory subscriptions or also persist quest state.
- The client-facing request IDs and protobuf field tags remain unknown.
- This does not yet establish a durable quest-progress save path.

No Android server source or APK was changed.
