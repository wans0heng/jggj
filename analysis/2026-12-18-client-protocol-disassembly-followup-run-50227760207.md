# Client protocol analysis continuation — run 50227760207

Date: 2026-12-18

## Workflow result

GitHub Actions run 50227760207 completed with conclusion `success`. APK download, Android DEX/JADX analysis, IL2CPP metadata dump, protocol index extraction, and report commit all completed. The private-analysis upload step was skipped by workflow configuration.

The generated file `analysis/client-il2cpp-targeted-disassembly.txt` contains only:

- Targeted IL2CPP ARM64 disassembly
- Address values are taken directly from Il2CppDumper script.json.
- No exact target methods found in script.json.

Therefore the disassembly step's green status is not evidence that any native method was actually disassembled.

## Root cause and correction

The workflow's target-name strings used a single dollar separator, while the actual Il2CppDumper `Name` values use the double-dollar form, for example:

- `GOEGame.TcpClient$$InitAllMsgType`
- `GOEGame.Message.MsgParser$$Parse`
- `GOEGame.Message.MessageBase$$get_MessageID`
- `GOEGame.NetMod$$Connect`

The target names have been corrected in commit `cc372bdff1e3a8482196454e7fd6be8e4f0304f7`.

A second robustness fix was committed as `8a5d800013abd949381624efbab13692d29cc182`: the script now recursively walks the parsed JSON tree to collect method records instead of assuming that method records are stored in a top-level list. It also records the number of scanned method records and target matches in the output.

These fixes are committed to `server-0.5.17-protocol-repair`. A fresh workflow execution using this updated workflow definition is still required before the disassembly can be considered validated.

## New confirmed client-side protocol clues

The existing generated method index contains these exact method signatures:

- `GOEGame.TcpClient$$InitAllMsgType`: accepts a `System.Reflection.FieldInfo[]` and an ignore-output-type list.
- `GOEGame.Message.MsgParser$$Parse`: accepts a 32-bit message ID and protobuf `ICodedInputStream`, returning `MessageBase`.
- `GOEGame.Message.MessageBase$$get_MessageID`: returns a 32-bit message ID.
- `GOEGame.TcpClient$$LogPackageToConsole`: receives a message object and message ID.

This is useful evidence that the client initializes message types using reflection and dispatches decoded protobuf payloads by numeric message ID. It does not yet reveal the actual registration table, the IDs of the login/role messages, or their field schemas.

The focused index still has no exact entries for `GOEGame.Message.CSLogin`, `SCLogin`, `CSCharacterQuery`, `SCCharacterQuery`, `CSCharacterCreate`, `SCCharacterCreate`, or `CSAccountReconnect`. This is a limitation of the current indexed namespace/output, not proof that the client lacks those messages.

## Remaining verification

1. Run the updated workflow definition and inspect the actual disassembly output, not just the step conclusion.
2. If target matches are found but objdump emits no useful instructions, verify the Il2CppDumper address convention and ELF load mapping before interpreting offsets.
3. Trace the body of `InitAllMsgType` to identify the reflection source and the message class registration set.
4. Search all generated method/type metadata, not only the `GOEGame.Message` namespace, for message classes and role/login callbacks.
5. Do not copy legacy ILProject message IDs or field layouts into the current APK implementation until they are corroborated by this build or a captured client session.
