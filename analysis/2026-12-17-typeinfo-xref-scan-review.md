# 2026-12-17 TypeInfo global xref scan review

## Run status

- Workflow run: 50000859929
- Commit analyzed: 2f5b063e36debe7622c8a2847db505bfa07fea2e
- Result: completed successfully
- Output: analysis/2026-12-17-typeinfo-global-xrefs.txt

## What the scan actually establishes

The scan reports instruction references to all ten Main.createModules() global slots:

| Slot | Address | Matching memory instructions |
|---:|---:|---:|
| 1 | 0x032852D8 | 38 |
| 2 | 0x03270468 | 15 |
| 3 | 0x032924F8 | 55 |
| 4 | 0x0324C738 | 51 |
| 5 | 0x032A4FB8 | 55 |
| 6 | 0x03278120 | 72 |
| 7 | 0x032A4278 | 13 |
| 8 | 0x03259778 | 9 |
| 9 | 0x03295B68 | 14 |
| 10 | 0x03249DE8 | 43 |

The eleven candidate ScriptMetadata TypeInfo addresses (GridBuildMgr through WaterReflectionProbeMod) each report zero direct instruction references in this scan.

The report's WRITE XREFS section is empty; the matching references are READ-side uses of the ten global slots. This is consistent with the slots being populated by runtime metadata initialization rather than direct stores of an address literal in the scanned instruction patterns, but it does not prove that initialization mechanism.

## Important limits

1. A successful workflow means the disassembly and report-generation steps completed; it does not mean the TypeInfo slots have been mapped to managed classes.
2. The scan is instruction-pattern based (ADRP followed by limited ADD and memory-operand tracking). It does not parse ELF relocations, writable data/BSS contents, IL2CPP metadata-usage tables, or all register dataflow.
3. The scanner retains register aliases in a short instruction window and does not model all register clobbers, control flow, MOV propagation, indexed addressing, or helper-call side effects. Counts are candidate xrefs, not proof that every listed instruction is a semantically valid reference.
4. Zero direct code references to a ScriptMetadata address do not show that the class is absent or unregistered. Metadata addresses and runtime TypeInfo global slots are different layers.

## Next reliable mapping route

1. Parse the ELF program/section headers and relocation records for the ARM64 image, including writable data and BSS ranges.
2. Identify the IL2CPP metadata registration structures and metadata-usage tables for this build; recover the usage indices corresponding to each candidate class TypeInfo.
3. Trace the runtime metadata initialization helper(s) that resolve those usage indices and populate the ten global slots.
4. Cross-check each resolved slot against the class static-fields layout and the module object passed as x1 to ModuleMgr.AddModule() in Main.createModules().
5. Only then assign slot-to-class names. Do not infer the omitted eleventh subclass from the ten registration calls.

## Evidence boundary

This remains static analysis of the archived ARM64 client binary. It does not establish a live runtime class mapping, an actual TCP login, or successful entry into the game.