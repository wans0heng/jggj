# NetMod state branch resolved to GOEGame.GameState

Date: 2026-12-17

Client ARM64 libil2cpp Build ID: `bae1389691c47de697b63f1f1108ba7e33892ecc`.

## High-confidence type mapping

The global slot `0x3292390` (instruction form: `adrp 0x3292000; ldr #0x390`) used by `GOEGame.NetMod.onTcpClientConnected()` maps to the `GOEGame.GameState` TypeInfo/static-fields slot.

The mapping is independently confirmed by the following methods and dump declarations:

1. `GOEGame.GameState.EnterState()`, RVA `0x18AC2F0`:
   - accesses the same global slot;
   - resolves the class static-fields pointer at Il2CppClass offset `+0xB8`;
   - reads the first static field and compares it with the requested state;
   - writes the requested state into that first static field when it changes.
2. `GOEGame.GameState.IsState()`, RVA `0x18AC560`:
   - accesses the same global slot;
   - reads the first static field and compares it with the requested state.
3. `GOEGame.NetMod.onTcpClientConnected()`, RVA `0x12CE70C`:
   - reads the first static field through the same global slot;
   - branches on its numeric value before choosing the event callback.

The IL2CPP dump declares:

```csharp
public enum States
{
    INIT = 0,
    PRELOAD = 1,
    LOGIN = 2,
    SWITCHROLES = 3,
    CREATEROLE = 4,
    NORMAL = 5
}

public class GameState
{
    public static States CurrentState; // static field offset 0x0
}
```

This matches the native access pattern: TypeInfo slot -> Il2CppClass -> static_fields at class offset `+0xB8` -> `CurrentState` at static field offset `+0x0`.

## Exact NetMod callback selection

At `NetMod.onTcpClientConnected()`:

- It reads `GameState.CurrentState`.
- Computes `state - 2` and checks whether the result is in the range 0..2.
- Therefore states 2, 3, and 4 select `GOEGame.Events.Net.CSLogin` at offset `+0x18`.
- All other states select `GOEGame.Events.Net.CSAccountReconnect` at offset `+0x20`.
- It then calls `SafeAction.SafeInvoke()` (RVA `0x15A32A4`).

Thus the exact branch is:
- `LOGIN`, `SWITCHROLES`, `CREATEROLE` -> `CSLogin.SafeInvoke()`
- `INIT`, `PRELOAD`, `NORMAL` -> `CSAccountReconnect.SafeInvoke()`

## Important limitation

This identifies the callback selected after TCP connection success. It does not identify who populates the `CSLogin` or `CSAccountReconnect` SafeAction delegates, nor prove that either delegate has a target at runtime. The earlier full-image scan found a native `SafeAction.op_Addition` subscription for `OnConnectFailed`, but no confirmed native subscription to `CSLogin`.

The state-object scan's broad candidate list also contained loose false positives where a later load used a different slot offset. Only the three method-level accesses listed above are relied on for this mapping.

Static analysis only; no live client login or server acceptance is implied.
