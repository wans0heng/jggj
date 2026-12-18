# Original client login and role flow — findings from Actions Run30

- Branch: `server-0.5.17-protocol-repair`
- Source analysis: GitHub Actions Run `50231655771` (success)
- Extracted string report: `analysis/client-login-role-stringliterals.txt`
- DEX/JADX report: `analysis/client-jadx-relevant.txt`
- Protocol/method report: `analysis/client-protocol-message-schemas.txt`

## Confirmed client-side stages

1. **Platform authentication (Android/SDK layer).** The client contains `LoginCallback`, `onLoginSucceed`, `onLoginFailed`, `onLoginCancelled`, SDK login/logout and scan-login callbacks. These are platform SDK callbacks, not game TCP message IDs.
2. **HTTP gateway stage.** The string table contains request templates for `login?serviceId=...&uid=...&version=...`, a token-bearing login variant, `recommendServerList`, `roleList`, and paginated `selectServerList`.
3. **Game/role stage.** The string table contains `BeforeEnterGame`, `TrackEventRoleCreate`, `TrackEventRoleLogin`, `afterRoleLogin`, `beforeRoleLogin`, and `lastLoginServerSId`. These indicate role and enter-game lifecycle instrumentation, but do not disclose the TCP request/response schema.
4. **Platform role-info callback.** `WMOnePlugin.GetRoleInfoListCallback` and `WMOneUserRoleInfo` appear in the IL2CPP/JADX output. Treat these as platform account SDK role-info interfaces unless call-chain evidence proves they are used for game-server character selection.

## Important negative evidence

- Run30's dump search did not find `CSCharacterQuery`, `SCCharacterQuery`, `CSCharacterCreate`, `SCCharacterCreate`, `CSCharacterLogin`, or `SCCharacterLogin` by those names.
- The focused generated `GOEGame.Message` namespace index contains only 18 types, mostly data structures (`DExterior`, key/value records, vectors) and the message parser/base types. It does not expose the expected character request/response classes.
- Absence by name is not proof the protocol is absent: message classes may be in another namespace, renamed, generated dynamically, loaded from hot-update assets, or registered through reflection.

## TCP framing already confirmed

- Client receive and send use an 8-byte outer header: 4-byte big-endian total frame length, 4-byte big-endian message ID, then Protobuf payload.
- Total frame length includes the 8-byte header; accepted receive length is 8 through 262144 bytes.
- The current server receive framing matches this structure; do not change it based on the present findings.

## Next analysis actions

1. Enumerate **all** IL2CPP classes and methods whose namespace or type name is related to login, gateway, server, role, character, player, and enter-game; do not restrict the search to `GOEGame.Message`.
2. Trace callers/callees around the `BeforeEnterGame`, `TrackEventRoleCreate`, and `TrackEventRoleLogin` string references to identify the actual UI/game flow methods.
3. Inspect hot-update assemblies, asset bundles, and configuration/resource files for role UI and message schema names.
4. Resolve the message registration table from `InitAllMsgType` and map each registered message type to its numeric ID and Protobuf parser.
5. Compare the client HTTP request/response JSON shape with `ClientGatewayProtocol.kt`, especially token handling, server list fields, and empty-role behavior.

## Server-side decision

No server protocol or role-flow changes are justified by this scan alone. Keep the current server behavior unchanged until the client request IDs, fields, and call order are evidenced. In particular, do not assume the platform SDK `GetRoleInfoListCallback` is the game TCP role-list response.