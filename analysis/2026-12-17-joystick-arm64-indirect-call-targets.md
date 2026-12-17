# Joystick ARM64 indirect call target resolution

Date: 2026-12-17

## Source and verification

- Original-client symbol scan: workflow run `50076089280` (success).
- ARM64 joystick disassembly: workflow run `50075913181` (success).
- Original `libil2cpp.so` Build ID: `bae1389691c47de697b63f1f1108ba7e33892ecc`.
- The metadata scan records joystick methods in decimal addresses; convert to RVA before matching ARM64 disassembly.

## Resolved call targets

The ARM64 call-target lookup now resolves the indirect/helper targets used by the joystick path:

| Method | Metadata decimal address | RVA |
|---|---:|---:|
| `UnityEngine.RectTransform.set_anchoredPosition` | 18404704 | `0x118D560` |
| `UnityEngine.Events.UnityEvent.Invoke` | 22598552 | `0x158D398` |
| `UnityEngine.Vector2.get_zero` | 37956608 | `0x2432C00` |
| `ETCAxis.UpdateAxis` | 28534192 | `0x1B365B0` |
| `ETCAxis.DoGravity` | 28537124 | `0x1B37124` |
| `ETCBase.SetAnchorPosition` | 28537400 | `0x1B37238` |

These targets support the interpretation that the joystick path updates UI position, computes/reset vector values, updates the ETC axis, and dispatches UnityEvent callbacks.

## Input methods

- `ETCJoystick.OnPointerDown`: RVA `0x1B40474`
- `ETCJoystick.OnBeginDrag`: RVA `0x1B4049C`
- `ETCJoystick.OnDrag`: RVA `0x1B40594` and overload `0x1B405AC`
- `ETCJoystick.OnEndDrag`: RVA `0x1B40738`
- `ETCJoystick.UpdateJoystick`: RVA `0x1B3F99C`
- `ETCJoystick.ForceResetJoyStick`: RVA `0x1B40930`

## What is now established

1. The touch/drag handlers compute joystick input and update the ETC axis.
2. The joystick path dispatches UnityEvent callbacks.
3. The currently resolved call targets are Unity/UI/ETC input helpers, not `GOEActorEntity.MoveToDirection` and not a network sender.
4. `GOEActorEntity.MoveToDirection` remains a plausible local actor movement method (metadata address 23463192 = RVA `0x1660518`), but no direct call from the joystick handler has been proven.
5. The callback subscriber/target methods remain unknown. This is the next critical reverse-engineering step.

## Next step

The symbol workflow has been corrected to extract only exact `ETCJoystick` and `GOEActorEntity` class declaration lines. This avoids a previous overly broad substring scan that accidentally captured unrelated classes mentioning these names. The new run is queued as workflow `50076678998`.

After exact class declarations are available, trace event subscription sites and all call references to `MoveToDirection`; only then can the client movement uplink message and server handler be identified. Do not add guessed movement message IDs or persistence behavior to the Android server yet.
