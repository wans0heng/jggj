# NetMod control-event owner: GOEGame.Functions.Net

Date: 2026-12-17

Client build ID: `bae1389691c47de697b63f1f1108ba7e33892ecc`.

## Finding

The three SafeAction subscriptions performed by `GOEGame.NetMod.Start()` at RVAs `0x12CDBE0`, `0x12CDC28`, and `0x12CDC70` update fields at offsets `+0x08`, `+0x20`, and `+0x28` of the same static event object. The matching removals in `NetMod.Dispose()` at `0x12CE01C`, `0x12CE064`, and `0x12CE0AC` operate on those same offsets.

The IL2CPP dump declares `GOEGame.Functions.Net` (TypeDefIndex 10761) with:
- `+0x00`: `Connect`
- `+0x08`: `ReConnect`
- `+0x10`: `ReturnToLogin`
- `+0x18`: `ReturnToServerList`
- `+0x20`: `CloseConnect`
- `+0x28`: `RemoveConnect`
- `+0x30`: `Send`
- `+0x38`: `CheckSendOfflineServer`

The three field offsets match exactly. Therefore the static slot used by these Start()/Dispose() references, `0x32A105B8`, is a high-confidence mapping to the `GOEGame.Functions.Net` TypeInfo/static-fields slot.

## Delegate method-info pointer slots

The delegate-construction calls pass method-info pointers loaded from these global slots:
- ReConnect subscription: `0x329DCE8`
- CloseConnect subscription: `0x32663C8`
- RemoveConnect subscription: `0x328B960`

The names represented by those method-info slots are not yet resolved. Do not infer the delegate target method names from the event field names.

## Distinguish two different Net classes

`GOEGame.Functions.Net` is the control/event surface used by NetMod for connection lifecycle commands.

It is distinct from `GOEGame.Events.Net` (TypeDefIndex 10782), whose fields include:
- `+0x08`: `OnConnectFailed`
- `+0x18`: `CSLogin`
- `+0x20`: `CSAccountReconnect`
- `+0x50`: `HideLoading`

The latter is mapped to a different global slot, `0x324D3A0`, based on independent field cross-references. The two static classes must not be conflated simply because both are named `Net`.

## Relevance to login path

This resolves the control event owner and the connection lifecycle hooks, but it does not identify the callback that populates `GOEGame.Events.Net.CSLogin`, nor does it prove that a `CSLogin` message (30101) is sent. The next target remains the delegate write/addition to `GOEGame.Events.Net` field `+0x18`, followed by tracing that delegate to the protobuf message send path.

Static analysis only; no live client runtime success is implied.
