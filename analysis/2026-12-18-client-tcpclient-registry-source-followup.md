# Client protocol registration follow-up: TcpClient static initializer and registry loop

Date: 2026-12-18
Repository: `wans0heng/jggj`
Branch: `server-0.5.17-protocol-repair`

## Scope

Reviewed the committed IL2CPP extraction outputs:

- `analysis/client-protocol-message-schemas.txt`
- `analysis/client-login-server-flow-disassembly.txt`
- `analysis/client-login-role-symbols.txt`

This is static analysis of the original ARM64 client. It is not a device login test.

## Confirmed observations

### 1. The actual game wrapper is distinct from System.Net.Sockets.TcpClient

The extracted method index contains the game-owned type `GOEGame.TcpClient`, including:

- `.cctor`: RVA `0xfaedbc`
- `InitAllMsgType(FieldInfo[], List<string>)`: RVA `0xfaaa9c`
- `DealMessage()`: RVA `0xfac978`
- `Send(GOEGame.Message.MessageBase)`: RVA `0xfad044`
- `PushPackage(int msgid, object msg)`: RVA `0xfaed1c`

These are distinct from the framework's `System.Net.Sockets.TcpClient`. Earlier type-name ambiguity must not be used to attribute framework fields to the game wrapper.

### 2. TcpClient static initializer does not reveal the message registry source

The body at RVA `0xfaedbc` is short. It performs class-initialization checks and writes a byte flag through a static object reference. The visible body does not construct a `FieldInfo[]`, enumerate message classes, or call `InitAllMsgType`.

Therefore the static initializer alone does not identify the registry input. It remains possible that a normal instance initialization, network-module setup, or another registration owner supplies the array.

### 3. InitAllMsgType is a reflection-driven registry routine

At RVA `0xfaaa9c`, the method receives:

- `x0`: `GOEGame.TcpClient` instance
- `x1`: `FieldInfo[] fields`
- `x2`: `List<string> ignoreOutputType`

The ARM64 body:

- Reads the array length and loops over its elements.
- Loads each FieldInfo element and makes indirect virtual calls through its vtable (including `blr x9` at `0xfaab88` and `0xfaabf8`).
- Uses field/type-derived values and a list/dictionary-like object held by the TcpClient instance.
- Calls further helper routines to test/insert entries and optionally record message types.

This supports the prior conclusion that registration is reflection-based. It does not expose the actual field names or the concrete `FieldInfo[]` contents, because the caller/array-construction path has not yet been located.

### 4. Send path explicitly carries a message ID separately

The method signature for `PushPackage` is `PushPackage(int msgid, object msg)`. In its body, the integer argument arrives in `w1`, the message object in `x2`, and both are forwarded to a helper. This confirms that the package layer accepts a message ID independently of the serialized object.

The `Send(MessageBase)` body uses the message object's virtual dispatch and then enters the framing/write path. This does not yet prove the source of the numeric ID: it may be obtained from a concrete override, a registry lookup, or another helper. Do not assign protocol IDs based only on this signature.

### 5. Type identity caution remains important

The extraction includes several unrelated types with similar names:

- `Mono.Security.Protocol.Ntlm.MessageBase` (TypeDefIndex 10754), unrelated to game messages.
- `Google.ProtocolBuffers.IMessageBase` (TypeDefIndex 8335), a library abstraction whose virtual `MessageID` getter is not itself proof of the game registry's message classes.
- `GOEGame.Message.MessageBase`, the game-owned type used by `GOEGame.TcpClient.Send`.

The GOEGame type's method index exists, but this review did not recover a complete reliable class declaration or a set of concrete game message subclasses with IDs. The short/stub getter previously observed must not be generalized to every concrete message type.

## Still unresolved

1. Which class or method creates and passes the `FieldInfo[]` to `InitAllMsgType`.
2. The exact field names, concrete message classes, and numeric message IDs in that array.
3. Whether message IDs come from virtual overrides, static constants, or a separate map.
4. The precise parser registration/map path behind `MsgParser.Parse`; the method-pointer/thunk discrepancy noted in earlier reports is still open.
5. The exact login, character query/create/login request and response messages.
6. Runtime call order and real-device compatibility.

## Next analysis target

Trace all managed call sites and metadata references to `GOEGame.TcpClient.InitAllMsgType`, including indirect/delegate/reflection call paths; recover the actual `FieldInfo[]` construction and its declaring type. In parallel, enumerate concrete subclasses of `GOEGame.Message.MessageBase` using class metadata and vtable/slot relationships rather than name-only text matching. Only after that should message IDs and server handlers be changed.

## Status

- Static extraction evidence reviewed: yes.
- Registry routine semantics partially confirmed: yes.
- Concrete registry contents recovered: no.
- Server implementation changed: no.
- Real Android login/character/game-entry test: no.
