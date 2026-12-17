# Script library retrieval probe result

Date: 2026-12-17
Workflow run: `49940172414`
Artifact: `original-script-library-bundle-probe` (ID `17065028016`).

## CDN probe results

The manifest-listed candidate was tested with a bounded 1 MiB HTTP Range request against the known CDN host:

| Candidate URL suffix | Result |
|---|---|
| `/script_lib.bundle` | HTTP 403, `{"code":1023,"message":"文件不存在"}` |
| `/assets/script_lib.bundle` | HTTP 403, `{"code":1023,"message":"路径不存在"}` |
| `/0.1.270/script_lib.bundle` | TLS handshake timeout; no conclusion |
| `/0.1.251/script_lib.bundle` | HTTP 403, `{"code":1023,"message":"路径不存在"}` |
| `/config.bundle` | HTTP 403, `{"code":1023,"message":"文件不存在"}` |

These results rule out only the tested CDN paths at the time of the probe. They do not invalidate the APK-embedded copy.

## Extraction route

The full original APK's inventory already records `assets/script_lib.bundle` (5,339,146 bytes), matching the packaged update manifest size. The gateway-protocol workflow was updated in commit `af36ae23ea5ea3c3f28fc445c83cc1d6086bb241` to preserve:
- `assets/script_lib.bundle`
- `assets/config.bundle`
- `assets/bundlemap.map.txt`
- the previously targeted opaque Unity runtime payloads.

Workflow run `49940255538` is processing that updated extraction. Its artifact should be used to inspect the embedded bundle directly; do not continue guessing CDN path variants unless updater code establishes another exact URL rule.

## Current conclusion

The APK copy is the next actionable source for dynamic code. CDN object retrieval at the guessed paths is unsuccessful. No DLL or ILProject payload has been extracted yet, and no new game message IDs or protobuf fields are established.
