# Original update CDN live probe (2026-12-16)

## Scope and method

Workflow run `49744965110` completed successfully. The job downloaded the original APK, traced the IL2CPP update path and performed read-only HTTP GET probes against the version API and the two CDN hostnames already embedded in the APK / returned by the API. No remote data was modified.

## Live endpoint results

Version API request:

`https://lb.zxgl.net/game/getVersion?serviceId=4001&version=0.1.251`

- HTTP 200; response body 108 bytes.
- JSON: `{"ret":0,"ts":false,"updateUrl":"https://4007151206.cdn.123clouddisk.com/4007151206/ZZ","version":"0.1.270"}`
- Body SHA-256: `90c479d3d6f358ff6cb6165f2411bcb316e2361595e94519ea2cfe75d94cccd5`.

The following five filenames were probed at both CDN roots:

- `https://4007151206.cdn.123clouddisk.com/4007151206/ZZ`
- `https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ`

| Path | HTTP | Bytes | Result |
|---|---:|---:|---|
| `version.json` | 200 | 116 | JSON version config |
| `recommend.json` | 200 | 227 | JSON server list |
| `filelist.txt` | 403 | 41 | `{"code":1023,"message":"文件不存在"}` |
| `insidelist.txt` | 403 | 41 | `{"code":1023,"message":"文件不存在"}` |
| `update.txt` | 403 | 41 | `{"code":1023,"message":"文件不存在"}` |

Both CDN hosts returned the same status/size pattern. The successful CDN `version.json` body has SHA-256 `3bcd6ab1d4f6a4ba258c48451f226bb3bb79dc8e9b10ac486dcbabe330fe4a9d` and contains:

`{"ret": 0, "ts": false, "updateUrl": "https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ", "version": "0.1.270"}`

This is a notable distinction: the business version API returned a .com updateUrl, while the CDN-hosted version.json returned a .cn updateUrl. Treat them as separate observed responses; do not silently normalize one to the other.

The successful `recommend.json` response contains one entry named `诛仙归来首区`, with `ip` set to `127.0.0.1` and `port` 18086. This is what the endpoint returned; it is not evidence that the address is publicly reachable.

## Code-level findings correlated with the probe

- `GameConfig.ParseVersionConfig` (RVA `0xF4ABD8`) stores the JSON `updateUrl` value in `GameConfig.UpdateUrl` (static offset `0x48`).
- `Main.SendGetUpdateCDNPath` (RVA `0x10CC418`) calls `GameSDK.GetUpdateCDNPath` (RVA `0x1891B74`).
- `Main.OnSDKCDNResult(bool,string)` (RVA `0x10CC57C`) writes the callback's domain-list argument into `PlatformSDK.CDNList` at instance offset `0x150`, on the success branch.
- `PlatformSDK.GetCDNPath` (RVA `0x1257094`) returns the singleton's `CDNList` field (with a fallback branch when empty).
- `UpdateManager.DownloadRemoteFileList` (RVA `0xEBE704`) calls that getter, splits its result on comma, and prepares the CDN candidate list.
- The inspected Android Java `BaseSDK.LT_GetUpdateCDNPath()` remains an empty stub. Static callback wiring does not prove the Android runtime supplies a successful domain-list callback.

## Interpretation and limits

1. The version API and two CDN roots are live and return configuration JSON.
2. The three tested root-level manifest names are absent at both hosts as of this probe. HTTP 403 here is the CDN's JSON “file does not exist” response, not a general authorization failure.
3. This does **not** prove the CDN host is invalid or that manifests are unavailable elsewhere. Only the exact tested paths are ruled out.
4. The client contains `/update.txt`, `filelist.txt`, `insidelist.txt`, and the embedded path strings `version.json`, `recommend.json`, and `servers-`; the precise manifest subdirectory / dynamic filename remains unresolved.
5. No bulk download should be started and no client/server URL should be changed until the real manifest URL and SDK callback behavior are established.

## Artifact

The successful workflow artifact is `original-client-resource-update-pipeline` from run `49744965110`. It contains `original-update-probe/report.json`, response bodies, hashes, IL2CPP disassembly, class layouts, and the packaged APK manifest samples.
