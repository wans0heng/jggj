# 2026-12-21 Map transfer: eliminate current ClientPatch as the blocker

Branch: `server-0.5.17-protocol-repair`

## Finding: the recovered active DiagnosticPatch does not override the transfer hook

The repository's earlier audit of the APK-matched ClientPatch assembly (SHA-256 `17b1635fb6faf655ec9fc9bda1b4c44fbdc4e84724b639c3624336d4a35bb19b`) records that `PatchEntry.Initialize()` installs `DiagnosticPatch`.

The recovered `DiagnosticPatch` override inventory contains only:
- `OnGatewayLogin`
- `ResetGatewayLogin`
- `RewriteDirectoryUrl`
- `PrepareCharacterQuery`
- `ResolveCharacterSelection`
- `OnRoleReady` (sends diagnostic 65001 after role entry)

It does not contain a `BlockSceneTransfer()` override. Therefore the currently identified active ClientPatch falls through the base PatchHost null/default behavior for this hook, which returns false. There is no evidence that this patch blocks map transfer. Do not spend further time treating this ClientPatch as the leading cause unless a different installed assembly is identified.

Reference audit: `analysis/2026-12-17-clientpatch-entry-no-server-selection-hook.md`, `analysis/2026-12-17-clientpatch-gateway-connect-handoff-audit.md`, and `analysis/2026-12-17-server-0.5.11-clientpatch-test-reply.md`.

## Existing server log evidence

The supplied 2026-12-18 22:56:50–22:57:49 session:
- logged in and entered scene 301;
- received the automatic ClientPatch diagnostic request 65001 and returned 65002;
- continued normal movement and scene-object traffic;
- contains no inbound message 30366 anywhere in this session.

This proves only that no map-transfer request reached the server during this captured session. It does not prove that the user tapped the map-transfer UI during that exact session, so it is not a reproduction of the reported failure.

## Current map-transfer gate status

- Original scene 301 has `isTransfer=1`; the built-in client current-scene gate should pass there.
- The current ClientPatch implementation does not supply a transfer veto.
- The original client still requires the selected target ConfScene record and its scene resource to be loaded before sending 30366.
- If 30366 reaches the server, the current server accepts only targets 301–306 with verified spawn data and entry points. Other ordinary-map targets remain unverified and must not be added based only on `conf_Scene`.

## Next diagnostic split

1. Capture the server log for the exact session in which the user taps a destination on the world map.
2. If no `TCP 收到 msgId=30366` appears, inspect target scene config/resource loading and any other original-client UI preconditions. The active DiagnosticPatch is no longer the leading suspect.
3. If 30366 appears, decode `TransferType` and target SN. For world-map transfer, expected values are type 1 and one target scene SN. Then compare the target with the server's verified spawn/index/entry-point coverage.
4. Keep ordinary maps and dungeon scenes distinct; do not broaden the allowlist without the matching original spawn data and entry point.

No application code or transfer allowlist was changed in this audit. No real-device reproduction was performed.
