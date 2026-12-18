# 2026-12-19 client authentication and server-selection integration gap review

## Scope

Reconciled the checked-in client patch audit, ILRuntime login callback findings, native network helper disassembly, GameState lifecycle audit, and roleList header audit. This is a static evidence review; no binary was modified and no device test was performed.

## Confirmed client-side behavior

1. The audited active ClientPatch bundle (SHA-256 `17b1635fb6faf655ec9fc9bda1b4c44fbdc4e84724b639c3624336d4a35bb19b`) installs `DiagnosticPatch`.
2. `OnGatewayLogin(json)` delegates to `AccountDirectoryClient.OnGatewayLogin(json)`; the latter caches gateway UID only when `ret == 0` and `uid` exists.
3. `RewriteDirectoryUrl(url)` only fills a missing/empty `uid` query parameter. It does not alter an existing nonempty UID.
4. The audited patch does not hook `NetMod.Connect`, `LoginMod.ConnectToServer`, TCP socket addressing, or an HTTP Authorization header. It cannot by itself implement username/password submission or bearer injection.
5. The client ILRuntime callback evidence establishes that `LoginMod.Start` subscribes `LoginMod.OnCSLogin` to `Events.Net.CSLogin`. `OnCSLogin` creates `Message.CSLogin`, writes UID and Token, and calls `Functions.Net.Send.Invoke(req)`.
6. Native ARM64 disassembly confirms `NetMod.Send` (RVA `0x12CE380`) forwards the message to the TCP client at instance offset `+0x18`, invoking `TcpClient.Send` (RVA `0xFAD044`). `TcpClient.Send` enters the socket write-buffer path (`WriteBuffer`, RVA `0xFACE18`).
7. This native forwarding path does not prove that the ILRuntime static delegate `Functions.Net.Send` is bound to this `NetMod.Send` instance. That delegate binding remains a separate unresolved item.

## Role-list authentication compatibility

- The original URL literal is `roleList?serviceId=...&uid=...&version=...`.
- The audited patch rewrites UID query data only; the reviewed helper artifacts do not contain the roleList caller or HTTP request-header construction.
- Therefore, whether the original client attaches `Authorization: Bearer` remains unknown. Lack of a header in the scoped excerpts is not proof that no header is ever attached.
- The Kotlin server's Bearer-only `/roleList` contract must remain unchanged. Do not reintroduce UID-only role lookup.
- The next required client evidence is the exact roleList caller, HTTP abstraction, header population, request execution, and response consumer from the same client build.

## Server selection and GameState boundary

- `ServerDataMgr.SetSelectServerData(ServerData)` only assigns `curServerData` at offset `+0x30`; it does not connect or invoke the UI confirmation flow.
- `UI_LoginServer.OnSelectMyServer` calls `OnRefreshSelectServer` and conditionally reuses `OnClickEnterBtn`. The method-body evidence does not yet fully resolve the relevant MemberRef/Field tokens or prove the subsequent GameState transition.
- `NetMod.onTcpClientConnected` chooses `CSLogin.SafeInvoke` only for LOGIN/SWITCHROLES/CREATEROLE; INIT/PRELOAD/NORMAL choose `CSAccountReconnect.SafeInvoke`.
- Two direct native `GameState.EnterState` callers found in the current scan pass INIT (0). This does not exclude indirect, delegate, reflection, or ILRuntime state changes.
- Do not force GameState to LOGIN or directly assign `curServerData` as a substitute for the original confirmation path.

## Safe integration design

1. Add an explicit account/password UI or secure login handoff that POSTs username/password to the gateway over HTTPS. Never put the password in a URL, SDK token field, or TCP packet.
2. On successful gateway authentication, retain the server-issued short-lived ticket and the server-resolved UID/account binding.
3. Inject that ticket into the original client's authenticated HTTP roleList request as a Bearer header, if roleList is used by the selected UI path.
4. Ensure the existing CSLogin construction path writes the same server-issued ticket to protobuf field 4 and the bound UID to field 3. The service must continue rejecting unbound, expired, revoked, reused, or mismatched tickets.
5. Preserve the original server-selection confirmation and GameState lifecycle. Do not bypass it with a raw `curServerData` assignment or forced state value.
6. Verify in a controlled device run: POST login success; roleList request header present; selected server confirmation; TCP connect; CSLogin 30101 with field 3/4; successful SCLogin 30102; then role query 30201/30202.

## Remaining evidence gaps

| Item | Status |
|---|---|
| ClientPatch caches gateway UID | Confirmed in audited patch |
| ClientPatch injects Bearer into roleList | Not present in audited patch; actual HTTP caller/header behavior unknown |
| LoginMod constructs CSLogin UID/Token | Confirmed |
| NetMod.Send calls TcpClient.Send | Confirmed |
| Functions.Net.Send delegate binds to NetMod.Send | Not confirmed |
| Selected-server callback transitions to LOGIN | Not confirmed |
| Device sends 30101 and receives 30102 | Not verified |
| Device completes 30201/30202 role-list exchange | Not verified |

## Validation boundary

Static artifact reconciliation only. No code change, CI run, APK build, or device login test was performed for this review.
