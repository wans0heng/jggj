# 2026-12-19 — Reconcile Functions.Net.Send binding evidence

## Finding

A prior report in this repository already directly established the delegate assignment: analysis/2026-12-17-functions-net-send-binding-confirmed.md

It records native ARM64 disassembly of GOEGame.NetMod.Start() at RVA 0x12CD954. Around RVA 0x12CDB44–0x12CDBA4, the code:
1. Loads the GOEGame.Functions.Net static-fields pointer (global TypeInfo slot 0x32A105B8, static-fields pointer at class offset +0xB8).
2. Reads the delegate at static-field offset +0x30, identified by dump.cs as Functions.Net.Send (Action<MessageBase>).
3. Constructs/combines a delegate using the NetMod.Send method metadata and the NetMod instance.
4. Stores the resulting delegate back to the same static field at offset +0x30 (instruction at 0x12CDBA4: str x0, [x9, #0x30]).

The associated native method mappings are NetMod.Start RVA 0x12CD954, NetMod.Send RVA 0x12CE380, TcpClient.Send RVA 0xFAD044, TcpClient.WriteBuffer RVA 0xFACE18.

Combined with ILRuntime method-body evidence that LoginMod.OnCSLogin() invokes Functions.Net.Send.Invoke(req), this closes the static client-side delegate-to-socket path: LoginMod.OnCSLogin → Functions.Net.Send → NetMod.Send → TcpClient.Send → WriteBuffer.

## Reconciliation with later reports

The 2026-12-19 report cslogin-delegate-and-ci-state-reconciliation.md described the binding as unresolved. That statement is superseded by the older direct assignment-site report above and should not be repeated as a current gap.

The separate report netmod-start-dispose-safeaction-subscriptions.md discusses SafeAction subscriptions at offsets +0x08/+0x20/+0x28. Those event subscriptions are distinct from the delegate assignment at +0x30; they do not invalidate the direct Send-field assignment evidence.

## Remaining gaps

- The protobuf message ID for Message.CSLogin must be confirmed independently; do not assume 30101 from class name.
- Confirm exact protobuf field numbers and compatibility with the Kotlin server decoder.
- No real-device trace yet proves the client sent the frame, the server received it, or the client accepted the response.
- HTTP roleList Authorization Bearer header and account-password-to-ticket client integration remain separate unresolved items.
- GameState transition after server selection and the complete role query/create/login response chain still need runtime verification.

## Scope

Static evidence reconciliation only. No APK build, deployment, or device login test. Authentication requirements remain unchanged: no passwordless UID login, no arbitrary UID fallback, and roleList remains Bearer-short-ticket-only.
