# Client resource update analysis

## Confirmed from the original client

- Package: `com.pwrd.zxback.laohu`
- APK package version: `0.1.40`
- Embedded resource config version: `0.1.251`
- Official version endpoint response previously observed for service ID `4001` and client version `0.1.251`:
  - `ret: 0`
  - `version: 0.1.269`
  - `updateUrl: https://4007151206.cdn.123clouddisk.com/4007151206/ZZ`
- Android CDN provider path includes `GameSDK.GetUpdateCDNPath`, the Android LTSDK implementation, and a callback into the game-side listener / `Main.OnSDKCDNResult`.
- The client has separate local, package, and remote resource file-list handling, plus MD5/size checks and ZIP extraction.

## Important distinction

The APK version, embedded config version, and remotely reported resource version are separate values. Do not treat `0.1.40` as the resource version.

## Version-isolated resource storage requirement

Every resource version must have its own immutable namespace. Never merge files from different versions or overwrite another version's files.

Recommended server-side layout:

```text
resources/
  0.1.251/
    filelist.txt
    insidelist.txt
    files/...
  0.1.269/
    filelist.txt
    insidelist.txt
    files/...
  versions.json
```

Repeated synchronization of one version may verify and fill missing files in that same version only. A new version must be written to a new directory. Publish a version only after all listed files pass size and MD5 validation.

## Still unresolved — do not guess

- Exact URL path returned by the Android SDK callback.
- Exact JSON key-to-value mapping in the SDK callback.
- Whether SDK-provided CDN domains are tried sequentially and the exact retry/fallback policy.
- Exact mapping from the returned CDN base to `update.txt`, `filelist.txt`, `insidelist.txt`, and individual resource files.
- Whether `SERVER_FOLDER` or another version/channel component is appended by the client.
- Complete official remote file-list retrieval path.

Do not start a bulk downloader until these path rules and the remote list format are confirmed.

## Additional verified CDN callback findings (2026-12-16)

The successful AArch64 trace of the original ARM64 IL2CPP library identifies these method signatures:

- `Main.SendGetUpdateCDNPath()`
- `GameSDK.GetUpdateCDNPath()`
- `GameSDKListener.OnSDKGetUpdateCDNPathFinish(string json)`
- `GameSDKListener.OnSDKGetUpdateCDNPathFinish2(bool result, string domainList)`
- `Main.OnSDKCDNResult(bool result, string domainlist)`
- `LTSDKImpl_Android.GetUpdateCDNPath()`
- `LTSDKNative_Android.LT_GetUpdateCDNPath()`

This confirms the game-side callback contract is a success boolean plus a domain-list string. The JSON parser compares object keys and reads values; the exact mapping of its compared keys is not yet fully proven.

### New finding: domain list delimiter

The ARM64 disassembly of `UpdateManager.DownloadRemoteFileList` shows it calls `GOEGame.PlatformSDK.GetCDNPath()`, then calls `System.String.Split` with character `0x2c` (ASCII comma). Therefore, the string consumed by this update-manager path is comma-separated. This is a concrete code-level finding; it does not establish which domain is preferred or the complete failure/fallback policy.

The trace also shows `UpdateManager.OnErrorCDN` calls `GOEGame.PlatformSDK.GetCDNPath()` again. This proves the SDK path is consulted during CDN error handling, but does not by itself prove that the client advances through mirrors in a particular order.

### Resource-list observations

- The client contains the literal paths `/update.txt`, `filelist.txt`, and `insidelist.txt`.
- `SysConf` declares these names as update/resource list constants.
- `UpdateManager.DownloadRemoteFileList` and `DownloadUpdateFileList` are separate methods.
- The precise URL concatenation chain from the comma-separated CDN base to each list and resource file is still unresolved. No guessed URL template should be used for bulk synchronization.

## Next reverse-engineering targets

1. Resolve the four compared JSON keys in `GameSDKListener.OnSDKGetUpdateCDNPathFinish` to their exact literal values and semantics.
2. Recover `GOEGame.PlatformSDK.GetCDNPath()`'s source configuration field and normalization behavior.
3. Trace `UpdateManager.DownloadRemoteFileList` through its string concatenation and web-request calls to identify the exact `update.txt` URL.
4. Trace `DownloadUpdateFileList` and the subsequent file-download code to identify the exact `filelist.txt`, `insidelist.txt`, and payload URL rules.
5. Confirm the mirror retry order and termination conditions in `OnErrorCDN`.

Only after these are proven should `scripts/sync_official_resources.py` be implemented. It must keep each official resource version separate and verify every downloaded file's size and MD5 before publishing.

## Verified SDK CDN source field (2026-12-16)

The corrected declaration extraction now exposes the complete `PlatformSDK` field list. Its instance field `CDNList` is at offset `0x150` (336 bytes). The ARM64 body of `GOEGame.PlatformSDK.GetCDNPath()` reads the singleton `PlatformSDK` instance and reads the string at offset 336, with an emptiness check. This ties the CDN value consumed by `UpdateManager.DownloadRemoteFileList` to `PlatformSDK.CDNList`, rather than leaving the source as an unknown SDK field.

The same method has a fallback branch that reads a static string when the instance field is empty. The likely corresponding config field is `GameConfig.CDN_URL`, which is declared as a static field; the exact static-field mapping still needs a direct cross-reference before treating that fallback name as proven.

