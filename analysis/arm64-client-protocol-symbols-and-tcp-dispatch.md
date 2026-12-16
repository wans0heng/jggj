# Original ARM64 client: protocol symbols and TCP dispatch

Target build is the original APK's ARM64 `libil2cpp.so`, Build ID `bae1389691c47de697b63f1f1108ba7e33892ecc`, paired with metadata v27. The metadata SHA-256 is `4f12715da172220099cec072cea98a36b8ba869b4c8af5d2a7d3dea2a64e88fd`. The same metadata file is present beside the newer ARM64 binary, but native addresses from that newer Build ID `2dcf30505fbe6a451a9abe1a580797f535fd9d2b` must not be mixed into this target's native analysis.

## Correction and resolution: protocol labels are callback fields

A direct scan of the metadata MethodDefinition table found **no method definitions** named `CSLogin`, `CSAccountReconnect`, `CSPing`, or `CSClientWakeUp`. They are FieldDefinition entries, and their declaring type is now resolved as `GOEGame.Events.Net` (TypeDef index 10782).

Evidence:
- TypeDef 10782 is named `Net` in namespace `GOEGame.Events`.
- Its field range begins at FieldDefinition index 45645.
- The next TypeDef, index 10783 (`GOEGame.Events.UI`), begins its field range at index 45656.
- Therefore the 11 fields 45645–45655 belong to `GOEGame.Events.Net`.

Relevant fields in that range:

| Field index | Field name | Metadata type index |
|---:|---|---:|
| 45647 | `OnSendMsg` | 11099 |
| 45648 | `CSLogin` | 23479 |
| 45649 | `CSAccountReconnect` | 23479 |
| 45650 | `CSPing` | 23479 |
| 45651 | `CSClientWakeUp` | 23479 |
| 45652 | `OnConnectWebFailed` | 11087 |
| 45653 | `OnNetworkReconnect` | 11097 |

These are event/callback fields grouped in `GOEGame.Events.Net`, not proven message classes or methods. The shared type index 23479 for the four `CS*` fields is consistent with a shared callback/delegate type, but the delegate signature and invocation sites still need to be resolved. This is a more precise interpretation than the earlier provisional classification.

## TcpClient method metadata recovered

The metadata MethodDefinition table identifies `GOEGame.TcpClient` as declaring type index 10690. Its 36 methods include:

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
- The `CSLogin`, `CSAccountReconnect`, `CSPing`, and `CSClientWakeUp` labels are fields on `GOEGame.Events.Net`, not MethodDefinition entries.
- `GOEGame.TcpClient.InitAllMsgType` metadata index, token, owner, and parameter names.
- Original build TCP frame layout, byte order, size checks, serializer/ID virtual slots, and parser dispatch as documented in the native analysis.

Not yet confirmed:
- Delegate signature and call sites for the `GOEGame.Events.Net` callback fields.
- Numeric message IDs for login, account reconnect, ping, or wake-up.
- Native RVA for `TcpClient.InitAllMsgType` in Build ID `bae1389691c47de697b63f1f1108ba7e33892ecc`.
- Exact login handshake order, ping interval, reconnect policy, and payload fields.

Newer-build strings such as `C2SHeartbeatRequest` and `HandleHeartbeatResponse` are deliberately excluded from native conclusions because their source artifact has a different Build ID.
