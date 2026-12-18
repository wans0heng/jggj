# Current APK TCP message dispatch: confirmed static evidence

Date: 2026-12-18  
Branch: `server-0.5.17-protocol-repair`

## Scope and caveat

This note records what is directly visible in the currently committed ARM64 disassembly. The current disassembly file predates the latest wider-window workflow change, so both `MsgParser.Parse` and `TcpClient.InitAllMsgType` are truncated before their function epilogues. Do not infer their full behavior from these partial windows.

## Receive path: direct call chain

- `GOEGame.TcpClient$$DealMessage` is at RVA `0xFAC978`.
- Its receive loop calls the substantive `GOEGame.Message.MsgParser$$Parse` body at `0x12BF144` (BL at `0xFACA84`).
- At that call site, the first argument is the extracted message ID (loaded from the receive-loop temporary), the second is the coded input stream, and the third is null.
- The parser signature from IL2CPP metadata is `MessageBase* Parse(int msgid, ICodedInputStream ci)`.
- The method metadata entry at `0x12BF13C` is only a two-instruction zero-return stub. The substantive body starts at `0x12BF144`. Treating the stub as the whole parser would be incorrect.

## Parser body: what the current partial window proves

- The body preserves the incoming message ID in a callee-saved register and the coded input stream separately.
- It accesses a global/static object and follows object fields before calling an internal helper with the incoming message ID and an output temporary.
- It checks the helper result and output object, then checks a field at offset `+0x18` before continuing.
- The currently committed disassembly ends around `0x12BF2B8`, before the decisive dispatch/instantiation and function return path. The exact message-ID-to-class mapping is therefore not yet established.

## Registration function: what the current partial window proves

- `GOEGame.TcpClient$$InitAllMsgType` is at RVA `0xFAAA9C`, with metadata signature accepting:
  - a `FieldInfo[]`,
  - a list of ignored output type names,
  - the TcpClient instance.
- The function loops over the supplied FieldInfo array.
- It invokes metadata/vtable function pointers indirectly (`blr x9`) to inspect reflected field/type information.
- It compares type metadata and invokes further indirect helpers; a later indirect call uses a function pointer loaded from a runtime type/vtable structure.
- It writes through the TcpClient object's fields, including a registry-like member at offset `+0x10`.
- The current committed window ends around `0xFAAC18`, before the complete function exit. The actual FieldInfo[] producer/caller remains unknown.

## Send path cross-check

- `GOEGame.TcpClient$$PushPackage` at `0xFAED1C` receives an explicit integer message ID and message object.
- `GOEGame.TcpClient$$WriteBuffer` at `0xFACE18` accepts an `IMessage` and reaches an indirect interface/vtable call for message serialization.
- Together these signatures support a runtime message registry/dispatch design, but do not reveal the concrete current-Apk message IDs by themselves.

## Next analysis steps

1. Consume the widened disassembly produced by workflow commit `bee4b446`; inspect the complete `MsgParser.Parse` body through its return.
2. Inspect the complete `InitAllMsgType` loop and identify the exact registry key/value layout.
3. Search all native callsites and metadata references for the `InitAllMsgType` method pointer; account for virtual, delegate, reflection, and function-pointer dispatch rather than relying only on direct BL xrefs.
4. Trace the source of the FieldInfo array passed to registration.
5. Check whether message types are supplied by runtime-loaded bundles/hot-update assemblies before treating the absent concrete message classes in the main IL2CPP dump as absent from the running game.

## Current conclusion

The receive path demonstrably routes framed messages into a message-ID-based parser, and the client has a reflection-driven registration routine. The exact message registry contents, concrete message IDs, and concrete login/character message schemas are still unproven from the current APK evidence. Legacy C# protocol IDs remain candidates only.
