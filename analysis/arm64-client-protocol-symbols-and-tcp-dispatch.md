# Original ARM64 client: protocol symbols and TCP dispatch

Target build is the original APK's ARM64 `libil2cpp.so`, Build ID `bae1389691c47de697b63f1f1108ba7e33892ecc`, paired only with its own `Metadata/global-metadata.dat` (metadata v27). Do not mix addresses or symbol mappings from the newer Build ID `2dcf30505fbe6a451a9abe1a580797f535fd9d2b`.

## Newly recovered from the original metadata

The original `global-metadata.dat` contains the following exact method-name strings adjacent in the metadata string heap:

- `OnSendMsg`
- `CSLogin`
- `CSAccountReconnect`
- `CSPing`
- `CSClientWakeUp`
- `OnConnectWebFailed`
- `OnNetworkReconnect`

The names occur in the `GOEGame.Functions`-adjacent symbol region, not in the SDK callback symbol region. This is strong evidence that the original client has explicit game-side handlers or message-related methods for login, account reconnect, ping, and client wake-up. The string heap alone does **not** establish their method signatures, message IDs, payload schema, or exact call order. In particular, do not equate these names with protobuf class names or assign numeric IDs without resolving the metadata method definitions and registration code.

The same original metadata string heap contains `MsgDef` and `MsgParser` in the GOEGame message namespace region. The original metadata also contains `TcpClient`. This confirms these are symbols in the target build; it does not by itself resolve the `InitAllMsgType` native RVA.

## Existing native TCP framing findings (same original build)

The client sends a frame with:
- bytes 0–3: total frame length, big-endian 32-bit;
- bytes 4–7: message ID, big-endian 32-bit;
- bytes 8 onward: serialized message body.

The send path serializes the message body through the `MessageBase.WriteTo` virtual slot (vtable offset `0x1B8`), obtains the ID through `MessageBase.get_MessageID` (vtable offset `0x1A8`), writes the length and ID into the frame header, then passes the assembled buffer to the network send path.

The receive path reads the same big-endian header, rejects lengths below 8 and above `0x40000` (262144), extracts the body at offset 8, and dispatches message ID plus body to the message parser.

The parser dispatch routine at RVA `0x12BF144` performs registry/dictionary lookup and invokes the registered parser/constructor for the message ID. The complete registry and numeric message IDs remain unresolved.

## What this narrows down

The original client exposes four especially relevant game-side message names: `CSLogin`, `CSAccountReconnect`, `CSPing`, and `CSClientWakeUp`. These provide concrete targets for the next metadata/native cross-reference pass. The likely next steps are to resolve each method's metadata token and native method pointer, then inspect the registry population path and the call sites that construct/send these messages.

## Evidence boundaries

Confirmed:
- Exact symbol strings above exist in the original build's metadata.
- Original build TCP frame layout, byte order, size checks, serializer/ID virtual slots, and parser dispatch are established by the original ARM64 disassembly and metadata mapping.

Not yet confirmed:
- Numeric message IDs for any of the four message names.
- Whether these names are protobuf message types, handlers, or helper methods (the string neighborhood points to GOEGame.Functions; signatures are required).
- Exact login handshake order, ping interval, reconnect policy, and payload fields.
- Native RVA for `TcpClient.InitAllMsgType`.

Newer-build strings such as `C2SHeartbeatRequest` and `HandleHeartbeatResponse` were deliberately excluded because their source artifact has a different Build ID.