The practical implication is that the update manager does not directly use `GameConfig.CDN_LIST` as its immediate runtime source. It asks `PlatformSDK.GetCDNPath()`; the SDK-populated `PlatformSDK.CDNList` is the primary value to trace. The next reverse-engineering target is the producer that writes `PlatformSDK.CDNList` (including `GetPathSuccess(JsonData)` / the SDK callback chain), then the exact URL construction in the two list-download methods.

## Current server compatibility gap

The current Android test server exposes a custom JSON `/resource/version`, a single-root `/resource/filelist.txt`, and `/resource/files/{path}`. Its manifest generator emits four pipe-separated fields (`path|md5|size|1`), but its resource root is currently one shared directory and the endpoint format is not yet proven to match the original client's update protocol. It must not be described as original-client compatible yet.

Before changing the server routes to imitate the official protocol, the client URL construction and response expectations must be confirmed. Independently, resource storage must be made version-isolated so publishing a new version cannot overwrite the previous version.

## SDK CDN response parser follow-up (2026-12-16)

The corrected trace now includes `GameSDKListener.GetPathSuccess(JsonData)` and `GetPathFail(int)` (ARM64 RVAs `0x18A7FB4` and `0x18A8340`). `GetPathSuccess` receives parsed `JsonData`, performs indexed property lookups, and forwards the resulting value through the SDK callback/delegate path. This confirms the native SDK response is transformed into the callback consumed by the game's SDK listener; it is not simply a raw URL string passed directly into `UpdateManager`.

The exact JSON property names used by those indexed lookups are not yet proven from the disassembly's static-string references. The string metadata contains the candidate keys `domainList`, `result`, `msg`, and `code`, and the SDK log format names those four values in that order, but the log format alone is not enough to assign each key to each lookup. Keep this mapping marked unconfirmed until the static-string references are resolved.

The latest trace workflow completed successfully (run `49677272345`). Its artifact includes the missing `GetPathSuccess` and `GetPathFail` method bodies. The next trace should include `CheckRemoteVersion`, `CheckUpdate`, and `CheckLocalVersion` alongside the existing download methods, to connect the version response to the actual update-list URL construction.


## URL-construction trace follow-up (2026-12-16)

- UpdateManager.DownloadRemoteFileList calls GOEGame.PlatformSDK.GetCDNPath(), splits the returned string on comma (,), and iterates the resulting entries.
- For each candidate entry, it assembles a URL from a six-element string array using System.String.Concat(string[]). It then passes that URL to UpdateManager.FastStrFileGetWWW(string Url) and stores the returned text in fileListText (field offset 0xC8).
- The method stores the current CDN candidate index in cdnIdx (offset 0xF8) while processing the candidate list. This is consistent with candidate iteration, but the exact retry/fallback state transitions still need to be read from the error branches before describing mirror order.
- UpdateManager.DownloadUpdateFileList is a later, separate stage. It parses the downloaded remote list with ParseRemoteFileList, parses the downloaded update description, then calls CalculationDownloadList to determine the files to fetch.

The current artifact does not map the six concatenated string elements to their exact static-field names, so it is not yet safe to publish a literal URL template. The trace workflow has been extended to include FastStrFileGetWWW, OnDownloadStart, OnDownloadFinish, and OnDownloadCompleted, as well as the relevant DownloadFile / MtWebClient declarations. These additional method bodies are needed to connect the list URL to the actual request and payload download paths.

No server endpoint or resource directory layout has been changed based on an unproven URL guess.


## File verification and download-path trace follow-up (2026-12-16)

The latest successful trace run is `49678847520` (job `trace` succeeded; artifact `client-cdn-provider-trace`, ID `16944392994`). The artifact confirms:

- `DownloadFile` records each resource's `name`, `size`, `md5`, `tpe`, `ver`, `index`, `verStr`, and `isDownload`.
- The metadata contains the explicit client error text: `The Md5 of the downloaded file {0} does not match the expected. Expected:{1}, actual:{2}`. The client therefore has an expected-versus-actual MD5 mismatch path; a compatible resource publisher must calculate MD5 from the exact bytes it serves.
- The same metadata also contains a CRC64 mismatch error string. Its exact use in the original resource-update path has not yet been established, so do not treat CRC64 as a required resource-list field.
- `MtWebClient.DownloadFileAsync(url, fileName, outPathName, speedLimit)` is the actual file-transfer entry point identified in the method index. The previous artifact included its declarations and method address, but not its body.
- `UpdateManager.DownloadUpdateFileList` parses the remote resource list and update description before calling `CalculationDownloadList`; the file payload transfer is a later stage.

The exact six-part URL assembly in `DownloadRemoteFileList` is still not mapped to literal static-field names. The URL for individual payload files, local output-path rules, retry handling, and the precise MD5-check call chain also remain unresolved. Do not change server routes or publish a guessed URL template yet.

### Next trace targets

The next workflow run is being expanded to disassemble `MtWebClient.DownloadFileAsync`, `LoadW3File`, `OnLoadedFile`, `CreateFile`, `GetFileLength`, `IsErrorCode`, `UpdateManager.OnDownloadFileFailed`, `OnDownloadFileListFailed`, and the file MD5 helper methods. This should establish the real payload URL, disk-write behavior, and integrity-check sequence.
