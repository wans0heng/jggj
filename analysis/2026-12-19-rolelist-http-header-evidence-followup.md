# 2026-12-19 roleList HTTP header evidence follow-up

## Scope
Follow-up against the checked-in ARM64 analysis outputs on branch `server-0.5.17-protocol-repair` (HEAD at review: `311f68462b192c154287a79ba1333c24e7c2b7f1`).

## Rechecked artifacts
- `analysis/client-login-role-stringliterals.txt`
- `analysis/client-login-role-symbols.txt`
- `analysis/client-il2cpp-network-helper-index.txt`
- `analysis/client-il2cpp-network-helper-disassembly.txt`
- `analysis/client-il2cpp-targeted-disassembly.txt`
- `analysis/client-login-server-flow-disassembly.txt`

## Findings
1. The string-literal inventory contains the URL format `{0}roleList?serviceId={1}&uid={2}&version={3}`. This establishes that the URL template includes a UID query parameter; it does not establish whether an Authorization header is also attached.
2. The focused ARM64 helper index/disassembly reviewed here is scoped to `GOEGame.NetMod`, `GOEGame.TcpClient`, message framing and protobuf helpers. It does not include an identified HTTP request builder or a roleList caller.
3. Searches across these checked-in excerpts did not locate a roleList callsite, `SetRequestHeader`, `Authorization`, `UnityWebRequest`, or `HttpWebRequest` method body. This is a coverage limitation, not proof that the APK never adds an Authorization header.
4. The currently checked-in reports therefore still do not prove whether the original client sends Bearer authentication on roleList requests.

## Server compatibility boundary
The Kotlin `/roleList` endpoint must continue to authenticate using a valid Bearer ticket and derive the account from that ticket. The UID query parameter must not become an authentication fallback. If the client callsite is later shown to omit Authorization, the compatible fix is a client-side authenticated request/header injection or a redesigned authenticated role-list handoff—not restoring UID-only lookup.

## Next evidence required
Obtain the exact current-build ILRuntime/managed method body or native xref chain for the roleList URL format through its HTTP request construction and response parsing. Specifically identify the HTTP abstraction, request method, header population, caller, and JSON consumer. Until then, mark Authorization behavior as unknown.

## Validation boundary
This is a static artifact re-review and documentation update only. No APK was rebuilt, no GitHub Actions run was triggered or verified for this documentation commit, and no device test was performed.
