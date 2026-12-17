# 2026-12-17 ILProject PE header repair progress

## Findings from first ILSpy attempt
- The first ILSpy job (run `49941485749`) did not actually reach the assembly because the workflow referenced the wrong export directory. The uploaded log was `File .../work/payload/exports/script_lib_ILProject.dll does not exist!`.
- After correcting the path, the second ILSpy attempt (run `49941658396`) loaded the file and failed with `System.BadImageFormatException: Missing data directory.`
- Local file identification after restoring the PE locator fields confirms the payload is a PE32 i386 Mono/.NET assembly with three sections. Its original header has masked fields.
- PE fields already restored in the diagnostic copy: `e_lfanew=0x80` and `SizeOfOptionalHeader=0xE0`.
- The CLR runtime metadata signature `BSJB` is present at file offset `0x6316AC`. The PE32 optional header has a CLR data-directory entry at index 14 (RVA `0x2008`, size `0x48`) in the unpatched bytes.
- The previous exception is consistent with the optional header's `NumberOfRvaAndSizes` field being zeroed/masked. The next diagnostic copy restores it to 16.

## Current attempt
- Workflow run `49941795743` (`Parse Unity client script bundles`) includes the corrected export path and restores `NumberOfRvaAndSizes=16` at optional-header offset `0xF4`.
- At report creation time the run is still processing the UnityFS export step; no new ILSpy result is available yet.
- Do not claim decompilation succeeded until the new artifact contains actual source files or a successful ILSpy log.

## Next technical path
1. Inspect the next ILSpy log.
2. If it reports another malformed PE header field, reconstruct the remaining PE32 optional-header and section-table values using the CLI directory and CLR header metadata.
3. If ILSpy succeeds, extract exact login/gateway/character handlers and message ID fields.
4. If PE repair remains brittle, parse CLR metadata directly using a managed metadata reader and map TypeDef/MethodDef and string heap entries.
