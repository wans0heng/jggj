# 2026-12-17 — Functions.Net.Send binding confirmed in NetMod.Start

Branch: `server-0.5.2-client-test-gateway`

## Finding

The previously unresolved delegate assignment is present in native IL2CPP disassembly for `GOEGame.NetMod.Start()` at RVA `0x12CD954`.

The relevant sequence is around RVA `0x12CDB44–0x12CDBA4`:

1. Load the `GOEGame.Functions.Net` static-fields pointer (TypeInfo global slot `0x32A105B8`, static fields at object offset `0xB8`).
2. Read the existing delegate at static field offset `+0x30`, which dump.cs identifies as `GOEGame.Functions.Net.Send` (`Action<MessageBase>`).
3. Load the method metadata associated with `NetMod.Send`, construct/combine the delegate.
4. Store the resulting delegate back to the same static field at offset `+0x30` (instruction at `0x12CDBA4`: `str x0, [x9, #0x30]`).

The method metadata independently identifies:
- `GOEGame.NetMod$$Start` at RVA `0x12CD954`
- `GOEGame.NetMod$$Send` at RVA `0x12CE380`
- `GOEGame.Functions.Net.Send` as static field offset `0x30` in dump.cs.

This confirms the binding rather than merely inferring it from the two methods existing.

## Closed static call chain

`LoginMod.OnCSLogin()`
→ `GOEGame.Functions.Net.Send.Invoke(CSLogin)`
→ delegate target `GOEGame.NetMod.Send(MessageBase)` (bound in `NetMod.Start`)
→ `GOEGame.TcpClient.Send(MessageBase)` at RVA `0xFAD044`
→ `GOEGame.TcpClient.WriteBuffer(IMessage)` at RVA `0xFACE18`
→ framed TCP send path.

The TCP frame header is 8 bytes: 4-byte length followed by 4-byte message ID.

## Remaining verification

This closes the client-side static delegate-to-socket path. Still to verify independently:
- the precise protobuf message-ID mapping for `GOEGame.Message.CSLogin` (do not infer 30101 from the class name);
- protobuf field numbers and server decoder compatibility;
- a real device run showing the outgoing frame and server receipt/response.

Static analysis does not prove runtime login success.
