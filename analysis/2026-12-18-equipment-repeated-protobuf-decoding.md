# 2026-12-18 — Protobuf repeated integer decoding for equipment requests

## Source evidence
The uploaded C# client protocol classes `CSPutOnEquipment.MergeFrom` and `CSTakeOffEquipment.MergeFrom` accept both tags for repeated integer fields:
- unpacked wire-type 0
- packed wire-type 2

For 37402, field 1 is repeated int64 item IDs and field 2 is repeated int32 positions. For 37403, field 1 is repeated int32 positions. The optional enum fields are separate varints (37402 field 3; 37403 field 2).

## Implementation
Added Kotlin protobuf helpers:
- `readRepeatedInt64Field`
- `readRepeatedInt32Field`
- shared decoder that accepts packed and unpacked encodings, skips unrelated supported wire types, and rejects truncated or malformed fields.

## Scope / remaining work
This is protocol parsing groundwork only. It does not yet dispatch 37402/37403, validate equipment configuration, mutate equipment, or send 37401. Those steps remain separate and must be implemented against the original Equip.cs behavior.
