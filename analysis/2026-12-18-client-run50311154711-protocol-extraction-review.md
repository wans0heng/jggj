# Current APK protocol extraction: Run 50311154711 review

Date: 2026-12-18
Repository: `wans0heng/jggj`
Branch: `server-0.5.17-protocol-repair`
Workflow run: `50311154711` (completed, success)

## Completed stages

The workflow completed successfully, including:
- Original APK download and DEX decompilation
- IL2CPP metadata dump
- Message hierarchy / MessageID override enumeration
- Login and role protocol schema extraction
- IL2CPP login/role symbol extraction
- Native disassembly of message registration and TCP methods
- Native caller scan for registration and MessageID methods
- TCP framing / protobuf helper indexing and disassembly
- Login and server-selection flow trace
- TCP helper and protocol report commits

The full runtime-bundle scan was skipped. Private analysis artifact upload was skipped/disabled.

## Message hierarchy result

`analysis/client-message-hierarchy.txt` reports 9,752 type declarations scanned and 20 selected message-related declarations.

The `GOEGame.Message` namespace declarations surfaced by this extraction include:
- Shared protobuf/data types: `DVector2`, `DVector3`, key/value structures, `DWearShowPriority`, `DExterior`, `DExteriorColor`, and `DMonthCard`
- `MessageBase` (abstract)
- `IMessage`
- `MsgDef` (static)
- `MsgParser` (static)

No concrete login, character-query, character-create, or character-login request/response classes were identified in this extracted list. In particular, the names `CSCharacterQuery`, `SCCharacterQuery`, `CSCharacterCreate`, `SCCharacterCreate`, `CSCharacterLogin`, `SCCharacterLogin`, and `SCInitRoleDetailData` remain unverified in this APK metadata output.

The report also contains similarly named framework classes (including NTLM MessageBase classes) and a `Google.ProtocolBuffers.IMessageBase` declaration. These must not be conflated with `GOEGame.Message.MessageBase`.

## Message ID and parser limitations

The cross-reference report `analysis/client-message-registration-xrefs.txt` found zero immediate direct BL references to:
- `TcpClient.InitAllMsgType` (RVA `0xfaaa9c`)
- `GOEGame.Message.MessageBase.get_MessageID` (RVA `0x10d6b0c`)
- `GOEGame.Message.MsgParser.Parse` (RVA `0x12bf13c`)
- `Google.ProtocolBuffers.IMessageBase.get_MessageID` (RVA `0x17e20d4`)

This is only a direct-branch scan. It does not rule out indirect calls, virtual dispatch, delegates, reflection, metadata registration, or method-pointer tables.

`InitAllMsgType` takes a `FieldInfo[]` and an ignore-output-type list, but this run still does not establish the caller or the producer of that array. The base MessageID getter and parser symbol also require body/dispatch verification; a stub or absent direct xref is not evidence that every message ID is zero or that no parser exists.

## Login and server-selection status

The run successfully generated and committed `analysis/client-login-server-flow-disassembly.txt` and `analysis/client-login-role-symbols.txt`. The flow file contains a 170,753-method index and selected login/network/server-data method symbols, including:
- `ServerDataMgr.parseServerData` RVA `0xe79670`
- `ServerDataMgr.parseServerJson` RVA `0xe79200`
- `ServerDataMgr.SetSelectServerData(JsonData)` RVA `0xe7a7cc`
- `ServerDataMgr.SetSelectServerJson` RVA `0xe7ab44`
- `NetMod.Connect` RVA `0x12ce18c`
- `TcpClient.Connect` RVA `0xfacc74`

The committed flow file is a method index, not a complete instruction-level extraction of the server JSON parser bodies. Therefore exact server-entry JSON keys and the complete login-to-selection call sequence are not newly proven by this run. Existing hypotheses about common keys such as server ID, name, IP, and port must remain provisional until those method bodies and their JSON key constants are recovered.

## Server impact and next steps

No server code, gateway response, message ID, protobuf schema, or APK was changed by this analysis. No real-device login, server selection, role selection, or game-entry success is claimed.

Next work should:
1. Recover full native bodies for `parseServerData`, `parseServerJson`, `SetSelectServerData`, and the caller chain, including LitJson indexer/string constants, to identify exact server JSON keys.
2. Resolve `InitAllMsgType(FieldInfo[])` argument construction and its caller through metadata, virtual method, delegate, and pointer-table analysis rather than direct BL scanning alone.
3. Inspect `MsgDef` static fields and `MsgParser.Parse` implementation/dispatch table to locate concrete message type registration and IDs.
4. Only then reconcile current APK message IDs and protobuf schemas with legacy C# candidates and decide whether server changes are justified.
