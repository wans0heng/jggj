# Current APK server selection and game TCP handoff: additional static findings

Date: 2026-12-18
Branch: `server-0.5.17-protocol-repair`
Source: `analysis/client-login-server-flow-disassembly.txt`, ARM64 IL2CPP disassembly.

## 1. Recommended server response is an array/list path

`GOEGame.ServerDataMgr$$ParseRecommendConfig` (RVA `0xE79BA8`) operates on the supplied `LitJson.JsonData`:

- It calls collection/count and indexed-element helpers on the JSON object.
- It obtains the number of entries and loops with an integer index.
- For each entry, it calls `ServerDataMgr.parseServerData` (RVA `0xE79670`).
- For each parsed server object, it obtains the manager's collection member at `this + 0x20` and calls a helper with the parsed server ID and server object.
- The loop increments the index and continues until the JSON collection count is exhausted.

This is direct evidence that the recommend-config parser expects an enumerable JSON collection of server entries, not a single bare ServerData object. It supports the gateway's `serverLists: [server]` response shape as a candidate, but does not alone prove the precise root JSON key or response envelope.

## 2. Login-selected server JSON is parsed as a server object

`GOEGame.ServerDataMgr$$SetSelectServerData(JsonData)` (RVA `0xE7A7CC`):

- Reads an integer from the supplied JSON object using LitJson indexed/key access.
- Uses that integer to look up an existing server entry with `GetServerData` (RVA `0xE795F4`).
- If needed, creates/initializes a ServerData object and stores the selected integer ID in its field at offset `+0x10`.
- Reads another JSON member and passes the JSON value through the same server-object parsing path.
- Writes the parsed object into selected-server state (manager member at offset `+0x78` is assigned in the visible body).

The dynamic string keys used by the LitJson indexers are loaded from native metadata/string literals; the current report does not yet decode those literals into their exact text. Therefore this proves the object flow, not the exact key names.

## 3. ServerData parsing field layout is consistent with the model

`ServerDataMgr.parseServerJson` (RVA `0xE79200`) performs repeated LitJson key/index reads and writes values into a newly created ServerData instance. Its body writes integer fields at offsets including `+0x10`, `+0x28`, `+0x40`, and `+0x2C`, and reference/string fields at offsets including `+0x18`, `+0x20`, `+0x32`/aligned storage and later members. Exact per-key mapping still requires decoding the referenced string literals and validating IL2CPP field layout. Use the authoritative ServerData field declaration rather than infer JSON key names from these offsets.

## 4. Selected server IP/port reaches the TCP socket layer

- `GOEGame.NetMod$$Connect` (RVA `0x12CE18C`) reads the TcpClient member at `this + 0x18` and tail-branches to `TcpClient.Connect(ip, port)` at `0xFACC74`.
- The lower TcpClient.Connect implementation stores the IP and port arguments in its own state and proceeds into socket connection setup.
- `GOEGame.NetMod$$Send` (RVA `0x12CE380`) is the game-level message send entry point and takes a `GOEGame.Message.MessageBase` object; the TcpClient layer's `PushPackage` accepts the explicit message ID and message object.

This confirms the boundary between server selection (which supplies the endpoint), NetMod's TCP connection wrapper, and the message send layer. It does not establish that the gateway currently returns the correct endpoint or that a live connection has succeeded.

## 5. Gateway implementation implications

- Keep the recommend-server response as a JSON collection containing server objects; do not replace it with a bare object.
- Preserve the selected-server response object path and all ServerData model fields.
- Do not guess exact JSON key names from C# field names; decode the LitJson string-literal references first.
- A successful HTTP server-list response is not proof of successful TCP login. The next validation boundary is endpoint handoff, TCP connect, first outbound login packet, and corresponding server response.

## Remaining work

1. Decode the string literal addresses referenced by `parseServerJson` and `SetSelectServerData` to establish exact JSON keys.
2. Trace callers of `SetSelectServerData(JsonData)` to identify the exact login response root/envelope.
3. Trace the UI/server selection caller into `NetMod.Connect` and then the first `NetMod.Send` call.
4. Establish concrete message registry entries and login/role message IDs before changing server protobuf handlers.
