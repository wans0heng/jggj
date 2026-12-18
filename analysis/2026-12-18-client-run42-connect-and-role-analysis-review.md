# Client login/server selection analysis — Run42 review

Date: 2026-12-18  
Source run: https://github.com/wans0heng/jggj/actions/runs/50297710437  
Branch: `server-0.5.17-protocol-repair`

## Verified findings

1. Run42 completed all analysis steps through protocol schema extraction, IL2CPP method indexing, TCP/protobuf disassembly, login/server-selection flow tracing, and committed its output. The workflow job concluded successfully.
2. `GOEGame.NetMod.Connect(string ip, int port)` at RVA `0x12ce18c` delegates to `GOEGame.TcpClient.Connect` at RVA `0xfacc74`.
3. In `TcpClient.Connect`, ARM64 instructions save the supplied IP string to object offset `+144` and port integer to `+152`, then continue into connection setup. This confirms the final TCP endpoint is passed as an IP/port pair. It does not identify which JSON keys populate those arguments.
4. `ServerDataMgr.parseServerData` at RVA `0xe79670` calls `parseServerJson` and compares a 32-bit integer at offset `+16` in two returned objects before update logic. The semantic name of that field and the endpoint fields are not yet established.
5. The latest Run42 schema output still has invalid one-character class-body extracts (`p` fragments) for several targeted declarations, including platform callbacks and TcpClient. Therefore it cannot be used as reliable field-layout evidence. The Run44 workflow patch fixes the remaining role-declaration extraction boundary and broadens Connect method matching.

## Important negative findings / limits

- Targeted scans did not locate exact declarations for `CSCharacterQuery`, `SCCharacterQuery`, `CSCharacterCreate`, `SCCharacterCreate`, `CSCharacterLogin`, `SCCharacterLogin`, or `DHuman` in the scanned dump/schema output. This is not proof that the runtime lacks role messages; reflection-based registration, alternate naming, generated types, or hot-update/resource code may be involved.
- The role/login UI class declaration section in Run42 is still malformed, so its `NO CLASS DECLARATION` / `p` outputs must not be interpreted as evidence that the UI types are absent.
- Run42's `client-login-role-symbols.txt` still contains broad false-positive class-name matches (e.g. generic .NET/Unity Character symbols); use focused method signatures and exact namespaces instead.
- No client-confirmed TCP role message IDs or field schemas were established in this run.
- No successful device login, character selection, or in-game entry was tested.

## Next analysis steps

1. Verify Run44's corrected class declarations and confirm the extracted class bodies contain actual fields/methods.
2. Extract `ServerData` and `MyServerData` declarations; map JSON property accesses in `parseServerJson` to fields, then trace the selected object to the call site of `NetMod.Connect(ip, port)`.
3. Inspect all callers of `NetMod.Connect` and the selected-server JSON parsing methods; identify IP/port keys only from direct dataflow evidence.
4. Identify the exact `FieldInfo[]` passed to `TcpClient.InitAllMsgType`, then enumerate reflected message types and IDs. Do not assume server-side IDs 30201/30203/30207 are confirmed by the client.
5. Keep gateway/TCP protocol behavior unchanged until response envelope, message IDs, and field schemas are supported by client evidence.

## Source files

- `analysis/client-login-server-flow-disassembly.txt`
- `analysis/client-protocol-message-schemas.txt`
- `analysis/client-login-role-symbols.txt`
- `analysis/client-login-role-stringliterals.txt`
