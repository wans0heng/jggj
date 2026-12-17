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

The exact disassembly from run `49997993303` shows the direct `ModuleMgr.AddModule()` call at each listed callsite, targeting RVA `0x12BC8E8`. Immediately before each call, the code prepares the manager in `x0`, loads the module object into `x1` from the manager/list-related object chain, and sets `x2 = xzr`.

Correction to the earlier interpretation: the conditional helper visible near these callsites is RVA `0xB5FF8C`, not `0xB5FEDC`. It is not the `AddModule` call itself. The ten global slots are loaded in the registration sequence, but this instruction window alone does not establish their managed class names. Do not infer a class name from registration order or from the nearby helper.

The first extracted callsite is at `0x10CAF30`, with the first slot `0x032852D8`; the remaining callsites follow the corrected ten-slot table above. The dedicated retry for exact address-context extraction is run `49997993303` (commit `30c7133b39a756bac1b561f5c34db5bfcd50661b`), completed successfully. It located all eleven requested address targets: the `Main.createModules` entry plus all ten direct AddModule callsites.


## Full-function extraction follow-up

Run `49997993303` completed successfully and confirmed the requested callsite windows. A subsequent full-function/metadata run `49998579153` (commit `81681074216a0aa97b6c756af81b721971c19811`) also completed successfully. It dumped the full `0x10CADD8–0x10CB3F4` function range and enumerated concrete classes deriving from `GOEModule`, including `NetMod`, `ServerTimeMod`, `SoundMod`, and `TimerMod`.

However, the emitted Il2CppDumper JSON reports `ScriptMetadataUsage count 0`, `ScriptMetadataType count 0`, and `ScriptMetadataField count 0`. Thus this run did not produce the metadata-usage bridge needed to map the ten native global slots to exact managed class names. The class list is candidate inventory only; no slot-to-class mapping is claimed. Next step is to resolve each slot through ELF data/relocations and IL2CPP runtime metadata structures, or correlate the module object construction and constructor targets in the full function with the managed class method map.


## Exact-callsite correction and metadata-run result (2026-12-17)

Run `49997993303` completed successfully (job `154117158845`). Its disassembly confirms that the ten direct calls at the addresses listed above each branch to `ModuleMgr.AddModule()` RVA `0x12BC8E8`. The nearby conditional helper call is `0xB5FF8C`; the previous text incorrectly named `0xB5FEDC` as the repeated helper. This correction is important: the helper is not the AddModule target.

Run `49998579153` completed successfully (job `154119084916`). It dumped the complete `Main.createModules()` range and the concrete `GOEModule` class declarations. It did not resolve the ten slot names because its parsed JSON had zero `ScriptMetadataUsage`, `ScriptMetadataType`, and `ScriptMetadataField` entries. Therefore the ten module names remain unresolved, despite the available candidate class inventory.

Evidence remains static only; no runtime login or in-game entry is demonstrated.


## Registration object construction pattern and candidate inventory (2026-12-17)

A line-by-line extraction of the complete disassembly from successful run `49998579153` confirms the same structure repeats for all ten registrations:

1. Load a TypeInfo global slot into `x21`.
2. Load `[x21]` (the `Il2CppClass*`) and inspect class initialization flags at offsets `+0x133` and `+0xE0`.
3. If the class requires initialization, call conditional helper RVA `0xB5FF8C`.
4. Read the class static-fields pointer at `[class + 0xB8]`, then the first pointer in that static-fields block into `x1`.
5. Call `ModuleMgr.AddModule()` at RVA `0x12BC8E8`, with manager in `x0`, the static-field object in `x1`, and `x2 = xzr`.

This corrects the overly vague earlier wording that described `x1` as coming from a manager/list object chain: the disassembly specifically shows it coming from the TypeInfo class's static-fields block. The repeated helper at `0xB5FF8C` is conditional class initialization, while the earlier `0xB5FEDC` calls in the function are a separate initialization/helper sequence.

The dump lists these concrete subclasses of `GOEModule`:

- `GridBuildMgr` (TypeDefIndex 10627)
- `AnimationCurveMod` (10641)
- `AssetMod` (10643)
- `DownloadMod` (10647)
- `InputMod` (10654)
- `MainHeroMod` (10656)
- `NetMod` (10657)
- `ServerTimeMod` (10664)
- `SoundMod` (10666)
- `TimerMod` (10668)
- `WaterReflectionProbeMod` (10670)

