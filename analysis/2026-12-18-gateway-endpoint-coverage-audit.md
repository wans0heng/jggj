# Gateway endpoint coverage audit (2026-12-18)

Scope: static comparison of `analysis/client-network-findings.md` with
`android-test-server/app/src/main/java/net/zxgl/testserver/ClientGatewayProtocol.kt`.
This is source review only; no original-client session or packet capture was performed.

## Endpoint coverage

| Client URL template | Local gateway handler | Current behavior | Remaining verification |
|---|---|---|---|
| `getVersion` | `versionInfo` | Returns ret/ts/updateUrl/version | Confirm the original client's response-field semantics and whether updateUrl is consumed as a full CDN base or another resource URL. |
| `login` | `gatewayLogin` | Creates/loads local account; returns test ticket and embeds one selected server record | Confirm required response fields and token use from the real client flow. This is a local test identity, not platform authentication. |
| `roleList` | `roleList` | Reads existing roles; does not create a role | Confirm whether client calls this before TCP character query and how an empty list is handled. |
| `recommendServerList` | `recommendServer` | Returns one local server in `serverLists` and `server` | Confirm exact response envelope and list key against client parser. |
| `getARecommendServer` | `recommendServer` | Same response as recommendServerList | Confirm whether client expects a different envelope or direct server object. |
| `selectServerList` | `serverPage` | Returns one local server and echoes offset | Confirm pagination fields and whether pageSize/uid/serviceId are validated or used. |
| `serverMaintenanceInfo` | `maintenanceInfo` | Returns ret/inWhiteList/serverInfo status | Confirm exact fields and semantics from client parser. |

Both short paths (for example `/login`) and `/game/` aliases are recognized by
`endpoint()`. Only GET and HEAD are accepted. Invalid account UID arguments are
mapped to HTTP 400; unexpected exceptions are mapped to HTTP 500.

## Important behavior and risks

1. The endpoint names and URL templates are supported by static client evidence.
   Exact response schemas are not yet established merely because the local mock
   returns similarly named fields.
2. The login response currently includes the selected server record at its root.
   The source comment says this is based on the native `OnSCLoginGateway` /
   `ServerDataMgr.SetSelectServerData` path, but exact JSON field parsing still
   needs to be checked against the corrected IL2CPP type extraction.
3. `roleList` returns an empty array for a new account and does not bootstrap a
   role. Existing TCP `CSCharacterQuery` logic may create a default role later.
   This can produce a UI/order mismatch if the client expects role creation before
   the TCP query. Do not change this behavior until the real call order is known.
4. All server-list handlers currently return the same fixed local endpoint
   `127.0.0.1:19012`; this is suitable only when the client runs on the same
   Android device and the redirect/patch is configured accordingly.
5. The live production service's empty-UID probes returned authorization errors;
   they do not establish the full live response schema and must not be copied as
   proof that these mock responses are compatible.

## Conclusion

The seven URL-template paths identified in the client findings have local mock
handlers. This establishes route coverage, not client compatibility. The next
decision gate is the corrected client IL2CPP/JADX report: recover the exact
JSON parser fields and actual login/role request sequence, then make only
evidence-backed response changes. No game TCP protocol code or APK was changed
as part of this audit.
