# 2026-12-17 — v0.5.14 copy-log build and login stall diagnosis

## v0.5.14 build and release

- Branch: `server-0.5.2-client-test-gateway`
- Version: `0.5.14`
- versionCode: `47`
- Build workflow run: `50023855015`
- Workflow conclusion: success
- APK asset: `zx-test-server-app-0.5.14.apk`
- Asset size: 902,718 bytes
- SHA-256 (GitHub Release asset digest): `07e6f96c23c8daa1f99045368f218645c7b13eb4d0c557ac803dcdc029d4f5b7`
- Download: https://github.com/wans0heng/jggj/releases/download/testserver-v0.5.14/zx-test-server-app-0.5.14.apk
- Release: https://github.com/wans0heng/jggj/releases/tag/testserver-v0.5.14

The app source was re-read after build and confirms:
- A `复制日志` action is displayed in the runtime log header.
- It copies the complete `ServerLog.getText(applicationContext)` content to Android ClipboardManager.
- The existing `清空` action remains available.
- No storage permission is needed for clipboard copying.

## User's v0.5.13 test evidence

The user reported that the game client remains on the login screen. The supplied server screenshot shows two manual login attempts, each with:
- request path logged as `/login` after endpoint normalization (HTTP route shown as `/game/login`);
- `ret=0`;
- `uidLength=6`;
- `serviceId=4001`;
- `version=0.1.251`;
- `tokenLength=20`;
- response keys: `ret,cdk,token,uid,ts,lastLoginServerSId,serverStatus,serverName,debug,serverNum,result`;
- HTTP 200.

The screenshot does not show subsequent `/roleList`, `/getARecommendServer`, `/recommendServerList`, `/selectServerList`, nor TCP 19012 accept/message logs.

## Interpretation

This is stronger evidence than a bare HTTP 200: the local gateway receives a non-empty UID and returns a non-empty token with ret=0. However, the absence of subsequent directory requests means the next debugging boundary is the client-side `OnSCLoginGateway` response parsing and its continuation into `ServerDataMgr.SetSelectServerData` / `PatchHost.GatewayLogin`, not the game TCP message handlers.

The current gateway response includes `cdk` as an empty string, `lastLoginServerSId` as a string, and a nested `result.status`; these are current server implementation facts, not yet proven client requirements. Do not change them speculatively without recovering the exact callback/parser expectations from the same client build.

## Next investigation

1. Recover the complete same-build `OnSCLoginGateway` body and all JSON fields read on its success path from the user's `sjkwj.zip` ARM64 libil2cpp.so/global-metadata.dat.
2. Recover the exact `SetSelectServerData` and `GatewayLogin` preconditions and whether they synchronously start a follow-up request or UI transition.
3. Determine whether the login callback throws or returns early on empty `cdk`, string-vs-number server ID, `result` shape, or another field.
4. Only then change the gateway response. Keep logging privacy-safe; do not log UID or token plaintext.
5. On the next test, use v0.5.14's copy-log action to capture a complete run in text.

## Verification boundary

The v0.5.14 APK build and Release asset are confirmed. The client-side callback has not yet been proven to accept the current JSON, and no real client login, server selection, TCP connection, or scene entry is confirmed.
