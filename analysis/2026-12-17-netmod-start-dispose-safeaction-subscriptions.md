# NetMod.Start SafeAction subscriptions are distinct from Events.Net login dispatch

Date: 2026-12-17

Client build:
- libil2cpp Build ID: `bae1389691c47de697b63f1f1108ba7e33892ecc`
- ARM64 client image analyzed from run40 artifact.

## Confirmed method boundaries

From `il2cpp/dump.cs`, TypeDefIndex 10657 (`GOEGame.NetMod`):
- `.ctor()`: RVA `0x12CD7A8`
- `Init()`: RVA `0x12CD8C8`
- `Start()`: RVA `0x12CD954`
- `Update()`: RVA `0x12CDD08`
- `Dispose()`: RVA `0x12CDDF0`
- `Reconnect()`: RVA `0x12CE1A8`
- `Close()`: RVA `0x12CE230`
- `Remove()`: RVA `0x12CE314`
- `onTcpClientConnected()`: RVA `0x12CE70C`

## Start() subscriptions

Within `NetMod.Start()`, three calls to `Utils.SafeAction.op_Addition(SafeAction, Action)` are visible:

| Call site | Target |
| --- | --- |
| `0x12CDBE0` | `0x15A3194` |
| `0x12CDC28` | `0x15A3194` |
| `0x12CDC70` | `0x15A3194` |

For each call, the resulting SafeAction is written back into the nested event object reached through the static slot at `0x32A105B8`, then dereferenced through `+0xB8`. The updated fields are:
- `+0x08` at `0x12CDBEC`
- `+0x20` at `0x12CDC34`
- `+0x28` at `0x12CDC88`

The call arguments show a delegate is created from a method-info slot and the NetMod instance; the exact delegate target names and owning event type are not established by this excerpt alone.

## Dispose() cleanup

Within `NetMod.Dispose()`, three calls to `Utils.SafeAction.op_Subtraction(SafeAction, Action)` appear:

| Call site | Target |
| --- | --- |
| `0x12CE01C` | `0x15A322C` |
| `0x12CE064` | `0x15A322C` |
| `0x12CE0AC` | `0x15A322C` |

The updated fields are again `+0x08`, `+0x20`, and `+0x28` of the same nested event object. This matches the Start/Dispose subscribe-unsubscribe lifecycle.

## Important distinction from GOEGame.Events.Net

The previously established high-confidence mapping for static slot `0x324D3A0` is `GOEGame.Events.Net`. Its independently cross-referenced fields include:
- `+0x08`: `OnConnectFailed`
- `+0x18`: `CSLogin`
- `+0x20`: `CSAccountReconnect`
- `+0x50`: `HideLoading`

The three Start/Dispose subscription sites above instead operate on the separate slot `0x32A105B8` and nested offsets `+0x08/+0x20/+0x28`. They must not be used as evidence that those methods subscribe to `GOEGame.Events.Net.CSLogin`.

## Next reverse-engineering targets

1. Resolve the static TypeInfo represented by slot `0x32A105B8` and its nested object at `+0xB8`.
2. Resolve the three method-info slots used to create delegates at the Start() subscription sites.
3. Separately locate writes/additions to `GOEGame.Events.Net` static field `+0x18` (`CSLogin`) and identify its delegate target.
4. Trace that target to the actual construction/send path for message ID `30101`.

## Evidence limits

This is static ARM64/IL2CPP evidence only. It does not prove a live TCP connection, that the client invokes `CSLogin`, or that the test server's `30102` reply is accepted.


## Delegate MethodInfo slots (addresses recovered, names unresolved)

The three delegate-construction sequences in `Start()` load the third argument from these global slots before calling the common helper at `0x16FDBF0`:

| Delegate creation call site | MethodInfo pointer slot | Call |
| --- | --- | --- |
| `0x12CDBD0` | `0x329DCE8` | `0x16FDBF0` |
| `0x12CDC18` | `0x32663C8` | `0x16FDBF0` |
| `0x12CDC60` | `0x328B960` | `0x16FDBF0` |

These are the next concrete targets for metadata-usage resolution. The method names are intentionally left unresolved: the current `script.json` dump does not directly map these runtime global-slot VAs to a named method. Do not infer the callback names from the SafeAction field offsets.


## Owning event type resolved: GOEGame.Functions.Net

The dump declares `GOEGame.Functions.Net` (TypeDefIndex 10761) with these static fields:

- `Connect` at `+0x00`
- `ReConnect` at `+0x08`
- `ReturnToLogin` at `+0x10`
- `ReturnToServerList` at `+0x18`
- `CloseConnect` at `+0x20`
- `RemoveConnect` at `+0x28`
- `Send` at `+0x30`
- `CheckSendOfflineServer` at `+0x38`

The three Start() writes and Dispose() removals line up exactly with `ReConnect`, `CloseConnect`, and `RemoveConnect`. This upgrades the owning type of the static slot `0x32A105B8` to a high-confidence mapping of `GOEGame.Functions.Net` TypeInfo/static-fields slot.

This also clarifies the architecture:
- `GOEGame.Functions.Net` is the control/event surface used to tell NetMod to reconnect, close, or remove its connection.
- `GOEGame.Events.Net` is a separate event surface containing `CSLogin`, `CSAccountReconnect`, connection-failure notification, and loading events.
- Do not conflate the two static classes despite both being named `Net`.

The exact delegate target method names for the three `Functions.Net` subscriptions remain unresolved. The static field names are confirmed from the dump and the field offsets written by Start()/Dispose().
