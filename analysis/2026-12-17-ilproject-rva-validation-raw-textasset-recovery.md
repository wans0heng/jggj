# 2026-12-17 ILProject metadata RVA validation and raw TextAsset recovery

## RVA fix is verified
The corrected CLR metadata RVA is `0x6334AC`, calculated from:
- metadata root raw file offset: `0x6316AC`
- .text PointerToRawData: `0x200`
- .text VirtualAddress: `0x2000`

PEReader now maps that RVA to the raw `BSJB` signature (`42 53 4A 42 01 00 01 00`). This confirms the PE section mapping and CLR metadata root are correct.

## ILSpy result after RVA correction
ILSpy now gets past the COR20 header and metadata-root checks, but reports:
`System.BadImageFormatException: Illegal tables in compressed metadata stream.`

This moves the fault inside the metadata tables stream. The original stream directory has masked-looking values (0x3F bytes) in several offsets/sizes, and the compressed metadata table payload also contains many 0x3F bytes.

## Key extraction hypothesis
The previous UnityPy export path converted `m_Script` to UTF-8 when it was a Python string:
`script.encode("utf-8", "replace")`.
If the TextAsset contains a binary PE assembly and UnityPy decoded it as text, invalid bytes would have been irreversibly replaced with question marks (0x3F) in the exported DLL.

The parser workflow has now been updated (commit `9a2e833f096025bfbec0db933108e459c9d4371c`) to:
1. Preserve each TextAsset's exact serialized object via `obj.get_raw_data()`.
2. Parse the TextAsset layout (aligned name, int32 script length, exact script bytes).
3. Export both the exact raw script and the previous decoded view for comparison.
4. Record the m_Script runtime type, raw script magic, size, hash and symbol hits.

Validation run: `49943871905`.

## Next
- Check whether the raw-script export starts with `MZ` and whether its metadata tables contain fewer 0x3F bytes.
- If raw export is intact, repair only the PE header/RVA and run ILSpy again.
- If raw export remains corrupted, inspect UnityPy's TextAsset reader and the serialized object bytes to recover the original field without string conversion.
