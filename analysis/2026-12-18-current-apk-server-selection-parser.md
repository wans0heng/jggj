# Current APK server-selection parser findings (2026-12-18)

## Source and run

- APK analysis workflow run: `50307805036`
- Workflow result: success
- Workflow commit: `78e61deb36ecce31c4c700b69c2bfc01effd0ec3`
- Current branch: `server-0.5.17-protocol-repair`
- Native architecture: ARM64 IL2CPP.

## Confirmed native method chain

The targeted IL2CPP output contains these current-APK methods:

| Method | RVA | Signature / role |
|---|---:|---|
| `ServerDataMgr.parseServerJson` | `0xe79200` | Accepts a LitJson JsonData object and returns ServerData |
| `ServerDataMgr.parseServerData` | `0xe79670` | Accepts a LitJson JsonData object and returns ServerData |
| `ServerDataMgr.ParseServerConfig` | `0xe797d0` | Parses server configuration |
| `ServerDataMgr.ParseRecommendConfig` | `0xe79ba8` | Parses recommended server configuration |
| `ServerDataMgr.SetSelectServerData(JsonData)` | `0xe7a7cc` | Accepts JSON and stores selected-server data |
| `ServerDataMgr.SetSelectServerJson` | `0xe7ab44` | Calls parseServerJson and stores its returned object |
| `ServerDataMgr.SetSelectServerData(ServerData)` | `0xe7ab68` | Stores a parsed ServerData object |

The method chain establishes that server JSON is parsed into a native ServerData object before selected-server state is stored. It is stronger evidence than inferring field names from legacy C# source.

## Relevant string literals

The current APK string-literal extraction includes:

- `serverLists`
- `lastLoginServerSId`
- `SERVER_LIST_HOST`
- `recommendServerList?serviceId=...`
- `selectServerList?serviceId=...&offset=...&pageSize=...`

These establish the server-list vocabulary and HTTP request templates, but do not by themselves prove the exact fields inside each server object.

## Important boundary

The disassembly report shows the parser methods and their calls, but the current compact string-literal report was filtered for login/role terms and did not yet expose a complete per-method JSON-key mapping. Therefore fields such as `id`, `serverId`, `sid`, `name`, `ip`, and `port` remain unconfirmed as the exact current-APK schema.

The current analysis workflow has now been expanded to extract the full `ServerData`, `ServerDataMgr`, and `MyServerData` type declarations, plus server-data/config-related string literals. This is intended to close the remaining schema gap on the next run.

## TCP and login implications

- This result concerns HTTP server selection, not TCP authentication.
- The previously confirmed TCP frame header remains 8 bytes: 4-byte big-endian total frame length followed by 4-byte big-endian message ID, with protobuf payload at offset 8.
- Current APK IL2CPP metadata still does not contain the old source class names `SCCharacterQuery`, `SCCharacterLogin`, or `SCInitRoleDetailData` as exact generated protocol declarations. Legacy IDs must not be treated as proven current-APK IDs.
- No real-device login or successful game entry has been demonstrated.

## Next actions

1. Extract current-APK `ServerData` model fields and broaden server-related string-literal output.
2. Correlate parser calls with JSON key strings and HTTP response envelopes.
3. Confirm current-APK message registry population and login/role message types before changing TCP IDs.
4. Only then make minimal gateway response-shape changes and validate them against the original client.


## Additional findings from direct ARM64 instruction review

The focused disassembly gives more precise behavior than the initial symbol index:

- `SetSelectServerJson(JsonData)` at RVA `0xe7ab44` directly calls `parseServerJson(JsonData)` at `0xe79200`, then stores the returned `ServerData` object at the `ServerDataMgr` instance field offset `+0x30` (decimal 48).
- `parseServerData(JsonData)` at RVA `0xe79670` directly calls `parseServerJson` and then compares/uses parsed object state before returning. This confirms that the JSON-to-model conversion is centralized in `parseServerJson`.
- `ParseRecommendConfig(JsonData)` at RVA `0xe79ba8` treats its input as a collection, obtains its count, iterates indexed entries, calls `parseServerData` for each item, and inserts parsed results into manager-owned collections. Thus the recommended-server endpoint must return the expected collection shape, not just an arbitrary server object.
- `ParseServerConfig(JsonData)` at RVA `0xe797d0` checks/iterates its JSON input and uses LitJson indexed/keyed accessors. Its exact property names still need to be recovered from string-literal pointer mapping.
- `ServerDataMgr` also exposes `ParseMyServerConfig`, `GetIdListByPage`, `GetServerData`, `GetSelectServerData`, `IsHaveMyServer`, and page-loading methods in the current APK symbol index. This indicates that the server-selection subsystem has separate recommended, all-server, and prior/my-server state paths.

## Consequence for the current gateway

The current `recommendServer()` response includes both `serverLists` and a single `server` object. The native `ParseRecommendConfig` behavior supports keeping a list/array for the recommended-server path; returning only a bare object would be incompatible.

The current `serverPage()` response also exposes `serverLists`, but the native parser's exact response-envelope key and the per-entry fields are not yet proven for every endpoint. Do not remove compatibility aliases or change the response envelope until the remaining model/string-literal extraction finishes.

The current workflow's next run is intended to add full `ServerData` / `MyServerData` declarations and a broader server-related string index; the currently completed run predates that workflow edit.
