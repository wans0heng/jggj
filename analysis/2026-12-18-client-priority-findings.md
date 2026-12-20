# Client priority analysis update — 2026-12-18

## Workflow verification

- Run 50304841261 completed successfully (older scan revision).
- Run 50306231950 completed successfully using commit `db2b627249895d08a62dbbb53e96d865cd59e6dc`.
- The corrected IL2CPP symbol normalization now produces 13 targeted method matches. This confirms the double-dollar matching fix is effective; it does not by itself prove gameplay protocol compatibility.

## High-value native findings

### Message registration

Current APK ARM64 IL2CPP method:
- `GOEGame.TcpClient$$InitAllMsgType`, RVA `0xfaaa9c`.
- Signature accepts a `FieldInfo[]` and an ignore-output-type list.
- Disassembly iterates the supplied FieldInfo array, performs indirect virtual calls (`blr x9`) while obtaining field/type information, checks a type relationship, then uses the resulting field index/value in a registry-like object at `this + 16`.
- This is direct evidence that message-type registration is reflection-driven and uses indirect dispatch. It explains why a direct-BL-only xref scan reports zero callers; zero direct BL references must not be interpreted as no caller.
- The exact source of the FieldInfo array and the registry's key/value semantics are not yet established.

### Receive and parse path

- `GOEGame.TcpClient$$DealMessage`, RVA `0xfac978`, is present and has a substantial function body.
- `GOEGame.Message.MsgParser$$Parse` is matched at RVA `0x12bf13c`; the first instructions at that address form a tiny zero-return stub, while a separate substantial body begins at `0x12bf144`. Do not treat the stub alone as the complete parser implementation.
- Continue tracing the indirect dispatch and data passed from DealMessage into the parser before assigning exact message-ID mappings.

### Send path

- `GOEGame.TcpClient$$PushPackage`, RVA `0xfaed1c`, takes an explicit integer message ID and an object, then forwards both into a helper before handing the result to the send/queue object.
- `GOEGame.TcpClient$$WriteBuffer`, RVA `0xface18`, serializes an IMessage and handles message metadata; this supports the already-established framed TCP transport model, but does not reveal the login message IDs by itself.

## Important compatibility warning

The current APK's IL2CPP dump search does not find named types `SCCharacterQuery`, `SCCharacterLogin`, or `SCInitRoleDetailData`. The current schema extraction also fails to identify these message classes. Those names and IDs in older uploaded C# server/source material therefore remain legacy protocol candidates, not verified current-APK definitions.

Do not modify the server's login/role message IDs based only on the older source. First establish which message classes are registered in this APK and how the registry maps IDs to concrete protobuf types.

## Faster execution plan

1. Stop expanding the broad Unity Bundle scan; it did not yield non-empty TextAsset payloads in the previous run.
2. Trace the input to `InitAllMsgType(FieldInfo[])`: find its caller or the metadata/static field initializer that constructs the FieldInfo array.
3. Recover registry insertion and lookup semantics, including the actual integer ID source.
4. Trace `DealMessage` through the parser and identify current login/role message classes from metadata, string literals, or runtime type names.
5. Only then compare with server handlers and make the smallest compatibility patch.
6. Validate each milestone with protocol-level tests; final proof still requires a real client login and entry into a scene.

## Current status

- Static method matching: verified working.
- Reflection-based registration mechanism: partially understood.
- Current APK login/role message IDs: not yet verified.
- Real client login, server selection, character login, and scene entry: not yet demonstrated.
