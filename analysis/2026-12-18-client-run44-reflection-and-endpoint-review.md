# Run44 client analysis review

- Workflow run: 50298291084
- Run URL: https://github.com/wans0heng/jggj/actions/runs/50298291084
- Branch: `server-0.5.17-protocol-repair`
- Result: completed successfully; APK download, DEX decompilation, IL2CPP dump, schema extraction, symbol indexing, TCP disassembly, flow tracing, and report commit steps all succeeded. Private analysis upload was skipped.

## Verified findings

1. The corrected declaration extraction now produces full, multi-line class bodies for selected types. For example:
   - `WMOnePlugin.GetRoleInfoListCallback` TypeDefIndex 8105: callback field and `onGetUserRoleInfo(int code, string msg, AndroidJavaObject roleInfos)`.
   - `WMOnePlugin.LoginCallback` TypeDefIndex 8117: `onLoginSucceed(string userId, string token)`, failure and cancellation callbacks.
   - This confirms the previous one-character declaration extraction defect is repaired for these selected declarations.
2. These callbacks belong to the platform Android SDK. They do not establish the game's TCP role-list or character-login protocol.
3. The current targeted scan still does not find exact game message declarations named `CSCharacterQuery`, `SCCharacterQuery`, `CSCharacterCreate`, `SCCharacterCreate`, `CSCharacterLogin`, `SCCharacterLogin`, or `DHuman`. This is not proof that runtime role messages do not exist; alternate names, reflection, generated code, or separately loaded content remain possible.
4. The selected-type extraction does not yet provide `GOEGame.ServerData` / `ServerDataMgr` field declarations. The method index confirms their methods, but field names for the endpoint are still unknown.
5. ARM64 disassembly confirms `GOEGame.NetMod.Connect(ip, port)` forwards to `GOEGame.TcpClient.Connect(ip, port)`. In `TcpClient.Connect` (RVA `0xfacc74`), the IP argument is stored at object offset +144 and the port at +152 before socket setup. This confirms the final connection argument pair, not which server JSON keys populate it.
6. `ServerDataMgr.parseServerData` (RVA `0xe79670`) calls `parseServerJson` and compares a 32-bit value at offset +16 in two returned server objects. The meaning of that field is not established.
7. `TcpClient.InitAllMsgType` (RVA `0xfaaa9c`) accepts a `FieldInfo[]`, iterates the fields, obtains field values through reflection, and invokes further registration logic. This supports a reflection-based message registry; the current static name scan alone is insufficient to conclude the client has no role messages or to assign their IDs.
8. No evidence from this run confirms the server-side candidate IDs 30201/30203/30207 as the original client's role protocol IDs. Do not change server protocol IDs or schemas based on those candidates alone.

## Next investigation

- Trace the caller that obtains the selected `ServerData` and invokes `NetMod.Connect`; correlate object field offsets with `parseServerJson` JSON-key lookups.
- Trace the caller and input source of `InitAllMsgType`, enumerate the actual FieldInfo array and the reflected message IDs/types.
- Continue looking for client-side role flow through method references, string literals, reflection registration, and hot-update/resource code.
- Do not modify gateway response shapes or role protocol handlers until the client-side request/response evidence is established.

## Test status

This is static APK/IL2CPP analysis only. No device login, server selection, character creation, or in-game entry was performed or verified.
