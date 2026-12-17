# 2026-12-17 ILProject metadata RVA correction

## Root cause found
The raw metadata root is at file offset `0x6316AC`. The .text section has:
- VirtualAddress = `0x2000`
- PointerToRawData = `0x200`

The correct RVA conversion is:

`RVA = file_offset - PointerToRawData + VirtualAddress`

Therefore:
`0x6316AC - 0x200 + 0x2000 = 0x6334AC`

The previous workflow incorrectly used `0x6318AC` (an arithmetic error of `0x1C00`). PEReader was behaving correctly: it mapped the incorrect RVA into the wrong raw bytes. The raw `BSJB` signature and all five metadata stream headers are present at the expected file offsets; the prior stream-header reconstruction was unnecessary and merely rewrote the same observed values.

## Corrective commit
Commit: `a3d00721aef76ce8381d32a1bdaa588c93889e55`

The workflow now patches the CLR metadata RVA to `0x6334AC` in both the diagnostic and ILSpy recovery copies. Run `49943423088` is the validation run.

## Next validation
1. Confirm PEReader maps RVA `0x6334AC` to `BSJB`.
2. Run ILSpy on the repaired copy.
3. If successful, extract login, gateway-login, character-login and message-registration implementations, then recover concrete message IDs and Protobuf fields.
4. If ILSpy still fails, inspect the next exact metadata/PE diagnostic rather than changing protocol assumptions.

No message IDs or Protobuf field numbers are claimed until recovered from code or verified runtime traffic.
