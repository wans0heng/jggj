# Client SDK token to gateway login review

## Confirmed client evidence

The committed IL2CPP string-literal extraction contains two distinct login URL templates:

```
{0}login?serviceId={1}&uid={2}&version={3}
{0}login?serviceId={1}&uid={2}&version={3}&token={4}
```

The SDK callback declaration is also present:

```
WMOnePlugin.LoginCallback.onLoginSucceed(userId, token)
```

The generated native method index identifies this callback at RVA `0x2270d3c`.

Together, these establish that the client has a login request form with an optional token query parameter and an SDK success callback that supplies a user ID and token. They do not establish which client branch selects which URL template or whether the token is mandatory for this build.

## Current local test gateway

In `ClientGatewayProtocol.kt`:

- `/login` currently extracts only `uid` from query parameters and passes it to `gatewayLogin`.
- `gatewayLogin` creates/loads a local test account and returns the fixed local ticket `zx-local-test-ticket`.
- The incoming `token` query parameter is not read or validated.
- The source comment explicitly describes this as a test gateway, not platform account authentication.

## Compatibility and security interpretation

This is acceptable only as a deliberately local test-authentication stub. It must not be described as authenticating the platform account or validating the SDK token.

If the original client chooses the token-bearing URL form, the current endpoint still responds because it ignores unknown query parameters; however, no evidence currently proves that the client receives or expects a token-derived response.

The SDK token is sensitive authentication material. Do not write its value to logs or commit it into analysis artifacts. If future diagnostics need to confirm whether it was supplied, record only a boolean presence flag or length, not the value.

## Next evidence needed

1. Trace callers of `LoginCallback.onLoginSucceed` and the code that builds the two login URL variants.
2. Establish whether the SDK token is forwarded to `/login` in this client configuration.
3. Inspect the exact login response parsing path and determine whether `ret`, `token`, `uid`, and selected-server fields are required.
4. Keep the local test gateway clearly separated from production authentication; do not invent token validation.

No server behavior was changed in this review.

## Source artifacts

- `analysis/client-login-role-stringliterals.txt`
- `analysis/client-login-role-symbols.txt`
- `analysis/client-login-server-flow-disassembly.txt`
- `android-test-server/app/src/main/java/net/zxgl/testserver/ClientGatewayProtocol.kt`
