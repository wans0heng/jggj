# ARM64 TCP send-frame construction — confirmed

Date: 2026-12-17  
Source: uploaded `sjkwj.zip`, file `sjkwj/lib/arm64-v8a/libil2cpp.so`  
ELF: 64-bit little-endian AArch64  
GNU Build ID: `bae1389691c47de697b63f1f1108ba7e33892ecc`

## Call sequence

The send routine around `0xFAD0F0..0xFAD244` receives a message object in `x21`, an output/backing stream in `x20`, and uses the stream-view object stored at `[x19+0xB0]`.

- `0xFAD130`: reads backing stream length from `[x20+0x18]`.
- `0xFAD134`: computes body length = stream length - 8.
- `0xFAD138`: sets slice offset = 8.
- `0xFAD144`: calls `0x1E006C8` to initialize the stream view.
- `0x1E006C8`: stores backing stream pointer at object offset `+0x10`, total length (body length + 8) at `+0x18`, and slice offset 8 at `+0x1C`.
- `0xFAD154..0xFAD15C`: invokes message-object vtable slot `0x1B8` with the stream view. This is the serialization call corresponding to the client's `WriteTo` pattern.
- `0xFAD168..0xFAD16C`: calls `0x1E00914`, which obtains the backing stream's current Position and adds the view offset. After serialization this is the final frame position/length.
- `0xFAD178..0xFAD180`: invokes a second virtual method on the message object through vtable slot `0x1A8`; in this context it supplies the message identifier, consistent with `MessageBase.MessageID` and receive-side dispatch.
- `0xFAD220..0xFAD23C`: writes the final frame position at offset 0 and message ID at offset 4.
- `0xFAD244`: passes the assembled buffer and frame length into the network send path.

The integer writer at `0xFAD4E4` emits a 32-bit value most-significant byte first. The receive routine reads the same two fields at `0xFAE65C` and `0xFAE66C`, rejects lengths below 8 or above `0x40000`, reads payload at offset 8, and calls message parser `0x12BEE54`.

## Wire format

| Offset | Size | Meaning |
|---:|---:|---|
| 0 | 4 | Total frame length, unsigned 32-bit big-endian; includes header |
| 4 | 4 | Message ID, unsigned 32-bit big-endian |
| 8 | remainder | Serialized message payload |

Receive-side accepted frame length: 8..262144 bytes.

## Confidence and remaining work

- High confidence: 8-byte header, big-endian encoding, payload offset 8, receive length bounds, and message serialization call position.
- High confidence: the value written at offset 0 is the post-serialization stream position; the value at offset 4 is obtained from the message object immediately after serialization and is used as the message ID by the corresponding receive dispatch contract.
## Managed vtable symbols recovered from metadata

The current binary's metadata v27 was parsed directly and matched the message class definitions:

- `GOEGame.Message.MessageBase` is TypeDef index `10754`.
- Its virtual `get_MessageID()` is method index `80167`, metadata token `0x06002B2E`, vtable slot `7`.
- Its virtual `WriteTo(...)` is method index `80168`, metadata token `0x06002B2F`, vtable slot `8`.
- Its virtual `MergeFrom(...)` is method index `80169`, metadata token `0x06002B30`, vtable slot `9`.
- The generated vtable uses 16-byte method/method-info pairs. Slot 7 maps to offset `0x1A8` (base `0x138` + 7×16), and slot 8 maps to offset `0x1B8` (base `0x138` + 8×16).

This directly identifies the send call sites:
- `0xFAD154..0xFAD15C`, vtable offset `0x1B8` = `MessageBase.WriteTo`.
- `0xFAD178..0xFAD180`, vtable offset `0x1A8` = `MessageBase.get_MessageID`.

The same metadata parse identifies the next registration target:
- `GOEGame.TcpClient.InitAllMsgType`: method index `79552`, metadata token `0x060028C7`.
- `GOEGame.Message.MsgParser.Parse`: method index `80175`, metadata token `0x06002B36`.
- `GOEGame.TcpClient` also contains `Connect`, `WriteBuffer`, `Send`, `ReceivePayload`, `setBufferInt`, and `getBufferInt`.

The managed names for the send vtable calls are now confirmed. The next unresolved item is the implementation/RVA of `InitAllMsgType` and its registrations, which should expose the message ID catalogue for login, role selection, heartbeat, and reconnect.
