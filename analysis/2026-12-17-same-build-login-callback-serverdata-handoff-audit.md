# 2026-12-17 — Same-build login callback and server selection handoff audit

## Source identity and evidence

This pass uses the locally archived ARM64 IL2CPP dump and ILRuntime method dump from the user's `sjkwj.zip` analysis set:
- ILRuntime dump: `/mnt/data/loginmod_il_dump.txt`
- ARM64 native disassembly: `/mnt/data/netmod-analysis/server-data-manager-selection.txt`
- IL2CPP metadata dump: `/mnt/data/netmod-analysis/il2cpp/dump.cs`
- Script method map: `/mnt/data/netmod-analysis/il2cpp/script.json`

The native method map confirms these ServerDataMgr RVAs:
- `parseServerJson`: `0xE79200`
- `parseServerData`: `0xE79670`
- `ParseServerConfig`: `0xE797D0`
- `ParseRecommendConfig`: `0xE79BA8`
- `SetSelectServerData(JsonData)`: `0xE7A7CC`
- `SetSelectServerJson(JsonData)`: `0xE7AB44`

## Confirmed OnSCLoginGateway success path

The IL dump for `LoginMod.OnSCLoginGateway` (RVA `0x1BA1C4`, 588 bytes) confirms this sequence:

1. Parse the response body using `ToObject`; parse failure is caught and logged as JSON parse failure.
2. Read `ret` from the JSON object and parse it as an integer.
3. If `ret > 0`, enter an error/ban handling branch.
4. If `ret == 0`, enter the success branch:
   - set `LoginMod.IsLoginGW = true`;
   - read `cdk` and assign it to static `cdkCallbackUrl`;
   - read `token` (null-coalesced to empty string) and store it as PlayerPrefs key `login.ticket`;
   - call `ServerDataMgr.Instance.SetSelectServerData(jsonData)` with the **entire login JSON object**;
   - call `PatchHost.GatewayLogin(originalJson)`.

Important: empty `cdk` is not rejected by this IL sequence; it is converted to string and stored. Missing/null `token` is explicitly converted to an empty string. Therefore neither empty cdk nor a missing token causes an explicit early return in this callback body. The observed test response has ret=0 and token length 20, so it satisfies these direct conditions.

## Critical new handoff detail

The client does not immediately request `roleList` inside the visible `OnSCLoginGateway` IL body. The next calls are:
- native `ServerDataMgr.SetSelectServerData(JsonData)`;
- `PatchHost.GatewayLogin(json)`.

Thus a lack of subsequent HTTP directory requests cannot be diagnosed only as a failed JSON parse. The handoff can stall inside or after SetSelectServerData / GatewayLogin, or in a later UI/state callback.

The `SetSelectServerData(JsonData)` native method is a separate parser, RVA `0xE7A7CC`, and receives the full login object. It consults the ServerDataMgr server map via `GetServerData(id)`; if the requested ID is not already in the map, the disassembly shows fallback allocation/initialization of a ServerData object and subsequent JSON reads before assigning it as current server data. This makes the login response's server-selection fields and embedded server object a high-priority compatibility check.

## What this rules out / does not rule out

Ruled out as direct causes in the shown callback:
- `ret=0` is accepted (the error branch is only when ret > 0).
- empty `cdk` is not explicitly rejected.
- null/missing token is explicitly null-coalesced to an empty string (although later code may still require a non-empty ticket).

Not yet proven:
- whether `SetSelectServerData` expects a nested `server` object, a specific server-ID field, or a particular shape for fallback parsing;
- whether `PatchHost.GatewayLogin` invokes a callback or throws/returns early for the response;
- whether the login UI awaits a later SDK callback before moving on;
- whether the server JSON returned by the gateway is accepted by the exact installed client patch.

## Implication for the current server response

Current gateway response has:
- `ret=0`
- `cdk=""`
- `token="zx-local-test-ticket"`
- `uid`
- `lastLoginServerSId="1"`
- `serverStatus`, `serverName`, `debug`, `serverNum`, `result.status`

It does **not** currently include a nested `server` object or the full native `ServerData` shape (`id/name/ip/port/recommend/status/platform/whiteliststatus/maintenanceNotice/type/isDebug`) directly under the login response.

This is now the most concrete response-shape mismatch candidate: `SetSelectServerData(jsonData)` receives the login object before any later directory list request is observed, and its native method is responsible for initializing the current ServerData. Do not treat this as fully proven until the exact JSON key accesses in the SetSelectServerData body are mapped; however, it is stronger than speculative cdk/token hypotheses.

## Next action

1. Complete key-name recovery for `SetSelectServerData(JsonData)` and `parseServerJson(JsonData)` from the same-build metadata usage slots.
2. Compare those required keys against the current `gatewayLogin()` response.
3. If the nested server object/fields are confirmed, add that object to login response and build the next app version.
4. If server selection completes but still no directory request, inspect the installed `PatchHost.GatewayLogin` callback behavior and add a safe local callback trace to the client patch.

## Runtime verification boundary

The user's v0.5.13 screenshot proves two requests reached the local `/game/login` handler and returned `ret=0`, UID length 6, token length 20, and HTTP 200. It shows no subsequent role-list/recommendation request and no TCP accept. It does not expose the client exception log or prove that SetSelectServerData completed.

The v0.5.14 server app build and Release are independently confirmed, including its copy-log UI. A fresh copied v0.5.14 runtime log has not yet been supplied.
