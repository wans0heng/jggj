# 2026-12-17 CSLogin Token field and TCP server gap audit

Branch: `server-0.5.2-client-test-gateway`

## New confirmed client protocol evidence

The same-build ILProject report `2026-12-17-cslogin-sc-login-id-and-protobuf-schema-confirmed.md` confirms that `GOEGame.Message.CSLogin.WriteTo()` serializes:

| Protobuf field | Property | Type |
|---:|---|---|
| 1 | SnId | string |
| 2 | ServerId | string |
| 3 | Uid | string |
| 4 | Token | string |
| 5 | Version | string |
| 6 | Os | string |
| 7 | ServiceCode | string |
| 8 | Mac | string |
| 9 | Seed | int64 |
| 10 | DeviceId | string |
| 11 | ServiceId | string |
| 12 | Ip | string |
| 13 | ChannelUid | string |
| 14 | DeviceUuid | string |
| 15 | Platform | string |
| 16 | Mediaid | string |
| 17 | Language | string |
| 18 | Udid | string |
| 19 | DeviceModel | string |
| 20 | DeviceSys | string |
| 21 | DeviceRam | string |
| 22 | PlatformOS | int32 |
| 23 | LOGIN_VIDEO_PATH | string optional |

Message ID is 30101. Field 4 is protobuf tag 34 (length-delimited string). Field 3 is tag 26. The client LoginMod.OnCSLogin constructs this message and calls Functions.Net.Send; its event registration and send path are cross-checked across two ILRuntime assemblies. Native analysis further traces NetMod.Send to TcpClient.Send.

## Important current server omission

The current `GameTcpProtocolServer.kt` branch for `CS_LOGIN` only calls:

```kotlin
val uid = Proto.readStringField(payload, 3).orEmpty()
val account = database.loginOrCreateAccount(uid)
activeAccountId = account.id
send(output, SC_LOGIN, scLogin())
```

It does not read field 4 (Token), does not compare it with the HTTP gateway ticket, and does not create an HTTP-to-TCP authenticated session.

The HTTP gateway currently returns the fixed string `zx-local-test-ticket`. The client callback report confirms it stores the root login response's token as PlayerPrefs key `login.ticket`; the LoginMod CSLogin writer includes a Token property. The exact runtime provenance of the value assigned to CSLogin.Token should still be confirmed in the method-body dataflow before claiming that this exact ticket is what arrives on TCP.

## Consequence for the selected token policy

The active UI selection is `optional` with expiry `0` (permanent). The intended semantics should be:

- **optional**: allow a missing token for legacy/test compatibility; if a token is supplied, validate it and reject invalid/revoked tokens.
- **required**: require a valid token.
- **off**: skip token validation entirely (test-only); this must not disable password authentication once password authentication exists.
- **expiry 0**: no automatic time expiry, but explicit revocation/logout must remain possible.

A fixed shared ticket is not an authenticated session token: anyone who knows the constant can replay it. It must not be treated as a completed token-authentication implementation. Before implementing permanent tokens, add per-account random tokens (store only a cryptographic digest), issue them only after successful authentication, and support revocation. Password registration/login remains unimplemented because no client-side username/password HTTP contract has been confirmed.

## Recommended next implementation boundary

1. Confirm the exact assignment/dataflow for CSLogin.Token in the same client build, and confirm field 4 reaches the server payload.
2. Add a token/session table through a real SQLite schema migration, preserving existing accounts and roles.
3. Add a persisted token mode setting defaulting to the selected `optional` mode; expose required/optional/off in the Android management UI.
4. Add token issuance and revocation only after a trusted authentication method exists. Do not issue secure-looking tokens from the current unauthenticated UID-only GET endpoint.
5. Update TCP CS_LOGIN to parse field 4 and bind the validated token's account identity to the socket. When mode is optional and token is absent, keep the explicitly marked legacy UID test path; if a token is present but invalid, reject it.
6. Add tests for missing, valid, invalid, revoked, and permanent tokens under all three modes.

## Verification boundary

This is a static protocol/source audit. No server source code was changed in this pass, no APK was built, and no device runtime login was tested. The evidence confirms that the client protocol has a Token field and that the current server ignores it; it does not prove that a live client has successfully authenticated with the current test server.
