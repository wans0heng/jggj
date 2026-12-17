# 2026-12-17 CLI metadata root and table inventory

## Input

Original PE file:
`netmod-analysis/unity-analysis/exports/a9902510919229aa1a20578c3c96d037_ILProject`

The file was inspected directly, not through the decompiled type list.

## PE and CLI directory

- File size: 12,850,688 bytes.
- PE signature: `PE\0\0` at file offset `0x80`.
- Machine: `0x014c` (I386).
- Optional header: PE32 (`0x010b`).
- Section count: 3.
- CLI data directory: RVA `0x2008`, size `0x48`.
- CLI metadata RVA: `0x62e2ec`, size `0x6148d8`.
- Metadata root signature: `BSJB`.
- Metadata root file offset: `0x62c4ec`.

## Metadata streams

The metadata root exposes five streams:

| Stream | Relative offset | Size |
|---|---:|---:|
| `#~` | `0x6c` | `0x3e9130` |
| `#Strings` | `0x3e919c` | `0x10e2ac` |
| `#US` | `0x4f7448` | `0x7d138` |
| `#GUID` | `0x574580` | `0x10` |
| `#Blob` | `0x574590` | `0xa0348` |

## Table inventory

The `#~` stream header reports these row counts:

| Table ID | Table | Rows |
|---:|---|---:|
| 0 | Module | 1 |
| 1 | TypeRef | 754 |
| 2 | TypeDef | 12,073 |
| 4 | Field | 63,720 |
| 6 | MethodDef | 95,519 |
| 8 | Param | 58,937 |
| 9 | InterfaceImpl | 250 |
| 10 | MemberRef | 20,880 |
| 11 | Constant | 12,309 |
| 12 | CustomAttribute | 10,155 |
| 15 | ClassLayout | 10 |
| 17 | StandAloneSig | 13,169 |
| 18 | EventMap | 2 |
| 20 | Event | 2 |
| 21 | PropertyMap | 3,636 |
| 23 | Property | 19,285 |
| 24 | MethodSemantics | 25,933 |
| 25 | MethodImpl | 136 |
| 27 | TypeSpec | 5,863 |
| 29 | FieldRVA | 58 |
| 32 | Assembly | 1 |
| 35 | AssemblyRef | 31 |
| 41 | NestedClass | 2,405 |
| 42 | GenericParam | 277 |
| 43 | MethodSpec | 2,457 |
| 44 | GenericParamConstraint | 104 |

The string heap contains the literal names `QuestManager` and `ModQuest`. Their presence in the heap alone does not establish their TypeDef row or methods.

## Current status

This pass successfully located and inventoried the original CLI metadata. It did **not** yet decode TypeDef/MethodDef rows, map string-heap indices to metadata owners, or extract method bodies. Therefore no new QuestManager implementation behavior is claimed.

## Next technical step

Implement table row-size calculation from the `#~` valid mask, heap-size flags, simple table indices, and coded indices. Then:
1. Locate TypeDef rows whose name/namespace identify `QuestManager` and `ModQuest`.
2. Read their FieldList and MethodList ranges.
3. Resolve MethodDef names and signatures through `#Strings` and `#Blob`.
4. Map method RVAs through PE sections and decode IL for `EventHandlerForRole`, `FireEvent`, and `SyncQuestGoal`.

No Android server code or APK was changed.
