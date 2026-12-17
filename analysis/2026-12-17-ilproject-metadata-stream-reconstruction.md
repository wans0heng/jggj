# 2026-12-17 ILProject metadata stream directory reconstruction hypothesis

## Evidence
The primary `script_lib_ILProject` metadata root is at file offset `0x6316AC`. Its stream header fields contain suspicious `0x3F` placeholder bytes. The five stream names and header field offsets are:
- `#~` header at root+0x20
- `#Strings` header at root+0x2C
- `#US` header at root+0x40
- `#GUID` header at root+0x4C
- `#Blob` header at root+0x5C

## Candidate reconstruction (not yet validated by successful decompilation)
Using contiguous stream boundaries and 4-byte alignment, the diagnostic copy now proposes:
| Stream | Offset | Size |
|---|---:|---:|
| #~ | 0x6C | 0x3EAFCC |
| #Strings | 0x3EB038 | 0x108F20 |
| #US | 0x4F3F58 | 0x83FE8 |
| #GUID | 0x577F40 | 0x10 |
| #Blob | 0x577F50 | 0xA092E |

These values are a reconstruction hypothesis based on adjacent stream boundaries, not yet a verified recovered assembly. The run `49943137559` tests the candidate stream directory in the repaired PE copy and prints both raw bytes at the known `BSJB` offset and PEReader's RVA-mapped bytes.

## Known mapping discrepancy
PEReader successfully parsed:
- PE32, 3 sections
- .text: VA `0x2000`, VirtualSize `0xC4A600`, raw pointer `0x200`, raw size `0xC4A600`
- CLR metadata RVA `0x6318AC`, size `0x61887E`

But `GetSectionData(0x6318AC)` returned `0106730323000A28`, while the raw file at offset `0x6316AC` begins `BSJB`. The current run prints the section headers and raw bytes together to isolate the discrepancy.

## Status
No method-body decompilation or message-ID/Protobuf schema recovery is claimed yet. Only after the candidate metadata streams and RVA mapping are accepted by PEReader/ILSpy can the login method bodies be trusted.
