# 2026-12-17 ModuleMgr registration and GameState lifecycle caller audit

## Source identity

- ARM64 `libil2cpp.so` Build ID: `bae1389691c47de697b63f1f1108ba7e33892ecc`.
- Analysis workflow: `Trace ModuleMgr Registration and Lifecycle`, run `49992126620`, job `154098057505`, completed successfully.
- Disassembly was taken from the original client ARM64 image. GitHub artifact upload is best-effort because repository artifact quota has been exhausted; relevant evidence was captured in the Actions job log.

## Confirmed ModuleMgr implementation

IL2CPP dump, TypeDefIndex 9921, declares:

- `ModuleMgr._inst`: static singleton
- `_isUpdating`: offset `0x15`
- `_adding`: offset `0x18`
- `_deling`: offset `0x20`
- `mods`: offset `0x30`
- `get_Inst()`: RVA `0x12BC82C`
- `AddModule(IModule)`: RVA `0x12BC8E8`
- `Start()`: RVA `0x12BCAB4`
- `Init()`: RVA `0x12BDA8C`
- `Clear()`: RVA `0x12BDE68`

Native `AddModule` confirms:
- It reads `_isUpdating`.
- While updating, it queues the module in `_adding`.
- Otherwise, it adds the module to `mods`.
- The append operation is performed through the List.Add implementation.

This is a central module-registration manager, not a network-specific component.

## Main.createModules is the registration site

IL2CPP dump maps `Main.createModules()` to RVA `0x10CADD8`.

A full-image direct-call scan found exactly 10 direct callsites to `ModuleMgr.AddModule()`. All ten callsites are clustered inside `Main.createModules()`, from approximately `0x10CAF30` through `0x10CB368`.

The method also calls `ModuleMgr.get_Inst()` at `0x10CAEB4` and stores the returned manager instance in the Main object. The subsequent AddModule calls pass that manager instance and distinct module instances obtained from separate IL2CPP class/static-field paths.

This confirms that `Main.createModules()` is the central startup registration routine and registers ten modules in this client build.

The current disassembly excerpt does not yet safely identify all ten module class names. The global TypeInfo/static slots must be mapped through the matching metadata usage entries before assigning names; do not infer module identities from slot addresses alone.

## GameState.OnStateChange is an indirect lifecycle dispatch

The earlier method mapping identifies:
- `GameState.EnterState(States)`: RVA `0x18AC2F0`
- `GameState.OnStateChange()`: RVA `0x18AC3D8`
- `GameState.IsState(States)`: RVA `0x18AC560`

The current full-image scan found no direct native `bl` callsites to `ModuleMgr.Start`, `ModuleMgr.Init`, `ModuleMgr.Clear`, or `GameState.OnStateChange`. This is consistent with lifecycle invocation through virtual dispatch and the Action callback registered by `GameState.EnterState`, rather than proving that those methods are unused.

The disassembly of `GameState.OnStateChange` obtains `ModuleMgr.Inst`, reads the `mods` list, iterates its entries, and invokes module virtual methods through vtable offsets `+0x188` and `+0x1D8` (the runtime method slots observed in this build). Therefore state transitions fan out to registered modules rather than calling a fixed list of module methods directly.

## Login relevance

- The client has a central startup module-registration phase: `Main.createModules()`.
- The state-change callback enumerates registered modules and invokes virtual lifecycle hooks.
- `NetMod.Start()` separately subscribes to three callbacks in its own event object; those subscriptions are not `Events.Net.CSLogin`.
- The existing evidence still does not identify a confirmed writer/subscriber for `Events.Net.CSLogin` (+0x18), nor prove which module sends `CS_LOGIN(30101)`.

The next high-value step is to resolve the ten class TypeInfo slots passed by `Main.createModules`, identify the module corresponding to `NetMod` and any login/role modules, then inspect their state lifecycle virtual methods for registration of the login callback and state transitions to LOGIN/SWITCHROLES/CREATEROLE.

## Evidence boundary

Static ARM64/IL2CPP evidence only. No live-device trace, TCP capture, or successful client login is established by this report.
