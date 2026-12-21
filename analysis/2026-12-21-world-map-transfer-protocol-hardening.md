# 2026-12-21 World-map transfer protocol hardening

Branch: `server-0.5.17-protocol-repair`

## Evidence from supplied session log

The complete supplied `日志1(1).txt` session (201 lines) was read. It shows:
- TCP session accepted and role entered scene 301.
- Automatic ClientPatch diagnostic request 65001 and reply 65002 succeeded.
- Movement and scene-object requests continued normally.
- No inbound 30366 occurs in this captured session.

This does not prove a failed map click occurred during that session. It only establishes that this particular captured TCP session contains no map-transfer request.

## Code issue found and fixed

Before this change, the server read `TargetList[0]` as a scene SN for every `CSTransfer` type. The original C# protocol uses different TargetList layouts for different transfer types. In particular:
- `WORLD_MAP_TRANSFER = 1`: TargetList contains the target scene SN.
- `TELEPORTER_TRANSFER = 2`: TargetList contains a scene SN but is a distinct transfer mode.
- `SWITCH_LINE_TRANSFER = 4`: TargetList contains a line identifier.
- `SPECIAL_SCENE = 5`: TargetList contains scene SN and line.

Treating every type as a world-map scene transfer risks misrouting other transfer modes.

### Changes

- Added `MapTransferPolicy` to decode a target scene only for type 1 (world-map transfer).
- Other transfer types now receive the existing 30367 rejection instead of being silently treated as a world-map transfer.
- Added explicit diagnostic logging: current scene, transfer type, full target list, decoded target, and rejection reason.
- Retained the existing verified target allowlist 301–306 and spawn-index requirement. No unverified ordinary map or dungeon was opened.
- Added unit tests for transfer-type separation, empty/invalid targets, supported scene gating, and verified spawn data gating.

## Validation

- Commit with code and tests: `93274fdd3f3f733986c40e0d11c2a16846a71ef1`.
- GitHub Actions validation run: `50712339613`.
- Android app build run: `50712339581`.
- At report creation both runs were queued; results must be checked before claiming build/test success.

## Remaining blocker

The original user-reported map-click failure is not reproduced in the supplied logs. The next decisive observation is whether a real map click emits inbound 30366:
- no 30366: investigate client-side selected-target config/resource readiness and UI gate;
- 30366 with type 1: use the new log to see target SN and whether verified server scene data permits it.

No real-device test has been performed by this change.
