# Client message registration follow-up — Run 50300338666

## Execution
- Workflow: Analyze Original Android Client
- Run: 50300338666
- Result: success
- Workflow commit: 772237fdf8238656ee4138a29cf8950fa53cdcfb
- APK analysis method records scanned: 170,753
- Primary native input: ARM64 `libil2cpp.so` plus Il2CppDumper `script.json`

## Confirmed method addresses
- `GOEGame.TcpClient.InitAllMsgType`: RVA `0xfaaa9c`
- `GOEGame.Message.MessageBase.get_MessageID`: RVA `0x10d6b0c`
- `GOEGame.Message.MsgParser.Parse`: Il2CppDumper maps the method record to `0x12bf13c`; disassembly at `0x12bf13c` is a two-instruction zero-return stub, while a substantial adjacent body begins at `0x12bf144`. This split is unresolved and must not be silently treated as a confirmed method body address.

## What the native code establishes
1. `InitAllMsgType` is not an empty stub. Its body at `0xfaaa9c` iterates a supplied `FieldInfo[]` (array length read from the array object, loop index in `w24`, element address computed from the array base).
2. For each field it performs indirect virtual calls through loaded object vtables (for example `blr x9` at `0xfaab88` and `0xfaabf8`). It then uses the field value/type and a list/dictionary-like object passed in the third argument. This is consistent with reflection-driven message registration rather than a static sequence of direct calls to each generated message class.
3. The full-binary direct-call scan found zero direct `BL` instructions to the exact method entry `0xfaaa9c`. This does **not** establish that the method is unused: it may be invoked through a delegate, reflection, a function pointer, a method pointer table, or a different thunk/entry.
4. `MessageBase.get_MessageID` at `0x10d6b0c` is a two-instruction stub returning zero. This is not evidence that all concrete message IDs are zero; concrete generated message types may override the virtual property or use a separate mapping.
5. `MsgParser.Parse` is indexed at `0x12bf13c`, but its adjacent code at `0x12bf144` contains a large parsing implementation. The 8-byte discrepancy needs metadata/thunk/entry-point resolution before assigning the body to the method.

## Implications for server compatibility
- Do not invent or hardcode message IDs based on the base-class getter.
- The server-side TCP frame header remains independently confirmed as an 8-byte header (4-byte total frame length + 4-byte message ID); this investigation does not change that finding.
- The next useful target is the reflection input: identify the exact `FieldInfo[]` passed to `InitAllMsgType`, its static initializer/owner, and the concrete field values. Then enumerate concrete message types and their `MessageID` overrides or parser registration keys.
- Also resolve the `MsgParser.Parse` entry/body offset using IL2CPP method pointer metadata and surrounding call sites, not by assuming the adjacent body is the method.

## Important correction to the xref result
The report `client-message-registration-xrefs.txt` currently says zero direct BL references. It only tests direct immediate branch targets and does not resolve indirect calls, delegates, reflection, or method-pointer tables. Treat this as “no direct BL xref found”, not “no caller exists”.

## Artifacts
- `analysis/client-message-registration-xrefs.txt`
- `analysis/client-il2cpp-network-helper-disassembly.txt`
- `analysis/client-il2cpp-network-helper-index.txt`
- `analysis/client-login-server-flow-disassembly.txt`

## Scope / limitations
This is static APK analysis only. No real device login, server selection, character creation, or in-game entry was performed. No server protocol implementation or APK was modified in this run.

## Additional declaration-scope correction
The generic schema extraction section labelled `TYPE TcpClient` resolves to `System.Net.Sockets.TcpClient` (TypeDefIndex 3174), not `GOEGame.TcpClient`. Its fields (socket, stream, etc.) are framework socket fields and must not be attributed to the game's TCP wrapper. The game's `GOEGame.TcpClient` native method index is valid, but its managed field declaration/static initializer and the exact `FieldInfo[]` owner remain unresolved. Likewise, `GOEGame.Message.MessageBase` must be kept distinct from the unrelated `Mono.Security.Protocol.Ntlm.MessageBase` (TypeDefIndex 1724). The available dump confirms `Google.ProtocolBuffers.IMessageBase` (TypeDefIndex 8335) has a virtual `MessageID` property; this alone does not identify the concrete generated message classes or IDs.
