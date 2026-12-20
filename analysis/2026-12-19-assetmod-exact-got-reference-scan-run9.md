# 2026-12-19 — AssetMod TypeInfo exact GOT-reference scan (Run #9)

## Result

GitHub Actions workflow `Inspect IL2CPP ELF Registration Structures`, run #9 (`50411560277`), completed successfully on the exact archived client build (release asset `885431640`). The workflow's streaming Capstone pass identified seven executable ADRP+LDR pairs whose computed effective address is exactly the AssetMod TypeInfo relocation slot `0x03250DD8`:

| Instruction pair | Effective address |
|---|---:|
| `0x10CAE04 / 0x10CAE08` | `0x03250DD8` |
| `0x10CB2F4 / 0x10CB2F8` | `0x03250DD8` |
| `0x10CB324 / 0x10CB328` | `0x03250DD8` |
| `0x10EBD24 / 0x10EBD28` | `0x03250DD8` |
| `0x10EBD38 / 0x10EBD3C` | `0x03250DD8` |
| `0x10EC160 / 0x10EC164` | `0x03250DD8` |
| `0x10EC174 / 0x10EC178` | `0x03250DD8` |

The relocation audit already established that this GOT slot has an `R_AARCH64_RELATIVE` relocation whose addend is `0x0333DC68`, the known AssetMod ScriptMetadata/TypeInfo address. This is stronger than the earlier same-page-only ADRP candidates: the seven instruction pairs compute the exact slot address.

## What this proves and what it does not

- Proven: executable code in this archived build contains seven direct loads from the GOT slot that relocates to AssetMod TypeInfo.
- Not yet proven: which native methods contain these references, whether each load is a class-initialization guard or a runtime type access, whether any path constructs an AssetMod instance, and whether AssetMod is registered with ModuleMgr.
- Not proven: ILRuntime DLL loading or the runtime source/path for `script_lib_ILProject`.

The current workflow emits the instruction pairs but not containing method names or sufficient surrounding control-flow context. The next scan must map each address to IL2CPP method metadata/native method ranges and emit a wider disassembly window. Then inspect call targets and constructor/ModuleMgr.AddModule references before drawing a lifecycle conclusion.

## Next step

Extend the exact-build scanner to:
1. resolve each address to its containing native method using the method pointer table and metadata;
2. emit a bounded disassembly window around all seven loads;
3. resolve direct BL targets against IL2CPP method metadata where possible;
4. test whether any containing method is an AssetMod constructor, cctor, registration method, or loader path.

## Scope

Static analysis only. No protocol implementation, APK, server build, deployment, or device test was performed. Authentication policy remains unchanged.
