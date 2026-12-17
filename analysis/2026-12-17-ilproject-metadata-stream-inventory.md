# 2026-12-17 ILProject metadata stream inventory and diagnostic correction

## Confirmed bundle exports
The UnityFS parser successfully exports two independent ILProject TextAssets:
- `script_lib_ILProject`: 12,888,064 bytes; metadata root `BSJB` at file offset `0x6316AC`.
- `a9902510919229aa1a20578c3c96d037_ILProject`: 12,850,688 bytes; metadata root `BSJB` at file offset `0x62C4EC`.

Both contain CLR metadata version `v4.0.30319` and five stream names: `#~`, `#Strings`, `#US`, `#GUID`, `#Blob`.

## Important correction to PEReader diagnostic
Run `49942463331` did not inspect the repaired PE. The PEReader diagnostic step ran before the later ILSpy step created `script_lib_ILProject.dll`, so it failed with `FileNotFoundException`. The later ILSpy step still emitted `Invalid COR20 header signature`. The diagnostic has now been reordered internally to create the patched DLL before PEReader opens it; run `49942668526` contains that correction and is in progress.

## Metadata stream header bytes
At the `BSJB` root, the script_lib metadata stream headers currently decode to:
- `#~`: offset `0x6C`, size `0x3EAFCC`
- `#Strings`: offset `0x3E3F38`, size `0x103F20`
- `#US`: offset `0x4F3F58`, size `0x73F3F`
- `#GUID`: offset `0x577F3F`, size `0x10`
- `#Blob`: offset `0x577F3F`, size `0xA093F`

Several fields contain suspicious `0x3F` bytes, and the `#GUID` and `#Blob` offsets are identical, which is not a valid layout for ordinary non-empty adjacent streams. These are likely additional masked/corrupted fields. The second ILProject copy has the same five stream names but different field values, so it is a useful comparison, not a byte-for-byte substitute.

## Protocol implications
The method-name inventory still supports the existence of account login, gateway login, character login, and reconnect paths. It does not yet expose verified message IDs or Protobuf schemas. Recovering the metadata stream headers/heaps is now the next prerequisite to decompile actual method bodies and static message type definitions.
