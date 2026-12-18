# Client TCP connect and message parser review

## Evidence sources checked

- `analysis/client-il2cpp-network-helper-index.txt`
- `analysis/client-il2cpp-network-helper-disassembly.txt`
- `analysis/client-protocol-message-schemas.txt`

These are generated from the original Android client's ARM64 `libil2cpp.so` and Il2CppDumper `script.json`.

## Confirmed TCP connection API

The IL2CPP method index identifies:

- `GOEGame.NetMod.Connect(string ip, int port)` at RVA `0x12ce18c`
- `GOEGame.TcpClient.Connect(string ip, int port)` at RVA `0xfacc74`

The `NetMod.Connect` disassembly loads its TcpClient instance and tail-branches to `TcpClient.Connect`, forwarding the connection call. The `TcpClient.Connect` body stores the supplied IP string and port in the client object before beginning its socket connection logic.

This confirms the game TCP layer accepts an IP string and integer port from an upstream caller. It does **not** yet identify which server-list JSON fields or selected-server object properties supply those arguments. The source of the IP/port remains an open trace item.

## Confirmed receive/parser pipeline

The generated method index identifies:

- `TcpClient.DealMessage()` at RVA `0xfac978`
- `MsgParser.Parse(int msgid, ICodedInputStream ci)` at RVA `0x12bf13c`

The `DealMessage` disassembly extracts a message identifier from each received frame and calls `MsgParser.Parse` with the identifier and protobuf input stream. This corroborates the previously established separation between outer TCP framing and inner protobuf parsing.

The current `MsgParser.Parse` native body is a substantial registry/lookup path, but the present static output does not yet expose a trustworthy complete mapping of every numeric message ID to its concrete generated message type.

## Important caution about message names

The focused schema inventory currently reports only 18 types in the `GOEGame.Message` namespace, mostly shared data types and parser/base types. Exact names such as `CSCharacterQuery`, `SCCharacterQuery`, `CSCharacterCreate`, and `CSCharacterLogin` were not found.

Do not infer that the game has no character messages. The next pass must examine all script.json type names and the registry initialization logic, not just the `GOEGame.Message` namespace allowlist.

## Next analysis

1. Resolve the caller(s) of `NetMod.Connect` and identify the object/property values passed as IP and port.
2. Inspect `ServerDataMgr` selected-server getters and parse methods in the same native binary; correlate the data fields with the Connect call arguments.
3. Trace `TcpClient.InitAllMsgType` and `MsgParser.Parse` registry population to map numeric IDs to runtime message types.
4. Compare those confirmed IDs and schemas with the server's implemented character/login handlers.

No server implementation or protocol constants were changed in this review.
