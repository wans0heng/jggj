# ARM64 joystick input disassembly: pointer and drag path

Date: 2026-12-17

## Binary identity

Workflow run 50075913181 succeeded and verified the exact original ARM64 library:
- Build ID: `bae1389691c47de697b63f1f1108ba7e33892ecc`
- APK and `libil2cpp.so` hashes are preserved in `analysis/client-movement-arm64-run-50075913181/sha256.txt`.

## Correct method RVAs

The script metadata stores addresses in decimal. Converted values:
- `ETCJoystick.OnPointerDown`: decimal 28574836 = RVA `0x1B40474`
- `ETCJoystick.OnBeginDrag`: decimal 28574876 = RVA `0x1B4049C`
- `ETCJoystick.OnDrag` overload: decimal 28575124 = RVA `0x1B40594`
- `ETCJoystick.OnDrag(PointerEventData, Vector2)`: decimal 28575148 = RVA `0x1B405AC`
- `ETCJoystick.OnEndDrag`: decimal 28575544 = RVA `0x1B40738`
- `ETCJoystick.UpdateJoystick`: decimal 28572060 = RVA `0x1B3F99C`
- `ETCJoystick.ForceResetJoyStick`: decimal 28576048 = RVA `0x1B40930`
- `GOEActorEntity.MoveToDirection`: decimal 23463192 = RVA `0x1660518`

Correction: an earlier conversational summary listed incorrect joystick RVAs. The values above are the corrected decimal-to-hex conversions and are also reflected in the prior joystick symbol report.

## What the machine code shows

### Pointer down
At `0x1B40474`, the code marks the joystick pressed/active and stores the initial pointer-related state. It calls Unity/input helper routines and stores two float components at object offsets `0x180` and `0x184`.

### Drag
At `0x1B405AC`, the drag handler:
- marks drag state flags;
- reads pointer delta data;
- computes and clamps two-dimensional movement values;
- writes the resulting X/Y values to object offsets `0x15C` and `0x160`;
- invokes an indirect callback/helper using the joystick object and the two float components.

This is consistent with the joystick computing a 2D direction/strength vector and passing it into its event/update path.

### End drag
At `0x1B40740`, the handler clears pressed/drag flags, resets movement values, updates related UI/input state, and performs indirect callback invocations.

### Update
The `UpdateJoystick` function at `0x1B3F99C` is a large update routine that reads joystick state and updates dependent controls. Its call sites include helper routines and callback dispatch. The full disassembly is retained in the run folder.

## Important limitation

This disassembly confirms the joystick input calculation and callback dispatch, but the indirect calls are not yet resolved to their managed delegate targets. It does not show a proven call to `GOEActorEntity.MoveToDirection`, a protobuf serializer, `Net.Send`, or a client-to-server movement message.

The `MoveToDirection` metadata address is `0x1660518`, but the captured 0x200-byte window begins with short code and neighboring methods. Its true method boundary/body must be recovered from the class declaration and metadata rather than assuming the whole window belongs to that method.

## Next steps

1. Resolve the indirect callback targets in the joystick drag/update routines.
2. Recover ETCJoystick and GOEActorEntity class method boundaries from dump.cs.
3. Trace listeners that consume `OnMoveHandler` / `OnMoveSpeedHandler`.
4. Determine whether the listener calls `MoveToDirection` and then any network send/message serialization.
5. Keep the Android server unchanged until the exact uplink message ID and field schema are established.
