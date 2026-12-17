# 2026-12-17 Main.createModules TypeInfo slot extraction and metadata dump

## Source and tooling

- Original client ARM64 image Build ID: `bae1389691c47de697b63f1f1108ba7e33892ecc`.
- Client image extracted from the archived APK release asset `885431640`.
- ARM64 `libil2cpp.so`: 55,188,186 bytes.
- `global-metadata.dat`: 9,068,280 bytes.
- Metadata version: 27; Il2CppDumper identified IL2CPP version 27.1.
- Il2CppDumper v6.7.46 completed metadata parsing, code registration discovery and dummy DLL generation. It then throws on Console.ReadKey because Actions has redirected stdin; the generated `work/dumper/script.json` and `dump.cs` were nevertheless created and parsed successfully.

## Ten AddModule callsites

Workflow `Trace Main Module TypeInfo Slots`, run `49993149390`, job `154101387889`, completed successfully.

`Main.createModules()` at RVA `0x10CADD8` contains exactly ten direct calls to `ModuleMgr.AddModule()` at:

- `0x10CAF30`
- `0x10CAFA8`
- `0x10CB020`
- `0x10CB098`
- `0x10CB110`
- `0x10CB188`
- `0x10CB200`
- `0x10CB278`
- `0x10CB2F0`
- `0x10CB368`

The ten TypeInfo indirection globals loaded between registration calls are:

| Registration order | Global slot |
|---:|---:|
| 1 | `0x032852D8` |
| 2 | `0x03270468` |
| 3 | `0x032924F8` |
| 4 | `0x0324C738` |
| 5 | `0x032A4FB8` |
| 6 | `0x03278120` |
| 7 | `0x032A4278` |
| 8 | `0x03259778` |
| 9 | `0x03295B68` |
| 10 | `0x03249DE8` |

These are global pointer/TypeInfo indirection slots used by the registration sequence. Their class names have not yet been proven from these addresses alone; do not label them as specific modules until the indirection is joined to metadata usage.

## Metadata names recovered

Workflow `Map Main Module TypeInfo Metadata`, run `49994625957`, job `154106209471`, completed successfully.

Il2CppDumper generated `script.json` with:
- 133,890 `ScriptMethod` entries
- 15,301 `ScriptString` entries
- 10,002 `ScriptMetadata` entries
- 26,861 `ScriptMetadataMethod` entries
- 159,414 `Addresses` entries

Relevant `ScriptMetadata` entries include:

| TypeInfo name | ScriptMetadata address |
|---|---:|
| `GOEGame.GOEModule_TypeInfo` | `0x33401F0` |
| `Utils.IModule_TypeInfo` | `0x3340CD0` |
| `GOEGame.NetMod_TypeInfo` | `0x3342268` |
| `GOEGame.ServerDataMgr_TypeInfo` | `0x3343730` |
| `GOEGame.ServerTimeMod_TypeInfo` | `0x3343758` |
| `GOEGame.SoundMod_TypeInfo` | `0x3343A80` |
| `GOEGame.TimerMod_TypeInfo` | `0x3344380` |

These metadata addresses are not the same values as the ten `Main.createModules` global slots. They must not be conflated. The next join must trace the runtime metadata indirection/initialization that connects a global slot to its corresponding `ScriptMetadata` TypeInfo entry.

## Login-relevant names and methods

The dump confirms `GOEGame.NetMod_TypeInfo` exists and lists metadata method entries for:
- `GOEGame.NetMod.Connect()`
- `GOEGame.NetMod.Reconnect()`
- `GOEGame.NetMod.Send()`
- `GOEGame.NetMod.onTcpClientConnectFailed()`
- `GOEGame.NetMod.onTcpClientConnected()`

This corroborates the prior NetMod mapping but does not yet prove which of the ten registration slots is NetMod.

## Next analysis

