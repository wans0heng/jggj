# Current APK message hierarchy extraction: run 50310462074 review

Date: 2026-12-18
Repository: `wans0heng/jggj`
Branch: `server-0.5.17-protocol-repair`

## Execution result

GitHub Actions run `50310462074` completed successfully. The following stages succeeded:
- Original APK download
- DEX decompilation
- IL2CPP metadata dump
- Message hierarchy / MessageID extraction step
- Protocol schema extraction
- Native method disassembly and caller scan
- TCP framing / protobuf helper indexing
- Login and server-selection flow trace
- Report commit steps

The full Unity runtime-bundle scan was skipped. Private analysis artifact upload is disabled in this workflow.

## Important report-publication defect found and fixed

The hierarchy step wrote `analysis-output/client-message-hierarchy.txt`, and its step completed successfully. The subsequent TCP-helper commit step copied that file into `analysis/client-message-hierarchy.txt`, but its `git add` list omitted the new file. Therefore the report was not included in the branch despite the step being green.

Workflow commit `fc0c4ffdf0e03d0791f89ca2700784af292beaa2` adds `analysis/client-message-hierarchy.txt` to the commit staging list. A new workflow run will regenerate and publish it. Do not treat the missing report as an empty message hierarchy.

## Current protocol conclusions (evidence-bounded)

1. The current IL2CPP dump contains a generated method symbol `GOEGame.Message.MessageBase$$get_MessageID` at RVA `0x10d6b0c`, and `GOEGame.Message.MsgParser$$Parse` at RVA `0x12bf13c`.
2. The current cross-reference report found zero direct ARM64 BL references to `InitAllMsgType`, `MessageBase.get_MessageID`, `MsgParser.Parse`, and the interface MessageID getter. This is only a direct-branch scan; it does not exclude indirect calls, virtual dispatch, delegates, reflection, metadata registration, or method-pointer tables.
3. `InitAllMsgType` accepts a `System.Reflection.FieldInfo[]` plus an ignore-output-type list. Its caller and the source of that array remain unconfirmed.
4. The existing protocol schema report does not identify `CSCharacterQuery`, `SCCharacterQuery`, `CSCharacterLogin`, `SCCharacterLogin`, or `SCInitRoleDetailData` in the current dump. `SCInitRoleBaseData` appears as an application callback/event name, which is not proof of a same-named wire message class.
5. The method index includes `TcpClient.Send(MessageBase)`, `WriteBuffer(IMessage)`, `PushPackage(int, object)`, `ReceivePayload`, and `DealMessage`. These confirm the transport pipeline's existence but do not by themselves establish concrete message IDs.
6. Legacy C# message IDs remain candidates only. No server protocol IDs or protobuf schemas should be changed on this evidence alone.

## Next analysis

- Publish and inspect `analysis/client-message-hierarchy.txt` from the rerun.
- Verify the exact `GOEGame.Message.MessageBase` declaration, its base type, and all derived types; distinguish it from unrelated framework `MessageBase` classes.
- Inspect IL2CPP metadata registration / generic method pointers / virtual method tables for the registry initializer and message parser dispatch.
- Trace the actual argument construction for `InitAllMsgType(FieldInfo[])`.
- Only map IDs after a concrete class override, parser registry entry, or equivalent runtime metadata evidence is found.

## Server impact

No server code, gateway response, message ID, protobuf schema, or APK was modified by this analysis. No real-device login, role selection, or game-entry test is claimed.
