# Joystick input symbols identified; callback path still unresolved

Date: 2026-12-17

## Confirmed from the original client's IL2CPP metadata

The expanded symbol scan (workflow run 50075151811, successful) identifies the UnityEvent callback types used by the on-screen joystick:

- `ETCJoystick.OnMoveStartHandler : UnityEvent<Vector2>` (TypeDefIndex 9647)
- `ETCJoystick.OnMoveSpeedHandler : UnityEvent<Vector2>` (TypeDefIndex 9648)
- `ETCJoystick.OnMoveHandler : UnityEvent<Vector2>` (TypeDefIndex 9649)
- `ETCJoystick.OnMoveEndHandler : UnityEvent` (TypeDefIndex 9650)

It also identifies parallel movement event types on `ETCDPad` and `ETCTouchPad`. The joystick's movement events therefore expose 2D direction/speed values to UnityEvent listeners. The declaration metadata alone does not identify which listener is wired in the scene or what the listener does.

## Actor-side movement entry points

The same scan lists:
- `GOEngine.Implement.GOEActorEntity.MoveToDirection(Vector3 moveDir, Vector3 faceDir)` at RVA `0x165F??` (metadata Address 23463192 decimal; use exact RVA after conversion in the next binary pass).
- `GOEngine.Implement.GOEActorEntity.MoveTo(Vector3 pos, ...)` and path overloads.
- `GOEngine.Implement.GOEActorEntity.OnSyncMove(Vector3 pos, Vector3 velocity, Vector3 faceDir, int moveType, double svrTime)` at RVA `0x1660828`.

The `OnSyncMove` path was previously disassembled and confirmed to forward state into `GOEEntityMoveToSync`. `MoveToDirection` is a promising local-control entry point, but its name/signature is not proof that it is called by the joystick.

## Why this is not yet an uplink protocol

- `ETCJoystick.OnMoveHandler` is an event declaration, not the gameplay subscriber.
- `MoveSyncPacket` is a local in-memory interpolation record, not a TCP/protobuf packet schema.
- The existing Android TCP server has no verified movement request handler.
- The user's real-device observation (local joystick moves the hero, relog returns to spawn) remains consistent with local movement without persisted server coordinates.

## Next reverse-engineering pass

Two follow-up scans were started to recover the full `ETCJoystick` and `GOEActorEntity` declarations and their method addresses. Next, disassemble:
1. `ETCJoystick` input processing / event invocation methods.
2. `GOEActorEntity.MoveToDirection` and the methods that call it.
3. Any gameplay controller methods registering listeners for `OnMoveHandler` / `OnMoveSpeedHandler`.
4. Any call chain from those listeners to `Net.Send`, protobuf serialization, or a client-to-server message class.

Only after the call chain and exact message schema are recovered should the Android server implement position synchronization and SQLite persistence.
