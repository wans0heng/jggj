# 2026-12-22 — PAID_TRANSFER (203310 world-map immediate flight) protocol compatibility

Branch: `server-0.5.17-protocol-repair`

## Confirmed client payload

In the recovered client `GOEGame/TransferMod.cs`, `OnCSTransfer()` maps `TransferClientType.PaidTransfer` to `TransferType.PAID_TRANSFER`. It serializes:
- field 1: transfer type
- field 2 repeated target list: target scene SN, then X/Y/Z each rounded after multiplying by 100.

The world-map immediate-flight path uses `NPCMod.TransferImmediatly()` and reaches this `PaidTransfer` branch when consuming the ordinary teleport-talisman path. Thus it is not equivalent to the world-map enum type 1 branch.

The supplied original server source `源码/ZxGame/Scene.cs` documents the transfer enum values, including `11=PAID_TRANSFER`, and its original `HandleTransfer` obtains the target scene from the first repeated target value. It validates scene existence/type and spawn data, then transfers to the scene entry point. It does not consume the coordinate tail in that handler.

## Confirmed Kotlin mismatch

Before this change, `MapTransferPolicy.targetSceneSn()` accepted only types 1 and 2. The Kotlin `CS_TRANSFER` handler therefore rejected type 11 as an unsupported transfer type, even though the client sends type 11 for immediate paid flight. This was a real server-side compatibility defect independent of the earlier client-side no-30366 observation.

## Changes made

- Added `PAID_TRANSFER = 11` to `MapTransferPolicy`.
- Accepted type 11 when extracting the target scene from `TargetList[0]`; coordinate tail remains ignored, matching the supplied original server `HandleTransfer` behavior that uses the configured scene entry point.
- Updated rejection-reason classification so type 11 is not mislabeled unsupported.
- Added regression coverage for type 11 with a four-integer target list and empty target list.

Commits:
- `115e33c89b54cf7ad9493953c20b65f982038802` — policy accepts PAID_TRANSFER.
- `18f27911f399fbba11ee356334704f65033f903c` — regression test.
- `2d2d55abb06af0b27fe881d7113821861db0ab6c` — accurate rejection reason.

## Limits / next verification

This fixes the server's handling **after a 30366/type-11 request arrives**. It does not by itself explain the earlier log with zero 30366 frames, because that indicates a separate client-side gate may have stopped that particular attempt before sending.

No APK build or Actions test result is claimed here. No main-branch change. No task, equipment, or item business logic was changed. The earlier separate change removing automatic 203310 grants to role 1 remains in the same working branch.
