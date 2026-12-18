# Current APK login/server string literals: exact key candidates

Date: 2026-12-18
Branch: `server-0.5.17-protocol-repair`
Source: `analysis/client-login-role-stringliterals.txt`, extracted from the current APK IL2CPP string-literal table.

## Exact server/login literals recovered

| Address | Literal | What it establishes |
|---|---|---|
| `0x3398850` | `serverId` | A server identifier key/name exists in the current client. |
| `0x3398858` | `serverIp` | A server IP key/name exists in the current client. |
| `0x3398860` | `serverLists` | A server-list collection key/name exists in the current client. |
| `0x3398880` | `serverPort` | A server port key/name exists in the current client. |
| `0x3398278` | `recommend` | A recommendation marker/name exists in the current client. |
| `0x339AA60` | `{0}login?serviceId={1}&uid={2}&version={3}` | Current client login URL template. |
| `0x339AA68` | `{0}login?serviceId={1}&uid={2}&version={3}&token={4}` | Current client login URL template with token. |
| `0x339AA78` | `{0}recommendServerList?serviceId={1}&uid={2}&version={3}` | Current client recommend-server URL template. |
| `0x339AA80` | `{0}roleList?serviceId={1}&uid={2}&version={3}` | Current client role-list URL template. |
| `0x339AA88` | `{0}selectServerList?serviceId={1}&offset={2}&pageSize={3}&uid={4}&version={5}` | Current client paged server-list URL template. |

## Interpretation with the native parser flow

- The native `ParseRecommendConfig` method iterates a JSON collection and parses each entry as ServerData.
- The literal `serverLists` is a strong candidate for the collection property consumed by that flow.
- The native `SetSelectServerData(JsonData)` method reads an integer selector and parses a nested server object; `serverId` is a strong candidate for the selected server identifier key.
- `serverIp` and `serverPort` are strong candidates for endpoint fields used by the server selection-to-TCP handoff.
- `recommend` is present as a client literal, consistent with the ServerData recommendation field.

The string table proves that these exact strings exist in the current APK. It does not, by itself, prove which individual LitJson indexer instruction consumes each address. Therefore they are documented as strong key candidates rather than a fully mapped key-to-field table until the ADRP/LDR references are resolved against the literal table.

## Protocol boundary

The same literal table contains both login URL forms and role/server-list URL forms. This is evidence of HTTP gateway endpoints used before or around game-server selection. It does not disclose the TCP protobuf message IDs used after the client connects to the selected server.

## Immediate gateway cross-check

Verify the gateway's emitted JSON uses these exact key spellings where appropriate:
- `serverLists`
- `serverId`
- `serverIp`
- `serverPort`
- `recommend`

Retain any compatibility aliases only where the native client actually reads them; avoid relying on guessed aliases as substitutes for the exact client literals.
