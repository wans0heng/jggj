# 2026-12-17 ILProject COR20 header diagnostic

## Confirmed result from run 49942105443
The second PE repair moved ILSpy past the previous `Missing data directory` exception, but decompilation still failed with:
`System.BadImageFormatException: Invalid COR20 header signature.`

The extracted and patched copy was independently inspected:
- CLR header at file offset `0x208`, size field `0x48`
- CLR metadata RVA patched to `0x6318AC`
- CLR metadata size patched to `0x61887E`
- metadata root at file offset `0x6316AC` begins with `BSJB`
- .text section size was extended, but image-size consistency had not yet been restored.

## Follow-up patch in run 49942322705
The next diagnostic copy additionally restores:
- PE32 `SizeOfImage=0xC4E000`, aligned to the extended .text extent
- PE32 `SizeOfCode=file_size-0x200`

The run completed bundle extraction and .NET setup; its ILSpy step was still running when this note was created. No final result is asserted.

## Protocol status
No numeric message IDs, concrete Protobuf field numbers, or complete login request/response layouts have yet been verified. The dynamic assembly symbol names are confirmed, but symbol presence alone is insufficient to implement the TCP login protocol.
