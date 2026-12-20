# 2026-12-17 GameState transition lifecycle and native caller audit

## Client build identity

- ARM64 `libil2cpp.so` Build ID: `bae1389691c47de697b63f1f1108ba7e33892ecc`.
- Source archive: previously supplied `sjkwj.zip`; no re-upload was needed.
- Static disassembly workflow run: `49991360522` (job `154095538312`), successful disassembly. Artifact upload was skipped by GitHub because repository artifact storage quota is exhausted; relevant disassembly was captured in the job log.

## GameState methods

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
    public static bool EnterState(States state); // RVA 0x18AC2F0
    public static void OnStateChange(); // RVA 0x18AC3D8
    public static bool IsState(States state); // RVA 0x18AC560
}
```

The native disassembly confirms that `EnterState`:
1. Reads `GameState.CurrentState` through TypeInfo slot `0x3292390` -> Il2CppClass static_fields (`+0xB8`) -> first static field.
2. Returns early if the requested state is unchanged.
3. Writes the new integer state to the first static field.
4. Creates/registers an Action callback using `SafeAction.op_Addition` (RVA `0x15A3194`) and a method pointer associated with the state-change dispatch path.

The separate `GameState.OnStateChange()` method obtains `Utils.ModuleMgr.Inst` (RVA `0x12BC82C`), accesses its module collection, iterates the modules, and dispatches module virtual methods. The dispatch checks the module's runtime type compatibility and invokes virtual slots at offsets `+0x298` and `+0x2D8`. This is the module lifecycle fan-out associated with state changes; it is not itself a TCP login packet sender.

## Direct native callers of EnterState

A full ARM64 disassembly scan found two direct `bl` callsites:

| Callsite | Enclosing method | Argument | Meaning |
|---|---|---:|---|
| `0x10CD0E0` | `Main.ClearMemory` (RVA `0x10CCE48`) | 0 | Reset state to INIT while clearing memory |
| `0x10CD5E8` | `Main.<startInit>b__63_0` (RVA `0x10CD29C`) | 0 | Set INIT in the start-init callback |

No direct native `bl` caller to `GameState.OnStateChange` was found; its registration/dispatch path is indirect. The full-image direct-call scan found six callsites to `GameState.IsState`, including `ServerTimeMod.OnStateChange` (RVA `0xE7BCCC`) and `SoundMod.OnStateChange` (RVA `0xE885D0`).

## Relevance to login

- `NetMod.onTcpClientConnected` still branches on `GameState.CurrentState`: states 2/3/4 select `Events.Net.CSLogin`; all other states select `Events.Net.CSAccountReconnect`.
- The new lifecycle analysis explains that state changes fan out through `ModuleMgr` and module callbacks.
- The two direct native calls to `EnterState` found by the scan both pass state 0. This does **not** prove that states 2/3/4 are unreachable: they may be set through indirect/delegate/reflection paths or through other state-transition code that does not issue a direct call to this method.
- No direct reference to `Events.Net.CSLogin` registration was identified by this work. Prior full-image scan still shows only `NetMod.onTcpClientConnected` reading that field; it did not identify a native writer/subscriber.

## Next trace target

Continue from the `ModuleMgr` state-change fan-out and the login/role-selection code that sets `GameState.CurrentState` to 2, 3, or 4. In parallel, inspect all indirect writes to the `Events.Net` static-fields block and any dynamic registration/patch entry points. Do not infer that the callback is null at runtime until those indirect paths are excluded.

## Evidence boundary

Static native disassembly and IL2CPP metadata only. No live-device logs, TCP capture, or successful client login were observed in this run.
