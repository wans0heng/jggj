# Client movement sync packet layout and ARM64 verification

Date: 2026-12-17

## Binary identity

The disassembly was performed against the original client ARM64 library, with exact GNU Build ID match:
- Build ID: `bae1389691c47de697b63f1f1108ba7e33892ecc`
- APK SHA-256: `0dd75f7b196127c6557a594441510554f4e2e4b28f321254561dcbbc54af8d3f`
- `libil2cpp.so` SHA-256: `49890e50e57c22108d0ef760dbd02832af9d11e6e6833fd4aaf08225f6d3c954`
- ARM64 disassembly workflow: run 50074632153 (success)
- Raw disassembly is committed under `analysis/client-movement-arm64-run-50074632153/`.

## Recovered MoveSyncPacket layout

Il2CppDumper's `dump.cs` declaration for private struct `GOEEntityMoveToSync.MoveSyncPacket` (TypeDefIndex 8613) gives:

| Offset | Field | Type |
|---:|---|---|
| 0x00 | Pos | UnityEngine.Vector3 |
| 0x0C | Velocity | UnityEngine.Vector3 |
| 0x18 | FaceDir | UnityEngine.Vector3 |
| 0x24 | MoveType | int32 |
| 0x28 | Timestamp | double |
| 0x30 | IsStop | bool |
| 0x34 | PathId | int32 |
| 0x38 | Id | int32 |

The packet is a local client movement/interpolation queue record. This is not itself proof of the TCP/protobuf wire message schema.

## Movement component state corroboration

The same `GOEEntityMoveToSync` type declaration also shows:
- `mPacket` (current packet) at object offset `0x98`.
- `mBuffer` (MoveSyncPacketBuffer) at object offset `0xE8`.
- `mNetworkDelayCompensation` at `0xF0`.
- `mLastPacketTimestamp` at `0x58`, `mPlaybackSpeed` at `0x60`.
- `MaxExtrapolationTimeSeconds = 0.45000002`, `LagThreshold = 0.4`, and `MaxPlaybackSpeedMultiplier = 2`.

Together with the sorted packet queue and timestamp-based dequeue, these fields strongly characterize a time-buffered interpolation/extrapolation component. They do not establish the source or direction of the packets.

## ARM64 cross-check

- `GOEEntityMoveToSync.OnSyncMove` at RVA `0x1d919f4` receives the Vector3/Vector3/Vector3/int/double parameter set, constructs a MoveSyncPacket via `0x182d74c`, then calls `0x182da48`, which the metadata names as `MoveSyncPacketBuffer.Enqueue`.
- `GOEEntityMoveToSync.OnSyncStop` at RVA `0x1d91b2c` follows the same packet construction/enqueue pattern, with the stop flag set in the constructed record.
- `TryDequeuePacket` at RVA `0x1d90300` peeks the sorted queue, compares packet timestamp to the current time, and dequeues when the packet is ready.
- `OnDequeueMovePacket` at RVA `0x1d91388` copies the packet's fields into the entity's movement state. It checks byte offset `0x30` (`IsStop`) and uses the position at offset `0x00`; when not a stop packet it blends from the current actor position.
- `GOEActorEntity.OnSyncMove` at RVA `0x1660828` forwards the movement arguments to its `GOEEntityMoveToSync` instance at object offset `0x1e0`.

This confirms the packet's in-memory layout and a receive/consume/interpolation pipeline. It does not identify the original client-to-server request message or prove that local joystick movement is transmitted through this path.

## Remaining unknowns

1. Joystick event callback to movement command path.
2. The code that packages/sends client movement over the network (if this client build sends it).
3. Exact request message ID, protobuf fields, and wire types.
4. Server-side response/broadcast semantics and persistence behavior.

Do not implement a guessed movement handler or persist a guessed packet format. The user's observed local movement followed by respawn at the fixed spawn point remains consistent with local-only movement plus the current server's fixed spawn bootstrap; it is not conclusive runtime packet evidence.

## Scan workflow persistence note

The expanded symbol scan workflow run 50074433764 completed the dump and generated the report, but its final push failed because another workflow advanced the branch concurrently. The exact MoveSyncPacket declaration and field layout were recovered from the scan job log and cross-checked against the successful ARM64 run. The ARM64 disassembly itself was successfully committed.
