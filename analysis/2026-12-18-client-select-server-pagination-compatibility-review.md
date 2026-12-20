# Client select-server pagination compatibility review

## Confirmed client request contract

The original client string-literal extraction contains this exact request template:

```
selectServerList?serviceId={...}&offset={...}&pageSize={...}&uid={...}&version={...}
```

This is direct evidence that the client sends both `offset` and `pageSize` query parameters.

## Current test gateway behavior

In `android-test-server/app/src/main/java/net/zxgl/testserver/ClientGatewayProtocol.kt`:

- The `/selectServerList` route currently reads `offset`.
- It calls `serverPage(offset)`.
- The `pageSize` query parameter is not read or validated.
- `serverPage` returns a one-element `serverLists` array and echoes `offset`.

Thus the route accepts the request URL shape but does not yet consume the complete pagination parameter set used by the client.

## Impact and limits

The test server currently advertises only one test server, so ignoring pageSize may not prevent a single-item list from appearing. However, it is a real contract gap for multi-item paging and means pagination compatibility is not established.

The disassembly confirms the client has `GetIdListByPage(int)`, `IsLoadPage(int)`, and `AddLoadPage(int)`, but this alone does not reveal whether its `offset` is a row offset or a page number, nor the response envelope's page metadata.

## Safe next step

Before changing response shape, capture or recover the full client call path around the server-list request and resolve the server-list JSON keys referenced by `ParseServerConfig` and `parseServerJson`. Then add a focused test proving that `offset` and `pageSize` are parsed and that the returned `serverLists` content matches the client's expected paging semantics.

No server behavior was changed in this review.
