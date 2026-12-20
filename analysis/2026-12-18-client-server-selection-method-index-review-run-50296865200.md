# Client server-selection method index review — Run39

## Run result

GitHub Actions Run39 (`50296865200`) completed successfully. It scanned 170,753 IL2CPP method records and selected 155 methods associated with `ServerDataMgr`, `ServerData`, `MyServerData`, and platform SDK login/role callbacks.

Primary generated evidence:
- `analysis/client-login-server-flow-disassembly.txt`
- `analysis/client-login-role-symbols.txt`
- `analysis/client-protocol-message-schemas.txt`

## Confirmed server-selection methods

The original ARM64 client method index contains these concrete methods:

| Method | RVA |
|---|---:|
| `ServerDataMgr.ParseServerConfig` | `0xe797d0` |
| `ServerDataMgr.ParseRecommendConfig` | `0xe79ba8` |
| `ServerDataMgr.ParseMyServerConfig` | `0xe79dcc` |
| `ServerDataMgr.parseServerJson` | `0xe79200` |
| `ServerDataMgr.parseServerData` | `0xe79670` |
| `ServerDataMgr.SetSelectServerData(JsonData)` | `0xe7a7cc` |
| `ServerDataMgr.SetSelectServerData(ServerData)` | `0xe7ab68` |
| `ServerDataMgr.SetSelectServerJson` | `0xe7ab44` |
| `ServerDataMgr.GetSelectServerData` | `0xe7a7c4` |
| `ServerDataMgr.GetServerData(int)` | `0xe795f4` |
| `ServerDataMgr.GetIdListByPage(int)` | `0xe7ad94` |
| `ServerDataMgr.IsLoadPage(int)` | `0xe7abc4` |
| `ServerDataMgr.AddLoadPage(int)` | `0xe7ac5c` |

The native body for `parseServerData` calls `parseServerJson`, then compares integer fields at object offset `+0x10` between the parsed server object and an existing object before following an update/merge path. This is consistent with server records being parsed into a managed `ServerData` object and matched by an integer identity field. The exact semantic name of that field is not asserted here.

The getter `GetSelectServerData` is a direct field load from the manager object at offset `+0x30`, confirming a stored selected-server object.

## Platform SDK callbacks

The method index confirms:
- `WMOnePlugin.LoginCallback.onLoginSucceed(userId, token)` at `0x2270d3c`.
- `WMOnePlugin.GetRoleInfoListCallback.onGetUserRoleInfo(code, msg, AndroidJavaObject)` at `0x226e5dc`.

These are platform SDK callbacks. They do not by themselves establish the game TCP character-query/create/login protocol.

## Extraction limitation and correction

Run39 completed its native disassembly and method indexing, but its generated `Relevant type declarations` section contains one-character fragments (`p`) because the script sliced the declaration body using an offset relative to `tail[1:]` without adding the removed character back.

This makes that particular type-declaration section invalid evidence; it must not be used to infer class fields or that declarations are absent.

The workflow has been corrected:
- Role declaration boundary regex now uses real regex escapes (commit `520ef4c`).
- Declaration slice end offset now accounts for the one-character substring offset (commit `29640d9`).

A subsequent Actions run will regenerate the declarations. The current run's method index and ARM64 disassembly are still valid independent outputs.

## What remains unknown

- Exact JSON keys mapped to IP address and TCP port.
- Exact semantic names and full field list of `ServerData`.
- The caller that takes selected-server data and invokes `NetMod.Connect(ip, port)`.
- Complete message ID-to-Protobuf type registry and the first gameplay message after TCP connect.
- Original client's exact character query/create/login message types and IDs.

No server behavior, gateway response schema, or TCP protocol IDs were changed based on this review.
