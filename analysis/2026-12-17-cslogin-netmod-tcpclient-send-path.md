# 2026-12-17 — CSLogin send path reaches NetMod.Send and TcpClient.Send

Branch: `server-0.5.2-client-test-gateway`

## Confirmed path

The ILRuntime script analysis already established:

`LoginMod.OnCSLogin()` constructs `GOEGame.Message.CSLogin`, reads `GOEGame.Functions.Net.Send`, and invokes the `Action<MessageBase>` delegate with the request.

Native IL2CPP symbols and disassembly now confirm the downstream implementation:

- `GOEGame.NetMod$$Send` is at RVA `0x12CE380` (script.json address 19719040).
- The method loads its `_client` instance field and, on the connected/send-allowed branch, calls `GOEGame.TcpClient.Send(MessageBase)` at RVA `0xFAD044`.
- `GOEGame.TcpClient.WriteBuffer(IMessage)` is at RVA `0xFACE18`.
- The TCP client uses an 8-byte message header: 4-byte length + 4-byte message ID. The send implementation builds the framed buffer and queues it for socket transmission; see `goegame-tcpclient-connect-send-receive.txt` around the WriteBuffer and Send disassembly.

Relevant independent metadata:
- dump.cs identifies NetMod.Send at RVA 0x12CE380 and TcpClient.Send at RVA 0xFAD044.
- script.json maps 0x12CE380 to `GOEGame.NetMod$$Send`.
- Existing native disassembly shows the call from NetMod.Send to TcpClient.Send.

## What is not yet proven

This closes the downstream send implementation, but it does **not yet prove the assignment site** that stores `NetMod.Send` into `GOEGame.Functions.Net.Send` (static field offset +0x30). The ILRuntime `Functions.Net.Send.Invoke(req)` call and the existence of `NetMod.Send` are not, by themselves, proof of the delegate binding.

Next trace target: `NetMod.Init` / module initialization and the static field writer for `Functions.Net.Send`. Then confirm message-ID mapping and the server's 30101 decoder independently.

## Verification boundary

This is static analysis of the supplied client binary and ILRuntime assemblies. It does not establish that a device runtime actually connected or that the test server accepted a CSLogin packet.
