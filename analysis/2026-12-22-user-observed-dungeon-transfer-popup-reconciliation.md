# 2026-12-22 — user-observed “副本内不能传送” popup: reconcile against source

Branch: `server-0.5.17-protocol-repair`

## New user evidence

The user reports that after tapping **确定** on the prompt showing `消耗1金子`, the client displays `在副本内` / `副本内不能传送` (user's wording). This is more specific than the earlier generic transfer-failure hypothesis.

## Reconciliation with recovered client source

The known `TransferMod.GetIsTransfer` gate checks current `SceneConf.isTransfer`. Its source logs `当前场景不允许传送` and localization key `133006` maps to `当前场景不可以传送`. This is **not** the same wording as `副本内不能传送`.

The recovered source/config also says:
- ordinary scene 301: `gameplayType=0`, `isTransfer=1`;
- dungeon scenes such as 8020–8025: `gameplayType=48`, `isTransfer=0`;
- `SceneMod.SceneType` is derived from the active local `ConfScene.gameplayType`, selected using DStage scene SN and committed during scene entry;
- DStage field 5 is ordinary line number, not a dungeon flag;
- the transfer gate does not inspect `DungeonMod.Active` or a dungeon instance ID.

Therefore, if the actual current scene is 301 and the correct scene-301 config is active, the built-in `isTransfer` gate should allow transfer. The observed dungeon wording likely comes from a different client/UI gate, a client patch extension, or a mismatch in active scene/config/client build. It must not be casually equated with localization 133006.

## Evidence-based status

- The user's confirmation button tap is established.
- The server capture has no inbound 30366, so the standard transfer handler is not reached.
- The unknown IDs 30227 / 61368 / 61369 are lifecycle messages, unrelated to transfer.
- Earlier server log indicates scene 301, line 1 at capture time; it does not by itself prove the client still had active local SceneConf 301 at the exact tap.
- No evidence justifies changing server transfer allowlists, line IDs, dungeon handling, or currency debit.

## Next action

Trace the exact popup string in the exact installed APK/resource bundle and identify its call site. Also extract the active `ClientPatch.bytes` from that same APK and inspect whether an extension overrides `BlockSceneTransfer`. Correlate the popup timestamp with client logcat and the server's last 60001 scene-entry payload.

If the exact installed APK is not available, request its version/build identity and the client log around the popup rather than inferring from a different decompilation artifact.

No runtime code, APK, server policy, currency, inventory, item, equipment, task, or line/dungeon behavior was changed.
