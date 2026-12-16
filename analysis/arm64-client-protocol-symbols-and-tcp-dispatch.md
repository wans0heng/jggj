# Original ARM64 client: protocol symbols and TCP dispatch

Target build is the original APK's ARM64 `libil2cpp.so`, Build ID `bae1389691c47de697b63f1f1108ba7e33892ecc`, paired with metadata v27. The metadata SHA-256 is `4f12715da172220099cec072cea98a36b8ba869b4c8af5d2a7d3dea2a64e88fd`. The same metadata file is present beside the newer ARM64 binary, but native addresses from that newer Build ID `2dcf30505fbe6a451a9abe1a580797f535fd9d2b` must not be mixed into this target's native analysis.

## Correction: protocol labels are fields, not methods

A direct scan of the metadata MethodDefinition table found **no method definitions** named `CSLogin`, `CSAccountReconnect`, `CSPing`, or `CSClientWakeUp`. The prior report's wording calling these method names was too strong and is corrected here.

They are entries in the metadata FieldDefinition table, adjacent to the following field names:

- field index 45647: `OnSendMsg`
- field index 45648: `CSLogin`
- field index 45649: `CSAccountReconnect`
- field index 45650: `CSPing`
- field index 45651: `CSClientWakeUp`
- field index 45652: `OnConnectWebFailed`
- field index 45653: `OnNetworkReconnect`

The field table records for `CSLogin`, `CSAccountReconnect`, `CSPing`, and `CSClientWakeUp` share the same metadata type index (23479). This supports treating them as related fields in a common data structure, not as proven method names or protobuf message class names. Their declaring TypeDef and the semantic meaning of the shared field type still require resolution.

## TcpClient method metadata recovered

The metadata MethodDefinition table identifies `GOEGame.TcpClient` as declaring type index 10690. It contains 36 methods in one contiguous MethodDefinition range, including:

| Method | Metadata method index | Token |
|---|---:|---|
| `InitAllMsgType` | 79552 | `0x060028C7` |
| `Connect` | 79562 | `0x060028D1` |
| `WriteBuffer` | 79563 | `0x060028D2` |
| `Send` | 79564 | `0x060028D3` |
| `Reconnect` | 79566 | `0x060028D5` |
| `ReceivePayload` | 79580 | `0x060028E3` |
| `setBufferInt` | 79583 | `0x060028E6` |
| `getBufferInt` | 79584 | `0x060028E7` |

`InitAllMsgType` has two declared parameters, named `fields` and `ignoreOutputType`, in the metadata ParameterDefinition table. Its native RVA in the original Build ID is not yet established; the metadata index/token alone is not a native address.

## Existing native TCP framing findings

The client sends a frame with:
- bytes 0–3: total frame length, big-endian 32-bit;
- bytes 4–7: message ID, big-endian 32-bit;
- bytes 8 onward: serialized message body.

The send path serializes the message body through the `MessageBase.WriteTo` virtual slot (vtable offset `0x1B8`), obtains the ID through `MessageBase.get_MessageID` (vtable offset `0x1A8`), writes the length and ID into the frame header, then passes the assembled buffer to the network send path.

The receive path reads the same big-endian header, rejects lengths below 8 and above `0x40000` (262144), extracts the body at offset 8, and dispatches message ID plus body to the message parser.

The parser dispatch routine previously mapped at RVA `0x12BF144` performs registry/dictionary lookup and invokes the registered parser/constructor for the message ID. The complete registry and numeric message IDs remain unresolved.

## Evidence boundaries

Confirmed:
- The seven protocol-related labels above are FieldDefinition entries, not MethodDefinition entries.
- `GOEGame.TcpClient.InitAllMsgType` metadata index, token, owner, and parameter names.
- Original build TCP frame layout, byte order, size checks, serializer/ID virtual slots, and parser dispatch as documented in the native analysis.

Not yet confirmed:
- Declaring TypeDef and runtime meaning of the seven protocol-related fields.
- Numeric message IDs for login, account reconnect, ping, or wake-up.
- Native RVA for `TcpClient.InitAllMsgType` in Build ID `bae1389691c47de697b63f1f1108ba7e33892ecc`.
- Exact login handshake order, ping interval, reconnect policy, and payload fields.

Newer-build strings such as `C2SHeartbeatRequest` and `HandleHeartbeatResponse` are deliberately excluded from native conclusions because their source artifact has a different Build ID.