1. Trace the IL2CPP metadata usage indirection from each of the ten globals to the corresponding `ScriptMetadata` TypeInfo entry.
2. Resolve all ten module names and identify any login, role, server-list and network modules.
3. Inspect the identified login module's startup/state callbacks for writes to `Events.Net.CSLogin` (+0x18), then trace the delegate target to the actual 30101 sender.

## Evidence boundary

This is static analysis of the archived client binary and metadata. No runtime device trace, real server connection, or successful game entry is established by this report.


## Address correction (2026-12-17 follow-up)

A re-audit of the original AddModule callsite disassembly found that the earlier global-slot table had a hexadecimal digit-placement error. The effective addresses must be calculated as the ADRP page target plus the LDR byte offset. The corrected ten addresses, in registration order, are:

1. `0x032852D8` (ADRP `0x03285000` + LDR `0x2D8`)
2. `0x03270468` (ADRP `0x03270000` + LDR `0x468`)
3. `0x032924F8` (ADRP `0x03292000` + LDR `0x4F8`)
4. `0x0324C738` (ADRP `0x0324C000` + LDR `0x738`)
5. `0x032A4FB8` (ADRP `0x032A4000` + LDR `0xFB8`)
6. `0x03278120` (ADRP `0x03278000` + LDR `0x120`)
7. `0x032A4278` (ADRP `0x032A4000` + LDR `0x278`)
8. `0x03259778` (ADRP `0x03259000` + LDR `0x778`)
9. `0x03295B68` (ADRP `0x03295000` + LDR `0xB68`)
10. `0x03249DE8` (ADRP `0x03249000` + LDR `0xDE8`)

The prior values in the original table were incorrect and must not be used. The workflow's target-page list has been updated to these corrected values. This address correction does not yet resolve the module class names; that still requires mapping the TypeInfo pointer slots to metadata entries.


## AddModule callsite instruction audit

A separate successful disassembly workflow (run `49993149390`, job `154101387889`) extracted the instruction windows around all ten direct calls to `ModuleMgr.AddModule()` at RVA `0x12BC8E8`.

The repeated pattern is:

1. Load the next module's TypeInfo indirection slot into `x0`.
2. Call helper RVA `0xB5FEDC` (the same helper is used at each registration point).
3. Load the module-manager object and its current module-list field.
4. Pass the manager as `x0`, the module object as `x1`, and `xzr` as `x2` to `ModuleMgr.AddModule()`.

This confirms the ten globals are consumed in the registration sequence, rather than merely appearing as unrelated nearby references. The disassembly alone does not establish the managed class names: the slot-to-TypeInfo metadata join is still required. Do not infer a class name from registration order or from the helper call.

The first extracted callsite is at `0x10CAF30`, with the first slot `0x032852D8`; the remaining callsites follow the corrected ten-slot table above. The dedicated retry for exact address-context extraction is run `49997993303` (commit `30c7133b39a756bac1b561f5c34db5bfcd50661b`), completed successfully. It located all eleven requested address targets: the `Main.createModules` entry plus all ten direct AddModule callsites.


## Full-function extraction follow-up

Run `49997993303` completed successfully and confirmed the requested addresses in the disassembly. At the beginning of `Main.createModules()`, before the first `AddModule` call, the routine also loads `0x03259778` and `0x03250DD8` and passes each through helper RVA `0xB5FEDC`. The first address is also present in the corrected ten-slot set (registration-order slot 8); the second address is not one of those ten. These pre-registration operations must be kept distinct from the ten direct AddModule callsites and should not be counted as extra registrations.

The first extraction printed only a short instruction window around each target, so it did not include the entire function body needed to associate each created module object with its TypeInfo. A corrected metadata workflow now uses the corrected ten-slot addresses and dumps the complete `0x10CADD8–0x10CB3F4` function range plus class declarations implementing/deriving from `IModule`/`GOEModule`. Latest corrected run: `49998579153` (commit `81681074216a0aa97b6c756af81b721971c19811`), currently downloading the original client before metadata processing. No module-name mapping is claimed until that output is available and cross-checked.
