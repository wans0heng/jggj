# Utils.Joystick adapter method recovery (2026-12-17)

## Evidence source
- Repository branch: `server-0.5.2-client-test-gateway`
- Symbol scan workflow run: `50077926147` (run #16), completed successfully.
- Scan output: `analysis/client-movement-movement-symbol-scan.md`
- ARM64 binary Build ID expected by the disassembly workflow: `bae1389691c47de697b63f1f1108ba7e33892ecc`.
- This report records IL2CPP metadata declarations and method RVAs. It does not claim that a runtime callback or network send was observed.

## Recovered managed class
`Utils.Joystick`, TypeDefIndex 9908:
- `RootGameObject` at offset `0x10`
- `mJoystick` (ETCJoystick) at offset `0x18`
- `OnJoystickMoveStart` Action at offset `0x20`
- `OnJoystickMove` Action<Vector2> at offset `0x28`
- `OnJoystickMoveEnd` Action at offset `0x30`
- `OnJoystickTouchStart` Action at offset `0x38`
- `OnJoystickTouchUp` Action<bool,bool> at offset `0x40`

## Exact method RVAs
| Method | RVA |
|---|---:|
| get_ETCJoystick | 0x210713C |
| get_Enable | 0x2107144 |
| set_Enable | 0x2107160 |
| ForceResetJoyStick | 0x21071F4 |
| get_Axis | 0x210733C |
| .ctor(string name, ETCJoystick ej) | 0x210748C |
| EasyJoystick_On_JoystickMoveEnd | 0x2107844 |
| EasyJoystick_On_JoystickMoveStart(Vector2) | 0x2107858 |
| EasyJoystick_On_JoystickMove(Vector2) | 0x210786C |
| EasyJoystick_On_JoystickTouchStart | 0x21078E4 |
| EasyJoystick_On_JoystickTouchUp(bool,bool) | 0x21078F8 |
| Destroy | 0x2107970 |

## What is established
1. The adapter owns an ETCJoystick reference and exposes strongly typed Action callbacks.
2. The continuous move callback receives a Vector2, which is the expected managed handoff shape from the joystick component.
3. The constructor and callback bodies are now targeted for ARM64 disassembly in workflow run `50078277867`.
4. The existing actor movement candidate remains `GOEActorEntity.MoveToDirection(Vector3 moveDir, Vector3 faceDir)`, RVA `0x1660518`.

## What is not established yet
- Whether the constructor actually subscribes all ETCJoystick events, and the exact delegate targets used.
- Whether `EasyJoystick_On_JoystickMove` invokes `OnJoystickMove` directly or transforms/filters the Vector2 first.
- Which gameplay class subscribes to `OnJoystickMove`.
- Whether the subscriber calls `GOEActorEntity.MoveToDirection`.
- Which network message and protobuf payload carry movement upstream.

No movement message ID or protobuf schema should be implemented on the server until the client send path is established.

## Next trace
Inspect ARM64 instructions for the constructor and all five callbacks. Resolve any delegate constructor / event-add call targets, then search for the subscriber and trace from Vector2 to actor movement and network serialization.
