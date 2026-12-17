# 2026-12-17 joystick adapter discovery

## Evidence source
- Original client ARM64 IL2CPP metadata dump, same binary identity recorded in the movement reports.
- Corrected scan workflow run: 50077304904 (metadata dump and report commit steps succeeded).
- Scan report: analysis/client-movement-movement-symbol-scan.md

## New finding: Utils.Joystick is the adapter between ETCJoystick and gameplay
The dump declares `Utils.Joystick` (TypeDefIndex 9908) with:
- `RootGameObject` at 0x10
- private `ETCJoystick mJoystick` at 0x18
- `Action OnJoystickMoveStart` at 0x20
- `Action<Vector2> OnJoystickMove` at 0x28
- `Action OnJoystickMoveEnd` at 0x30
- `Action OnJoystickTouchStart` at 0x38
- `Action<bool,bool> OnJoystickTouchUp` at 0x40

This is the first concrete intermediate layer found between the serialized ETC joystick UnityEvents and gameplay code. It is an adapter/wrapper candidate, not yet proof of which gameplay class subscribes or how it forwards the Vector2.

The ETCJoystick component itself has serialized UnityEvent fields:
- onMoveStart at 0xA0
- onMove at 0xA8
- onMoveSpeed at 0xB0
- onMoveEnd at 0xB8

The movement target candidate remains:
- `GOEActorEntity.MoveToDirection(Vector3 moveDir, Vector3 faceDir)`
- metadata address 23463192 decimal = RVA 0x1660518

## Current boundary
The symbol scan establishes types, fields, and method signatures. It does not reveal serialized scene/prefab event wiring, runtime delegate subscribers, or the complete call chain from `Utils.Joystick.OnJoystickMove` to `MoveToDirection`. It also does not identify an outbound movement message ID or protobuf schema.

## Next trace
1. Extract every `Utils.Joystick` method RVA from script.json and disassemble the methods that initialize `mJoystick` and bind the ETCJoystick events.
2. Locate consumers of `Utils.Joystick.OnJoystickMove` / delegate registration and identify the Vector2-to-world Vector3 conversion.
3. Trace the resulting `MoveToDirection` call sites and follow any network send invocation.
4. Only after the outbound message type, ID, and fields are proven should the Android test server implement movement receive, broadcast, and SQLite transform persistence.
