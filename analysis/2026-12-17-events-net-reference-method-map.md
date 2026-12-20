# GOEGame.Events.Net full-image reference method map

Date: 2026-12-17

Client ARM64 libil2cpp Build ID: `bae1389691c47de697b63f1f1108ba7e33892ecc`.

## Method mapping

The full-image disassembly scan found 24 true references to the `GOEGame.Events.Net` static-fields slot at `0x324D3A0`. The two additional loose matches were false positives: they loaded `0x324D000 + 0xC0`, not `+0x3A0`. Reference RVAs were mapped to containing methods using the local IL2CPP `ScriptMethod` address index.

| Method | Event field access | Interpretation |
| --- | --- | --- |
| `GOEGame.ServerTimeMod.Update` RVA `0xE7BA08` | `+0x28` | `CSPing` invocation |
| `GOEGame.WebTask.OnEnable` RVA `0xEE1D48` | `+0x08` | Adds `OnConnectFailed` callback |
| `GOEGame.WebTask.OnDisable` RVA `0xEE1E60` | `+0x08` | Removes `OnConnectFailed` callback |
| `GOEGame.WebTask.showDialog` RVA `0xEE2760` | `+0x38` | `OnConnectWebFailed` invocation |
| `GOEGame.WebTask.resetDownload` RVA `0xEE2810` | `+0x50` | `HideLoading` invocation |
| `GOEGame.NetMod.Reconnect` RVA `0x12CE1A8` | `+0x50` | `HideLoading` invocation |
| `GOEGame.NetMod.Close` RVA `0x12CE230` | `+0x08` | `OnConnectFailed` invocation |
| `GOEGame.NetMod.Remove` RVA `0x12CE314` | `+0x08` | `OnConnectFailed` invocation |
| `GOEGame.NetMod.Send` RVA `0x12CE380` | `+0x10` | `OnSendMsg` invocation |
| `GOEGame.NetMod.onTcpClientConnected` RVA `0x12CE70C` | `+0x18` or `+0x20` | `CSLogin` or `CSAccountReconnect` invocation, selected by another object's state |
| `GOEGame.NetMod.onTcpClientConnectFailed` RVA `0x12CE798` | `+0x08` | `OnConnectFailed` invocation |
| `GOEGame.NetMod.OnApplicationPause` RVA `0x12CE94C` | `+0x28`, `+0x30` | `CSPing` / `CSClientWakeUp` invocation paths |

These field names/offsets come from the IL2CPP dump's `GOEGame.Events.Net` declaration. The native instructions show reads/invocations for these consumers.

## CSLogin registration result

Across the true `0x324D3A0` references, the only confirmed native `SafeAction.op_Addition` call is `GOEGame.WebTask.OnEnable`, which subscribes to `OnConnectFailed` at `+0x08`. The `CSLogin` field at `+0x18` appears in `NetMod.onTcpClientConnected` as an invocation target, but no matching assignment/addition site to `+0x18` has been identified in the full-image xref set.

The dump's `GOEGame.Events.Net` declaration lists fields only and no explicit static constructor. This strengthens the hypothesis that `CSLogin` is left at its default empty value in this build unless another indirect/reflection/managed-patch path populates it. This is not proof that no indirect path exists.

Practical implication: the current server's `CS_LOGIN=30101` handler may never be reached because the client-side `CSLogin` callback is not visibly wired. Before adding more server-side gameplay messages, identify any indirect assignment or external patch that populates `Events.Net.CSLogin`, or establish whether a client patch must wire this event.

## Evidence limits

This is static analysis. It does not prove that the callback is empty at runtime, that a TCP connection succeeds, or that the client accepts any server reply.
