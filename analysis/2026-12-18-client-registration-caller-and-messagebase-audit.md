# Follow-up: TcpClient registration caller and MessageID inheritance audit

Date: 2026-12-18  
Repository: `wans0heng/jggj`  
Branch: `server-0.5.17-protocol-repair`

## New checks

Reviewed the current Run44 exported ARM64 disassembly and IL2CPP type declarations, focusing on the TCP client's static constructor, instance constructor, registration method, and message base declarations.

## Findings

### 1. The extracted TcpClient static constructor is not the message-registration initializer

The method index identifies `GOEGame.TcpClient$$.cctor` at RVA `0xfaedbc`. Its extracted body performs a small static initialization sequence and returns. It does not contain a call to `InitAllMsgType` (`0xfaaa9c`).

The current exported disassembly also contains no direct call-site instruction targeting `0xfaaa9c`. The instance constructor `GOEGame.TcpClient$$.ctor` is present in the file, but its currently extracted body is not enough to establish a call to the registration method.

Therefore the earlier description that registration is reflection-driven remains supported by the body of `InitAllMsgType`, but its caller and the source of the `FieldInfo[]` are still unknown. It would be incorrect to claim that TcpClient's static constructor initializes the registry.

### 2. Do not conflate similarly named message base classes

The type dump contains multiple same-named or similarly named abstractions:

- `GOEGame.Message.IMessageBase` (TypeDefIndex 8335) declares virtual `uint MessageID { get; }`.
- `GOEGame.Message.IMessage` (TypeDefIndex 10755) declares protobuf read/write/reset methods.
- `Mono.Security.Protocol.Ntlm.MessageBase` (TypeDefIndex 10754) declares a virtual `MessageID` and implements the interface shown in the adjacent metadata namespace boundary. This type's namespace and relationship must be verified before treating it as the game's concrete transport message base.
- Another `MessageBase` (TypeDefIndex 1724) is an unrelated NTLM protocol class with an integer `Type` field.

The method index contains a generated `GOEGame.Message.MessageBase$$get_MessageID` symbol, but the current full-type-declaration excerpt does not unambiguously establish its base-class declaration or concrete derived message classes. Thus no specific game request's numeric ID can be recovered from this evidence alone.

### 3. Message class inventory remains incomplete

The current `GOEGame.Message` method inventory is dominated by shared data structures such as `DExterior`, `DVector2`, `DVector3`, `DMonthCard`, and key/value types. It does not expose verified concrete login/role request-response pairs.

Names previously sought (`CSCharacterQuery`, `SCCharacterQuery`, `CSCharacterCreate`, `SCCharacterCreate`, `CSCharacterLogin`, `SCCharacterLogin`) remain unverified.

## Next required evidence

1. Obtain a complete method/caller cross-reference for RVA `0xfaaa9c` from the original `script.json` plus native code xrefs, rather than relying only on the selected-method disassembly excerpt.
2. Identify the class/static field whose value is the `FieldInfo[]` passed to `InitAllMsgType`.
3. Dump the exact `GOEGame.Message.MessageBase` declaration and all derived message types, including their `MessageID` overrides or constructor constants.
4. Correlate the concrete type registry with the parser's ID lookup table.

## Server impact

No server code, protocol IDs, protobuf schemas, gateway responses, or APK were changed. Do not substitute server-side candidate IDs for client-confirmed IDs. No real-device login, role selection, or game-entry test is claimed.