There are eleven concrete subclasses in the dump but only ten direct `AddModule()` calls in `Main.createModules()`. This inventory therefore narrows the possible names but does not prove which ten are registered by this method, nor the slot-to-name order. Do not assume one specific class is the omitted one: a subclass may be instantiated/registered elsewhere or not registered at all.

Static disassembly establishes the static-field-object path and class-init checks. Exact TypeInfo-slot-to-class mapping still needs a reliable metadata/global mapping. No client runtime trace or successful game entry is established.


## Candidate module TypeInfo metadata addresses (2026-12-17)

A focused extraction from the completed metadata-name output of run `49998579153` found the following `ScriptMetadata` entries. These are metadata TypeInfo entries, not the native global slots in the ten-callsite table above:

| Candidate class | ScriptMetadata address | TypeDefIndex |
|---|---:|---:|
| `GridBuildMgr` | `0x3340548` | 10627 |
| `AnimationCurveMod` | `0x333DA28` | 10641 |
| `AssetMod` | `0x333DC68` | 10643 |
| `DownloadMod` | `0x333F7B0` | 10647 |
| `InputMod` | `0x33411B0` | 10654 |
| `MainHeroMod` | `0x3341C08` | 10656 |
| `NetMod` | `0x3342268` | 10657 |
| `ServerTimeMod` | `0x3343758` | 10664 |
| `SoundMod` | `0x3343A80` | 10666 |
| `TimerMod` | `0x3344380` | 10668 |
| `WaterReflectionProbeMod` | `0x3344D90` | 10670 |

The addresses above are converted from the decimal `Address` values printed by Il2CppDumper's `ScriptMetadata` name records. They provide a concrete target set for the next ELF cross-reference/relocation pass, but do not by themselves establish which native global slot points to which class.

## Global slot xref workflow

A new workflow was committed as `6cb32bfe7680bec72f3d1cf4136a57faac4ceb47` (run `49999527143`). It downloads the original archived APK, extracts ARM64 `libil2cpp.so`, disassembles it, and searches instruction windows for references to all ten corrected global slot addresses. At the time of this note, the run had downloaded the client successfully and was still executing the full disassembly/xref step; no scan results had yet been confirmed. The current scanner covers direct ADRP-to-memory references and may need extension for ADRP+ADD address formation if the binary uses that pattern.

Evidence boundary remains unchanged: these are static metadata and disassembly correlations, not a live client test.


### Hex conversion correction

The table in the immediately preceding section was corrected in-place after rechecking decimal-to-hex conversion. The correct hexadecimal ScriptMetadata addresses, in the same class order, are: `0x3340548`, `0x333DA28`, `0x333DC68`, `0x333F7B0`, `0x33411B0`, `0x3341C08`, `0x3342268`, `0x3343758`, `0x3343A80`, `0x3344380`, and `0x3344D90`. In particular, `NetMod_TypeInfo = 0x3342268` agrees with the previously established address. The decimal source values remain unchanged.


### Preliminary native global-slot xref results (run 49999527143)

The completed first-pass scan succeeded and reported the following total direct ADRP-to-memory xref counts for the ten `Main.createModules()` global slots:

| Global slot | Direct xref count |
|---:|---:|
| `0x032852D8` | 35 |
| `0x03270468` | 9 |
| `0x032924F8` | 56 |
| `0x0324C738` | 51 |
| `0x032A4FB8` | 53 |
| `0x03278120` | 75 |
| `0x032A4278` | 11 |
| `0x03259778` | 8 |
| `0x03295B68` | 13 |
| `0x03249DE8` | 24 |

The first-pass report found no direct STR/STUR/STP write xrefs to these slot addresses in its limited ADRP-plus-memory-instruction pattern. This is not proof that the slots are never initialized: initialization may occur through relocations, runtime metadata registration, or address formation using ADRP + ADD followed by a later memory access. The high read counts also include unrelated IL2CPP class-initialization paths; counts alone cannot identify the class. A second run now includes the eleven candidate ScriptMetadata TypeInfo addresses and preserves the report as a workflow artifact. That scan is still in progress at the time of this update.

The first-pass job completed successfully (run 49999527143), but its result is a static xref count only. No Main.createModules() slot-to-class mapping or client runtime success is claimed.
