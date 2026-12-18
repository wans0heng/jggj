# 2026-12-19 Login URL variants and SDK callback inventory

## Evidence sources

- `analysis/client-login-role-stringliterals.txt`
- `analysis/client-jadx-relevant.txt`
- `analysis/2026-12-18-client-login-role-flow-findings-run-50231655771.md`
- User's redacted Android log from 2026-12-19.

## Confirmed string-table entries

The IL2CPP string extraction contains these URL templates:

- `{0}login?serviceId={1}&uid={2}&version={3}`
- `{0}login?serviceId={1}&uid={2}&version={3}&token={4}`
- `{0}getARecommendServer?serviceId={1}&uid={2}&version={3}`
- `{0}recommendServerList?serviceId={1}&uid={2}&version={3}`
- `{0}roleList?serviceId={1}&uid={2}&version={3}`
- `{0}selectServerList?serviceId={1}&offset={2}&pageSize={3}&uid={4}&version={5}`
- `{0}serverMaintenanceInfo?serviceId={1}&serverId={2}&uid={3}&clientIp={4}`

The string table also contains SDK callback diagnostics for both `OnSDKLoginFinish` and `OnSDKSwitchLoginFinish`; their formatted log templates include result/code/message/UID/token/userName fields. The SDK success bridge in JADX independently confirms `BaseSDK.Login()` calls `XYSdk.login` and forwards `xyUserInfo.token` to Unity in the callback JSON.

## Correlation with real device request

The user's redacted server log confirms the client actually requested GET `/game/login` with one each of `serviceId`, `token`, `uid`, and `version`. The gateway diagnostic intentionally recorded only parameter names, counts, and lengths. No raw credential was exposed.

## Interpretation

- Both tokenless and token-bearing URL templates exist in the same client build's extracted string table.
- The observed device request is the token-bearing shape.
- The presence of switch-login callback diagnostics means account switching is a distinct SDK lifecycle path that a complete client integration must account for; it does not prove that the current observed request was produced by that callback.
- The extracted strings do not establish branch conditions, exact parameter source variables, response parser behavior, or the relationship between response token and TCP `CSLogin` field 4.
- The local gateway must not accept a client-supplied UID or arbitrary SDK token as authenticated identity. No token issuer verification contract has been established.

## Next code-analysis targets

1. Decode ILRuntime `GOEGame.LoginMod` method bodies from the original ILProject assembly; existing repository material currently contains type/method indexes and strings, not the needed decoded IL body.
2. Locate the methods consuming `OnSDKLoginFinish` / `OnSDKSwitchLoginFinish` and the exact branch constructing the token-bearing URL.
3. Trace gateway response JSON token into PlayerPrefs and then into `OnCSLogin.Token`.
4. Preserve separate handling for SDK account switching and server-side ticket revocation/reissue.

## Verification status

Static extraction review and redacted device-log correlation only. No server behavior changed, no APK built, no CI triggered, and no new device login test performed.
