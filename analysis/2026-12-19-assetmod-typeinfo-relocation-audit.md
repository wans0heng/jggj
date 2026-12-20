# AssetMod TypeInfo relocation and reference audit

Date: 2026-12-19
Branch: server-0.5.17-protocol-repair
Source build: archived client release asset 885431640
Workflow run: 50410814244 (#7)
Workflow result: success

## Confirmed direct relocation

The ELF scan found exactly one displayed candidate direct relocation for the known AssetMod ScriptMetadata address:

| TypeInfo | Relocation target slot | Section | Relocation section/type | Addend |
|---|---:|---|---|---:|
| AssetMod | 0x03250DD8 | .got | .rela.dyn / 1027 (R_AARCH64_RELATIVE) | 0x0333DC68 |

This establishes that the GOT slot at 0x03250DD8 is relocated to the AssetMod ScriptMetadata address 0x0333DC68 in this exact archived build. It does not by itself prove that the slot is read at runtime or that an AssetMod instance is created.

## Important correction: same-page ADRP is not an exact reference

The scanner reported executable ADRP instructions targeting page 0x03250000 near offsets that also contain the AssetMod relocation slot. The displayed instruction sequences use LDR offsets such as 0xF10:

- 0x95BF7C: `adrp x0, #0x3250000`; `ldr x0, [x0, #0xf10]`
- 0x95BFB8: `adrp x9, #0x3250000`; `ldr x9, [x9, #0xf10]`

Those effective addresses are 0x03250F10, not 0x03250DD8. Therefore these instructions are only same-page candidates and must not be described as accesses to the AssetMod TypeInfo slot. The current scanner has not established an exact executable reference to 0x03250DD8.

## Next analysis

1. Extend the scanner to calculate effective addresses from ADRP plus following ADD/LDR/STR offsets and report only exact matches to 0x03250DD8.
2. If an exact reference is found, identify its containing native method and inspect the surrounding control/data flow before inferring initialization.
3. Separately trace ILRuntime AppDomain assembly loading and the Functions.Net.Send delegate binding. The AssetMod relocation alone does not answer either question.

## Scope and limitations

- Static analysis only; no APK patch, build, deployment, or real-device test was performed.
- No authentication changes were made. Passwordless UID login remains prohibited; /roleList remains Bearer-ticket-only.
- A relocation to ScriptMetadata is evidence of a pointer slot, not proof of runtime module registration, object construction, or assembly loading.
