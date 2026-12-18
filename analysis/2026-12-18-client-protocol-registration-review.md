# 2026-12-18 client protocol extraction review

## Run status
- Run 50310655314 completed successfully.
- Its metadata dump, protocol search, registration/TCP disassembly, caller scan, TCP helper index/disassembly, and login/server-selection trace steps all completed successfully.
- The hierarchy report is still absent from the branch after this run; this was the staging omission addressed by commit fc0c4ffdf0e03d0791f89ca2700784af292beaa2.
- Follow-up run 50311154711 is in progress and currently downloading the original APK. Its corrected staging step has not run yet.

## Confirmed observations from current APK static analysis
1. `GOEGame.TcpClient.InitAllMsgType` at RVA `0xfaaa9c` takes a `System.Reflection.FieldInfo[]` plus an ignore-output-type list. Its ARM64 body iterates the supplied fields, invokes reflection/virtual methods on each FieldInfo, obtains field values and type information, checks the values, and writes accepted entries into a registry-like object associated with the TcpClient instance. The actual caller and the source of this FieldInfo array remain unresolved.
2. The native scan found zero immediate direct BL references to `InitAllMsgType`, `MessageBase.get_MessageID`, `MsgParser.Parse`, and the protobuf `IMessageBase.get_MessageID`. This only rules out the scanned immediate direct-branch patterns; it does not rule out indirect calls, virtual dispatch, delegates, reflection, metadata registration, or method-pointer-table dispatch.
3. `GOEGame.Message.MessageBase.get_MessageID` at RVA `0x10d6b0c` is a two-instruction zero-return stub. This is not proof that every concrete message ID is zero; a concrete implementation, another mapping layer, or runtime-registered value may be involved.
4. `GOEGame.Message.MsgParser.Parse` begins with a tiny zero-return stub at RVA `0x12bf13c`; a substantial implementation begins immediately at `0x12bf144`. The stub alone must not be treated as the whole parser.
5. Existing current-APK symbol/schema searches do not find the legacy names `SCCharacterQuery`, `SCCharacterLogin`, and `SCInitRoleDetailData` in the dumped metadata. Callback/event names are not evidence of protobuf wire-message types.
6. The TCP send path includes `PushPackage(msgid, object)` at RVA `0xfaed1c`, which forwards the supplied message ID and object to a downstream helper. Existing framing analysis supports the already documented 8-byte header; this review does not propose changing it.
7. Current server-selection methods are present in `ServerDataMgr`: `ParseServerConfig`, `ParseRecommendConfig`, `ParseMyServerConfig`, `parseServerData`, `parseServerJson`, `SetSelectServerData`, and `SetSelectServerJson`. Exact JSON field mapping still needs method-level verification.

## Evidence boundaries
- The older C# source's message IDs and schemas remain legacy candidates, not confirmed current-APK protocol.
- Static metadata/disassembly does not prove which optional bundles or assemblies are loaded at runtime.
- No successful real-device login, server selection, character selection, or scene entry has been demonstrated.

## Next investigation
- Verify the corrected `analysis/client-message-hierarchy.txt` is committed by run 50311154711.
- Inspect its actual type declarations and determine whether `GOEGame.Message` has generated message classes or only framework/base types.
- Follow `InitAllMsgType` through reflection/virtual dispatch and identify the actual FieldInfo[] producer; inspect runtime payloads/bundles only with static extraction and string/type indexes.
- Trace the concrete `ServerData` field reads from `parseServerData` before modifying the HTTP gateway response shape.
- Do not change server protocol IDs or generate an APK until current-APK evidence supports the change.
