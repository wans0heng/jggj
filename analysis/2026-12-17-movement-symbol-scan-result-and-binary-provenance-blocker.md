# 2026-12-17 — Movement-symbol scan result and binary provenance blocker

Branch: `server-0.5.2-client-test-gateway`

## Scan attempt

Workflow run `50072363819` completed successfully:
https://github.com/wans0heng/jggj/actions/runs/50072363819

It downloaded and extracted:
- APK SHA-256: `0dd75f7b196127c6557a594441510554f4e2e4b28f321254561dcbbc54af8d3f`
- ARM64 `libil2cpp.so` SHA-256: `49890e50e57c22108d0ef760dbd02832af9d11e6e6833fd4aaf08225f6d3c954`
- `global-metadata.dat` SHA-256: `4f12715da172220099cec072cea98a36b8ba869b4c8af5d2a7d3dea2a64e88fd`

However, the generated movement-symbol report contained no dump.cs or script.json candidate results. The workflow's success conclusion only indicates its shell steps completed; it does not establish that IL2CPP method extraction succeeded. No movement method, message ID, protobuf schema, or send path was recovered.

## Critical provenance mismatch

The previously archived partial client `sjkwj.zip` has a different ARM64 library hash:
`62f81e117a3c2c8389170ed0af3e5a88d4d42e60bc1abbdc3b9bfd4430bae5dc`

Therefore the APK used by this scan is not proven to be the exact binary build the user tested. Even if candidate method offsets were recovered from this scan, they must not be applied to the `sjkwj.zip` client without a same-build match.

## Current verified state

- User confirmed joystick movement works locally.
- User confirmed reconnect returns the character to the spawn point.
- Server scene entry still uses fixed spawn coordinates.
- No confirmed server-side movement request handler or position persistence exists.
- DVector3 field encoding is known (fields 1/2/3, fixed32 float), but this alone does not identify the movement message contract.

## Next required evidence

The next valid step is to obtain the exact tested client build's `libil2cpp.so` and matching `global-metadata.dat`, or capture server runtime logs while the user moves the character. The current archive record says `sjkwj.zip` was partial and did not include the full Unity metadata/assets, so it is not sufficient by itself for exact-build IL2CPP method recovery.

Do not invent a movement message ID, payload fields, update frequency, authority model, or persistence behavior. No server source or APK was changed in this analysis.
