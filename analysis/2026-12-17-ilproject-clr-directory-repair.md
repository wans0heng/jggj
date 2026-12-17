# 2026-12-17 ILProject CLR directory and section repair

## Why the previous PE repair still failed
The exported payload is a deliberately damaged PE32 assembly. Restoring only the PE signature locator, optional-header size, and `NumberOfRvaAndSizes` was insufficient. The previous ILSpy diagnostic still returned `System.BadImageFormatException: Missing data directory`.

## Independently verified PE/CLR layout
For `script_lib_ILProject` (12,888,064 bytes):
- PE header offset: `0x80`
- COFF machine: `0x014c` (i386), 3 sections
- PE32 optional header starts at `0x98`
- Optional header size: `0xE0`
- `NumberOfRvaAndSizes`: `16`
- CLR runtime header data-directory entry (index 14): RVA `0x2008`, size `0x48`
- CLR header file offset: `0x208`
- CLR metadata root signature `BSJB`: file offset `0x6316AC`
- CLR metadata root version string: `v4.0.30319`

The PE .text section's original raw size/virtual size fields are masked to `0x003F3F00`, which does not cover the metadata root. With the current .text mapping (VA 0x2000, raw pointer 0x200), the metadata file offset corresponds to RVA `0x6318AC`. The BSJB streams extend through file offset `0xC49F2A`; metadata root extent is therefore `0x61887E`.

## New diagnostic patch
Workflow run `49942105443` restores on a diagnostic copy:
- `e_lfanew=0x80`
- `SizeOfOptionalHeader=0xE0`
- `NumberOfRvaAndSizes=16`
- CLR metadata RVA `0x6318AC` and size `0x61887E`
- .text virtual size and raw size to `file_size - 0x200`

This run has completed UnityFS extraction and .NET tool installation. At report time, the ILSpy recovery/decompilation step is still running; no success or failure result is available yet.

## Remaining integrity issue
The metadata root's internal stream directory includes values with repeated `0x3F` bytes (for example `#~`, `#Strings`, `#US`, `#GUID`, `#Blob` offsets/sizes). These may be deliberately masked and could require a separate metadata reconstruction stage even if the outer PE/CLR directory is repaired.

## Next steps
1. Inspect run `49942105443` after completion and capture its ILSpy output.
2. If the outer PE now parses but metadata heaps/tables fail, reconstruct the masked metadata stream offsets and table indexes or use the second embedded ILProject copy as a comparison.
3. Recover concrete TypeDef/MethodDef and static message ID fields before asserting any message number or Protobuf schema.
