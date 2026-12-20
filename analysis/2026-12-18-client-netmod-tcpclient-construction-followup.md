# Client TCP construction and connection path follow-up

Date: 2026-12-18
Repository: `wans0heng/jggj`
Branch: `server-0.5.17-protocol-repair`

## Reviewed evidence

- `analysis/client-il2cpp-network-helper-index.txt`
- `analysis/client-il2cpp-network-helper-disassembly.txt`
- `analysis/client-login-server-flow-disassembly.txt`

The helper disassembly was generated from the original ARM64 `libil2cpp.so` using Il2CppDumper method RVAs. This is static evidence, not runtime tracing.

## New findings

### 1. NetMod owns and creates the game TCP wrapper

`GOEGame.NetMod` has a `_client` field at object offset `+24` in the extracted IL2CPP structure.

The constructor at RVA `0x12cd7a8` performs a direct call to `GOEGame.TcpClient..ctor` at RVA `0xfabac8`, then stores the returned object into `NetMod` offset `+24`. The `get_TcpClient` accessor at RVA `0x12cd8c0` simply loads that field.

This establishes the object ownership path:
`NetMod -> _client -> GOEGame.TcpClient`.

### 2. NetMod.Connect forwards the selected endpoint to TcpClient.Connect

`GOEGame.NetMod.Connect(string ip, int port)` at RVA `0x12ce18c` loads the `_client` field from offset `+24`. If non-null, it tail-branches to `GOEGame.TcpClient.Connect(string ip, int port)` at RVA `0xfacc74`.

This confirms that the endpoint selected upstream is passed through NetMod into the game TCP wrapper. It does not identify which JSON property names populate the IP and port; that remains a separate ServerDataMgr/ServerData question.

### 3. The visible NetMod constructor does not initialize the message registry

The recovered NetMod constructor creates and stores a TcpClient instance and initializes other NetMod fields. Its visible call path does not call `InitAllMsgType`.

The visible TcpClient static initializer reviewed previously also does not construct a FieldInfo array or call the registry routine.

This narrows the search: the registry setup, if used, is not demonstrated in these two constructor paths. It may be performed by a separate network/module initialization routine, reflection/delegate path, or the routine may be legacy/unused code. None of those possibilities is proven yet.

### 4. No concrete protocol message IDs recovered

The current helper index still contains only the game base message type and parser entry, not a verified list of concrete login/role message classes and IDs. The separate `PushPackage(int msgid, object msg)` path still indicates the numeric ID is supplied independently to the packaging helper, but its origin is unresolved.

## Consequences for server implementation

No server-side protocol change is justified by this evidence. Keep the current TCP framing and avoid inventing login/role message IDs or payload schemas.

## Next targets

1. Disassemble the full `GOEGame.TcpClient..ctor` body through the next method boundary and map its initialized fields.
2. Trace all references to the `GOEGame.TcpClient` instance and the call path that may invoke `InitAllMsgType`; account for indirect calls, delegates, reflection and metadata method pointers.
3. Inspect `GOEGame.NetMod` initialization and its callers to find when connection callbacks and registry initialization are wired.
4. Recover the `ServerData`/JSON parsing path to identify the endpoint IP and port keys.
5. Identify concrete subclasses/implementations of the game message base and map their message IDs from metadata/vtables or registry construction, not guessed names.

## Status

- NetMod-to-TcpClient ownership: confirmed statically.
- NetMod.Connect-to-TcpClient.Connect forwarding: confirmed statically.
- Registry initialization caller: unresolved.
- Endpoint JSON key names: unresolved.
- Concrete login/role protocol schemas and IDs: unresolved.
- Server code changed: no.
- APK rebuilt or device-tested: no.
