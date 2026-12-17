# 2026-12-17 Raw TextAsset bytes recovered; metadata stream offsets corrected

## Exact binary recovery confirmed
The UnityPy TextAsset reader exposed `m_Script` as a Python `str`, not bytes. The earlier export path encoded that string with UTF-8 replacement, corrupting many bytes. Exporting the serialized TextAsset object and extracting the script field directly recovered the exact binary payload.

For `script_lib.bundle`:
- raw script size: 12,888,064 bytes
- SHA-256: `aecc4ac7d9ecc4a0855f0a12bc170d1b1a8a74918e96c6f60a4ade1d9f2e556f`
- magic: `4D 5A 90 00 03 00 00 00`
- byte 0x3F frequency: 0.14%
- previous UTF-8 decoded view byte 0x3F frequency: 12.75%

The second bundle copy was recovered too:
- raw script size: 12,850,688 bytes
- SHA-256: `77eb65ae9af4eeccc41b566dd36954028d6362aef235b27f49f4867a5b7089d6`
- magic: `4D 5A 90 00 03 00 00 00`
- byte 0x3F frequency: 0.13%

Artifact from run `49943945784`: `17066950884`.

## Correct raw metadata stream directory
The exact first raw assembly contains these intact stream headers:
| Stream | Offset | Size |
|---|---:|---:|
| #~ | 0x6C | 0x3EAFCC |
| #Strings | 0x3EB038 | 0x10F020 |
| #US | 0x4FA058 | 0x7DF80 |
| #GUID | 0x577FD8 | 0x10 |
| #Blob | 0x577FE8 | 0xA099C |

The previous values `#Strings=0x3EB038/0x108F20`, `#US=0x4F3F58/0x83FE8`, etc. were incorrect because they came from the text-damaged view. The exact raw #Strings heap starts with `00 46 75 6E 63 74 69 6F 6E...` (valid string data).

The #~ valid mask and row counts now parse into plausible values. The previous ILSpy `Read out of bounds` error was caused by rewriting stream headers with those incorrect text-view values.

## Next validation
Commit `a7d03329151d9a660b10a82d1302c55567ac98de` removes both stream-directory rewrites, preserves the original raw metadata stream headers, updates the CLR metadata size to `0x618984`, and uses the exact raw script export. Run `49944186086` validates ILSpy against this corrected raw assembly.

No protocol message IDs or Protobuf field numbers are claimed until the recovered method definitions are inspected.
