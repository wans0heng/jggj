# 2026-12-17 — Login response selected-server fields compatibility patch

## Evidence from the exact client build

The user's archived client IL2CPP dump identifies:
- `ServerData` fields: `id`, `name`, `ip`, `port`, `recommend`, `status`, `platform`, `whiteliststatus`, `maintenanceNotice`, `type`, `isDebug`.
- `ServerDataMgr.SetSelectServerData(JsonData)`: RVA `0xE7A7CC`.
- `ServerDataMgr.parseServerJson(JsonData)`: RVA `0xE79200`.

The disassembly of `SetSelectServerData(JsonData)` performs JSON item lookups on the login response object itself and populates a `ServerData` object, including its id and fields at the offsets matching the ServerData layout. This is executed directly by `LoginMod.OnSCLoginGateway` after ret=0, before the later `PatchHost.GatewayLogin` handoff.

The prior v0.5.13 runtime screenshot shows the login JSON response keys were:
`ret, cdk, token, uid, ts, lastLoginServerSId, serverStatus, serverName, debug, serverNum, result`.
That response did not contain the standard selected-server keys `sid`, `id`, `name`, `ip`, `port`, `recommend`, `status`, `platform`, `whiteliststatus`, `maintenanceNotice`, `type`, or `isDebug` at the root.

This is a concrete structural mismatch candidate: the callback passes the root login object into SetSelectServerData, while the existing gateway placed the full server record only in later server-list responses and omitted the canonical server record from the login root.

## Patch committed

Branch: `server-0.5.2-client-test-gateway`

- Commit `570994cb983a0922a48f1056ecd6e1c9627abcd6`: login response now copies the complete `serverEntry()` fields into the root response, retaining existing login fields.
- Commit `a51ba3e750abf7b279558ecb96a77f5bdb5428f5`: version bump to `0.5.15`, versionCode 48.

Root login response now includes server aliases and fields:
`id`, `serverId`, `sid`, `name`, `ip`, `port`, `recommend`, `status`, `serverStatus`, `serverLoadStatus`, `platform`, `areaCode`, `whiteliststatus`, `whitelistStatus`, `maintenanceNotice`, `type`, `debug`, `isDebug`.

This is intentionally additive and preserves `ret=0`, ticket, uid, and prior response keys. It does not claim that every alias is consumed by the client; aliases are included to cover the unresolved identifier spelling while the server record fields are now present at the exact root level where the native method reads.

## Build status

GitHub Actions:
- source patch run: `50025331349` (in progress at report creation)
- version bump run: `50025344877` (queued at report creation)

No APK release URL should be presented until a successful workflow conclusion and matching Release asset are verified.

## Runtime verification boundary

The structural fix is based on same-build disassembly and the user's prior response-key log. It has not yet been validated on-device. After installing v0.5.15, the decisive evidence is whether login proceeds to subsequent directory endpoints such as `/roleList`, `/getARecommendServer`, `/recommendServerList`, or `/selectServerList`. If it still remains on login, capture the copied full runtime log and inspect the client-side callback/exception path; do not assume the patch solved it.
