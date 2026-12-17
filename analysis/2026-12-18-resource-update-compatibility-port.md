# Original client resource-update compatibility port — 2026-12-18

## Evidence used

- The retained ARM64 client CDN trace artifact from workflow run `49681922264` completed all analysis steps and uploaded artifact `16945278392`.
- The Android implementation was read from branch `feature/original-resource-update`:
  - `OriginalUpdateProtocol.kt`
  - `ResourceCatalog.kt`
  - `AppFileManager.kt`
- The implementation details below distinguish directly observed compatibility behavior from the new C# port.

## Observed Android compatibility contract

`OriginalUpdateProtocol.kt` accepts GET and HEAD. It normalizes the legacy `/test/` prefix and the `/game/` alias (except `/game/getVersion`). It handles:

- `/version.json` and `/game/getVersion`: JSON object with `ret:0`, `ts:false`, `updateUrl` set to the request origin, and `version` from server configuration.
- `/update.txt`: generated manifest with a `#version <version>` header.
- `/recommend.json`, `/insidelist.txt`, `/bundlemap.map.txt`, and `/filelist.txt`: served as files when uploaded. The Kotlin implementation explicitly says opaque manifests are not fabricated.
- Resource files: GET/HEAD, byte ranges, 206 Partial Content, 416 Range Not Satisfiable, `Content-Range`, `Accept-Ranges: bytes`, and cache headers.

`ResourceCatalog.kt` generates `filelist.txt` from real files using rows in the form `relativePath|md5|size|1`. It excludes the file list itself and certain control files from its generated file list. `update.txt` includes the generated file list as a downloadable entry.

## C# integration changes in the local integration source tree

Added `ZxGame/OriginalResourceUpdateHost.cs` and routed it from `GatewayHost.Handle` before the legacy JSON API handler.

Configuration:
- `ZX_RESOURCE_DIR`: resource root; defaults to `ZX_CONTENT_DIR`.
- `ZX_RESOURCE_VERSION`: numeric dotted version; defaults to `0.1.0`.
- `ZX_RESOURCE_BASE_URL`: optional externally reachable base URL. If unset, the request Host and validated forwarded scheme are used.

Implemented:
- `/game/getVersion`, `/getVersion`, `/version.json`, `/update.txt`, and file serving under the resource root.
- GET and HEAD; single byte-range support including 206 and 416 responses.
- Real MD5/size manifest generation if `filelist.txt` is absent; `filelist.txt` is included in the update manifest.
- Path traversal and reparse-point/symlink rejection.
- Missing opaque manifests return 404; they are not generated or guessed.

## Verification

- Static integration checks: **26/26 passed**.
- No `dotnet`, `csc`, or `mcs` executable is available in the current environment. C# compilation, Android APK generation, HTTP runtime tests, and device tests have **not** been performed.
- The standalone GitHub branch currently contains the Android host project and tests but does not contain the local `ZxGame` source tree. Therefore these C# changes are in the local integration workspace and are not represented as a completed server-source commit on that branch.

## Remaining protocol verification

- The ARM64 trace still needs to establish the exact production updater request URL, query semantics, and whether the client uses the `/game/getVersion` or `/getVersion` alias in this build.
- Opaque `recommend.json`, `insidelist.txt`, and `bundlemap.map.txt` must be supplied from authentic client/server data.
- Configure `ZX_RESOURCE_BASE_URL` to an address reachable by the phone; a loopback or emulator-only host value is not suitable for a physical device.
