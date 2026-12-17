# Full-image Events.Net SafeAction addition scan

Date: 2026-12-17

Client ARM64 libil2cpp Build ID: `bae1389691c47de697b63f1f1108ba7e33892ecc`.

## Scan method

A GitHub Actions workflow downloaded the original client APK from the repository release, extracted ARM64 `libil2cpp.so`, disassembled the full image with LLVM objdump, and scanned references to the known `GOEGame.Events.Net` static-fields slot:
- page `0x324D000`
- slot offset `0x3A0`
- full slot VA `0x324D3A0`

The scan found 26 static-slot reference sequences. It then searched the full disassembly for calls to `SafeAction.op_Addition` at RVA `0x15A3194` whose preceding code references this Events.Net slot.

## Confirmed SafeAction addition

Exactly one matching `op_Addition` call was found:
- method: `GOEGame.WebTask.OnEnable()`
- method RVA: `0xEE1D48`
- addition call RVA: `0xEE1DE4`
- destination static field offset: `+0x08`

The dump declares `GOEGame.Events.Net.OnConnectFailed` at offset `+0x08`. The disassembly loads the existing SafeAction from `static_fields + 0x08`, combines it with a delegate for the WebTask instance, then stores the result back to `static_fields + 0x08`.

This confirms the static-slot mapping through a direct event subscription and identifies the sole matching native `SafeAction.op_Addition` call found by this scan as the `OnConnectFailed` subscription, not `CSLogin`.

## Important false-positive rejection

A broader neighborhood scan initially reported two stores at offset `+0x18`. Mapping their containing methods using the local IL2CPP `ScriptMethod` address index showed:
- RVA `0x13BDF90`: `UnityEngine.Rendering.Universal.Internal.DeferredLights..cctor`
- RVA `0x1EAA704`: `Cinemachine.CinemachineImpulseManager.AddImpulseEvent`

These are unrelated static objects and are not evidence of writes to `GOEGame.Events.Net.CSLogin`. They are explicitly excluded.

## Current conclusion and limits

- `GOEGame.Events.Net` static slot `0x324D3A0` is confirmed by direct field access and the `WebTask.OnEnable` subscription to `OnConnectFailed`.
- The full-image scan found one native `SafeAction.op_Addition` call referencing this class, and it targets `OnConnectFailed`.
- No confirmed native `CSLogin` (+0x18) subscription or static-field write has been identified yet.
- This does not prove that the field is never initialized: a different write pattern, indirect delegate assignment, generic helper, or managed patch path remains possible.
- Static analysis only; no live client login or server acceptance is established.

## Next step

Enumerate every `0x324D3A0` reference by containing IL2CPP method, then inspect each complete method for direct assignments, indirect stores, and SafeAction invocation/initialization patterns around field `+0x18`.


## Containing-method map for the full static-slot xrefs

A second full-image pass enumerated the unique `adrp 0x324D000` + matching `ldr #0x3A0` references. The instruction addresses were mapped to containing methods using the local IL2CPP `ScriptMethod` address index. The two apparent references in Cinemachine were rejected because their actual load is from `0x324D000 + 0xC0`, not `+0x3A0`; a loose next-instruction match had incorrectly included them.

Confirmed consumers of the `Events.Net` static-fields slot include:

| Method | Event field access | Meaning |
| --- | --- | --- |
| `GOEGame.ServerTimeMod.Update` (RVA `0xE7BA08`) | `+0x28` | `CSPing` invocation |
| `GOEGame.WebTask.OnEnable` (RVA `0xEE1D48`) | `+0x08` | Adds `OnConnectFailed` callback |
| `GOEGame.WebTask.OnDisable` (RVA `0xEE1E60`) | `+0x08` | Removes `OnConnectFailed` callback |
| `GOEGame.WebTask.showDialog` (RVA `0xEE2760`) | `+0x38` | `OnConnectWebFailed` invocation |
| `GOEGame.WebTask.resetDownload` (RVA `0xEE2810`) | `+0x50` | `HideLoading` invocation |
| `GOEGame.NetMod.Reconnect` (RVA `0x12CE1A8`) | `+0x50` | `HideLoading` invocation |
| `GOEGame.NetMod.Close` (RVA `0x12CE230`) | `+0x08` | `OnConnectFailed` invocation |
| `GOEGame.NetMod.Remove` (RVA `0x12CE314`) | `+0x08` | `OnConnectFailed` invocation |
| `GOEGame.NetMod.Send` (RVA `0x12CE380`) | `+0x10` | `OnSendMsg` invocation |
| `GOEGame.NetMod.onTcpClientConnected` (RVA `0x12CE70C`) | `+0x18` or `+0x20` | `CSLogin` or `CSAccountReconnect` invocation, selected by the other object's state |
| `GOEGame.NetMod.onTcpClientConnectFailed` (RVA `0x12CE798`) | `+0x08` | `OnConnectFailed` invocation |
| `GOEGame.NetMod.OnApplicationPause` (RVA `0x12CE94C`) | `+0x28`, `+0x30` | `CSPing` / `CSClientWakeUp` invocation paths |

The field names and offsets come from the IL2CPP dump's `GOEGame.Events.Net` declaration. The native instructions show reads/invocations for these consumers.

## Stronger negative result for CSLogin registration

Across the true `0x324D3A0` references, the only confirmed native `SafeAction.op_Addition` call is the `WebTask.OnEnable` subscription to `OnConnectFailed` at `+0x08`. The `CSLogin` field at `+0x18` appears in `NetMod.onTcpClientConnected` as an invocation target, but no matching assignment/addition site to `+0x18` has been identified in the full-image xref set.

The dump's `GOEGame.Events.Net` declaration lists fields only and no explicit static constructor. This strengthens the hypothesis that `CSLogin` is left at its default empty value in this build unless another indirect/reflection/managed-patch path populates it. It is not proof that no such indirect path exists.

Practical implication: the current server's `CS_LOGIN=30101` handler may never be reached because the client-side `CSLogin` callback is not visibly wired. Before adding more server-side gameplay messages, the next investigation should identify any indirect assignment or external patch that populates `Events.Net.CSLogin`, or establish whether a client patch must wire this event.
