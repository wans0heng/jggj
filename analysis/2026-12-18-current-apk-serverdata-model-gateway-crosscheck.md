# Current APK server model and gateway compatibility confirmation

Date: 2026-12-18
Repository: `wans0heng/jggj`
Branch: `server-0.5.17-protocol-repair`
Source: original Android APK, ARM64 IL2CPP metadata and native disassembly.
Workflow source run: `50311154711`

## Confirmed ServerData model

The current APK's `GOEGame.ServerData` declaration (TypeDefIndex 10613) defines these exact fields:

| Field | Type | Offset |
|---|---|---:|
| `id` | int | 0x10 |
| `name` | string | 0x18 |
| `ip` | string | 0x20 |
| `port` | int | 0x28 |
| `recommend` | int | 0x2C |
| `status` | int | 0x30 |
| `platform` | string | 0x38 |
| `whiteliststatus` | int | 0x40 |
| `maintenanceNotice` | string | 0x48 |
| `type` | int | 0x50 |
| `isDebug` | bool | 0x54 |

This is direct current-APK metadata evidence for the model's field names and types. It is stronger than legacy-source assumptions. It does not, by itself, prove which JSON key aliases are read at every endpoint; those keys are consumed in `parseServerJson` and should be correlated to its string-literal references before removing aliases.

## Parser and selected-server path

Current-APK method index and native disassembly confirm:

- `ServerDataMgr.parseServerJson(JsonData)`: RVA `0xe79200`, creates/populates a `ServerData` instance from a LitJson object.
- `ServerDataMgr.parseServerData(JsonData)`: RVA `0xe79670`, calls `parseServerJson`, then compares parsed server ID with current selected-server state and updates related state.
- `ServerDataMgr.SetSelectServerJson(JsonData)`: RVA `0xe7ab44`, calls `parseServerJson` and stores the resulting `ServerData` as the selected server.
- `ServerDataMgr.ParseRecommendConfig(JsonData)`: RVA `0xe79ba8`, iterates a JSON collection and parses each entry with `parseServerData`.
- `ServerDataMgr.ParseServerConfig(JsonData)`: RVA `0xe797d0`.
- `ServerDataMgr.ParseMyServerConfig(JsonData)`: RVA `0xe79dcc`.

The recommended-server endpoint therefore needs a collection/list shape; the existing gateway's `serverLists` array is directionally consistent with the native parser.

## Gateway compatibility cross-check

Current `ClientGatewayProtocol.kt` emits these fields in `serverEntry()`:

- Exact model fields: `id`, `name`, `ip`, `port`, `recommend`, `status`, `platform`, `whiteliststatus`, `maintenanceNotice`, `type`, `isDebug`.
- Additional compatibility aliases/fields: `serverId`, `sid`, `serverStatus`, `serverLoadStatus`, `areaCode`, `whitelistStatus`, `debug`.

Thus the gateway already emits every field in the current APK's `ServerData` model. This is a static compatibility check only; it does not establish that the current APK successfully accepts the response at runtime. Keep aliases until exact JSON key-to-field reads are fully correlated.

The `recommendServer()` response contains `serverLists: [server]` and a `server` convenience object. The array is important because native `ParseRecommendConfig` iterates a collection.

## Remaining work (prioritized)

1. Correlate `parseServerJson` LitJson string-key constants to exact JSON keys and field stores; verify whether keys are `id`/ `serverId`/ `ServerID`, etc.
2. Recover the complete HTTP response-envelope and call chain for recommend, select-page, and my-server endpoints.
3. Resolve `TcpClient.InitAllMsgType(FieldInfo[])` caller/array producer through IL2CPP metadata, virtual dispatch and method-pointer tables. The immediate BL-only xref scan is insufficient.
4. Locate the concrete message registry/dispatch table and only then decide whether current APK uses legacy C# message IDs.
5. Make a minimal gateway change only when the above evidence demonstrates a mismatch; then build and test against the original client.

## Scope and non-claims

No server source, protocol ID, protobuf schema, or APK was changed by this report. No successful device login, server selection, role selection, or game entry is claimed.
