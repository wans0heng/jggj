# 2026-12-17 — DVector3 protobuf field numbers and wire type confirmed from ARM64 machine code

Branch: `server-0.5.2-client-test-gateway`

## Binary identity

The trace output is preserved under:

- `analysis/dvector3-run-50067601820/build-id.txt`
- `analysis/dvector3-run-50067601820/dvector3-writeto.txt`
- `analysis/dvector3-run-50067601820/dvector3-mergefrom.txt`
- `analysis/dvector3-run-50067601820/dvector3-accessor-neighborhood.txt`
- `analysis/dvector3-run-50067601820/verification.txt`
- `analysis/dvector3-run-50067601820/sha256.txt`

Workflow run: https://github.com/wans0heng/jggj/actions/runs/50067601820

Detected GNU Build ID: `bae1389691c47de697b63f1f1108ba7e33892ecc`

Expected GNU Build ID: `bae1389691c47de697b63f1f1108ba7e33892ecc`

The IDs match. The APK SHA-256 is `0dd75f7b196127c6557a594441510554f4e2e4b28f321254561dcbbc54af8d3f`; the ARM64 `libil2cpp.so` SHA-256 is `49890e50e57c22108d0ef760dbd02832af9d11e6e6833fd4aaf08225f6d3c954`.

## WriteTo evidence

At RVA `0x1487EF8`, the generated writer checks the three optional/presence flags at object offsets 0x0, 0x8 and 0x10, and loads the corresponding float values from offsets 0x4, 0xC and 0x14.

The three calls set the protobuf field-number argument register `w1` to:

- `1` at RVA `0x1487FB0`
- `2` at RVA `0x1488038`
- `3` at RVA `0x14880D8`

Each call passes the corresponding scalar float in `s8/v0` to the generated stream writer. This establishes the field numbers emitted by `DVector3.WriteTo`.

## MergeFrom evidence

At RVA `0x1488250`, the parser dispatches on the decoded protobuf tag:

- `0x0D` (decimal 13) branches to the first float reader and stores the value/presence flag for the first component.
- `0x15` (decimal 21) branches to the second float reader and stores the second component.
- `0x1D` (decimal 29) branches to the third float reader and stores the third component.

These tags decode as:

- `(1 << 3) | 5 = 0x0D`
- `(2 << 3) | 5 = 0x15`
- `(3 << 3) | 5 = 0x1D`

Protobuf wire type 5 is fixed32, which is the standard encoding for a 32-bit float.

## Confirmed schema

| Component | Field number | Wire type | Value type |
|---|---:|---:|---|
| X | 1 | 5 (fixed32) | float |
| Y | 2 | 5 (fixed32) | float |
| Z | 3 | 5 (fixed32) | float |

This confirms the existing server-side `Proto.float32(1, x)`, `Proto.float32(2, y)`, and `Proto.float32(3, z)` encoding used for scene spawn position and direction.

## Impact and boundary

The previous uncertainty about DVector3's field tags and wire types is resolved for this exact client binary. The server's three-component float32 encoding is correct.

This does not prove that the client accepts the entire `SCRoleEnterScene(60001)` object graph, that scene 301 loads successfully, or that the client reaches its after-role-enter/65001 diagnostic gate. Those still require runtime evidence. No change to server source or APK was made in this analysis.
