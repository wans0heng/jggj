# 2026-12-19 Android SDK login callback evidence supplement

## Newly confirmed from the committed JADX extraction

Source: `analysis/client-jadx-relevant.txt`, section `com/longtugame/rjsdk/BaseSDK.java` and `SDKJsonDefine.java`.

- `BaseSDK.Login()` invokes `XYSdk.login(UnityPlayer.currentActivity, new XYLoginCallback() ...)`.
- In `onLoginSuccess(XYUserInfo xyUserInfo)`, the SDK bridge writes `xyUserInfo.token` into the JSON field named `token`, then forwards that JSON to Unity through `UnityPlayer.UnitySendMessage(..., SDKCallbackDefine.LOGIN, json.toString())`.
- The same JADX extraction contains separate uses of `XYSDK_uid` for platform role reporting (for example create-role/play-log/update-role-grade calls). This is separate evidence from the token assignment; it does not prove that the gateway query parameter `uid` is sourced from the same variable.
- The extraction does not establish the issuer-side validation contract for `xyUserInfo.token`, its audience, expiry, signature, or whether the local gateway can verify it.

## Correlation with observed device request

The user's redacted device log records one each of `serviceId`, `token`, `uid`, and `version` in GET `/game/login`; only value lengths were logged. No credential value was collected. The observed token length is 10 characters, but length alone cannot identify its format or trustworthiness.

## Security and compatibility conclusion

1. The token query parameter is consistent with the Android SDK callback exposing a token to Unity, but direct data flow from `xyUserInfo.token` to this exact GET parameter is not yet demonstrated.
2. The presence of an SDK token is not proof that the local game server can authenticate it. Do not accept arbitrary client-supplied token strings, and do not restore UID-only login.
3. `XYSDK_uid` appearing in platform role-reporting code does not prove equivalence to the observed gateway `uid`, nor equivalence to the locally registered web username `123456`.
4. The next missing links are the Unity/ILRuntime callback consumer, the exact GET URL construction branch, response JSON parsing, and the assignment source for `OnCSLogin.Token`.

## Workflow limitation

The repository contains `.github/workflows/map-sdk-login-methods.yml`, configured for `workflow_dispatch` and push. The connected GitHub toolset available in this session exposes workflow-run inspection and artifact download, but no workflow-dispatch action. The prior run `50231655771` currently returns no retained artifacts. Therefore this supplement uses only committed extraction outputs and does not claim a new workflow execution or method-body disassembly.

## Verification status

Static report review only. No server source behavior changed, no APK built, no CI triggered, and no new real-device login test performed.
