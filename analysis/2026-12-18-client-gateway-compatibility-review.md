# Client gateway compatibility review — 2026-12-18

## Evidence from the current APK

The current APK string-literal table contains these concrete request templates:

- `login?serviceId={...}&uid={...}&version={...}`
- `login?serviceId={...}&uid={...}&version={...}&token={...}`
- `recommendServerList?serviceId={...}&uid={...}&version={...}`
- `roleList?serviceId={...}&uid={...}&version={...}`
- `selectServerList?serviceId={...}&offset={...}&pageSize={...}&uid={...}&version={...}`

These are stronger evidence than relying only on the older C# server source. They prove the APK contains both login URL variants and that the select-server request includes pageSize. They do not, alone, establish which login variant is used in every runtime path or what JSON envelope is expected.

## Existing local gateway behavior

Reviewed `android-test-server/app/src/main/java/net/zxgl/testserver/ClientGatewayProtocol.kt`:

- Supports GET and HEAD, and routes both short paths and `/game/` aliases.
- `/login` reads uid, creates/loads a local test account, returns a local test ticket and merges the selected server entry fields into the root JSON object. This root-level server data was intentionally added because the native `SetSelectServerData(JsonData)` path consumes the login JSON.
- The endpoint currently does not consume the incoming token, serviceId, or version for authentication/authorization. This is a local test gateway, not platform authentication.
- `/roleList` returns a `roleList` array for an existing account; it does not create a role.
- `/selectServerList` reads offset but currently ignores the APK's pageSize parameter. It returns a single server in `serverLists` and echoes offset.
- `/recommendServerList` and `/getARecommendServer` currently share the same response builder.

## Compatibility risks and safe next steps

1. Determine from the actual APK call path whether login uses the token-bearing URL variant, and whether token is sent on the initial login or a later retry/switch-account path.
2. Disassemble current-APK `ServerDataMgr` methods to identify exact server-entry JSON keys and response envelope:
   - `parseServerData` RVA `0xe79670`
   - `parseServerJson` RVA `0xe79200`
   - `ParseServerConfig` RVA `0xe797d0`
   - `ParseRecommendConfig` RVA `0xe79ba8`
   - `SetSelectServerData(JsonData)` RVA `0xe7a7cc`
   - `SetSelectServerJson` RVA `0xe7ab44`
3. A focused workflow update now includes those methods and `ServerDataMgr::.cctor` in targeted disassembly. Workflow run: https://github.com/wans0heng/jggj/actions/runs/50307805036 (queued at report time).
4. After exact parser keys/envelopes are recovered, make a minimal gateway adjustment. Do not change TCP message IDs based on legacy source alone.
5. For pagination, preserve the requested offset and pageSize in the response and apply a bounded page-size policy if multiple test servers are later exposed. With one local server, the current one-entry list may work, but it does not yet prove full pagination compatibility.

## Status

- Current APK HTTP endpoint templates: confirmed from string literals.
- Existing gateway endpoint coverage: reviewed.
- Token-bearing login path runtime usage: not yet confirmed.
- Exact server-entry field mapping from current APK: pending focused native disassembly.
- Real client HTTP login / server selection: not yet verified on device.


## Analysis efficiency change

- Updated `.github/workflows/analyze-client.yml` in commit `aab0722b951d0eed386837e42fe9a34f33895b96` to skip the broad Unity runtime Bundle scan by default for this focused protocol-recovery workflow. The earlier scan examined 250 large bundles and found no non-empty TextAsset payloads.
- The already-running run `50307805036` was created from the previous workflow revision and is still executing that older scan step; the skip applies to subsequent workflow runs, not retroactively to the active run.
- Focus is now limited to current-APK HTTP server parser methods and the TCP login/role message registration chain.
