# 2026-12-19 client server-list pagination compatibility audit

## Scope
Static cross-check of current original-client ARM64 method/string evidence against the current Kotlin gateway implementation on `server-0.5.17-protocol-repair`.

## Client evidence
- Original client endpoint template: `selectServerList?serviceId={1}&offset={2}&pageSize={3}&uid={4}&version={5}`.
- Method index confirms `ServerDataMgr.GetIdListByPage(int)`, `IsLoadPage(int)`, and `AddLoadPage(int)`; this establishes that the client has page-oriented server-list state.
- Separate native parsing methods exist for `ParseServerConfig`, `ParseRecommendConfig`, and `ParseMyServerConfig`; separate methods parse individual server records and selected-server state.
- This supports a multi-endpoint server discovery/selection model. It does not establish exact page index base, response envelope keys, or the exact request caller.

## Current Kotlin gateway behavior
- `/selectServerList` currently reads only `offset` and passes it to `serverPage(offset)`.
- The URL contract includes `pageSize`, but the current handler does not parse, validate, or honor it.
- `serverPage(offset)` always returns a one-element `serverLists` array, even when offset is nonzero; it echoes offset but does not apply slicing.
- `/recommendServerList` and `/getARecommendServer` currently share the same response builder. This may be acceptable for a single-server test environment, but exact client response parsing/call behavior is not yet established.
- `/roleList` remains Bearer-ticket authenticated. Do not use UID query as an identity fallback.

## Compatibility assessment
There is a concrete pagination mismatch: the client sends both `offset` and `pageSize`, while the gateway ignores `pageSize` and does not return an empty page for an offset beyond the only configured test server. With exactly one configured test server this may not block initial selection at offset 0, but it is not a faithful implementation of the observed pagination contract.

## Recommended implementation boundary
Before changing the endpoint, add pure unit tests for:
1. offset 0 with pageSize 1 or larger returns the single test server;
2. offset 1 or greater returns an empty list;
3. missing/duplicate/non-numeric/negative offset and missing/duplicate/non-numeric/out-of-range pageSize are handled deliberately;
4. returned offset and any pagination metadata match the original client parser once its JSON consumer is confirmed.

Do not invent a total count/page index convention. A safe minimal one-server implementation can validate pageSize and slice the single server record by offset, while preserving the client's expected response envelope only after its parser is confirmed.

## Security boundary
The pagination query's UID is not authentication. Keep server discovery endpoints separate from authenticated account role lookup. Preserve Bearer-only `/roleList` and one-time account-bound TCP login ticket consumption.

## Validation
This is a static source-to-client-contract audit. No source behavior was modified, no Actions run was triggered or verified for this report, no APK was built, and no device test was performed.
