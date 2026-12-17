# Authentication/token verification feasibility audit (2026-12-18)

## Scope and evidence

Inspected the supplied `源码.zip` directly, including:
- `ZxGame/GatewayHost.cs`
- `ZxGateway/Program.cs`
- `ZxGame/Login.cs`
- `ZxProtocol/Messages/CSLogin.cs`
- `ZxProtocol/Messages/CSAccountReconnect.cs`

This is static source inspection only. The archive does not contain the Unity client binaries, client LoginMod implementation, or a captured authenticated login exchange. No .NET build, HTTP integration test, or device test was run.

## Confirmed wire fields

- `CSLogin`: protobuf field 3 is UID (tag 26, length-delimited); field 4 is Token (tag 34, length-delimited).
- `CSAccountReconnect`: field 1 UID (tag 10); field 2 Token (tag 18); field 9 HumanId (tag 96, varint/int64).
- The generated protocol classes expose `HasToken` and `Token` on both requests.
- `HandleCSLogin` reads UID and Token but currently returns success without validating the token.
- `HandleAccountReconnect` reads UID and HumanId but does not read or validate `req.Token`; it only checks UID non-empty, role existence, deletion protection, and `row.Uid == uid`.

## Token issuer findings

Both gateway implementations construct the same token shape:

`zxlt2|{uid}|{timestamp}|{expiry}|0795f6235d59b364902126af|{publicIp}|0|3b59d07f90a67de76f567ca5a47225e7220d01d00057f3ad60331803fbbf3120`

- Expiry is currently timestamp + 30 minutes.
- The two opaque-looking segments are hard-coded constants in both gateway implementations.
- The supplied source tree contains no HMAC, SHA-1, MD5, HashAlgorithm, ComputeHash, FixedTimeEquals, or JWT implementation.
- No other source file in the archive contains either hard-coded token segment.
- The standalone gateway reads a query `token` parameter but does not use it in its `/login` response path.
- Both gateway implementations accept a caller-provided `uid` query parameter (default `a12580`) and issue the token-shaped string for that UID. No credential verification is visible in these source paths.

## Critical conclusion

The current token is not demonstrated to be cryptographically signed or verifiable. The two constants cannot be treated as a secret/signature algorithm merely because they look hash-like. Implementing a guessed hash check would create false security and could break client compatibility.

The current reconnect role-ownership check is useful authorization defense-in-depth, but it does not authenticate the caller: the UID is supplied in the same request and the reconnect Token is ignored.

## Required evidence before implementing compatible verification

1. Obtain the actual client-side token creation/verification routine (Unity managed assembly or IL2CPP native implementation), or a known-good client/server capture with the token redacted only after structural analysis.
2. Establish what the two fixed token segments represent and whether the client expects a signature, channel ticket, server secret, or compatibility constant.
3. Establish the real credential source for HTTP login. A UID query parameter is not proof of account ownership.
4. Determine whether client CSLogin and reconnect send the same token and how reconnect token refresh/replay behaves.
5. Only then implement an explicit verifier that checks signature/MAC, UID binding, expiry, audience/server ID, and replay policy. Compare signatures in constant time.
6. Keep development compatibility mode explicit and disabled by default for any public deployment. Never label UID-only role ownership as authentication.

## Safe next implementation boundary

Introduce an injectable `ITokenVerifier` / authentication service contract and a server-side session credential store only after the protocol semantics are confirmed. Production mode must fail closed when no verifier is configured; compatibility mode must be opt-in and visibly marked. Do not invent a signing format or hard-code a replacement secret in source.

## Relationship to session-gate patch v1

The previously generated `zx-session-gate-patch-v1.zip` remains a development session-state gate and log-redaction patch. It does not authenticate CSLogin or CSAccountReconnect. This audit does not claim that patch is merged into the source tree, compiled, or runtime-tested.
