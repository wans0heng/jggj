# 2026-12-22 — resolve unknown IDs from paid map-transfer capture

Branch: `server-0.5.17-protocol-repair`

## User-confirmed reproduction

The user confirmed they pressed **确定** on the paid world-map transfer prompt. The screenshot reads: `您的传送符不足，是否消耗1金子直接传送至目标点？`. The capture in `99.txt` is therefore a map-transfer-only reproduction.

## Exact client protocol identities recovered

The historical original-client analysis artifact (Actions artifact ID `17065253225`, previously reviewed and hash-identified in `analysis/2026-12-22-actions-client-map-transfer-source-review.md`) contains generated protobuf classes and the server message receiver registry.

- **30227 = CSClientWakeUp**, not a paid-transfer request. Its protobuf payload contains field 1 `sceneId` (int64). The server receiver registers 30227 to `SceneMsgHandler.OnCSClientWakeUp`; that handler calls `sceneRole.Reconnect()`. The observed payload `08AD82808010` is a field-1 varint and is consistent with this message shape. The repeated 30227 entries must not be interpreted as transfer attempts.
- **61368 = CSEnterBackground**, an empty client message.
- **61369 = CSLeaveBackground**, an empty client message.

Thus 61368/61369 are app foreground/background lifecycle signals, not map-transfer messages. Their temporal proximity to the map interaction was coincidental or reflects application lifecycle changes; it does not establish transfer semantics.

## Reconciliation with the actual transfer protocol

The recovered `CSTransfer.cs` defines **30366** as the client transfer request. Field 1 is the transfer type enum; field 2 is repeated int32 target list. For world-map transfer, the client code sets `WORLD_MAP_TRANSFER=1`, adds the target scene SN, and sends 30366.

The existing 99.txt capture has no inbound 30366 and no 30367 response. Therefore, even though the user pressed 确定, the server did not receive the standard transfer request in this capture. The three unknown IDs initially prioritized are now resolved and should be removed from the transfer-candidate list.

## Next investigation target

Inspect the client-side world-map paid-transfer confirmation callback and its pre-send conditions, especially:
1. the exact callback wired to the dialog's 确定 button;
2. the route from that callback to `TransferMod.GoToTaregtScene` / `OnCSTransfer`;
3. whether the target `ConfScene` is loaded;
4. the actual current `SceneConf.isTransfer` value at callback time;
5. whether a patch hook or team-follow branch returns before `Net.Send(CSTransfer)`.

The already-reviewed transfer source establishes that `OnCSTransfer` sends 30366 only after patch-hook, target-scene-loaded, and current-scene transfer checks pass. Scene 301 is documented as `isTransfer=1` in the recovered config, so if the live client truly has current scene 301 and that config is loaded, the built-in current-scene gate alone should pass.

Do not change server currency debit, transfer allowlists, generic reply mappings, items, equipment, tasks, or line/dungeon behavior on the basis of these resolved IDs. No runtime code or APK was changed by this source investigation.
