# Client TCP framing evidence review

Date: 2026-12-18
Source: original Android client APK, arm64-v8a `libil2cpp.so`, Il2CppDumper `script.json`, and GNU AArch64 objdump output.
Workflow run: [50228549912](https://github.com/wans0heng/jggj/actions/runs/50228549912)

## Confirmed from native instructions

### 32-bit buffer integer encoding is big-endian

- `GOEGame.TcpClient$$setBufferInt`, RVA `0x0fad4e4`, writes exactly four bytes at the supplied offset.
- Its loop starts with shift `0x18`, then subtracts eight each iteration, arithmetic-shifts the input value and stores the low byte. The byte order is therefore most-significant byte first (big-endian).
- `GOEGame.TcpClient$$getBufferInt`, RVA `0x0fae994`, reads four bytes at the supplied offset, shifts them by 24, 16, 8, and 0 bits respectively, and accumulates the result. This independently confirms big-endian decoding.
- Both methods perform array bounds checks before accessing the four bytes.

This proves the byte order of this helper pair, not yet which offsets the framing code passes to them.

### Message parsing and serialization path

- `GOEGame.TcpClient$$DealMessage` iterates the receive queue and calls the message parsing path.
- `GOEGame.Message.MsgParser$$Parse` accepts a 32-bit `msgid` and an `ICodedInputStream`, then looks up a registered parser/helper and parses the payload.
- `GOEGame.TcpClient$$WriteBuffer` obtains a send buffer and invokes the generated protobuf `IMessage` serialization path. The inspected instruction window is not sufficient to establish the final header offsets or the exact frame length convention.
- `GOEGame.TcpClient$$InitAllMsgType` iterates reflected fields and registers message parser/type helpers. This supports reflection-driven message registration; it does not by itself identify the complete set of message IDs.

## Not yet established

- Whether the outer TCP frame is `[length][message id][protobuf payload]`, and the exact offsets/widths of those fields.
- Whether the length counts the whole frame, the message ID plus payload, or only payload.
- Whether the message ID is written through the same big-endian helper or another serialization path.
- Whether the receive implementation at the branch target of `ReceivePayload` performs additional buffering, decryption, or framing transformations.
- The current APK's concrete login/role message IDs and complete generated schemas.

## Workflow integrity issue and correction

Two analysis runs overlapped. Run 22 committed the two new helper reports; Run 23 generated the same files from a newer workflow checkout and then hit Git add/add conflicts during rebase. Run 22's files remain on the branch. The workflow has now been updated to serialize future client-analysis runs and to normalize report line separators. It also expands the targeted disassembly set to include the integer helpers, async read methods, package sender, and the `ReceivePayload` branch target.

## Next analysis

1. Inspect the direct `ReceivePayload` branch target and the complete send/read call chain.
2. Trace every call to `getBufferInt` and `setBufferInt` to determine the actual offsets.
3. Expand `CodedInputStream` / `CodedOutputStream` primitive helpers and map generated message registration fields.
4. Only after the above evidence is complete, compare the client framing against the server implementation. Do not change protocol IDs or payload fields based on older client/server builds.
