# sjkwj.zip intake and archive manifest

## Intake
- Original upload: `sjkwj.zip`
- Archive size: 112,775,845 bytes
- SHA-256: `ef81d0f52c01fdde6c4a6ca8b21c32db43c96bffc9c9e9d88facce449fd78f17`
- ZIP entries: 143 (including directory entries)
- Intake inspected: 2026-12-17

## Important ABI finding
The archive contains both Android ABIs. This project targets **ARM64 only**:
- `sjkwj/lib/arm64-v8a/libil2cpp.so`: 55,188,186 bytes; ELF64, little-endian, machine 183 (AArch64); SHA-256 `62f81e117a3c2c8389170ed0af3e5a88d4d42e60bc1abbdc3b9bfd4430bae5dc`
- `sjkwj/lib/armeabi-v7a/libil2cpp.so`: 48,045,134 bytes; ELF32, little-endian, machine 40 (ARM). Do not use this binary for ARM64 disassembly.

## Core client files
- `sjkwj/AndroidManifest.xml` — 39,712 bytes; SHA-256 `272c2979f4c3cf9224e4ba9435cd0146716875fa411c55737ddac8fe827c65ae`
- `sjkwj/Metadata/global-metadata.dat` — 9,068,280 bytes; SHA-256 `4f12715da172220099cec072cea98a36b8ba869b4c8af5d2a7d3dea2a64e88fd`
- `sjkwj/classes.dex` — 1,793,908 bytes
- `sjkwj/classes2.dex` — 2,327,532 bytes
- `sjkwj/config.txt` — 321 bytes; SHA-256 `ca626aee14ca7f2508e032ecfe566fcb4a4e768b0b7aa195c705d0788db2ad0e`

## Embedded config.txt
```ini
#net def
SERVER_LIST_HOST = http://127.0.0.1:8787/game/
SERVER_FOLDER = test
PHOTOURL = http://127.0.0.1:8787/game/uploadFile?
VERSION_CODE = 0.1.251
DEF_LOG = true
LOW = false
SERVER_LIST_FROM_LOCAL = false
ZONE = 1
CHANNEL = intl
PlatformPath = android
CDN_LIST = http://127.0.0.1:8787/test/
SERVICE_ID = 4001
GM = true
```

## ARM64 native libraries
The archive includes `libil2cpp.so`, `libunity.so`, `libclient.so`, `libtcpcore-master.so`, `libtcpdownloadproxy.so`, `libtcpthirdparties-master.so`, `libthemis.so`, and other ARM64 libraries. The full file inventory was inspected from the uploaded ZIP.

## Storage status
This commit records the archive identity, integrity hashes, ABI validation, and core file inventory. It does **not** mean the 112.8 MB original ZIP or its native binaries have been uploaded as GitHub repository assets. The available GitHub connector supports repository text/blob operations and Actions artifact download, but exposes no binary release-asset upload operation. The original ZIP remains the source attachment in this conversation until a supported binary upload path is available.

## Analysis rule
All disassembly and protocol conclusions for this project must use files under `sjkwj/lib/arm64-v8a/`. The `armeabi-v7a` binaries are retained only as archive inventory and must not be mixed into ARM64 findings.
