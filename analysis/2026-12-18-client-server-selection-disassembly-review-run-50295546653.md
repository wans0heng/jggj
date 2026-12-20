# Client server-selection disassembly review (Run 50295546653)

## Scope and verification

The GitHub Actions run `50295546653` completed successfully. This review checked the committed output file `analysis/client-login-server-flow-disassembly.txt`, not merely the workflow conclusion.

- The output is 697,466 characters.
- It reports 170,753 method records scanned and 155 selected methods.
- It contains real ARM64 disassembly blocks with instruction addresses and decoded AArch64 instructions for the selected methods.
- The string-literal extraction contains 144 login/server/role-related candidates.

## Verified method index

The disassembly output confirms these method names and RVAs:

| Method | RVA |
|---|---:|
| `ServerDataMgr.ParseServerConfig(JsonData)` | `0xe797d0` |
| `ServerDataMgr.ParseRecommendConfig(JsonData)` | `0xe79ba8` |
| `ServerDataMgr.ParseMyServerConfig(JsonData)` | `0xe79dcc` |
| `ServerDataMgr.parseServerJson(JsonData)` | `0xe79200` |
| `ServerDataMgr.parseServerData(JsonData)` | `0xe79670` |
| `ServerDataMgr.SetSelectServerData(JsonData)` | `0xe7a7cc` |
| `ServerDataMgr.SetSelectServerJson(JsonData)` | `0xe7ab44` |
| `ServerDataMgr.GetSelectServerData()` | `0xe7a7c4` |
| `ServerDataMgr.GetServerData(int)` | `0xe795f4` |
| `ServerDataMgr.GetIdListByPage(int)` | `0xe7ad94` |
| `ServerDataMgr.IsLoadPage(int)` | `0xe7abc4` |
| `ServerDataMgr.AddLoadPage(int)` | `0xe7ac5c` |
| `WMOnePlugin.LoginCallback.onLoginSucceed(userId, token)` | `0x2270d3c` |
| `WMOnePlugin.GetRoleInfoListCallback.onGetUserRoleInfo(code,msg,AndroidJavaObject)` | `0x226e5dc` |

These RVAs are verified against the generated method index and the corresponding disassembly section in the output file. In particular, the earlier-mentioned `ParseServerConfig` RVA `0xe797d0` is confirmed.

## Grounded client-side findings

1. The client has distinct parsing entry points for general server configuration, recommended-server configuration, and the user's server configuration. It also has separate methods for parsing a server JSON object and parsing/handling server data.
2. The client has explicit selected-server getters/setters and paging helpers. The existence of `GetIdListByPage`, `IsLoadPage`, and `AddLoadPage` confirms that pagination is part of the client model; it does not by itself reveal the exact response envelope or page numbering.
3. Extracted endpoint format strings include:
   - `selectServerList?serviceId={...}&offset={...}&pageSize={...}&uid={...}&version={...}`
   This is direct evidence that the client sends both `offset` and `pageSize`; the server implementation must not silently assume offset is the only pagination input.
4. The SDK login success callback receives `userId` and `token`. This supports a platform-SDK identity/token stage before the game's own gateway flow, but does not prove that the local test gateway performs real platform-token validation.
5. The SDK role-info callback receives a Unity `AndroidJavaObject` for role information. This is a platform SDK role-info callback and must not be conflated with the game's TCP protobuf character query/create/login messages.
6. String literals include server-list request templates, `SERVER_LIST_HOST`, SDK login callback logs, role-login tracking strings, and server-list parse/error messages. These are useful anchors for the next cross-reference pass.

## Limits

- The current disassembly output does not yet provide a decoded, complete JSON key/value schema for every server object. ARM64 instructions alone are insufficient to claim exact field names without resolving the referenced string-literal addresses and following the relevant LitJson calls.
- The current output does not establish the complete call order from SDK login callback through HTTP gateway requests to TCP connection.
- It does not establish the exact server-list response envelope, page index base, selected-server persistence format, or required host/port field names.
- The protocol schema scan still did not find `SCInitRoleDetailData` or `DHuman` by those exact names. Absence from those name searches is not proof that the functionality is absent.

## Server implementation implications

- Do not change response JSON field names or role/TCP message IDs based only on this report.
- The server's `/selectServerList` handler should be reviewed against the client's confirmed `offset` + `pageSize` query format. Verify whether pageSize is parsed and honored before claiming compatibility.
- Next analysis should resolve string-literal references used by `parseServerJson`, `ParseServerConfig`, `ParseMyServerConfig`, and `SetSelectServerJson`; then trace the caller of these methods and the SDK login callback's call sites.
- After the server object schema is grounded, compare the required endpoint fields with the test server's actual JSON responses and add fixtures/tests before modifying behavior.

## Source artifacts

- `analysis/client-login-server-flow-disassembly.txt`
- `analysis/client-login-role-stringliterals.txt`
- `analysis/client-login-role-symbols.txt`
- Workflow: https://github.com/wans0heng/jggj/actions/runs/50295546653
