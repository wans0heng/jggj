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

## Payload transfer and integrity verification trace (2026-12-16, workflow run 12)

The corrected run 49679548509 completed successfully and its artifact includes the actual ARM64 method bodies that were missing from the prior trace.

### Confirmed payload-transfer behavior

- MtWebClient.DownloadFileAsync(string Url, string FileName, string OutPathName, int SpeedLimite) is the file-transfer entry point. Its body records the supplied URL, file name, and output path in a download-info object before starting the transfer.
- MtWebClient.LoadW3File(MtDownFileInfo pInfo) performs HTTP response processing. The disassembly explicitly accepts HTTP status 200 (OK) and 206 (Partial Content); other statuses follow an error path.
- The response body is read as a stream in repeated chunks and forwarded through the file-writing callback path. The trace shows progress accounting and a short delay in the read loop.
- Important limitation: accepting status 206 does not, by itself, prove the client sends a Range request. The exact request headers and byte-range construction still need to be confirmed before requiring a particular Range behavior from the server.
- MtWebClient.CreateFile(PathName, Name, byte[] bts, int Cnt) is part of the write path. Its signature confirms that the path/name and byte buffer/count are passed to the file creation/write routine; the exact final filename composition and temporary-file/rename behavior still need a closer trace.

### Confirmed post-download validation

UpdateManager.OnDownloadCompleted contains a direct integrity-check sequence for a completed resource:

1. It obtains the downloaded resource's expected MD5 and expected size from its DownloadFile record.
2. It calls Utils.FileUtil.md5FileStream(downloadedFilePath) and compares the returned MD5 string with the expected MD5. A mismatch branches to the failure path.
3. It calls Utils.FileUtil.GetFileLength(downloadedFilePath) and compares the actual byte length with the expected size. A mismatch also branches to the failure path.

This establishes that the original client validates both MD5 and byte length after download. The resource manifest's MD5 and size values must therefore describe the exact payload bytes served, not a compressed or transformed representation.

### What remains unresolved

- The exact URL construction for each individual payload file.
- Whether/how the request uses HTTP Range headers (206 acceptance is confirmed; Range request generation is not yet proven).
- Exact final on-disk path composition and whether a temporary file is renamed after completion.
- Retry count, delay, and mirror-selection behavior after payload failures.
- Exact relationship between the four-field remote manifest entry and the additional DownloadFile fields such as version/index flags.

No server endpoint, URL template, or resource layout has been changed based on these findings. Continue tracing the request setup, write completion, and failure branches before implementing compatibility changes.
### Payload failure and CDN candidate rotation (same trace)

The body of UpdateManager.OnDownloadFileFailed reads the isCDNChange flag at UpdateManager offset 0xFC. When that flag is set and a CDN list exists at offset 0xF0, it advances cdnIdx at offset 0xF8 by one modulo the CDN-list count, selects the corresponding candidate, and schedules the affected file again. This is direct evidence of a CDN-candidate rotation branch for payload-download failures.

Limits of this finding: it proves the conditional rotation path and modulo indexing, but not that every failure always rotates mirrors. The branch is gated by isCDNChange, and the exact code that sets/clears that flag plus the final retry termination policy still need to be traced. Do not describe an unconditional retry count or fixed mirror order yet.
### Payload URL construction call site

UpdateManager.OnDownloadStart is now confirmed as the caller of MtWebClient.DownloadFileAsync. In the loop over pending DownloadFile records, it builds the payload URL with a four-string System.String.Concat overload, then passes that URL together with the DownloadFile name and the output-path argument into DownloadFileAsync. This narrows the remaining URL question: the payload URL is assembled immediately before the transfer call, from four string components.

The four components have not yet all been mapped to literal config/static fields, so this is not a usable URL template. The DownloadFile record layout is confirmed: name at offset 0x10, size at 0x18, md5 at 0x20, tpe at 0x28, ver at 0x2C, index at 0x30, verStr at 0x38, and isDownload at 0x40.
### Payload URL prefix and filename handoff (workflow run 12, deeper call-site trace)

The OnDownloadStart disassembly now resolves the four-argument concatenation at the payload queue call site:

- The first component is UpdateManager.cdnDownloadURL (instance field offset 0x88).
- The second and fourth components are loaded from the same static string reference, so the same separator is placed on both sides of DownloadFile.verStr (field offset 0x38). The exact literal value of that separator still needs a direct literal-address mapping; do not hardcode it solely from this trace.
- The resulting string is passed as the Url argument to MtWebClient.DownloadFileAsync.
- DownloadFile.name (field offset 0x10) is passed separately as the FileName argument, and the output-path argument is also passed separately.

Inside DownloadFileAsync, Url, FileName, and OutPathName are stored as separate values in the download-info record. LoadW3File later reads the URL and filename fields and combines/normalizes them before querying the remote file length and performing the HTTP request. This establishes that the payload filename is not embedded in the OnDownloadStart prefix at the call site; the final request URL is formed downstream in MtWebClient.

Still not proven from this call-site trace: the exact separator literal, any filename escaping/normalization, and the final on-disk path composition. These need to be read from the relevant static-string mapping and the complete LoadW3File / CreateFile path before implementing a server route.
### Resumable HTTP transfer and disk-write call chain (run 12, re-read of ARM64 call targets)

A deeper resolution of the indirect calls in MtWebClient.LoadW3File changes one earlier open question: the client does issue an HTTP Range request for resumed downloads.

- LoadW3File creates a System.Net.WebRequest from the download URL and configures the request before obtaining its response.
- The method calls System.Net.HttpWebRequest.AddRange(int). The argument is the MtWebClient.m_LoadCnt field (offset 0x18), populated from FindLoadCnt(pInfo). This is a resume offset, not merely acceptance of status 206.
- The response-status branch accepts 200 (OK) and 206 (Partial Content); other status values take an error path.
- The response stream is read repeatedly and chunks are sent through the write path.
- MtWebClient.CreateFile passes the supplied output directory, file name, byte buffer, and byte count to BinFile.WriteApp. This confirms the game uses its BinFile writer for the destination write; it does not yet reveal the exact normalization or final full path inside BinFile.WriteApp.

Therefore the earlier statement that Range request generation was unproven is superseded: Range-based resume is now confirmed. A compatible server must support byte-range requests and 206 responses for resumed transfers, while still returning a normal 200 response for a fresh full-file transfer.

Remaining details: trace FindLoadCnt to determine precisely how the resume offset is calculated; trace BinFile.WriteApp to establish exact path joining, file-open mode, and append/truncate behavior; and map the four payload URL components to their exact literal/static sources. No server route has been changed yet.

## Resume offset and append-write behavior (workflow run 13, 2026-12-16)

Workflow run `49680879543` completed successfully. Its ARM64 method bodies establish the following:

- `MtWebClient.FindLoadCnt(MtDownFileInfo)` checks whether the target file exists and uses `BinFile.Size(outputPath, fileName)` to obtain its existing length. The resulting value is stored in `MtWebClient.m_LoadCnt` (field offset `0x18`).
- `MtWebClient.LoadW3File` passes that `m_LoadCnt` value to `HttpWebRequest.AddRange(int)`. The resume request therefore starts at the existing local file length.
- `MtWebClient.CreateFile(PathName, Name, byte[] bts, int Cnt)` forwards the output path, filename, received byte buffer, and byte count to `BinFile.WriteApp`.
- `BinFile.WriteApp(OutPath, Filename, bts, N)` constructs the target path by directly concatenating `OutPath + Filename`, then checks `File.Exists` for that combined path.
- If the target exists, `BinFile.WriteApp` constructs `FileStream` with mode value `6` (`FileMode.Append`). If it does not exist, it uses mode value `1` (`FileMode.CreateNew`). It then writes the received byte array starting at offset zero within the stream operation; because the existing-file stream is in append mode, the bytes are appended to the existing content.

This confirms the client's resume design end-to-end: determine the existing file length, request the remote resource from that byte offset with HTTP Range, and append the returned bytes to the same local file. A compatible server must return the correct partial content for Range requests; a fresh transfer still follows the normal full-response path.

The output directory and filename are passed separately into the writer, and the writer concatenates them directly. The exact upstream construction of the output-directory string (including whether it ends with a path separator and which Unity storage root it uses) is still unresolved. Do not assume a particular Android storage directory until the caller that supplies `OutPathName` is traced.

No server endpoint or URL template has been changed based on this finding.


### Output-directory caller identified (workflow run 13)

The `UpdateManager.OnDownloadStart` body passes the result of `GOEGame.FolderMod.GetFolder(5)` as the `OutPathName` argument to `MtWebClient.DownloadFileAsync`. This narrows the destination-path investigation: the output root is selected by the game's `FolderMod` helper using folder-type value `5`, rather than being assembled directly in `MtWebClient`.

The meaning of folder type `5` and the concrete Android path returned by `FolderMod.GetFolder` are not yet established. A follow-up trace must inspect that helper and its enum/constants before naming a storage location.


## Resource folder type identification (workflow run 15, 2026-12-16)

The latest successful trace includes the complete `FolderType` enum and the ARM64 bodies for `FolderMod.GetFolder`, `FolderMod.Init`, and `FolderMod.CreateFolder`.

- `FolderType.Resources` is explicitly declared as numeric value `5`.
- `FolderMod.GetFolder(int)` forwards the integer value into the enum-typed `GetFolder(FolderType)` overload.
- The existing `UpdateManager.OnDownloadStart` call passes `FolderMod.GetFolder(5)` as the output directory to `MtWebClient.DownloadFileAsync`.

Therefore the resource payload destination is definitively the game's `FolderType.Resources` directory. This resolves the meaning of the value `5`; it does **not yet** establish the literal directory name or the final absolute Android path returned by `FolderMod`.

The new artifact also preserves `libil2cpp.so`, `global-metadata.dat`, and `dump.cs` under `analysis-inputs/`, so subsequent targeted disassembly can reuse these extracted inputs rather than downloading and unpacking the original 2GB APK again. Artifact retention is configured for 30 days.

### Next storage-path trace

Resolve the `FolderMod.Init/CreateFolder` path-map values and their string literals, then confirm whether the resource root is based on Unity's `Application.persistentDataPath`, another Android path, or a configurable root. Do not publish an absolute path until the string/path construction is mapped.


### Unity storage root confirmed (workflow run 15)

The ARM64 body of `GOEGame.FolderMod.CreateFolder(FolderType)` calls `UnityEngine.Application.get_persistentDataPath()` before constructing the directory path. The call is direct in the original client binary (Unity method RVA `0x15C41A0`).

This proves that the folder manager's base storage root is Unity's `Application.persistentDataPath`, not the APK's read-only assets directory. Combined with the previously confirmed `FolderType.Resources = 5`, the downloaded resources are placed under a directory constructed by `FolderMod` beneath that persistent-data root.

The exact subdirectory string and final separator/path format have not yet been resolved. Do not assume a literal `Resources` directory name or publish an absolute Android path until the path-map/string construction is confirmed.


### Resource directory construction narrowed further (workflow run 15)

The `FolderMod.CreateFolder(FolderType)` ARM64 body shows this sequence:

1. Calls Unity `Application.get_persistentDataPath()`.
2. Boxes the supplied `FolderType` value and invokes its virtual string conversion (the enum name).
3. Calls `System.String.Format` with the persistent-data root and that enum-name string.
4. Creates the resulting directory and stores the resulting path in `FolderMod.pathMap`.
5. `FolderMod.GetFolder(FolderType)` retrieves that stored path.

The string-literal table contains the matching path-format candidates `{0}/{1}` and `{0}/{1}/`. The downstream `BinFile.WriteApp` directly concatenates `OutPath + Filename`, so the folder value used for resource downloads must provide a trailing separator for ordinary filenames to be written correctly. This strongly supports the resource directory shape:

```text
Application.persistentDataPath + "/Resources/"
```

The exact selected format literal and the device-specific absolute value of `Application.persistentDataPath` have not yet been directly resolved. Treat the directory shape as a code-supported inference, not a measured absolute path.


### FolderMod enum-to-path behavior clarified

A closer read of the saved ARM64 disassembly for `FolderMod.CreateFolder(FolderType)` confirms that it obtains the enum object's virtual string representation (the enum name) and passes that value together with `Application.persistentDataPath` to a string-formatting call. Therefore, for `FolderType.Resources = 5`, the directory-name component is the exact enum name `Resources` (case-sensitive).

The format string is held through a static field and its exact initialization/reference has not yet been resolved. The metadata string table contains both `{0}/{1}` and `{0}/{1}/`; do not claim which one is selected until the static-field initialization is traced. The expected directory is consequently rooted under `persistentDataPath` with a `Resources` component, while the exact trailing-separator format remains open.


### Android persistent-data base path (Unity platform documentation)

The original APK package identifier is `com.pwrd.zxback.laohu`. Unity's Android documentation states that `Application.persistentDataPath` normally resolves through `Context.getExternalFilesDir` to:

```text
/storage/emulated/<userid>/Android/data/<packagename>/files
```

Applying the APK's package identifier gives this device-dependent base-path pattern:

```text
/storage/emulated/<userid>/Android/data/com.pwrd.zxback.laohu/files
```

This is the documented Unity Android base path, not a path measured on a running device. Combining it with the reverse-engineered `FolderType.Resources` component yields the expected resource-directory pattern:

```text
/storage/emulated/<userid>/Android/data/com.pwrd.zxback.laohu/files/Resources[separator]
```

The exact final separator remains subject to resolving the static format-string field in `FolderMod.CreateFolder`. Unity documentation: https://docs.unity.cn/2023.2/Documentation/ScriptReference/Application-persistentDataPath.html


### Download output path and filename argument confirmed (workflow run 15)

In `UpdateManager.OnDownloadStart` (RVA `0xEBA9DC`), the call to `FolderMod.GetFolder(5)` produces the output-directory argument. In the download loop, the client then calls `MtWebClient.DownloadFileAsync` (RVA `0x12BFE54`) with these arguments:

- URL: the URL assembled for the current download record.
- FileName: the current `DownloadFile.name` field (object offset `0x10`), passed directly as the second argument.
- OutPathName: the directory returned by `FolderMod.GetFolder(5)`, i.e. the `Resources` folder.
- SpeedLimit: zero in this call site.

`BinFile.WriteApp` later forms the target path by direct concatenation of `OutPath + Filename`. Thus, the updater does not add a separate version-number directory at this call site. The effective destination has the shape:

```text
Application.persistentDataPath + Resources-folder + DownloadFile.name
```

Whether an individual manifest filename contains nested relative path components must be determined from the actual manifest records; do not assume all names are flat filenames. The exact static path-format string (including trailing separator) also remains to be resolved.


### What is passed as the downloaded filename

The download call-site disassembly confirms that the second argument to `MtWebClient.DownloadFileAsync` is loaded directly from the current `DownloadFile` object's `name` field at offset `0x10`. No filename transformation is visible between loading that field and the call. The third argument is the `FolderMod.GetFolder(5)` result.

This establishes the call-site relationship, but does not yet prove that `DownloadFile.name` is identical to the first column of the original `filelist.txt` in every update path. The parser-to-object field assignment and actual manifest examples still need to be checked before specifying the server's exact filename normalization rules.


### Manifest filename-to-download filename mapping confirmed

The saved disassembly of `UpdateManager.ParseFileList(string, ref Dictionary<string, DownloadFile>)` (RVA `0xEC124C`) splits each manifest record on the pipe character (`|`) and constructs a `DownloadFile` using the first field as the constructor's `name` argument. The constructor signature is:

```text
DownloadFile(string name, int size, string md5, int tp, string ver1 = "", int index = 0)
```

The parser converts the third manifest field to the integer size and the fourth field to the integer type; it passes the second field as the MD5 string. This confirms the manifest record order used by this parser:

```text
filename | MD5 | size | type
```

Combining this with the `OnDownloadStart` call-site trace, the first manifest column becomes `DownloadFile.name`, and that exact field is passed as the `FileName` argument to `MtWebClient.DownloadFileAsync`. The effective local target therefore uses the manifest's first column without a separate version-directory prefix added by the download call site. Nested relative path behavior still depends on whether the first-column value itself contains path separators.


### CDN SDK callback payload field names confirmed from original client diagnostics

The original APK's string-literal table contains the exact diagnostic format emitted by the CDN callback path:

```text
获取资源更新CDN地址功能 domainList = {0},result = {1},msg = {2},code = {3}
```

This confirms that the SDK callback diagnostics expose four named values: `domainList`, `result`, `msg`, and `code`. The callback method signature is `OnSDKGetUpdateCDNPathFinish(bool result, string domainList)`; the JSON success parser receives a `JsonData` object and accesses its fields before forwarding the domain list to the game callback.

Important distinction: the diagnostic format alone does not prove which JSON key supplies each callback argument, nor whether `msg` and `code` are mandatory. Keep the exact JSON key-to-field mapping open until the individual JsonData indexer string arguments are resolved.


### CDN JSON key vocabulary identified in original IL2CPP string table

The saved `metadata-stringliteral.json` contains the exact, case-sensitive string literals used by the SDK integration:

- `domainList` at string-literal address `0x3395260`
- `msg` at `0x3397530`
- `result` at `0x3398488`
- `code` at `0x3394650`

These are not merely words inferred from a log: they are distinct string literals in the original binary, and the `GameSDKListener.GetPathSuccess(JsonData)` implementation performs multiple `JsonData` key lookups before forwarding the parsed result to the game callback. The associated diagnostic format lists the same four fields in the order `domainList, result, msg, code`.

The exact lookup-to-local-variable mapping and success-condition logic are still not fully established from the current extracted evidence. For implementation purposes, treat these four exact JSON key spellings as confirmed vocabulary, but do not yet assume optionality, types, default values, or failure semantics for each field.


### Raw SDK CDN callback JSON parsing path traced

The original IL2CPP dump gives the raw SDK entry point as:

```text
GameSDKListener.OnSDKGetUpdateCDNPathFinish(string json)
```

Its ARM64 implementation at RVA `0x18A1300` parses the incoming JSON string into a `JsonData` object, performs keyed lookups against that object, and ultimately forwards a boolean plus a string to:

```text
GameSDKListener.OnSDKGetUpdateCDNPathFinish2(bool result, string domainList)
```

The downstream callback at RVA `0x1891BE0` forwards those two values to the game's callback delegate. Separately, `GetPathSuccess(JsonData)` and `GetPathFail(int)` are the SDK's success/failure handler methods.

This confirms the callback architecture and types at the final game-facing boundary: boolean result + string domain list. It does not yet prove the exact JSON key-to-value mapping, whether the raw JSON uses `result` as a boolean or numeric/string value, or which conditions select the success/failure handler. Do not implement those details based only on the log-field names.


### Important correction: manifest URL assembly uses the string-array overload

The call at RVA `0xEBEAA0` in `UpdateManager.DownloadRemoteFileList` targets `System.String.Concat(string[] values)` (RVA `0x1EC86E0`), not a six-argument `String.Concat` overload. The method first builds/populates a string array, then passes that array to the one-argument array overload to produce the URL string. It subsequently passes the resulting string to the remote-list download helper.

This narrows the mechanism but does not yet identify every array slot's exact value. In particular, the current evidence is insufficient to publish a literal manifest URL template or claim the array has exactly six entries. The previous shorthand description of a "six-part concatenation" should be treated as unverified; the confirmed fact is array-based concatenation.


### CDN provider string is split into candidate URLs on comma

The `UpdateManager.DownloadRemoteFileList` disassembly constructs a one-character separator containing decimal value `44` (ASCII comma, `,`) and calls the string-splitting routine on the string returned by `PlatformSDK.GetCDNPath()`. The resulting string array is stored in the `UpdateManager.cdnURLList` instance field at offset `0xF0`.

The method then iterates that array, so the provider response is a comma-separated list of CDN candidates, not necessarily one URL. This is consistent with the previously confirmed candidate rotation state (`cdnIdx`) and CDN-change retry path.

The subsequent manifest-URL builder uses an array-based concatenation call. Its assembly includes dynamically populated entries derived from the candidate list; the exact complete array layout and all fixed prefix/suffix values remain unresolved. Do not treat the manifest URL as a fixed six-component template.


### Six-slot manifest URL array layout recovered from loop body

A closer register/stack trace through `UpdateManager.DownloadRemoteFileList` resolves the array layout that was not established in the earlier pass. The method allocates a six-element string array and, for each candidate in `cdnURLList`, populates all six positions before calling `String.Concat(string[])`.

Observed slot assignments in the ARM64 body:

| Array index | Value source established by data flow | Status |
|---|---|---|
| 0 | Static string field loaded through the class static-field table | Exact literal unresolved |
| 1 | Static string field; same value is also used at index 3 | Exact literal unresolved |
| 2 | Current candidate URL from the CDN candidate loop | Confirmed |
| 3 | Same static string value as index 1 | Exact literal unresolved |
| 4 | Another static string field | Exact literal unresolved |
| 5 | Another static string field | Exact literal unresolved |

The six array entries are concatenated without an automatic separator. Therefore any slash, version component, or manifest filename must already be present in the relevant static string entries or candidate URL. The method passes the concatenated result to the remote-list request helper.

This supersedes the earlier statement that even the array length was unknown: the six positions and their data-flow roles are visible in the loop body. The literal contents of slots 0, 1, 4, and 5 still need static-field initialization/xref resolution; do not yet publish a complete URL template.


### Correction to six-slot manifest URL array index mapping (verified against saved ARM64)

A re-check of the actual `UpdateManager.DownloadRemoteFileList` instruction sequence corrects the earlier slot table. The six-element string array is populated in this order (array data begins at object offset `0x20)):

| Array index | Assignment in ARM64 | Value |
|---|---|---|
| 0 | `str x25, [x24, #32]` at `0xEBE960` | Current CDN candidate, loaded from `cdnURLList[index]` |
| 1 | `str x8, [x24, #40]` at `0xEBE98C` | Static string field value A |
| 2 | `str x25, [x24, #48]` at `0xEBE9D8` | Static string field value B |
| 3 | `str x8, [x24, #56]` at `0xEBEA04` | Same static string field value A as index 1 |
| 4 | `str x25, [x24, #64]` at `0xEBEA60` | Static string field value C |
| 5 | `str x8, [x24, #72]` at `0xEBEA9C` | Static string field value D |

The array is then passed to `System.String.Concat(string[])` at `0xEBEAA0`. Thus the confirmed expression is:

```text
candidateCDN + A + B + A + C + D
```

This supersedes the immediately preceding six-slot table, which incorrectly placed the CDN candidate at index 2. The exact literal contents of A, B, C, and D remain unresolved; the duplicated A at indices 1 and 3 is confirmed by both slots loading the same static-field value. No URL template should be published until those static fields are traced to their initialization values.


### Further static-field data-flow resolution for the six URL slots

Re-reading the actual saved instructions (rather than the earlier summary table) narrows the four non-candidate values:

- Slot 1 and slot 3 both load the same static string field value through the pointer held in `x20`. The method initializes `x20` from the static-field address at RVA/data address `0x325BBA8`; both slots read `[x20]`.
- Slot 2 is loaded from a class static-data block at field offset `0x58` (decimal 88): the code loads the class static-data pointer and then reads `[staticData + 0x58]`. In the dumped `GameConfig` declaration, offset `0x58` is `CDN_LIST`. This is a strong layout match, but the owning class pointer at this use site still needs an explicit cross-reference before assigning the value definitively to `GameConfig.CDN_LIST`.
- Slot 4 is loaded through a separate static-field address at `0x32AC330`; the string value itself is read from that location. Its declaring field is not yet identified.
- Slot 5 is read from a class static-data block at offset `0x38` (decimal 56). In the dumped `GameConfig` declaration, offset `0x38` is `VERSION_SHOW`. As with slot 2, the owning class identity still needs explicit confirmation.

The current best data-flow representation is therefore:

```text
candidateCDN
+ staticString(0x325BBA8)
+ staticField(classStaticData + 0x58)
+ staticString(0x325BBA8)
+ staticString(0x32AC330)
+ staticField(classStaticData + 0x38)
```

The `GameConfig` field-offset matches suggest slots 2 and 5 may be `CDN_LIST` and `VERSION_SHOW`, respectively, but they are not promoted to confirmed field identities until the class static-data owner is cross-referenced. No complete URL template is asserted yet.


### GameConfig static-field offsets matched to manifest URL slots

The saved `dump.cs` declaration for `GameConfig` provides the exact static-field layout:

- `VERSION_SHOW` at static offset `0x38`
- `CDN_LIST` at static offset `0x58`

In `UpdateManager.DownloadRemoteFileList`, the value stored in URL-array slot 2 is loaded from a class static-data block at offset `0x58`, and slot 5 is loaded from that same class static-data block at offset `0x38`. Both offsets match the `GameConfig` declaration exactly. This strongly identifies slot 2 as `GameConfig.CDN_LIST` and slot 5 as `GameConfig.VERSION_SHOW`; the class metadata identity at the static-field access site is still being cross-checked, so retain this as a high-confidence field-layout match rather than a final owner-class proof.

The resulting high-confidence URL-array expression is:

```text
candidateCDN + A + GameConfig.CDN_LIST + A + C + GameConfig.VERSION_SHOW
```

where A is the same static string at both slots 1 and 3, and C is read from the static field address `0x32AC330`. Exact values for A and C remain unresolved. Note that `GameConfig.CDN_LIST` here is the config value in the manifest URL builder; it is distinct from the parsed candidate list held in `UpdateManager.cdnURLList`.


### Correction: exact static-field slot positions rechecked against complete method body

A direct re-read of the saved `UpdateManager_DownloadRemoteFileList.asm` corrects the previous slot-identity assignment. The six array slots are stored at array-object offsets `0x20, 0x28, 0x30, 0x38, 0x40, 0x48`:

| Index | Store instruction | Actual data source |
|---|---|---|
| 0 | `0xEBE960: str x25, [x24,#32]` | Current candidate from `cdnURLList` |
| 1 | `0xEBE98C: str x8, [x24,#40]` | Static string pointer loaded from `[0x325BBA8]` |
| 2 | `0xEBE9D8: str x25, [x24,#48]` | `GameConfig` static field offset `0x58`, i.e. `CDN_LIST` |
| 3 | `0xEBEA04: str x8, [x24,#56]` | Same static string pointer as index 1 |
| 4 | `0xEBEA60: str x25, [x24,#64]` | `GameConfig` static field offset `0x38`, i.e. `VERSION_SHOW` |
| 5 | `0xEBEA9C: str x8, [x24,#72]` | Static string pointer loaded from `[0x32AC330]` |

The relevant evidence is explicit in the instructions:
- Slot 2 loads the static-data pointer from the object reached through the class static field at `0x3270AF8`, then reads offset `0x58`.
- Slot 4 loads the static-data pointer from the object reached through `0x3252840`, then reads offset `0x38`.
- The `GameConfig` declaration in `dump.cs` lists `CDN_LIST` at `0x58` and `VERSION_SHOW` at `0x38`.

Therefore the corrected high-confidence expression is:

```text
candidateCDN
+ A
+ GameConfig.CDN_LIST
+ A
+ GameConfig.VERSION_SHOW
+ D
```

A is the same static string at indices 1 and 3. D is the separate static string at index 5. Their literal values are not yet decoded. This correction supersedes the earlier note that assigned `VERSION_SHOW` to slot 5 and treated slot 4 as an unidentified static string.


### Literal suffix D identified: `/update.txt`

The relocation at global pointer slot `0x32AC330` resolves to address `0x33807E0`. The saved `metadata-stringliteral.json` maps string-literal address `0x33807E0` to the exact value `/update.txt`. In `DownloadRemoteFileList`, the value loaded through this global pointer is stored in URL-array slot 5.

Therefore, the final component D in the six-element manifest URL concatenation is confirmed as the literal suffix `/update.txt`. This is the manifest filename suffix, not a guessed path.

The remaining unknown component A (duplicated at slots 1 and 3) is still unresolved. The corrected high-confidence expression is now:

```text
candidateCDN + A + GameConfig.CDN_LIST + A + GameConfig.VERSION_SHOW + "/update.txt"
```

The exact runtime class identity for the two GameConfig offset matches and the literal value of A still need final cross-reference confirmation before the complete URL can be treated as fully reconstructed.


### Literal A identified from the original ELF data

The static pointer used for URL-array slots 1 and 3 is loaded from global pointer slot VA `0x325BB98`. In the saved original `libil2cpp.so`, that pointer slot contains the string-literal address `0x3380670`; `metadata-stringliteral.json` resolves `0x3380670` to the exact one-character string `/`.

Therefore A is definitively the forward slash `/`, and the six-slot concatenation now has these literal/field components:

```text
candidateCDN
+ "/"
+ [static field at offset 0x58]
+ "/"
+ [static field at offset 0x38]
+ "/update.txt"
```

The static-field offsets match `GameConfig.CDN_LIST` (`0x58`) and `GameConfig.VERSION_SHOW` (`0x38`) in `dump.cs`. However, the class/type-info owner at each static-field access site must still be positively identified before treating those field names as fully proven at runtime. This is why the expression is recorded in terms of offsets above, with the GameConfig names noted as strong matches rather than an unconditional claim.

The resulting URL structure is now materially narrowed to:

```text
candidateCDN + "/" + field_0x58 + "/" + field_0x38 + "/update.txt"
```

Do not substitute guessed values for either static field until the owning class and runtime field values are confirmed.


### GameConfig.GetVersionUrl() return value and FolderMod path construction (run 19)

The saved ARM64 disassembly in `GameConfig_GetVersionUrl.asm` confirms that the parameterless `GameConfig.GetVersionUrl()` returns the string reference loaded from the GameConfig static-data block at offset `0x50` (decimal 80). The `dump.cs` declaration identifies offset `0x50` as `SERVICE_ID`. This is a direct offset-to-field match; the method does not construct the URL itself.

The overload `GetVersionUrl(string serviceId)` passes the supplied argument together with other GameConfig static values to a downstream formatting/helper routine. The call site alone does not establish the final URL text; use the separately observed format literal `{0}getVersion?serviceId={1}&version={2}` as evidence of the endpoint template, while continuing to trace the caller's arguments.

The saved `FolderMod_Init.asm` confirms the initialization sequence:
- Create and assign the first static dictionary at object offset `0`.
- Create and assign the second static dictionary at object offset `8`.
- Loop an integer directory type from `1` through `8`, inclusive, calling `FolderMod.CreateFolder(type)` for each value.

The saved `FolderMod_CreateFolder_full.asm` confirms a call to Unity's `Application.get_persistentDataPath()` at RVA `0xF41684`. The returned string is then passed through path/directory helper calls, and the method updates the static directory-map data. This establishes that the folder mapping is built from the runtime persistent-data root, rather than a hard-coded absolute Android path. The exact suffix associated with each enum value is not yet mapped; string-table presence alone is insufficient to assign `/Image/`, `/Log/`, `/Res/Config/`, or `/resources/` to a particular enum value.

### ParseVersionConfig field-write boundaries (run 19)

The saved `GameConfig_ParseVersionConfig.asm` contains a write to GameConfig static-data offset `0x38` at RVA `0xF4AED8`, and a separate write to offset `0x48` at RVA `0xF4AFA8`. The `dump.cs` declaration maps these offsets to `VERSION_SHOW` and `UpdateUrl`, respectively. These writes establish the destination fields, but the JSON key-to-field mapping still requires tracing the corresponding JSON key arguments; do not infer it solely from source order.


### Run 19 re-check: exact ParseVersionConfig destination offsets

A direct re-check of `GameConfig_ParseVersionConfig.asm` confirms the two destination writes:
- At RVA `0xF4AED8`, the parser stores the parsed string at static-data offset `0x38`; `dump.cs` identifies this as `GameConfig.VERSION_SHOW`.
- At RVA `0xF4AFA8`, the parser stores the parsed string at static-data offset `0x48` (decimal 72); `dump.cs` identifies this as `GameConfig.UpdateUrl`.

The subsequent code reads the value at offset `0x38` and passes it to a comparison/helper call. This is consistent with the version display value being used after parsing. The JSON key-to-destination mapping is not yet proven: the parser performs indexed/dictionary lookups through helper calls, and the key string pointers still need to be resolved from their global pointer slots and metadata string-literal table. Do not claim that the JSON keys map to the fields solely from their names or instruction order.

### FolderMod.CreateFolder: boundary of current evidence

The full saved method body shows `Application.get_persistentDataPath()` at RVA `0xF41684`. It then calls helper methods to obtain/transform path strings and uses the passed integer directory type in subsequent lookup/helper calls. The method's control flow confirms runtime path construction and dictionary update, but the exact directory suffix mapping is not recoverable from the method's visible literal references alone. In particular, do not assign `/Image/`, `/Log/`, `/Res/Config/`, or `/resources/` to enum values until their actual xrefs or helper return values are identified.

This section intentionally records the evidence boundary rather than presenting an unverified path table.


### Exact JSON key-to-field mapping confirmed by ELF relocation and ARM64 data flow

The original ELF relocation table and `metadata-stringliteral.json` resolve the JSON key pointers used by `GameConfig.ParseVersionConfig()`:
- Global pointer slot `0x32ACF20` relocates to string literal `0x3399D38`, whose exact value is `version`. In the parser, the value retrieved using this key is held in `x19` and stored at RVA `0xF4AED8` to GameConfig static-data offset `0x38`. The `dump.cs` declaration identifies offset `0x38` as `VERSION_SHOW`.
- Global pointer slot `0x3253B08` relocates to string literal `0x3399A28`, whose exact value is `updateUrl`. In the parser, the value retrieved using this key is held in `x19` and stored at RVA `0xF4AFA8` to GameConfig static-data offset `0x48`. The `dump.cs` declaration identifies offset `0x48` as `UpdateUrl`.

This closes the JSON key-to-field mapping: JSON `version` -> `GameConfig.VERSION_SHOW`; JSON `updateUrl` -> `GameConfig.UpdateUrl`. This conclusion is based on the actual key string relocations, lookup data flow, destination stores, and field declarations, not on instruction order alone.

### Folder suffix mapping remains unresolved

The relocation table confirms pointers to the directory-related literals `/Log/` (`0x3380708`), `/Image/` (`0x33806F0`), `/Res/Config/` (`0x3380738`), and `/resources/` (`0x33807C0`). The current `FolderMod.CreateFolder()` method body does not directly load these literal pointers in its visible instruction sequence; it delegates path handling through helper calls and a runtime type-based lookup. Consequently, these strings cannot yet be assigned to `FolderType` values from this method alone. The next trace must follow the helper methods and the path-map insertion call chain, rather than assuming enum-to-name correspondence.


### FolderMod.CreateFolder: recovered type-to-path dispatch mechanism (run 19 re-analysis)

A fresh disassembly of the original ARM64 body at RVA `0xF41610` clarifies how the folder suffix is selected:

1. The incoming `FolderType` integer is saved at stack offset `[sp,#0x0C]`.
2. The method obtains Unity's `Application.persistentDataPath` at `0xF41684`.
3. It loads a global configuration/object reference and passes the saved enum integer by address to helper `0xB5FF9C`. The helper returns an object; this object is retained in `x20`.
4. The method performs an indirect virtual call through that object's vtable at byte offset `0x168` (decimal 360; virtual slot index 45). The returned string is retained in `x21`. This is the per-type path-string result used by the next stage.
5. It calls helper `0x1EBB41C` with the path-map object, persistent-data root, returned path string, and a null fourth argument. This helper builds the path-related value and passes it to the downstream dictionary helper at `0x1EC7ABC`.
6. The method then checks/updates the relevant path-map state and invokes the follow-on helper paths for directory handling.

This proves that the enum-to-suffix decision is indirect: a type-based lookup returns a configuration object, and that object's virtual method supplies the string. The literal suffixes are not selected by direct string comparisons inside `CreateFolder()`. The exact class name and concrete virtual-method implementations behind slot 45 are still unresolved, so no enum-to-suffix table is asserted yet.

The generic helpers `0x1AFC06C` and `0x1AFB6C0` are called after the path-map helper and participate in the subsequent object/state checks; their names and high-level semantics are not inferred from their addresses alone. Continue by identifying the concrete object class returned from `0xB5FF9C`, then resolve its vtable slot 45 target(s) and match those implementations to the four confirmed directory literals.


### Folder path format literal and directory API calls resolved from method index (run 19 re-analysis)

The indirect helper calls in `FolderMod.CreateFolder()` have now been identified by matching their RVAs against the original IL2CPP method index:

- `0x1EBB41C` is `System.String.Format(string, object, object)`.
- `0x1AFC06C` is `System.IO.Directory.Exists(string)`.
- `0x1AFB6C0` is `System.IO.Directory.CreateDirectory(string)`.
- `0x21F7760` is `Dictionary<FolderType, string>.ContainsKey(FolderType)`.
- `0x21F74EC` is `Dictionary<FolderType, string>.Add(FolderType, string)`.

The format string used by the `String.Format` call is resolved through global pointer slot `0x329A638`, which relocates to string literal `0x339A960`. The exact literal is `{0}/{1}/`.

The register data flow at the call site supplies:
- `{0}`: Unity `Application.persistentDataPath` result.
- `{1}`: the string returned by virtual method slot byte offset `0x168` (360) on the object selected for the requested `FolderType`.

Therefore the constructed directory path has the exact format:

```text
persistentDataPath + "/" + typeSpecificPathString + "/"
```

The resulting path is checked with `Directory.Exists`; if absent, `Directory.CreateDirectory` is called. The path is then registered in the static `Dictionary<FolderType, string>` path map if that type is not already present.

This closes the path-format and directory-creation behavior, but not the actual type-specific string values. The object lookup and virtual slot 45 implementation still need to be resolved before assigning the observed literals (`/Log/`, `/Image/`, `/Res/Config/`, `/resources/`) to specific `FolderType` enum values. Also note that the format string itself adds its own leading/trailing slash around the returned component; do not append another slash when reconstructing the final path.


### FolderMod virtual dispatch instruction-level evidence (run 19, exact call-site offsets)

The saved `FolderMod_CreateFolder_full.asm` confirms the type-specific path component is obtained through an indirect virtual call:

- `0xF41694`: passes the address of the saved `FolderType` integer to the lookup/helper call.
- `0xF416A0`: calls helper RVA `0xB5FF9C`; its returned object is checked for null at `0xF416A4`.
- `0xF416A8`: loads the returned object's class/vtable pointer.
- `0xF416B0`: loads the function pointer pair from vtable byte offset `0x168` (360 decimal).
- `0xF416B4`: invokes the function pointer indirectly.
- `0xF416B8`: retains the returned string as the type-specific path component.

Thus the per-type path string is produced by virtual slot 45 on the object returned by the type lookup helper. The exact concrete class and target method are not present as a statically named call at this site. Do not infer the slot implementation or map directory literals to enum values until the returned object's runtime class/vtable is resolved.

The helper at `0xB5FF9C` is intentionally left unnamed in this analysis: the current evidence establishes its arguments and return use at this call site, but does not establish a safe semantic name for it.


### Correction: exact CreateFolder instruction offsets and helper identification boundary

A fresh read of the saved `FolderMod_CreateFolder_full.asm` corrects the instruction offsets in the preceding virtual-dispatch note:

- `0xF41694`: computes the address of the saved `FolderType` argument (`sp + 0x0C`).
- `0xF416A0`: calls helper/thunk `0xB5FF9C` with the type-configuration object and argument address.
- `0xF416A4`: checks whether the returned object is null.
- `0xF416A8`: loads the returned object's vtable pointer.
- `0xF416AC`: saves the returned object in `x20`.
- `0xF416B0`: loads the virtual function pointer from vtable byte offset `0x168` (360).
- `0xF416B4`: invokes that virtual function.
- `0xF416B8`: saves the returned string in `x21`.

The call-site evidence therefore establishes a type-selected object and a virtual call at vtable byte offset 360. It does not identify the concrete class or virtual implementation.

Also, do not assign semantic names to helper RVAs solely from their call position. The original method-index artifact explicitly identifies `0x1AFB6C0` as `System.IO.Directory.CreateDirectory(string)`, and identifies `0x21F7760` / `0x21F74EC` as `Dictionary<FolderType,string>.ContainsKey` / `Add`. The current method-index file does not contain direct named entries for `0x1EBB41C` or `0x1AFC06C`; their semantic labels require an independent signature/xref confirmation. Treat any earlier labels for those two addresses as provisional, not established facts.


### String-reference audit: /Log/ and /Res/Config/ are not FolderType mappings

A follow-up cross-check against `dump.cs` identifies the owning methods for two previously noted string references:

- The `/Log/` pointer slot `0x3259728` is referenced inside `ReportCurrentLog()`, whose method RVA is `0xDF91D8`. The surrounding code constructs a path and checks whether the directory exists as part of log reporting. This is log-reporting logic, not evidence for the `FolderMod.CreateFolder(FolderType)` switch.
- The `/Res/Config/` pointer slot `0x3273B00` is referenced inside `LoadSQLiteEditor(string dataPath)`, whose method RVA is `0xFA5BD8`. This is SQLite editor/database path logic, not evidence for the `FolderType` directory mapping.

Therefore neither string can currently be assigned to a `FolderType` enum value. These references are now classified as unrelated consumers and must not be used to infer the eight resource-folder suffixes. The concrete implementation behind the virtual call in `FolderMod.CreateFolder` remains unresolved.


### Confirmed FolderType directory suffix: enum boxing followed by virtual ToString

A deeper inspection of the call target behind thunk `0xB5FF9C` resolves the key ambiguity in `FolderMod.CreateFolder`:

- At `0xF41688–0xF4169C`, the method loads a static runtime type/class pointer from the global slot at `0x3274320`, then passes that pointer as argument `x0`; argument `x1` is the address of the local integer parameter `FolderType type`.
- Relocation entry `0x3274320` points to runtime metadata address `0x333FEB0`.
- Thunk `0xB5FF9C` branches to `0xA575F4`. The target receives the type/class descriptor and address of the enum value, allocates/copies a managed value-type object, and returns the boxed object. The implementation copies the value bytes using the runtime type-size information; it is not the folder-name selector.
- Back in `CreateFolder`, `0xF416A8` loads the boxed object's vtable. `0xF416B0` loads the method pointer at byte offset `0x168` (vtable entry 45), and `0xF416B4` calls it. Since the boxed value is the `FolderType` enum, this virtual call obtains its string representation (the enum name) for the path.
- Therefore the suffix is the enum name, not one of the unrelated string literals previously investigated. Combined with the already-confirmed format string `{0}/{1}/`, the path rule is:
  `Application.persistentDataPath + "/" + FolderType.ToString() + "/"`.

The resulting directory names are consequently grounded by the enum declaration:
`Log`, `Image`, `Voice`, `DBData`, `Resources`, `Config`, `Video`, and `Download` for enum values 1 through 8 respectively. This resolves the per-enum suffix mapping at the managed-code level. The exact device-specific value of `Application.persistentDataPath` remains runtime/device-dependent and has not been measured on the user's phone.


### Resource manifest parser and output-path behavior (new disassembly confirmation)

The static method `UpdateManager.ParseFileList(string, ref Dictionary<string,DownloadFile>)` is at RVA `0xEC124C`.

- It first splits the text into lines using the newline delimiter (character code 10).
- It iterates the resulting lines and splits each line using the pipe delimiter `|` (character code 124).
- The parser checks that a row has at least four fields before constructing a `DownloadFile`.
- The constructor call passes the first four parsed values as `name`, `size`, `md5`, and `tp`; if a fifth field exists it is passed as `ver1` (the constructor's optional version-string argument). The parsed row index is also supplied as the index argument.
- The `name` value is passed through as the DownloadFile name; this parser path does not show normalization, basename extraction, or conversion of slash characters.

The download pipeline uses `DownloadFile.name` as the downloader's filename argument and supplies `FolderMod.GetFolder(FolderType.Resources)` as the output directory. The previously inspected `BinFile.WriteApp` path construction combines the output directory and filename, then opens the resulting file for create/append. No parent-directory creation call has been established in this write path.

Practical implication: a manifest name containing a relative subpath would be treated as part of the filename/path under the Resources root, not reduced to its basename. However, the current evidence does not prove that arbitrary nested paths are supported: the required parent directories must already exist or be created elsewhere. Before implementing nested-path support server-side, verify actual manifest examples and check whether another update stage creates those directories. The currently recovered asset-list sample was not available in the active analysis workspace for a fresh row-by-row path audit.


### ZIP extraction versus ordinary asset download: confirmed distinction

The original `UpdateManager.UnZipFile(string zipFile, string dir, string password, bool overWrite)` method is at RVA `0xEC2BB0`. Its disassembly shows:

- It opens a ZIP stream and iterates entries using `ZipInputStream.GetNextEntry()` (RVA `0x2540F20`).
- It obtains the current entry name through the entry-name getter (call at `0xEC2D48`, target RVA `0x207978C`).
- In the extraction loop it concatenates path strings (calls to `System.String.Concat(string,string)`, RVA `0x1EB391C`, and `Concat(string,string,string)`, RVA `0x1EB3B4C`).
- It calls `System.IO.Directory.CreateDirectory(string)` at `0xEC2D6C` on the path produced immediately before the call.
- It then queries the ZIP entry's `IsDirectory` property and follows separate directory-entry versus file-entry handling.

This proves that ZIP extraction has an explicit directory-creation step associated with the current ZIP entry path. It is distinct from the ordinary resource downloader's `BinFile.WriteApp` path, for which the inspected implementation only concatenates output directory + filename and opens the resulting file; no parent-directory creation call has been established there.

Important limit: the current disassembly slice does not yet establish whether the ZIP extraction's CreateDirectory argument is always the entry's parent directory or the full entry path in every branch. Do not use this finding to claim that ordinary manifest downloads support nested folders. A definitive statement requires tracing the exact values in registers `x21/x23/x24` around `0xEC2D48–0xEC2D90` and the subsequent file-open path.


### ZIP extraction parent-directory behavior: exact path dataflow confirmed

The full instruction dataflow for `UpdateManager.UnZipFile` (RVA `0xEC2BB0`) resolves the earlier uncertainty:

- The current ZIP entry path is read from the entry object field at `0xEC2CE8` into `x24`.
- `0xEC2CF0–0xEC2CF4` checks whether this entry path is null or empty.
- For a non-empty entry path, `0xEC2D14` calls `System.IO.Path.GetDirectoryName(entryPath)` (RVA `0x2078E00`).
- `0xEC2D20–0xEC2D2C` concatenates the supplied extraction root `dir` (`x21`) with that parent-directory string.
- `0xEC2D6C` calls `System.IO.Directory.CreateDirectory(combinedRootAndParent)`.
- `0xEC2D48–0xEC2D54` separately calls `System.IO.Path.GetFileName(entryPath)` (RVA `0x207978C`) to obtain the leaf filename.
- The later output-file construction uses extraction root + parent-directory + leaf filename.

This confirms that ZIP extraction explicitly creates the parent directory for an entry with a non-empty directory component, then extracts using the leaf filename. Entries without a parent component skip this parent-directory creation step. This is stronger than the earlier conclusion and resolves the exact argument passed to `CreateDirectory`.

It remains a separate behavior from ordinary manifest downloads: the ordinary downloader still has no confirmed equivalent parent-directory creation call in its `BinFile.WriteApp` path.


### BinFile.WriteApp: exact filename handling and append/create behavior

The full `BinFile.WriteApp(string OutPath, string Filename, byte[] bts, int N)` disassembly at RVA `0x121B75C` confirms:

- It constructs the target path using `System.String.Concat(OutPath, Filename)` at `0x121B7CC–0x121B7D4`. There is no path separator inserted by this method; the caller must provide an `OutPath` that already ends in the appropriate separator.
- It checks the resulting path with `System.IO.File.Exists(string)` (RVA `0x1320560`) at `0x121B7DC–0x121B7E0`.
- If the file exists, it opens the stream using FileMode value `6` (`Append`) at `0x121B800–0x121B810`.
- If the file does not exist, it uses FileMode value `1` (`CreateNew`) at `0x121B814–0x121B828`.
- It then writes the supplied byte buffer to the stream. This is consistent with the downloader's Range-resume mechanism: an existing partial file is appended to rather than overwritten.

No call to `Path.GetFileName`, `Path.GetFullPath`, `Directory.CreateDirectory`, or an explicit slash/backslash sanitization routine appears in this method. The filename is concatenated as supplied. This establishes that `WriteApp` itself does not sanitize path components or create parent directories; it does not prove that no earlier caller/parser validation exists elsewhere.

Implementation constraint: do not treat arbitrary manifest filenames as safe. The server-side manifest generator should emit only expected relative asset paths, reject absolute paths and traversal components such as `..`, and ensure parent directories exist if nested ordinary downloads are intended. These are defensive compatibility constraints, not claims that the original client performs those checks.


### Download completion states and failed-file cleanup (enum cross-check)

The original `NotifyConstState` enum in `dump.cs` defines exactly:
- `Success = 1`
- `NotExist = 2`
- `Error = 3`

The `UpdateManager.OnDownloadCompleted(string fileName, NotifyConstState state, string err)` method is at RVA `0xEC1940`. Its disassembly contains explicit `System.IO.File.Exists(string)` and `System.IO.File.Delete(string)` calls (Delete RVA `0x13202B8`, Exists RVA `0x1320560`) on a non-success/error-handling path. Thus the completion handler can remove an existing local file during failure handling; it is not correct to assume every failed or incomplete file is always retained for Range resume.

The method also performs file metadata/hash-related processing and branches on the callback state, but the current static trace does not yet establish a universal retry count, retry delay, or that every MD5/size mismatch follows exactly the same deletion branch. Do not implement a fixed retry policy from this evidence alone. The separate `OnDownloadFileFailed()` callback is at RVA `0xEBC090`; it contains a CDN-list index update/modulo operation and selects another candidate when available, but the precise stop condition and relationship to per-file retry attempts still require tracing its callers and state fields.

The safe compatibility conclusions are: preserve the three callback state values; support file deletion/restart after certain failures; and do not assume Range resume is used after every failure. Range support is independently confirmed in `MtWebClient.LoadW3File`, but the decision to retain or delete a partial file is controlled by the higher-level completion/error path.


### MD5 and expected-size mismatch converge on the same cleanup branch

A direct disassembly trace of `UpdateManager.OnDownloadCompleted` (RVA `0xEC1940`) confirms the validation order for the success callback path:

- At `0xEC1E2C–0xEC1E34`, it calls `Utils.FileUtil.md5FileStream(filePath)` (RVA `0xF3C824`).
- At `0xEC1E3C–0xEC1E4C`, it compares the computed hash with the expected hash using `String.Equals(string)` (RVA `0x1EC1F30`). A mismatch branches to `0xEC22DC`.
- If the hash matches, at `0xEC1E74–0xEC1E84` it calls `Utils.FileUtil.GetFileLength(filePath)` (RVA `0xF3CC58`) and compares the result with the expected length stored in the parsed download record. A mismatch also branches to `0xEC22DC`.
- The shared branch at `0xEC22DC` calls `System.IO.File.Delete(filePath)` (RVA `0x13202B8`) before proceeding into the error/recovery handling path.

Thus both MD5 mismatch and length mismatch are treated as validation failures, and the target file is deleted rather than accepted. This establishes cleanup on these two validation-failure paths. The remaining recovery path performs additional state/map lookups and queue-related work, but a fixed retry count or guaranteed immediate retry has not yet been established from this method alone. Do not state that every validation failure necessarily retries a specific number of times.

The successful validation path continues into local update bookkeeping; the MD5 check precedes the length check. Range resume remains a lower-level transport capability, but these integrity-failure branches delete the file and therefore do not resume from the corrupted bytes.


### CDN failover trigger and candidate rotation: exact state condition

A cross-trace of `UpdateManager.OnDownloadCompleted` (RVA `0xEC1940`) and `UpdateManager.OnDownloadFileFailed` (RVA `0xEBC090`) narrows the CDN failover condition:

- `OnDownloadCompleted` reads the callback state. When state equals `NotifyConstState.NotExist` (numeric value 2), it sets `UpdateManager.isCDNChange` (field offset `0xFC`) to true at `0xEC1B74–0xEC1B78`. The `Error` state (3) does not take this exact flag-setting branch.
- `OnDownloadFileFailed` checks `isCDNChange` at `0xEBC300–0xEBC304`. If false, it does not rotate the CDN candidate in this block.
- If true, it clears the flag, reads `cdnURLList` (field `0xF0`) and increments `cdnIdx` (field `0xF8`). The increment is reduced modulo the array length, so a non-empty candidate array cycles to the next index and wraps around. It then selects that candidate and constructs a new `cdnDownloadURL` value, storing it at field offset `0x88` (`0xEBC338–0xEBC384`).
- The method then updates the resource-update status field at offset `0x60` to value 8 unless its prior state equals `0x13` (19), in which case it preserves that state.

This proves that the specific CDN-rotation flag is set by callback state `NotExist`, not indiscriminately by every `Error` callback. It also proves that the candidate index wraps modulo the candidate-array length; it does not establish a bounded number of total attempts or a terminal stop condition. Do not translate this into “tries every CDN exactly once and then stops”: the observed index arithmetic is cyclic. Whether another scheduler/callback prevents endless repeated attempts must be determined from the surrounding update-state machine.

The exact retry/requeue semantics for a failed individual file remain unresolved. The current evidence establishes the NotExist-triggered CDN URL rotation, not a guaranteed immediate re-download or a fixed per-file retry count.


### MtWebClient worker-level exception retry threshold (TheadFunc trace)

A direct read of `MtWebClient.TheadFunc` (RVA `0x12C0BA8`) resolves the previously unknown `m_ErrorCnt` behavior:

- The worker increments `m_ErrorCnt` (field offset `0x64`) after the exception/error path at `0x12C0FA4–0x12C0FB8`.
- It compares the incremented value with `3`. Values below 3 follow the worker's cleanup/retry loop; the path includes a 100 ms wait (`0x12C1004–0x12C100C`) before retrying while the exception flag remains set.
- When the incremented count is 3 or greater, the worker resets `m_ErrorCnt` to zero and clears the exception flag, then invokes `OnLoadedFile` with callback state value `3` (`0x12C103C–0x12C1068`). This value matches `NotifyConstState.Error`.
- The counter is initialized/reset to zero in the worker setup/reset paths (including `0x12C0318` and `0x12C06A8`).

This establishes a three-error threshold in this specific `TheadFunc` exception-handling loop, with a 100 ms retry wait before the terminal callback. Do not overgeneralize it to every HTTP response failure or every resource-level retry: `LoadW3File` has separate HTTP-status branches, and the higher-level `UpdateManager` has its own `NotExist`-triggered CDN rotation state. The threshold is specifically evidenced for this worker exception path; whether all transport failures enter it must be checked at their respective branches.


### HTTP response-status classification (MtWebClient.IsErrorCode)

The exact body of `MtWebClient.IsErrorCode` (RVA `0x12C223C`) is only four AArch64 instructions:

- HTTP status `200` (`0xC8`) returns `false` (not an error).
- HTTP status `206` (`0xCE`) also returns `false`.
- Every other status value returns `true` (error).

`LoadW3File` calls the response-processing path that accepts the normal and partial-content cases, while the helper provides the exact status classification above. This independently confirms that a compatible HTTP resource server must return `200` for a fresh full response and `206` for a valid resumed-range response. A `403`, `404`, `416`, redirect status, or any other status is classified as an error by this helper; do not assume the client treats such responses as successful transfers. The helper alone does not prove whether each such status enters the `TheadFunc` exception counter or a separate callback path.


### Non-200/206 HTTP response enters the transport error path (LoadW3File)

The `LoadW3File` trace provides a more precise bridge between HTTP status handling and the worker error logic:

- After obtaining the HTTP response, the client reads the response status code and branches directly to the normal body-stream path only for `200` or `206` (`0x12C14E8–0x12C14F4`).
- Any other status branches to `0x12C1840`. That block reads the status code again, formats it into an error string, and constructs the transport exception/error object before control reaches the method's exception-handling tail (`0x12C1840–0x12C18C4`).
- This is not the `NotifyConstState.NotExist` branch by itself. The status is first handled as a transport error inside `LoadW3File`; the worker's exception/retry machinery and eventual callback state are separate stages.

Consequently, do not model HTTP `403`/`404` as an immediate `NotExist` CDN-switch signal solely from the status code. The confirmed `NotExist`-driven mirror rotation is a higher-level callback state; this HTTP branch first constructs a transport error. The exact mapping from each HTTP status/exception subtype to the eventual callback state remains unproven and needs a complete trace through the worker's catch/error routing. This distinction prevents conflating an HTTP 404 response with a missing-file callback state without evidence.


### OnLoadedFile preserves the supplied callback state (delegate handoff trace)

The `MtWebClient.OnLoadedFile` body (RVA `0x12C1A04`) and its generated closure `MtWebClient.<OnLoadedFile>b__0` (RVA `0x10B896C`) show how the transport result reaches the registered completion delegate:

- `OnLoadedFile` receives the callback state in argument `w2` and the error string in argument `x3`; it stores them in the closure object alongside the filename and callback target.
- The generated closure reloads the captured filename, state integer, and error string, then invokes the registered delegate at the call site `0x10B89C4`.
- There is no state translation or HTTP-status-to-`NotExist` conversion in this `OnLoadedFile` handoff. The integer state supplied by the caller is forwarded unchanged to the registered callback.

This narrows the remaining question: the decisive mapping is upstream, at the caller(s) of `OnLoadedFile` in `MtWebClient`'s worker/error paths. The HTTP non-200/206 branch in `LoadW3File` constructs a transport error, but this handoff alone does not show whether its caller supplies `NotifyConstState.Error` (3), `NotExist` (2), or another state. Therefore the current evidence still does not justify saying that HTTP 404 triggers CDN rotation. Resolve the `TheadFunc` call site that invokes `OnLoadedFile` to close that mapping.


### HTTP status error to worker callback: exception-path mapping narrowed

A fresh instruction-level re-read of `MtWebClient.TheadFunc` (RVA `0x12C0BA8`) resolves the callback state for the worker's caught-exception path:

- The worker invokes the transfer operation from its loop. When the operation throws into the worker's exception handler, the handler increments `m_ErrorCnt` at `0x12C0FA4–0x12C0FB8` and sets the exception flag (`m_isException`, offset `0x60`).
- While the count is below 3, the worker clears/reinitializes the per-attempt request object and re-enters the transfer loop after its 100 ms wait.
- At count 3 or above, it resets the counter and exception flag, obtains the exception message, loads literal integer state `3` into callback argument `w2` at `0x12C105C`, and calls `OnLoadedFile` at `0x12C1068`.
- `OnLoadedFile` forwards that integer unchanged to the registered completion delegate (as documented above).
- `LoadW3File` routes every HTTP status other than 200/206 to its error/exception branch (`0x12C1840–0x12C18C4`). That branch constructs an error object and throws into the worker's catch path.

Taken together, a non-200/206 HTTP response handled through this `LoadW3File` exception route reaches the worker's three-error threshold and, if it reaches the terminal callback, is reported as `NotifyConstState.Error` (3), not `NotExist` (2). Therefore this specific HTTP-status error route does not set the `isCDNChange` flag through the previously identified `NotExist` branch. This does not rule out a separate CDN retry mechanism elsewhere, nor does it establish how DNS/connectivity exceptions or other non-HTTP failures are classified if they take a different path.


### Direct `NotExist` callback-state emission found in LoadW3File (resume-length branch)

The full `MtWebClient.LoadW3File` disassembly identifies an explicit producer of callback state `2` (`NotifyConstState.NotExist`), separate from the HTTP-status exception branch:

- `FindLoadCnt(pInfo)` is called at `0x12C128C`; its result is stored as the resume offset `m_LoadCnt` at `0x12C1294` (field offset `0x18`).
- The response/file-length query is performed at `0x12C12E4` through `MtWebClient.GetFileLength`; the returned length is stored in the download-info object at offset `0x10`.
- The code compares the returned length with the resume offset at `0x12C12F0–0x12C12F4`. If the returned length is greater than the offset, normal transfer processing continues. If it is less than or equal to the offset, control branches to `0x12C1634`.
- In that branch, when the resume offset is at least 1 (`0x12C1634–0x12C1638`), the method explicitly loads integer state `2` into argument `w1` at `0x12C1644` and passes it to the subsequent download-result/error-object handling path.
- When the resume offset is zero, this particular branch follows a different path at `0x12C16FC`; it does not emit state 2 at the shown instruction.

This is the first direct code-level source found for `NotExist` within `LoadW3File`: it is associated with the response/file-length comparison when an existing resume offset is non-zero and the reported remote length is not greater than that offset. It is not emitted by the non-200/206 HTTP-status branch, which constructs a transport exception and is ultimately reported as `Error` (3) by the worker exception path.

Interpretation limit: the instructions prove the condition and the literal state value passed into the subsequent result-handling path. They do not yet prove whether the underlying cause is a missing remote object, a stale/oversized local partial file, an unexpected zero/short response length, or another server/content-length inconsistency. Trace the helper/delegate path around `0x12C1640–0x12C1728` and the corresponding `UpdateManager` callback before assigning a more specific user-facing meaning.


### Correction: final NotExist callback condition is zero remote length

A closer register/data-flow audit of the full `MtWebClient.LoadW3File` body refines the earlier resume-length finding:

- `pInfo` is held in `x19`. `FindLoadCnt(pInfo)` returns the local resume offset, stored at `pInfo + 0x18` (`0x12C1290–0x12C1294`).
- `GetFileLength(...)` returns the server-reported remote length, stored at `pInfo + 0x10` (`0x12C12E4–0x12C12EC`).
- The comparison at `0x12C12F0–0x12C12F4` branches when remote length is less than or equal to the resume offset. In the nonzero-resume sub-branch, the code passes literal state value `2` to an intermediate result/error helper at `0x12C1644`; this is an intermediate handling step, not by itself proof of the final `OnLoadedFile` callback argument.
- The final `OnLoadedFile` call in this path is at `0x12C1728`. Immediately before it, the code loads `pInfo + 0x10` (the remote length), compares it with zero, and computes callback state `w2` as `2` when remote length is zero, otherwise `1` (`0x12C1708–0x12C1728`).
- A separate branch at `0x12C175C–0x12C1764` calls `OnLoadedFile` with state `1`.

Therefore, the strongest direct statement is: in this `LoadW3File` completion path, the final `NotExist` callback state is emitted when the remote length value stored in `pInfo + 0x10` is zero. The earlier `remoteLength <= resumeOffset` condition selects the surrounding special handling path, but must not be described alone as the final callback-state condition. This also means a nonzero remote length that is less than or equal to the resume offset is not proven to produce final state `NotExist` by the callback argument calculation; it computes state `Success` (1) at the identified final call site.

This resolves the key state mapping for this path: a zero remote-length result can produce `NotifyConstState.NotExist` (2), which is the state already proven to set `UpdateManager.isCDNChange` and rotate the CDN candidate. It still does not prove why the remote-length query returned zero (missing object, server response semantics, or another condition); that depends on the `GetFileLength` request/response behavior.


### MtWebClient.GetFileLength: separate HTTP request and response-length read

The method at RVA `0x12C1D38` is identified by `dump.cs` as `MtWebClient.GetFileLength(string wwwPath)`, returning `long`. Its control/data flow shows:

- It creates a request from the supplied URL (`wwwPath`) using the WebRequest creation path (`0x12C1DBC–0x12C1E20`).
- It sets the request timeout to `5000` milliseconds (`0x12C1E28–0x12C1E38`).
- It invokes the request's response method (`0x12C1E40–0x12C1E4C`).
- It reads the HTTP status code from the response and compares it with `200` (`0x12C1E8C–0x12C1EA4`). If it is not 200, the local response-length result register is set to zero (`0x12C1EC4`).
- For status 200, it invokes the response object's virtual getter at vtable offsets `0x228/0x230` (`0x12C1EA8–0x12C1EBC`) and retains the returned `long`. This is the response-length property path; the surrounding `dump.cs` metadata exposes `WebResponse.ContentLength` / `get_ContentLength()` as the corresponding virtual property.
- It then releases/disposes the response/request resources and returns the retained length (or zero on the non-200 branch).

Combined with `LoadW3File` (`0x12C12E4`), this establishes that the value stored in `MtDownFileInfo + 0x10` is the result of a separate HTTP response-length query. In this method, any response status other than exactly 200 is treated as length zero; this can consequently feed the `NotExist` state calculation in the caller. This is distinct from the actual file-transfer request, which separately accepts both 200 and 206. The method's 5-second timeout is also distinct from the worker's later retry logic.

Caution: this proves the client-side classification behavior, not that every non-200 response necessarily means the resource is absent on the server. In particular, a server that answers the length query with 206, 3xx, 403, 404, or 5xx will not supply its ContentLength through this method's success branch; the client records zero for this query path. The exact server behavior must be measured against the original CDN before implementing compatibility behavior.


### GetFileLength request method and response-body behavior

A focused review of the complete `GetFileLength(string wwwPath)` body (`0x12C1D38–0x12C1F4C`) clarifies what can and cannot be proven about the request:

- The method creates a `WebRequest` from `wwwPath` through the `WebRequest.Create` path at `0x12C1DBC–0x12C1DC4` (helper RVA `0x120A7B8`).
- It sets `Timeout = 5000` ms (`0x12C1E28–0x12C1E38`).
- There is no `set_Method` call or assignment to the request's HTTP method in this method body. Therefore it does not explicitly configure `HEAD`; with the standard `HttpWebRequest` default, the request method is `GET` unless altered by behavior outside this method.
- It calls `GetResponse` (`0x12C1E40–0x12C1E4C`), reads the response status code, and for status 200 calls the response's `ContentLength` getter (virtual slot at `0x228/0x230`, `0x12C1EA8–0x12C1EBC`). For non-200 it sets the returned length to zero.
- After reading `ContentLength`, this method does not call `GetResponseStream`, nor does it read response-body bytes. It disposes/releases request and response resources through its cleanup path.

Best-supported compatibility conclusion: this is a separate default-GET WebRequest used to obtain the response `ContentLength`, not an explicitly configured HEAD request. It does not consume the response body in the analyzed method. Because it uses GET rather than HEAD, the server/CDN may still begin handling a normal GET response; the client simply does not read the body here. Verify actual wire behavior against the original CDN if exact HTTP semantics are needed, since runtime handlers/proxies can affect transport details.


### Relationship between the length probe and the actual file-transfer request

The `LoadW3File` data flow confirms that the length probe and the transfer request use the same URL string:

- The URL is obtained from the download-info object and retained in `x20` (`0x12C12C0–0x12C12E0`).
- `GetFileLength(x20)` is called at `0x12C12E4`.
- After the length comparison and request setup, the actual transfer `WebRequest.Create(x20, ...)` call occurs at `0x12C13A4–0x12C13AC`. Thus the probe and transfer are separate requests to the same URL, not two different manifest/resource paths.
- The actual transfer request then sets its range start using the saved resume offset at `0x12C1474–0x12C1480` (the `AddRange(int)` call previously identified). The length-probe method does not add a Range header.
- The transfer response accepts status 200 or 206 (`0x12C14E8–0x12C14F8`), while the separate length probe accepts only status 200 before reading `ContentLength`.

Compatibility implication: the server should expect two requests to the same resource URL during this client path: first a length-probe request (default WebRequest method; no Range call in `GetFileLength`), then a transfer request that may carry `Range: bytes=<local-offset>-`. The first method reads response `ContentLength` and does not consume the response stream. The second method reads the body and supports 200/206. Do not implement the first request as HEAD based on this evidence.

Caveat: although the IL path proves two distinct WebRequest operations and the same URL argument, exact wire-level headers (User-Agent, Accept, connection reuse, redirects, compression) are not fully enumerated here and should not be invented in the server implementation.


### HTTP 200 versus 206 during actual transfer: shared receive/write path

In `LoadW3File`, the response status is checked at `0x12C14E8–0x12C14F4`: status 200 branches to the accepted path, status 206 also branches to the same address (`0x12C14F8`), and every other status goes to the error path (`0x12C1840`). There is no separate 200-specific versus 206-specific receive branch after this check. Both accepted statuses obtain the response stream and enter the same chunk-read loop (`0x12C1518–0x12C1630`).

The chunk writer call at `0x12C236C` passes each received buffer/count into `BinFile.WriteApp` (RVA `0x121B75C`). The previously traced `WriteApp` implementation concatenates output directory and filename, checks whether the destination file exists, opens an existing file in append mode (`FileMode.Append`), and creates a missing file with `FileMode.CreateNew`. No truncate/replace operation is visible in that writer.

Consequently, when a nonzero local resume offset caused `AddRange(offset)` to be sent, but the server ignores Range and replies 200 with the full file, the accepted response follows the same chunk path and the existing partial destination is append-written rather than explicitly truncated at the identified write site. The likely result is an oversized/corrupt file, later rejected by the already-confirmed size/MD5 validation and deleted. This is a static-code implication, not a live-device reproduction. A server should honor valid Range requests and return 206 with the requested suffix; if it cannot honor Range, returning a full 200 response may not be safely handled by this client when a partial file already exists.

The analysis does not establish whether some earlier setup path can remove/reset the partial file in every scenario; no such reset is present in the accepted-response/chunk-write path examined here. Therefore describe the append behavior as the observed writer behavior and the ignored-Range consequence as the strongly indicated path, not as a tested universal outcome.


### Transfer response headers and received-byte accounting: verified limits

A further pass over the full `LoadW3File` body and its `MtDownFileInfo` layout establishes the following:

- The actual transfer request calls the `AddRange(int)` path with `pInfo + 0x18` (`0x12C1474–0x12C1480`). This is the local resume offset.
- The response status getter is called at `0x12C14D4–0x12C14E4`; only 200 and 206 continue. Both converge at `0x12C14F8`.
- The response stream getter is called at `0x12C14F8–0x12C1508`. The subsequent loop reads chunks from that stream and passes each buffer and byte count to the writer (`0x12C1554–0x12C1580`, then `0x12C15D4–0x12C15E4`).
- The loop maintains received-byte/progress counters in the download-info object (fields at `+0x28` and `+0x48` are updated in this loop), and compares accumulated bytes against the expected transfer amount at `0x12C15B0–0x12C15C8`.
- No call to a `Content-Range` getter, no parsing of a `Content-Range` header, and no explicit validation of the returned range start/end/total is visible in the analyzed `LoadW3File` path. The code's visible response validation is status-code based (200/206), followed by stream reads and byte/progress accounting.
- The actual response `Content-Length` is not visibly used as a separate range-validation check in this method. The separate `GetFileLength` request reads `WebResponse.ContentLength`, but that is a different request and is used to populate the expected remote length before transfer.

Compatibility implication: implement standards-compliant `Content-Range` and `Content-Length` anyway. The disassembly proves the client sends a range offset and accepts 206, but does not prove it verifies the returned `Content-Range` header. The client also counts bytes as it reads and has later manifest size/MD5 validation. Do not claim the client explicitly validates `Content-Range` unless another code path is found.


### Actual receive-byte accounting and EOF completion behavior

A register/field audit of `LoadW3File` (`0x12C128C–0x12C1764`) corrects the earlier shorthand that described the counters as fields on the download-info object. The receiver object `x19` is the `MtWebClient` instance; its fields are declared in `dump.cs`:

- `m_MaxCnt` at `this + 0x10` (long): set to the value returned by `GetFileLength` at `0x12C12E4–0x12C12EC`.
- `m_LoadCnt` at `this + 0x18` (int): set from `FindLoadCnt` at `0x12C1290–0x12C1294`, then passed to `AddRange` at `0x12C1474–0x12C1480`.
- `m_LoadedSize` at `this + 0x48` (int): reset to zero at `0x12C128C`; incremented by each successful read count at `0x12C15F4–0x12C1608`.

The response stream read loop uses `w24` as the latest read result and accumulates the current buffer fill in `w23`. Positive read counts are written through `CreateFile` (`0x12C15D4–0x12C15E4`). The total bytes read in this invocation are accumulated in `w26`; this is compared with `m_MaxCnt` at `0x12C1604–0x12C1608`, but reaching that value does not immediately complete the download. The loop continues until its read/stop control path exits.

When the stream read returns fewer than one byte, the code flushes any remaining buffered bytes if present, then reaches the completion call at `0x12C1744–0x12C1764` with state `1` (`Success`) unless the stop flag diverts execution. The EOF completion branch does not compare `m_LoadedSize` or `w26` against `m_MaxCnt` before issuing that success callback. Thus a premature EOF can be reported as transport-level Success by this method even if fewer bytes arrived than the length probe predicted.

The separate `UpdateManager.OnDownloadCompleted` path already traced later compares the resulting file's MD5 and file length with the manifest entry; mismatches delete the file and enter error/recovery handling. Therefore the client uses a two-layer outcome: MtWebClient's read-loop completion callback is not sufficient to establish file integrity; the later manifest size/MD5 validation is the decisive integrity check. This is static disassembly analysis, not a live network reproduction.


### Integrity failure versus CDN failover: do not conflate the recovery paths

The `OnDownloadCompleted` disassembly (`0xEC1940` onward) shows the manifest-integrity failure path explicitly:

- After computing the downloaded file MD5, the result is compared with the manifest MD5; mismatch branches to `0xEC22DC`.
- If MD5 matches, the downloaded file length is obtained and compared with the manifest size; mismatch also branches to `0xEC22DC`.
- At `0xEC22DC–0xEC22E4`, the downloaded file path is passed to `System.IO.File.Delete`.
- The method then proceeds through its error/recovery handling and invokes its completion/delegate path; the integrity-failure branch is not the same as the previously identified `NotifyConstState.NotExist` branch.

The CDN-rotation behavior has a separately proven trigger: `OnDownloadCompleted` sets `isCDNChange` when its incoming download state equals `NotifyConstState.NotExist` (2), and `OnDownloadFileFailed` checks that flag before advancing `cdnIdx` and updating `cdnDownloadURL`. No equivalent assignment setting `isCDNChange` was identified in the MD5/size mismatch branch. Therefore the supported conclusion is:

- MD5/size mismatch: delete the bad file and enter the integrity-error/recovery path.
- NotExist state (2): set the CDN-change flag; the subsequent failure handler rotates the CDN candidate.
- It is not proven that an MD5/size mismatch automatically switches CDN. Do not implement that assumption in the server or claim it as original-client behavior.

The exact retry count/termination behavior after integrity mismatch remains unresolved and requires tracing the remaining `OnDownloadCompleted` delegate and `OnDownloadFileFailed` callers. In particular, the worker's three-exception retry counter is a separate transport-exception mechanism and must not be generalized to integrity failures.


### Integrity mismatch recovery: confirmed deletion and error notification, retry not proven

A closer pass over `OnDownloadCompleted` and `OnDownloadFileFailed` separates the observable actions from assumptions about retries:

- On MD5 mismatch or manifest-size mismatch, `OnDownloadCompleted` branches to `0xEC22DC`, calls `File.Delete(downloadedPath)` at `0xEC22E4`, then constructs an error/notification payload and reaches a delegate/event invocation at `0xEC22B0` via the common tail (`0xEC22B0–0xEC22D8`). The file is therefore deleted before the completion/error notification is dispatched.
- The integrity-failure path does not set `isCDNChange` at the identified branch. The only explicit `isCDNChange = true` assignment in this method remains the incoming state == `NotExist` (2) branch at `0xEC1B6C–0xEC1B78`.
- `OnDownloadFileFailed` (`0xEBC090`) checks `isCDNChange` at `0xEBC300`. If false, it skips the CDN index update and proceeds to its ordinary failure-state handling. If true, it clears the flag, increments/wraps `cdnIdx`, selects the next CDN entry and updates `cdnDownloadURL` (`0xEBC308–0xEBC384`). It then updates its failure state field at `this + 0x60` to value `8` on the ordinary tail (`0xEBC388–0xEBC3A0`), except when the existing state equals `0x13`.
- The inspected `OnDownloadCompleted` integrity-mismatch branch does not directly call `OnDownloadFileFailed`; it dispatches through the completion/error delegate path. The available disassembly and call-site evidence here do not establish that the delegate necessarily requeues the same file, retries it, switches CDN, or terminates the whole update.

Supported conclusion: on manifest MD5/size mismatch, the client deletes the bad file and emits an error/completion notification. Automatic retry count, requeue behavior, CDN switch behavior, and whole-update termination remain unproven until the delegate target and its consumers are identified. Do not implement an assumed retry loop based solely on this method. The `OnDownloadFileFailed` CDN rotation remains gated by the separate `isCDNChange` flag, not by the mere fact of an integrity mismatch.


### Correction: OnDownloadCompleted common tail ends in SDK logging, not a proven completion delegate

A direct cross-check of the call target at the end of `OnDownloadCompleted` found that RVA `0x18A9168` is `GameSDKLogger.LogPointBySDK(string logId, string LogKey, Dictionary<string,string> data)` in `dump.cs`, not a delegate Invoke method. The common tail at `0xEC22AC–0xEC22BC` calls this SDK logging method, then returns. Therefore the earlier wording that described this exact tail as a completion/delegate notification was too strong and is corrected here.

`UpdateManager` does declare public callbacks `updateCallBack` (`this + 0x18`) and `errorCallBack` (`this + 0x20`), plus `descCallBack` (`this + 0x28`) and `m_updateFiniahCallback` (`this + 0x38`). The inspected `OnDownloadCompleted` body also contains indirect generic/helper calls and collection updates, but the final `LogPointBySDK` call alone does not establish which callback is invoked, nor does it establish requeue/retry/termination behavior for an integrity mismatch. The exact consumer of the download completion callback still requires tracing the `MtWebClient.DownloadFileCompleted` event subscription and its delegate target.

This correction does not change the confirmed integrity actions: MD5/size mismatch deletes the downloaded file; only incoming `NotExist` state 2 explicitly sets `isCDNChange` in this method. It narrows the remaining unknown to the callback/event wiring and subsequent update-queue state transitions.


### MtWebClient.OnLoadedFile callback dispatch: concrete delegate field and captured payload

The `OnLoadedFile(string fileName, NotifyConstState state, string err)` body at RVA `0x12C1A04` now identifies the callback mechanism more precisely:

- It allocates the compiler-generated closure `MtWebClient.<>c__DisplayClass39_0` (constructor RVA `0x10B8964`).
- It stores the `MtWebClient` instance, `fileName`, integer `state`, and `err` into closure fields at offsets `0x10`, `0x18`, `0x20`, and `0x28` respectively (`0x12C1A98–0x12C1AA0`).
- It reads the instance field at `MtWebClient + 0x40`, which `dump.cs` declares as `Action<string, NotifyConstState, string> DownloadFileCompleted` (`0x12C1AA4–0x12C1ABC`).
- It then schedules/invokes the generated closure method `<OnLoadedFile>b__0` (RVA `0x10B896C`) through the runtime callback helper path (`0x12C1B14–0x12C1B50`). The closure method is the place where the stored callback delegate and the captured arguments are consumed.

This proves that `OnLoadedFile` dispatches the completion result through the `DownloadFileCompleted` delegate field, with the exact filename/state/error payload, using a generated closure. It does not yet identify which `UpdateManager` method is assigned to that delegate; that assignment must be found in the `UpdateManager.OnDownloadStart` setup path or its initialization/callback wiring. This is the next trace target. It also means the earlier `LogPointBySDK` call at the end of `UpdateManager.OnDownloadCompleted` is unrelated to this `MtWebClient` delegate dispatch mechanism.


### Confirmed event wiring: UpdateManager.OnDownloadCompleted is subscribed to MtWebClient.DownloadFileCompleted

The `UpdateManager.OnDownloadStart` body at RVA `0xEBA9DC` contains the concrete registration sequence:

- It creates a new `MtWebClient` via `.ctor` at `0x12C2394` and stores the instance in `UpdateManager.m_MtWebClient` (`this + 0x30`) at `0xEBAFFC–0xEBB000`.
- It reads the new client's `DownloadFileCompleted` field (`MtWebClient + 0x40`) at `0xEBB00C`.
- It constructs a delegate of the exact generic type `Action<string, NotifyConstState, string>` via constructor RVA `0x177E048` (`dump.cs` identifies this instantiation as `Action<string, NotifyConstState, string>..ctor`). The delegate target is the current `UpdateManager` instance (`x19`); the method-info values are loaded from metadata slots in this registration sequence (`0xEBB020–0xEBB03C`).
- It combines the existing completion delegate with the newly created delegate using `Delegate.Combine` at RVA `0x1AF9918` (`0xEBB040–0xEBB04C`) and stores the result back into `MtWebClient + 0x40` at `0xEBB064`.
- The matching `UpdateManager` instance method is `OnDownloadCompleted(string fileName, NotifyConstState state, string err)` at RVA `0xEC1940`; its signature exactly matches the delegate type and it is the completion handler registered by this setup path.
- After event wiring, `OnDownloadStart` sets up the resource output folder and progress bookkeeping, iterates `downloadList`, and calls `MtWebClient.DownloadFileAsync` for each pending file (`0xEBB16C–0xEBB210`, call at `0xEBB204`). Its arguments include the current CDN download URL, manifest filename, output directory, and speed-limit value.

This closes the callback registration chain: `MtWebClient.LoadW3File` -> `OnLoadedFile` -> `DownloadFileCompleted` -> `UpdateManager.OnDownloadCompleted`. The final `LogPointBySDK` call inside `OnDownloadCompleted` remains a logging call and is separate from this event dispatch.


### UpdateManager status-machine dispatch and post-download phase

The `EResourceUpdateStatus` enum in `dump.cs` defines `DownloadFinish = 10`, `DynamicDownload = 11`, and `Finish = 12`. The UpdateManager status-dispatch routine has a branch at `0xEB89E0–0xEB89F0` that transfers control to `OnDownloadFinish` (`0xEBB798`) for the DownloadFinish state. This is a state-machine dispatch, not a direct call from the `OnDownloadCompleted` method body.

The `OnDownloadFinish` body (`0xEBB798`) confirms a distinct post-download stage:

- It resets the current update status field at `this + 0x60` to `None` (0), except when the existing state is `Destory` (19).
- It performs its finish-stage bookkeeping/logging and invokes `SaveLocalVersion()` at `0xEC0BA8` (`0xEBB980`).
- At its tail (`0xEBBA30–0xEBBA38`), it writes status value `11` to `this + 0x60`, which the enum identifies as `DynamicDownload`.

Therefore, reaching `DownloadFinish = 10` leads to `OnDownloadFinish`, which persists the local version state and transitions to `DynamicDownload = 11`. It does not directly set the final `Finish = 12` state. The remaining work is to trace `OnDynamicDownload` (`0xEBBA50`) and identify the exact condition that advances from DynamicDownload to Finish, including whether dynamic/pre-download resources or callbacks are involved.


### 15) 主状态机与 DynamicDownload 阶段（新增）
- `UpdateManager.Update()` RVA `0xEB88A4`，由 dump.cs 方法声明和反汇编入口确认。
- Update每帧读取实例字段 `updateStatus`（`this+0x60`），通过跳转表分派状态；状态值范围检查为1..18（`0xEB88E0–0xEB88FC`）。
- 状态 `DownloadFinish=10` 分支跳转至 `OnDownloadFinish()` RVA `0xEBB798`。
- 状态 `DynamicDownload=11` 分支跳转至 `OnDynamicDownload()` RVA `0xEBBA50`。因此该阶段由Update持续调度，不是仅在进入时执行一次。
- `OnDynamicDownload()`开头进行若干静态类型/单例初始化；随后检查 `this+0x70`（`localFileList`）。为空时调用 `ReadLocalFileList()` RVA `0xEBDBD4`。这是本地资源清单在动态下载阶段按需初始化的直接证据。
- 函数还调用 `GameSDK.ShowRepairActive(true)` RVA `0xE97270`，并包含更新/SDK日志及状态清理逻辑；末尾检查另一个SDK对象的回调字段并将其布尔字段置为true。该回调字段的具体业务语义仍待进一步映射。
- 目前没有从 `OnDynamicDownload()`确认其直接将 `updateStatus`设置为 `Finish=12`；不能把DynamicDownload等同于最终Finish。
- 反汇编中出现立即数 `0xC`（12）的若干位置，有些作为传给SDK/文本辅助函数的参数，并非写入 `this+0x60`。因此不能仅凭立即数搜索认定最终Finish的设置点。
- 下一步需继续追踪 `DynamicDownload`阶段涉及的SDK回调/资源列表处理，以及所有对 `this+0x60`写入12的实际数据流，确认最终Finish条件。


### 16) DynamicDownload 的实际职责与 Finish 状态追踪（补充）
- 重新核对 `OnDynamicDownload()` RVA `0xEBBA50` 的完整函数体（结束于 `0xEBBBA8`返回）。
- 函数确认执行：一次性初始化若干静态类型/单例；检查 `localFileList`（`this+0x70`），为空则调用 `ReadLocalFileList()`；调用 `GameSDK.ShowRepairActive(true)`；随后执行SDK对象状态检查/调用，并在其回调对象存在时将该对象 `+0x1C` 的bool字段置true。
- 此函数没有直接写入 `this+0x60` 为 `Finish=12`。函数中可见的状态字段清理是写入0（None），不是12。
- 对 `UpdateManager` 主要方法代码范围内所有可识别的 `str wN,[x19,#0x60]` 状态写入点进行扫描，确认可见写入值包括1、3、4、5、7、8、9、10、11、13、16、19及0等；没有发现明确写入12的指令。部分状态由其他变量加载，不能将所有写入都仅按立即数归类。
- 因此当前只能确认 `Finish=12` 是枚举定义中的状态值，尚未找到该状态的实际赋值点或触发条件。可能涉及其他对象/回调/间接状态更新，需继续追踪，不应声称动态下载结束必然设置Finish。


### 17) 对 DynamicDownload 尾部调用的进一步核实（修正）
- 重新按完整函数逐条核对 `OnDynamicDownload()`（`0xEBBA50–0xEBBBA8`），修正此前把尾部 `+0x1C` bool字段描述为“SDK回调标记”的说法：目前没有足够类型证据确认该对象是SDK回调。
- 函数明确调用 `LoadingScreen.ShowRepairActive(true)`（`0xE97270`），其作用是显示/激活修复界面控件；这属于客户端UI行为。
- 函数还调用 `GameSDKLogger.LogPoint_ActInfo_BeforeEnterGame(string actId,string actName,string detail)`（`0x1893AE4`），这是进入游戏前的活动信息埋点，不是更新完成回调。
- `localFileList`（`this+0x70`）为空时仍会调用 `ReadLocalFileList()`（`0xEBDBD4`）。
- 函数末尾从某个静态单例对象读取偏移 `0xB8` 的引用，再将该引用对象偏移 `0x1C` 的bool置true。当前尚未可靠识别这个静态单例的具体类型及字段语义，因此不把它解释成SDK完成回调。
- 本次核对没有发现 `OnDynamicDownload()` 设置 `UpdateManager.updateStatus=12` 的代码；其对 `updateStatus` 的处理是在非Destroy状态下清零为None。
- 当前结论：DynamicDownload阶段包括本地清单准备、修复UI激活、进入游戏前埋点和一个尚待识别的对象标记；它本身不是已证实的Finish状态触发点。


### 18) SDK预下载回调与解压状态（新增）
- `UpdateManager.OnSDKPreDownLoadResult(string fileName,string md5,long fileLength,int status,long curLength,string fileUri)` RVA `0xEC2810`，参数由反汇编入口寄存器保存关系确认：`x1=fileName`、`x2=md5`、`x3=fileLength`、`w4=status`、`x5=curLength`、`x6=fileUri`（此处以函数内部保存寄存器/后续使用为准，尚未对每个参数做全路径语义验证）。
- 当传入的 `status` 等于2时，函数进入专门分支，处理本地文件名/MD5相关对象并更新对应下载/缓存记录；当不等于2时，走另一组记录/回调处理路径。
- 函数末尾检查 `UpdateManager.unZipTotalSize`（`this+0xD0`）。当该字段当前为0时，且对象未处于Destroy状态（`updateStatus != 19`），直接将 `updateStatus`（`this+0x60`）写为2，即 `EResourceUpdateStatus.StartUnZip`；随后将本次 `fileLength`（保存于`x20`）累加到 `unZipTotalSize`。
- 这是一个明确的SDK预下载回调触发 `StartUnZip=2` 状态的证据，也表明该回调参与预下载文件/缓存处理与解压阶段衔接。
- 该函数没有写入 `Finish=12`。因此当前已追踪到的预下载回调也不能解释最终Finish状态。
- 注意：`status==2` 是SDK回调自己的status参数，不等于 `EResourceUpdateStatus.StartUnZip=2`；二者只是数值相同，语义不同，不能混为一谈。


### 19) 预下载上游检查入口（新增）
- `CheckPreDownload()` RVA `0xEB8B98`，由 `dump.cs` 方法声明和反汇编入口确认。
- 函数开始阶段将 `UpdateManager.unZipTotalSize`（`this+0xD0`）清零，并将 `unzipWaitTimer`（`this+0xE8`）清零。
- 随后调用 `LT_BasegetPreDownloadlsSupport()` RVA `0x1895500`。dump.cs中该API声明为 `public static bool`，因此这里是在询问SDK是否支持预下载。
- 该函数存在多个条件分支，并在不同分支将 `updateStatus`（`this+0x60`）写为 `StartUnZip=2` 或 `LocalVersion=4`；当前不把这些分支简化为“支持即预下载/不支持即跳过”，具体条件仍需逐条追踪。
- SDK接口层还存在以下预下载相关API（`dump.cs`确认声明）：
  - `LT_BasegetPreDownloadQueryList(string fileName,string fileMD5)`，RVA `0x18955F8`；
  - `LT_BaseOpenPreDownloadInputStream_begin(string json)`，RVA `0x1895578`；
  - `LT_BasesubmitPreDownloadUpdateResult(int status,string fileName)`，RVA `0x1895688`。
- 这些API证明SDK接口层提供“查询预下载列表、打开预下载输入流、提交更新结果”三类能力；但仅凭接口声明不能确定实际调用顺序、JSON格式、文件内容读取方式或文件保存路径。下一步要沿SDK虚调用/回调链确认这些API何时被调用，并还原传入参数。


### 20) 预下载SDK接口的实际调用关系（新增）
- 在完整 `libil2cpp.so` 反汇编中检索三个接口的直接调用点：
  - `LT_BasegetPreDownloadlsSupport()` RVA `0x1895500`：在 `CheckPreDownload()`（`0xEB8B98`）中有直接调用，返回bool用于分支判断。
  - `LT_BasesubmitPreDownloadUpdateResult(int,string)` RVA `0x1895688`：在 `CheckPreDownload()` 中找到直接调用点 `0xEB9480`；该调用前 `w0=0`，`x1`取自一个静态字符串对象。可确认此处提交参数的第一个值为0；字符串具体内容需结合对应静态字段/字符串literal进一步确认。
  - `LT_BasegetPreDownloadQueryList(string,string)` RVA `0x18955F8`：未在 `libil2cpp.so` 中找到直接 `bl` 调用点。
  - `LT_BaseOpenPreDownloadInputStream_begin(string)` RVA `0x1895578`：未在 `libil2cpp.so` 中找到直接 `bl` 调用点。
- `LT_BasegetPreDownloadQueryList` 和 `LT_BaseOpenPreDownloadInputStream_begin` 仍有SDK基类虚方法及Android override实现（`dump.cs` RVA分别为 `0xDF2CE0` 和 `0xDF2B80`）。因此“主游戏程序集没有直接调用点”不等于接口未使用：它们可能由SDK/native层通过虚表/Java桥接触发。当前没有证据证明实际调用顺序或参数。
- 目前可确认的主流程范围：游戏侧检查SDK预下载支持；在特定分支提交一次 status=0 的结果；SDK回调 `OnSDKPreDownLoadResult` 接收文件名、MD5、长度、status、当前长度和URI；但查询列表和打开输入流的实际发起者仍未定位。
- 不能据此推断预下载文件URL规则或JSON格式。下一步应分析 Android override 的 `0xDF2B80/0xDF2CE0/0xDF2E7C` 方法体及其 JNI/native 调用，寻找真正的桥接入口。


### 21) Android SDK重写层与预下载JSON回调入口（新增）
- `dump.cs`确认四个预下载接口的Android实现位于 `LTSDKImpl_Android` 类：
  - `LT_BaseOpenPreDownloadInputStream_begin(string json)` RVA `0xDF2B80`；
  - `LT_BasegetPreDownloadQueryList(string fileName,string fileMd5)` RVA `0xDF2CE0`；
  - `LT_BasesubmitPreDownloadUpdateResult(int status,string fileName)` RVA `0xDF2E7C`；
  - `LT_BasegetPreDownloadlsSupport()` RVA `0xDF29E8`。
- 三个void重写方法不是空方法：函数体会取SDK Android实现的全局实例/Java对象，执行对象有效性检查，并通过间接虚调用进入Android Java桥接层；因此预下载操作确实从Unity/IL2CPP层转交到Android SDK实现。
- `LT_BasegetPreDownloadQueryList` 的两个字符串参数会被分别保存到桥接调用对象的参数槽（对象字段偏移 `0x20` 和 `0x28`），然后通过Java桥接调用传出。`LT_BaseOpenPreDownloadInputStream_begin` 将JSON字符串作为桥接调用参数传出。`LT_BasesubmitPreDownloadUpdateResult` 将整数status与fileName传出。
- 目前反汇编显示的是通用Android Java对象/虚调用分发，尚未从这些方法体可靠恢复Java端方法名、JSON字段名或文件流读取实现。因此不能把桥接层的参数传递误写成已知HTTP URL或文件格式。
- 另外发现 `LTSDKImpl` 抽象回调接口声明 `LTPreDownloadCallBack(string json)`；Android实现中存在对应Unity侧接收入口，RVA `0x18A6A40`。这提供了SDK把预下载结果以JSON字符串回传Unity的明确入口。
- `UpdateManager.OnSDKPreDownLoadResult(...)` 接收结构化参数，而 `LTPreDownloadCallBack(string json)` 接收JSON；二者之间是否由该入口解析并触发SafeAction，还需要完整追踪JSON解析末端和delegate调用点才能最终确认。
- 当前最重要的新结论：预下载的Unity→Android方向由 `LTSDKImpl_Android` 的虚方法桥接；Android→Unity方向存在 `LTPreDownloadCallBack(json)` 接口。真实协议细节仍需恢复Java端方法名和JSON schema。


### 22) LTPreDownloadCallBack JSON解析与六参数回调（新增）
- `LTPreDownloadCallBack(string json)` RVA `0x18A6A40` 的函数体已完整追踪到返回点 `0x18A7490`。
- 函数先将传入的JSON字符串交给JSON反序列化/对象构造路径（`0x23F300C`，随后经 `0x23E58E0` 取得解析后的对象）。之后遍历解析对象中的键，并将匹配到的值分别保存到多个局部槽位。
- 解析完成后，代码构造/填充一个六字段的参数对象；最后从SDK管理单例取得偏移 `0xE8` 的 `SafeAction<string,string,long,int,long,string>` 回调，并以六个参数调用其delegate invoke入口 `0x16BDB7C`。
- 六个值的最终传递顺序与 `UpdateManager.OnSDKPreDownLoadResult(string fileName,string md5,long fileLength,int status,long curLength,string fileUri)` 签名一致：fileName、md5、fileLength、status、curLength、fileUri。结合此前 `OnSDKPreDownLoadResult` 绑定/消费逻辑，已确认JSON回调会把六个字段转交给Unity侧预下载结果处理器。
- 反汇编中对JSON对象键进行字符串比较，确实存在字段名驱动的映射；但本次尚未完成所有比较目标的literal地址解析，因此不在文档中猜写JSON key的拼写，也不推断这些值来自HTTP响应还是SDK本地缓存。
- 关键进展：Android/SDK回传的JSON不是直接传给更新器当作整段文件内容；它先被解析成六个有类型的值，再通过 `SafeAction` 分发到 `OnSDKPreDownLoadResult`。这闭合了SDK JSON回调到Unity更新器的参数传递链。


### 23) 预下载JSON字段名线索与输入流参数（新增，映射未完全闭合）
- 对 `metadata-stringliteral.json` 中预下载回调相关字符串进行筛查，找到以下精确字段文字：
  - `file_name`（literal `0x3395930`）
  - `md5`（`0x33972B8`）
  - `file_length`（`0x3395928`）
  - `state`（`0x3398E60`）
  - `status`（`0x3398E88`）
  - `current_length`（`0x3394E50`）
  - `file_uri`（`0x3395938`）
- 同一字符串表还包含日志格式 `{0} state = {1} currentLength = {2} fileUri = {3}`（`0x339A830`），以及中文日志“渠道资源预加载回调 fileName = ”（`0x339BAD0`）。这与此前确认的六参数回调（fileName、md5、fileLength、status、curLength、fileUri）一致。
- 重要限制：目前确认的是二进制中存在这些精确字符串，不代表已逐个证明JSON解析器把哪一个键绑定到六参数中的哪一个槽位。尤其 `state` 与 `status` 同时存在，必须通过对应比较分支的数据流才能决定哪个进入回调的status参数；本节不将其猜定。
- 还找到预下载相关日志文字：`AddPreDownloadUnZip`、`StartPreDownloadUnZip`、`FinishPreDownloadUnZip`，以及“开始解压预下载资源”“完成预下载资源解压”。这些表明代码中有独立的预下载资源解压流程，但具体调用条件和文件输入来源仍需从对应函数调用点确认。
- 下一步重点：对 `file_uri` 对应值追踪到 `LT_BaseOpenPreDownloadInputStream_begin(json)` 的调用参数，并区分“URI作为SDK输入流句柄/本地缓存标识”与“可直接HTTP GET的URL”。目前没有证据可以把 `file_uri` 直接当作普通CDN下载URL。


### 24) fileUri 在预下载结果处理器中的数据流（新增）
- 重新核对 `UpdateManager.OnSDKPreDownLoadResult(...)` RVA `0xEC2810` 的完整反汇编，入口参数中第六个参数 `fileUri` 保存到 `x19`。
- 在 `status==2` 分支中，`fileUri`先被传给辅助调用 `0xF3C824`；随后相关处理对象和文件名/MD5信息被组合并传给辅助处理调用 `0x23339C0`。从当前可见调用点只能确认它参与SDK预下载资源处理对象的构建/处理，尚不能仅凭调用点断言该辅助函数执行HTTP请求或打开文件。
- 在另一条处理路径中，`fileUri`也被作为参数传给 `GameSDKLogger.LogPoint_ActInfo_BeforeEnterGame`（`0x1893AE4`），用于相关日志/埋点。
- 本次核查未发现 `fileUri`直接传给普通资源下载器 `MtWebClient.DownloadFileAsync`。因此不能将 `fileUri`直接等同于 `cdnDownloadURL + filename` 的普通资源下载URL。
- 当前结论：`fileUri`在SDK预下载结果回调中作为独立参数流入预下载资源处理辅助函数；其究竟是SDK流标识、本地缓存路径、URI还是可访问URL，仍需反汇编 `0xF3C824` 与 `0x23339C0` 的被调函数，并追踪 `LT_BaseOpenPreDownloadInputStream_begin(json)` 的调用方才能确定。


### 25) fileUri 的关键用途：本地文件MD5校验线索（修正此前判断）
- 反汇编确认 `0xF3C824` 并不是泛化的预下载辅助函数，而是 `Utils.FileUtil.md5FileStream(string f)`（`dump.cs` RVA `0xF3C824`）。
- 在 `OnSDKPreDownLoadResult()` 的 `status==2` 分支中，代码执行 `md5FileStream(fileUri)`，即把第六个参数 `fileUri` 直接作为文件路径参数交给文件MD5计算函数。
- 随后将计算结果与回调第二个参数 `md5`（`x22`）比较。由此可确认：至少在 `status==2` 这条处理分支中，`fileUri`必须能被该文件MD5函数当作文件路径读取；它不是仅用于日志的任意文本，也不是在此处直接当作HTTP URL交给 `MtWebClient`。
- 这强烈支持 `fileUri`在该分支代表本地可读取文件位置/SDK提供的本地资源路径。但由于 `md5FileStream`内部是否支持特殊URI scheme尚未逐项验证，当前严谨表述为“作为文件路径传入并用于本地文件MD5校验”，不直接断言具体绝对路径格式。
- `0x23339C0` 已由 `dump.cs` GenericInstMethod映射确认是 `Queue<T>.Enqueue(T)` 的多个泛型实例共享实现；在预下载处理路径中它是队列入队操作，不是打开文件或发起网络请求的函数。
- 因此此前把 `0xF3C824`称作“预下载辅助函数”的说法已更正；真正可确认的职责是计算 `fileUri` 指向内容的MD5，并与SDK回调提供的MD5核对。
- 下一步应追踪该本地文件路径由谁创建/填充，以及 `LT_BaseOpenPreDownloadInputStream_begin(json)` 的结果如何落地为该路径，再确认文件大小校验和解压入口。


### 26) fileUri 已确认是预下载ZIP文件路径，并进入Resources解压队列（新增）
- `UpdateManager`字段声明确认 `unzipfileList` 位于 `this+0xE0`，类型为 `Queue<string>`。
- 在 `OnSDKPreDownLoadResult()`（`0xEC2810`）的 `status==2` 分支中，先调用 `Utils.FileUtil.md5FileStream(fileUri)`，并将结果与SDK返回的 `md5` 比较。
- MD5比较成功后，代码检查/初始化 `unzipfileList`（`this+0xE0`），并调用 `Queue<string>.Enqueue(fileUri)`（泛型共享实现地址 `0x23339C0`）。因此 `fileUri`不仅是被当作本地文件路径读取，还会作为待解压文件名进入解压队列。
- `UpdateManager.<StartPreDownloadUnZip>b__37_0(object state)`（`0xEC324C`）是该队列的后台处理函数：读取 `this+0xE0` 队列，循环检查队列计数，调用 `Queue<string>.Dequeue()`（`0x2333BCC`）取得一个文件路径。
- 随后后台函数调用 `FolderMod.GetFolder(FolderType.Resources)`（`FolderType.Resources=5`，RVA `0xF41A88`），并将取出的队列字符串作为 `UnZipFile()`的第一个参数、Resources目录作为第二个参数、`overWrite=true` 传入 `UpdateManager.UnZipFile()`（`0xEC2BB0`）。
- 因此完整数据流已确认：SDK回调 `fileUri` → 本地文件MD5校验 → `unzipfileList`入队 → 后台线程出队 → `UnZipFile(fileUri, Resources目录, ..., true)`。在这条路径中，`fileUri`是本地待解压ZIP文件路径，而不是普通资源下载URL。
- `StartPreDownloadUnZip()`（`0xEB8EC0`）负责启动/调度该解压处理流程；其对队列和后台任务进行检查，并将预下载解压进度状态推进到 `UnZipProgress=3` 的相关路径。
- 仍待确认：ZIP文件最初由Android SDK哪一个Java方法/输入流写入、具体落盘目录、何时调用 `LT_BaseOpenPreDownloadInputStream_begin(json)`，以及解压完成后如何调用 `LT_BasesubmitPreDownloadUpdateResult`反馈结果。


## SDK CDN callback JSON and URL builder trace (runs 28–33, 2026-12-16)

- The SDK JSON callback parser at `OnSDKGetUpdateCDNPathFinish` (RVA `0x18A1300`) enumerates JSON keys and compares them using `System.String.Equals(string,string)` (RVA `0x1EC22A4`). Static pointer resolution confirms the exact outer key names and casing: `CDNList`, `Result`, `MSG`, and `Code`.
- The `Result` value is converted through `System.Boolean.Parse(string)` (RVA `0x1759D0C`), so it is a boolean represented as a string in this parsing path. Do not infer the types of `MSG` or `Code` without further tracing.
- `GetPathSuccess(JsonData)` (RVA `0x18A7FB4`) reads the nested key `domainList` from the CDN object. This is distinct from the outer `CDNList` key.
- `DownloadRemoteFileList` (RVA `0xEBE704`) splits the CDN provider string on comma and builds a six-element string array before calling `String.Concat(string[])` (RVA `0x1EC86E0`). Corrected exact assignments from runs 42–43: slot 0 = current CDN candidate; slots 1 and 3 = the same string literal `/`, loaded from GOT slot `0x325BB98` (relocation target/backing storage `0x3380670`, string-literal usage token `0xA000092B`, kind 5, literal index `0x495`); slot 2 = an object field reached through GOT slot `0x3270AF0`, then offsets `+0xB8` and `+0x58`; slot 4 = an object field reached through GOT slot `0x3252850`, then offsets `+0xB8` and `+0x38`; slot 5 = `/update.txt` (GOT slot `0x32AC330`, backing storage `0x33807E0`). The adjacent GOT slot `0x325BBA8` (backing storage `0x335B6F0`, tokens beginning `0xC0011715`) is NOT used by the URL builder; its kind-6 metadata usage tokens were incorrectly attributed to slots 1/3 in earlier notes and are unrelated. Thus the currently confirmed URL structure is `candidate + "/" + [object-derived slot 2] + "/" + [object-derived slot 4] + "/update.txt` only if the intervening array positions and values are exactly as listed; the actual object-derived strings remain unresolved, so do not assume this template is the final URL without resolving them.
- The SDK callback JSON schema is now partially established, but success/failure handling and the full URL template are not yet complete. No server routes should be changed based on an assumed template.


### CDN URL object-field metadata (run44)

The two object-derived URL segments are not plain string pointers in the static backing arrays. The arrays at `0x3341C00` (GOT `0x3270AF0`) and `0x33402B0` (GOT `0x3252850`) contain tagged runtime metadata values, e.g. `0x2000A4A5` and `0x200093A1`, rather than managed-string addresses. These tags have kind 1 and route through resolver `0xA61C78`; the corresponding extracted indices are `0x5252` and `0x49D0`. Run43's attempt to interpret these values as pointers was invalid and did not reveal either path. The exact resolved field/class and runtime string values remain unknown. Next work must trace kind-1 resolution and the associated field initialization/assignment. Do not infer URL path names from these tokens.


### Correction from run45: object-field token dispatch

Run45 disassembled the resolver used by the object-derived URL fields. The values `0x2000A4A5` and `0x200093A1` are passed to `a61c78`, which extracts the top six bits (`value >> 26`) as dispatch value 8 and the low 26 bits as indices `0xA4A5` and `0x93A1`. They are not kind-1 tokens with indices `0x5252`/`0x49D0`; that earlier interpretation in the run44 note was incorrect and is withdrawn. Dispatch value 8 enters `b128e0`, which resolves an entry from a metadata/runtime table and caches the resulting object. The exact resolved managed object and its string field have not yet been identified. The two path values therefore remain unknown; continue by tracing the table entry for indices `0xA4A5` and `0x93A1` and the object initialization that populates the fields.


### Run46 follow-up: kind-8 resolver cache path

Reviewing the full disassembly from run46 clarifies the kind-8 path. `a61edc` extracts `token >> 26` and the low 26-bit index, dispatches kind 8 through the resolver table to `b11fc8`. `b11fc8` first checks a per-kind cache array at runtime-context offset `+3176` (`0xC68`) indexed by the low 26-bit index. On cache miss it enters the metadata-object construction path (`b603f0` / `a62054`), then stores the resulting pointer back in that cache. This confirms the values are runtime metadata handles, not direct pointers or plaintext strings. The disassembly does not yet establish the managed object's class or reveal the two URL path strings. Next trace the kind-8 construction path and the metadata record selected for indices `0xA4A5` and `0x93A1`; do not infer the path values yet.


### Runs47–48 correction: kind-8 record object construction

Run47 shows `a62054` is the kind-8 cache-miss object builder. For nonzero kind it selects a per-kind runtime table, then addresses an 88-byte record (`index * 0x58`). It allocates/builds a structured metadata object and resolves several fields from that record; the returned value is therefore not proven to be a managed string. Run48 confirms the builder's helper at `b508bc` is a runtime-dispatch thunk, and `a60b60`/`a58c6c` are conversion/reference helpers used while filling the object. Important correction: `b603f0` is a thunk to `pthread_self`, used for thread/lock bookkeeping; it is NOT the metadata object-construction helper. Any earlier note calling `b603f0` an object resolver/construction helper is withdrawn. The actual builder is `a62054`, and its returned object's class and the specific field used by URL construction are still unresolved. Next trace the kind-8 table entry for indices `0xA4A5` and `0x93A1`, identify the resulting runtime object type, then follow the relevant field to the URL array.


### Run49 local binary follow-up: kind-8 table initialization and record layout

A full local disassembly cross-reference confirms `a60f50` initializes the runtime metadata tables. It obtains the metadata table descriptor, allocates runtime storage, then iterates metadata entries and resolves tagged tokens through `a62054`, storing the resulting object pointers into the runtime table. The kind-8 resolver table is reached through the runtime dispatch array at GOT `0x326F5D8`; the kind-8 entry is selected by dispatch index 8. The record builder `a62054` then uses the low 26-bit index to address an 88-byte record (`index * 0x58`) and a parallel 80-byte record (`index * 0x50`, plus `0x10`).

The 88-byte record contains multiple tagged metadata references, not a plaintext URL string. The builder resolves record fields at offsets including `+0x00`, `+0x04`, `+0x08`, `+0x0C`, `+0x10`, `+0x14`, `+0x18`, and later fields, and stores the resulting references into a constructed runtime object. In particular, the reference resolved from record offset `+0x0C` is stored at constructed-object offset `+0x58`; this is a useful candidate field to compare with the URL builder's object-field access chain, but the identity/value of that field is not yet established. The parallel 80-byte record supplies additional copied metadata fields.

This narrows the next task: recover the actual kind-8 record contents for indices `0xA4A5` and `0x93A1` after runtime initialization, identify which record field is consumed by the URL builder, then decode its final managed string. Do not interpret the raw tagged tokens in `.data` as pointers or strings; the startup initializer replaces/resolves them at runtime. No URL path or server route is confirmed by this run.


### Run49 correction: exact URL object-field to metadata-record mapping

A closer instruction-by-instruction read of `a62054` corrects the prior tentative field mapping. The URL builder reads two constructed-object fields: object `+0x58` (88) and object `+0x38` (56). In `a62054`, the value stored at object `+0x58` comes from resolving the tagged reference at 88-byte record offset `+0x10` (not `+0x0C`). The tagged reference at record offset `+0x0C` is resolved separately and stored at object `+0x50` (80); the earlier statement that `+0x0C` populated object `+0x58` is withdrawn.

The URL object's `+0x38` field is populated as part of a 16-byte pair copied from the resolved value of the tagged reference at record offset `+0x08`: the resolver returns a pointer to a 16-byte value, which is copied into object offsets `+0x20` and `+0x30`; the second 64-bit member therefore lands at object `+0x38`. Thus the two URL segments map to different sources:

- URL segment sourced from object `+0x58` -> resolve the kind-8 88-byte record's tagged field at `+0x10`.
- URL segment sourced from object `+0x38` -> resolve the kind-8 88-byte record's tagged field at `+0x08`, then take the second 64-bit member of the returned 16-byte pair.

The builder also copies a separate 80-byte companion record into later object fields; this is not the direct source of the two URL string fields above. The indices `0xA4A5` and `0x93A1` still need to be matched to the two actual kind-8 records and their resolved field values. No plaintext path has been recovered yet.


### Exact token-to-URL-segment mapping

Cross-checking the two static token arrays against the six-slot URL builder closes which index feeds which URL segment. The first object-derived segment (URL array slot 2) comes from GOT `0x3270AF0`, backing token array `0x3341C00`, whose first token is `0x2000A4A5`: index `0xA4A5` -> constructed object field `+0x58` -> kind-8 record field `+0x10` (resolved reference). The second object-derived segment (URL array slot 4) comes from GOT `0x3252850`, backing token array `0x33402B0`, whose first token is `0x200093A1`: index `0x93A1` -> constructed object field `+0x38` -> kind-8 record field `+0x08`, resolved to a 16-byte pair and using its second 64-bit member. This establishes the exact source-field chain for both URL segments, but not their plaintext string values. The next remaining work is to locate the runtime kind-8 record tables in the loaded metadata blob and decode these two referenced values.


### Run50: kind-8 table layout confirmed in `a62054`

The `a62054` disassembly establishes the exact runtime descriptor layout used for kind-8 tokens. It loads the kind-8 descriptor from the dispatch array at `0x326F5D8`, then reads:

- descriptor `+0xA80`: base of 88-byte records; selected record is `base + index * 0x58`.
- descriptor `+0xA68`: base of 80-byte companion records; selected companion is `base + index * 0x50`, then the code adds `0x10` before using it.

For the two CDN tokens, the record offsets are therefore deterministic: index `0xA4A5` selects the 88-byte record at `base + 0x3898B8`; index `0x93A1` selects the record at `base + 0x32BF58`. Their 80-byte companion offsets are `base + 0x337390` and `base + 0x2E2250` respectively (the function applies its documented `+0x10` adjustment to the companion pointer).

Important distinction: these are offsets within the runtime kind-8 table, not offsets in `global-metadata.dat` or the ELF file. The descriptor's runtime base pointers have not yet been mapped back to their source section/file offsets, so no plaintext CDN path is claimed. The next step is to trace how the kind-8 descriptor is allocated/populated and identify those two runtime base pointers' backing data.


### Run51: runtime metadata loader and record-field verification

A fresh line-by-line check of local `full-disasm-local.asm` confirms that `a60f50` first calls `a61144` with the literal `global-metadata.dat` (ELF string address `0x291DAF3`). The returned metadata descriptor is retained in runtime globals. Its nested descriptor exposes an entry count at `+0x30` and an entry/token pointer array at `+0x38`; `a60f50` iterates this array and resolves each tagged token. For kind-8 entries, it selects the kind-8 resolver descriptor from dispatch table `0x326F5D8`, obtains the 88-byte record base from descriptor `+0xA80`, and stores the selected record pointer back into the entry slot.

The `a62054` record-field mapping is also directly verified from instructions:

- record `+0x10` is resolved and the result stored at constructed object `+0x58` (instructions around `0xA62480–0xA624D4`).
- record `+0x0C` is resolved separately and stored at object `+0x50` (`0xA624D8–0xA6252C`).
- record `+0x08` is resolved as a 16-byte value and copied into object `+0x20` and `+0x30`; consequently its second 64-bit member occupies object `+0x38` (`0xA6222C–0xA62298`).

This validates the CDN URL field mapping: index `0xA4A5` -> record `+0x10` -> object `+0x58`; index `0x93A1` -> record `+0x08` -> object's `+0x38` (second 64-bit member). The remaining gap is now narrower: decode the kind-8 descriptor's `+0xA80` base and its companion `+0xA68` base back to the actual source ranges in `global-metadata.dat`. No literal URL path has been recovered yet.


### Run52: refine what is and is not mapped to the metadata file

A local disassembly cross-check refines the loader description. `a60f50` calls `a61144` with the literal `global-metadata.dat`; the returned top-level metadata object is stored in runtime globals at `0x34B8000+0x70` and `+0x78`. The nested descriptor at top-level `+0x88` supplies an entry count at `+0x30` and a pointer array at `+0x38`. `a60f50` walks that pointer array, examines tagged entries, and resolves them into runtime pointers. This is a runtime pointer array, not evidence that the raw `global-metadata.dat` section at file offset `+0x38` contains the CDN records.

The kind-8 descriptor is separately selected from dispatch table `0x326F5D8`; its `+0xA80` and `+0xA68` members are runtime table bases used by `a62054`. The 88-byte and 80-byte record offsets previously calculated are valid relative offsets within those runtime tables, but they cannot be treated as file offsets. The file's metadata header is version 27 and its header section pairs are ordinary offset/byte-count descriptors; none of the current evidence yet identifies which header section backs the kind-8 runtime table. The exact source-section mapping and plaintext CDN segments therefore remain unresolved. This corrects any interpretation that the table base or its record offsets have already been mapped directly into the metadata file.


### Run53: ELF relocation identifies the kind-dispatch table as runtime BSS

The ELF relocation table was checked directly. `libil2cpp.so` contains an `R_AARCH64_RELATIVE` relocation at virtual address `0x326F5D8` with addend `0x34B8B78`. Thus `a60f50` / `a62054` load a pointer to a runtime table at `0x34B8B78`; it is not a pointer into `global-metadata.dat`. The target address lies in the RW segment's zero-fill/BSS portion, outside its file-backed bytes. The per-kind descriptor pointers are therefore populated at runtime and cannot be recovered by simply reading the corresponding ELF file bytes.

This narrows the remaining problem: identify the initializer that populates the BSS dispatch array at `0x34B8B78`, then trace the kind-8 descriptor's `+0xA80` and `+0xA68` fields to the backing metadata allocation. Current static ELF evidence does not expose those runtime pointers or the CDN strings. No URL path or server endpoint is confirmed.


### Run54: correct interpretation of `a60f50` and the dispatch table

A direct instruction-level review of `a60f50` shows that it does not initialize/populate the dispatch array at `0x34B8B78`. It loads the pointer from GOT slot `0x326F5D8` (`adrp x10, 0x326f000; ldr x10, [x10,#0x5d8]`) and then reads entries from that array while resolving metadata tokens. It writes resolved record pointers into the metadata entry slots (`str x14,[x13]`), not into the dispatch array. Therefore, the earlier proposed next step “find the initializer that populates `0x34B8B78`” remains valid, but `a60f50` itself is a consumer, not that initializer. The BSS table's population path must be found elsewhere, likely in runtime metadata/registration setup. No new CDN string or URL path has been recovered in this pass.


### Run55: adjacent BSS relocation target found; relationship not yet proven

The `.rela.dyn` entries around the relevant GOT page show two nearby runtime BSS addends:

- GOT slot `0x326F5D8` has `R_AARCH64_RELATIVE` addend `0x34B8B78`; this is the dispatch-array pointer consumed by `a60f50` and `a62054`.
- GOT slot `0x32701F8` has `R_AARCH64_RELATIVE` addend `0x34B8750`.

The second target is `0x428` bytes before the first and lies in the same BSS region. This is a new structural lead, but proximity alone does not prove that the two globals belong to the same object or that `0x34B8750` initializes the dispatch table. The next step is to trace code references to GOT slot `0x32701F8` and inspect writes/reads around its target, then compare that initializer with the kind-8 descriptor layout. No CDN string has been recovered from this observation.


### Run56: `0x34B8750` is not evidence of metadata dispatch initialization

A targeted xref scan for GOT slot `0x32701F8` found two code references, at `0xA365C4` and `0xA36670`. Both load the pointer and read a byte at object offset `+0x2`, testing bit 4. These references occur in `JNI_OnUnload`-related native cleanup/control flow and may call `0xA6BF50` depending on that flag. No writes to the dispatch table at `0x34B8B78` were found through this GOT slot. Therefore the nearby BSS target `0x34B8750` is not a supported lead for initializing the kind-dispatch table; the earlier proximity-based association remains unproven and should not be used as an initializer claim. The actual dispatch-table initializer remains unidentified.


### Run57: direct dispatch-table population site identified

A targeted scan of direct references to BSS address `0x34B8B78` found a confirmed write site at `0xB0D9B4`:

- `0xB0D9A4`: load a 32-bit index from object `x19 + 0xA60`.
- `0xB0D9A8–0xB0D9AC`: form the table base `0x34B8B78`.
- `0xB0D9B4`: `str x19, [x9, x8, lsl #3]`, storing the descriptor/object pointer into `table[index]`.

This establishes that the dispatch table is populated by registration logic, not only consumed by `a60f50`/`a62054`. The registered object's `+0xA60` field supplies the table index; the same object pointer is stored as the entry. This is consistent with the kind-indexed descriptor lookup seen at `0xB191B8` and the kind-8 descriptor fields at `+0xA80` and `+0xA68`.

A second code site at `0xAA17DC–0xAA17EC` forms the same table base and calls a helper with arguments `(table_base, 0, 0x200)`. The argument pattern is consistent with clearing a 512-byte table, but the callee at `0xB12D2C` has not yet been semantically verified; therefore this is recorded as a likely table-clear operation, not a confirmed initializer. The exact owner/caller lifecycle of the registration function at `0xB0D9xx` remains to be established.


### Run58: dispatch table clear operation confirmed

Reinspection of `0xAA17D0` confirms the call sequence:

- `0xAA17D8`: calls helper `0xB12D2C`.
- `0xAA17DC–0xAA17E4`: forms the table base `0x34B8B78`.
- `0xAA17E8`: sets the byte count to `0x200`.
- `0xAA17EC`: sets the fill byte to zero.
- `0xAA17F4`: calls `memset(table_base, 0, 0x200)`.
- `0xAA17F8`: calls `0xB07C44` afterwards.

Thus clearing the 512-byte dispatch table is confirmed. This routine is in the `DllCanUnloadNow`-labelled region of the disassembly, so its placement alone does not establish that it is the one-time startup initializer; it may be a reset/teardown path. Separately, `0xB0D9F8` performs a locked registration and stores `x19` into `table[*(uint32_t *)(x19 + 0xA60)]`. Its registration caller/lifecycle is still unresolved. The two operations are now confirmed, but their order and startup relationship are not.


### Run59: trace of the clear-and-rebuild routine

The call chain around `0xAA17D0` is now more precise:

- `0xAA17D0` calls `0xB12D2C`, clears the 4-byte state at `0x34B8B70`, then clears `0x34B8B78..0x34B8B77F` (`0x200` bytes) with `memset`.
- It immediately calls `0xB07C44`.
- `0xB07C44` reads a global linked/list-like source rooted at `0x3492268` (head at `+0x268`, iteration pointer at `+0x270`). It walks entries, allocates 88-byte and 72-byte records, builds associated string/record nodes, and appends them through the global vector-like structure at `0x34B8B58`/`0x34B8B60`.

This is a confirmed clear-then-rebuild sequence for a registry-related structure. However, `0xB07C44` itself does not visibly write directly to the dispatch table at `0x34B8B78`; its direct work is rebuilding the companion registry/list structures. The direct dispatch-table store remains at `0xB0D9B4`, where a descriptor object is stored at `table[object->0xA60]`. A separate object-construction path at `0xB07DDC` allocates a `0xD48`-byte object, initializes its `+0xA60` field from a computed index, and calls `0xB0D8F8`; this is a strong candidate path feeding the registration routine, but the full call/lifecycle relationship still needs xref confirmation. Do not equate the `0xB07C44` rebuild with direct table population until that link is established.


### Run60: descriptor registration index is assigned at runtime; token kind and record index are distinct

Detailed inspection of `0xB07DDC`, `0xB08144`, `0xB08254`, and `0xB0D8F8` resolves the registration flow:

1. `0xB07DDC` allocates a `0xD48`-byte descriptor object. It calls `0xB08144`, which increments the global 32-bit counter at `0x34B8B70` and returns the new value.
2. That returned value is stored in the descriptor's `+0xA60` field (`0xB07ED4`).
3. The object is passed to `0xB0D8F8` (`0xB08010`). That routine uses `object->+0xA60` as the index and stores the object pointer in `0x34B8B78[index]` (`0xB0D9A4–0xB0D9B4`). Thus the dispatch table is populated in runtime registration order, with an incrementing registration index.
4. `0xB08254` serializes descriptor metadata. It reads the same `+0xA60` value and inserts its low six bits into bits 26–31 of a tagged 32-bit value (`bfi` at `0xB08280`), while copying the descriptor's `+0x42C` field into the following word. This ties the registration index to the tag used by the metadata resolver.

Important distinction: the kind-8 token's low 26-bit value (for example `0xA4A5` or `0x93A1`) is a separate metadata-record index. It is not the runtime registration index stored in object `+0xA60`. The upper six tag bits select the registered descriptor in `0x34B8B78`; the lower payload selects a record within that descriptor's kind-specific tables. This reconciles the previously observed kind-8 record offsets without conflating `0xA4A5` with the dispatch-array slot.

The exact strings held in the two kind-8 records are still not recovered. The registration path is now structurally explained, but the next step remains extracting the kind-8 descriptor's runtime record contents or identifying its static backing data.


### Run61: confirmed static token arrays, but raw token payloads are not strings or file offsets

The `.data` dumps `cdn-url-object-token-array-a.asm` and `cdn-url-object-token-array-b.asm` confirm that the two objects referenced by the kind-8 descriptor are static arrays of 64-bit tagged metadata tokens:

- Array A begins at `0x3341C00`; its first entry is `0x000000002000A4A5`.
- Array B begins at `0x33402B0`; its first entry is `0x00000000200093A1`.
- Subsequent entries are further `0x2000xxxx` tokens, not C strings or direct ELF pointers.

This confirms the earlier object-field mapping but also rules out treating `0xA4A5` / `0x93A1` as raw offsets into `global-metadata.dat`. The byte windows previously generated at candidate file offsets merely show unrelated bytes at those numeric offsets; they do not decode the tokens. The tokens must be resolved through the runtime kind-8 metadata tables, then their record fields interpreted according to the `a62054` resolver. No actual CDN path string has been recovered in this run.

The exact resolver field sequence remains: kind-8 descriptor `+0xA80` selects 88-byte records and `+0xA68` selects 80-byte companion records; record `+0x10` resolves into constructed object `+0x58`, while record `+0x08` resolves to a 16-byte pair copied into object `+0x20/+0x30`. These are the values to decode next, rather than scanning the global metadata file at the low token numbers.


### Run62: nested kind-8 token fields resolve through a third table at descriptor `+0xAB0`

A fresh line-by-line pass over `a62054` shows an additional indirection that was not explicit in the previous record map:

- The initial kind-8 descriptor selects its 88-byte record array at `descriptor +0xA80` and its 80-byte companion array at `descriptor +0xA68`, using the low 26-bit token index and strides `0x58` / `0x50`.
- Once the selected 88-byte record (`x21`) is loaded, its 32-bit fields at `+0x08`, `+0x0C`, `+0x10`, and `+0x18` are themselves independently resolved tokens/indices.
- For the tagged-token cases at record `+0x08` (`0xA6222C` onward), `+0x10` (`0xA62480` onward), `+0x0C` (`0xA624D8` onward), and `+0x18` (`0xA6253C` onward), the resolver extracts the nested token's six-bit kind, loads that kind's descriptor from the dispatch array, reads a pointer at descriptor `+0xAB0` (decimal 2736), and indexes a 16-byte entry using the low 26-bit payload (`index * 0x10`).
- In particular, the token `0x200093A1` at the selected record's `+0x08` does not directly encode the 16-byte pair. It selects the pair through `kind-8 descriptor +0xAB0 + 0x93A1*0x10`. The `0xA4A5` token at `+0x10` uses the same nested-table mechanism, with index `0xA4A5`.

This is a concrete new structural result: in addition to the already identified 88-byte and 80-byte record arrays (`+0xA80` / `+0xA68`), the kind descriptor has a separate 16-byte-entry table at `+0xAB0` used by nested token resolution. The actual runtime pointer stored at `descriptor +0xAB0` is still not recovered from static ELF data, because the descriptor is a runtime-registered object. The two target entries therefore remain undecoded, and no CDN URL segment is claimed yet.


### Run63: constructor/virtual-call recheck narrows the `+0xAB0` initialization question

A direct disassembly recheck of `0xB07DDC` establishes these exact operations:

- `0xB07EC0–0xB07EDC`: zeroes the 0x80-byte inline region at object `+0xA68` and stores the runtime registration index at `+0xA60`.
- `0xB07EE4–0xB07EF4`: zeroes 0x158 bytes at object `+0xAF0`.
- `0xB07F58–0xB08058`: completes construction, registers the descriptor, creates/links its 88-byte and 72-byte companion records, then invokes the object's vtable slot `+0x40`.
- The vtable for this class at `0x323FBF8` has slot `+0x40` = `0xB0D9DC`. That target performs cleanup/destruction work (including calls into `0xB0DAF8`), not population of the nested table. Therefore the earlier idea that the constructor's virtual callback fills `+0xAB0` is not supported and is withdrawn.

The resolver's `[descriptor +0xAB0]` access is still real. Since `+0xAB0` lies inside the zero-initialized inline region `[+0xA68,+0xAE8)`, the pointer/value consumed there must be established by a later registration/population path, or the field interpretation needs further validation. The teardown routine `0xB0DAF8` passes `descriptor +0xA80` and `descriptor +0xA68` to vector-like cleanup helpers; the latter walks 80-byte entries. This supports treating `+0xA68` as a container/record structure rather than assuming it is a raw static table pointer. The exact writer of the `+0xAB0` slot remains unidentified; no CDN string has been recovered.


### Run64: descriptor construction hands raw metadata to a parser; unrelated `+0xAB0` store excluded

Rechecking the exact constructor sequence at `0xB07DDC` shows the `0xD48`-byte registered descriptor is initialized, then its raw input buffer is passed to `0xB0821C` (`0xB07F58–0xB07F64`). That routine sets the parse-state byte at object `+0xA50` and delegates to `0xB075E4`, which parses the supplied metadata buffer and populates the descriptor's parsed fields. Only after parsing succeeds does the constructor allocate/link the 88-byte and 72-byte companion records, register the descriptor, and emit its tagged metadata record.

A global search for literal `#0xAB0` found one explicit store instruction, `0xAA201C: str q0, [x21, #0xAB0]`, inside `RuntimeApi_LoadMetadataForAOTAssembly`. That is a separate AOT-assembly metadata object allocation path (`0xAA1FD0` onward), with a different object size/layout; it is not evidence that the kind-descriptor object's `+0xAB0` pointer is initialized there. Do not conflate these two object types.

The resolver still reads `[kind_descriptor +0xAB0]` as the base pointer for 16-byte entries. The relevant descriptor's constructor clears the inline region containing `+0xAB0`, then passes the raw metadata to parser `0xB075E4`; therefore the next productive target is to trace stores performed by `0xB075E4` and its callees relative to the descriptor base, especially writes that reach `+0xAB0`. The actual CDN path strings remain unrecovered.


### Run65: identified the kind-8 `+0xAB0` 16-byte-vector writer

A targeted scan of every `#0xAB0` access in the full disassembly found the relevant descriptor-relative writer at `0xB0FD00–0xB0FD40` (distinct from the unrelated global trampoline cache at `0x34A6AB0`):

- `0xB0FD04` loads `descriptor->+0xAB0` (vector begin).
- `0xB0FD08` loads `descriptor->+0xAB8` (vector end).
- `0xB0FD0C` loads `descriptor->+0xAC0` (vector capacity end).
- `0xB0FD10` reads the descriptor registration index from `+0xA60`.
- If capacity remains, `0xB0FD20–0xB0FD34` copies a 16-byte entry from the input pair at `x22` into `[end]`, then advances `+0xAB8` by 0x10.
- If capacity is exhausted, `0xB0FD38–0xB0FD40` passes `descriptor +0xAB0` and the input pair to growth helper `0xB308D4`.

This confirms `+0xAB0/+0xAB8/+0xAC0` are the begin/end/capacity pointers of a dynamically grown vector of 16-byte records, not a single pointer field. The `0xB0FD00` routine is therefore the direct append path used to populate the nested 16-byte table consumed by the kind-token resolver (`0xB074CC`).

The resolver's token `0x200093A1` and `0x2000A4A5` select entries at vector base plus `index*0x10`; the next task is to identify the caller(s) of `0xB0FD00` and recover the 16-byte values passed in `x22`, then decode their string/pair references. The separate `0xDCF21C–0xDCF274` cache is a global trampoline cache at `0x34A6AB0`, not the kind descriptor's `+0xAB0`; this distinction is now explicit. No CDN string is claimed yet.


### Run66: callers of the 16-byte registry insertion helper identified; kind-8 parser path narrowed

The earlier `0xB0FD00` observation is refined: `0xB0FD00` is an internal branch inside the larger helper `0xB0FCC4`, not a standalone function entry. `0xB0FCC4` is a generic registry/hash-map insertion routine. It stores a 16-byte key/metadata pair in the descriptor's vector at `+0xAB0/+0xAB8/+0xAC0`, then updates the associated hash-bucket structure at `+0xAD0` and count at `+0xAE0`.

Nine direct call sites were found: `0xB0DC20`, `0xB0E278`, `0xB0E380`, `0xB0E7B4`, `0xB0E9A4`, `0xB0F1A0`, `0xB0FA18`, `0xB11460`, and `0xB114B0`. The call at `0xB0F1A0` is particularly relevant: its caller subsequently branches on parsed metadata kind values `4` and `8` (`0xB0F1AC–0xB0F1B8`), and the kind-8 path consults descriptor-side parsed tables. This makes the `0xB0F1xx` parser the highest-priority caller to inspect for the entries that later resolve tokens `0x200093A1` and `0x2000A4A5`.

The resolver `0xB10254` independently confirms how the vector is consumed: it extracts the low 26-bit index from the nested token, loads the vector base from descriptor `+0xAB0`, and accesses the selected 16-byte entry (`base + index*0x10`), then examines the entry's metadata word. Thus the `+0xAB0` structure is a vector of parsed metadata records with an associated hash index, not simply a flat pointer array of URL strings. The exact 16-byte entries for indices `0x93A1` and `0xA4A5` have not yet been recovered; no CDN URL segment is claimed.


### Run67: kind-8 branch behavior in parser `0xB0F110` verified from instructions

The full body of `0xB0F110` was inspected around the `0xB0F1A0` insertion call. The control flow is:

- `0xB0F168–0xB0F184` iterates metadata entries and calls `0xB103E0` to decode the current token; a two-bit class is mapped through a small table at `0x29210D60` to `w27`, while the low token payload is retained in `w23`.
- `0xB0F198–0xB0F1A0` builds a 16-byte temporary key/value record on the stack and inserts it through `0xB0FCC4`.
- `0xB0F1A4–0xB0F1B8` branches on the decoded class. For class 8, `0xB0F1BC–0xB0F1E4` uses descriptor arrays at offsets `+0xB68`, `+0xB80`, `+0xB98`, and `+0xBA0`; it computes a per-entry value and writes it into a 56-byte-stride record at `+0x2C`.
- `0xB0F1E8–0xB0F2C8` constructs an additional value from the source byte stream (`object +0x88` plus the decoded byte offset) using `0xB0BF58` when the fast-path condition is not met. It handles a special class/flag value `0xE0000` separately.
- `0xB0F2D4–0xB0F35C` appends a pair consisting of a 64-bit source/derived value and a 32-bit encoded index/tag to descriptor-side vectors at `+0xBA0` or `+0xC18`, advancing each end pointer by 12 bytes; on capacity exhaustion it calls growth helpers `0xB327A4` or `0xB323F8`.

This is useful because it shows the kind-8 parser is not simply copying URL strings into the `+0xAB0` vector. It builds multiple correlated tables: the generic 16-byte key/value registry inserted by `0xB0FCC4`, 56-byte kind-specific records, and 12-byte derived-value/tag pairs. The resolver's 16-byte nested-vector entries must therefore be interpreted together with the associated hash/index metadata rather than as plain character buffers. The source bytes are selected from the descriptor's raw input buffer, but the two exact target records (`0x93A1`, `0xA4A5`) have not yet been reconstructed. No CDN URL segment is claimed.


### Run68: correction — `0xB0FCC4` insertion from `0xB0F110` records a compact type key, not a URL/string payload

A fresh instruction-level audit of `0xB0F110` and the complete `0xB0FCC4` body refines the interpretation of the `+0xAB0` vector:

- In the loop at `0xB0F168–0xB0F1A0`, `0xB103E0` decodes the current metadata item. The caller constructs a 16-byte stack key at `sp+0x18`: `stp xzr,xzr` zeroes it, then `ubfiz w8,w0,#16,#8` writes only the low byte of the decoded `w0` into bits 16–23 of the second 64-bit word.
- That compact pair is passed to `0xB0FCC4`. The callee appends the 16-byte pair to the descriptor vector at `+0xAB0/+0xAB8/+0xAC0`, but it also hashes the pair, searches the bucket table at `+0xAC8/+0xAD0`, and creates a 0x28-byte hash node containing the pair and descriptor-local encoded index. It returns that encoded index.
- Therefore, this particular call from `0xB0F110` is registering/deduplicating a compact metadata type/signature key; it is not copying a URL string or the 16-byte source/pointer pair that the earlier notes tentatively associated with the CDN string fields. The vector is a generic indexed registry whose entries must be interpreted by the consumer and by the exact call path that inserted them.
- In the kind-8 branch (`0xB0F1B4–0xB0F1E4`), the parser separately consults arrays at `+0xB68`, `+0xB80`, `+0xB98`, and `+0xBA0`, then derives a source-buffer location from `object +0x88` and the decoded offset. It subsequently appends 12-byte `(64-bit derived value, 32-bit tagged index)` pairs to `+0xBA0` (or the class-4 vector at `+0xC18`). These 12-byte pairs are a more relevant lead for reconstructing the actual source references than treating the `+0xAB0` registry row as a string.

This correction does not invalidate the resolver's structural access to `descriptor +0xAB0 + index*0x10`; it narrows what the rows inserted by this specific call site represent. The exact source records for tokens `0x200093A1` and `0x2000A4A5` still need to be traced through their actual producer and the parallel 12-byte/56-byte tables. No CDN string has been recovered in this run.


### Run69: exact 12-byte kind-8 derived-pair layout recovered

A direct audit of `0xB0F1BC–0xB0F35C` now establishes the fields written to the kind-8 12-byte vector at descriptor `+0xBA0`:

- The parser selects a 56-byte kind-8 record using `descriptor +0xB68 + (record_index * 0x30)`; the index comes from the `+0xB80` lookup table.
- It reads the record's 32-bit field at `record +0x28` and stores that value zero-extended as the first 64-bit word of the derived pair (`sp+0x28`).
- It derives a byte position from the source-buffer pointer `descriptor +0x88` and the offset returned by `0xB103E0`; for ordinary values it calls `0xB0BF58` to measure/resolve the encoded source item, then computes the resulting offset relative to the source-buffer base.
- It combines that relative offset with the descriptor's runtime registration index from `+0xA60` in the upper six bits (`offset | (registration_index << 26)`), and stores this 32-bit tagged value as the second word of the pair (`sp+0x30`).
- The 12-byte pair is appended at `descriptor +0xBA0`, with the end pointer at `+0xBA8` advanced by 0x0C. If the vector is full, `0xB327A4` grows it.

Therefore the 12-byte records are not raw string bytes. They are `(source-record value, descriptor-tagged byte offset)` pairs. The first word points to/identifies the corresponding 56-byte record's `+0x28` value; the second word identifies a location in the descriptor's original metadata buffer. This gives a concrete route to reconstruct the source metadata bytes for the two target tokens: resolve their 56-byte record index through the `+0xB80` mapping, read `record+0x28`, then use the paired tagged offset to locate the encoded source item in the buffer at `+0x88`.

The exact 56-byte record indices and raw buffer bytes for tokens `0x200093A1` and `0x2000A4A5` have not yet been extracted. No CDN path is claimed in this run.


### Run70: correct the `0xB0BF58` interpretation — it decodes a compact integer, not a string length

Instruction-level inspection of `0xB0BF58` shows it is a variable-width integer decoder over the descriptor's raw byte stream:

- If the first byte has bit 7 clear, it returns that byte as the value and reports 1 byte consumed through `[x1]`.
- If the first byte is in `0x80..0xBF`, it reads a second byte and combines the low 6 bits of the first byte with that byte, reporting 2 bytes consumed.
- If the first byte is in `0xC0..0xDF`, it reads three more bytes and assembles a 32-bit value, reporting 4 bytes consumed.
- Prefixes above `0xDF` enter the error path.

Therefore, the earlier descriptions of `0xB0BF58` as measuring a string or resolving a string length are incorrect. In the kind-8 parser at `0xB0F270/0xB0F2A4`, the helper decodes a compact integer from the raw source stream and returns both the decoded value and encoded-byte count. The parser then computes a source-buffer-relative position from that decoded value. This makes the `+0xBA0` second 32-bit word a tagged source-stream offset/value derived from compact integer decoding, not a proven string pointer or direct character offset.

The `0xB103E0` helper was also rechecked: it reads three independent encoded columns from the descriptor's stream metadata at `+0x610`, using per-column element widths (byte/halfword/word) and per-row stride, and returns a packed 64-bit value plus a third 32-bit value. This is the source of the compact fields consumed by `0xB0F110`. The exact decoded rows corresponding to `0x93A1` and `0xA4A5` still require the runtime stream buffers and their row mappings; no CDN string has been recovered.


### Run71: exact stream-column decoder and kind-8 record selection verified against local full disassembly

The local full disassembly (`/mnt/data/cdn48/full-disasm-local.asm`) was re-read at `0xB103E0` and `0xB0F110`; this replaces the earlier loose description of the stream decoder:

- `0xB103E0` reads a stream-column descriptor pointer from object `+0x610`, a row stride from `+0x1E0`, and the stream data base from `+0x1D8`. It computes `row = (argument - 1) * stride`.
- The descriptor at `+0x610` contains three column specifications at offsets `0x00`, `0x08`, and `0x10`. Each specification has a width/type at `+0x00` and a byte offset within the row at `+0x04`.
- For the first column, width `2` reads a 16-bit value; otherwise it reads an 8-bit value. For the second and third columns, width `2` reads a 16-bit value; otherwise it reads a 32-bit value.
- Return values are exact: `x0 = column1 | (column2 << 32)` and `w1 = column3`. The caller `0xB0F110` extracts a 2-bit class from `x0[33:32]`, retains `x0 >> 34` as the low payload, and uses `w1` as the source-stream byte offset.

The kind-8 branch in `0xB0F110` then uses `payload - 1` to index the signed 32-bit mapping table at descriptor `+0xB80`; that mapped index selects a 56-byte record at `descriptor +0xB68 + mapped_index*0x38`? **Correction from the machine code:** the scale register is `0x30` (48 bytes), not `0x38`; the exact expression is `descriptor +0xB68 + mapped_index*0x30`. The branch reads that record's `+0x28` field and stores it as the first 64-bit word of the derived 12-byte pair. It then uses `w1` as an offset into the raw source buffer at `descriptor +0x88`, decodes the compact integer at that position with `0xB0BF58`, and stores the computed relative position tagged with `descriptor +0xA60` in the second 32-bit word.

This is a stronger, instruction-backed map from the three stream columns to the kind-8 mapping table and source-buffer reference. It still does not provide the runtime values of the stream data base (`+0x1D8`), row stride (`+0x1E0`), column specifications (`+0x610`), or raw source buffer (`+0x88`) for the particular registered kind-8 descriptor. Consequently, the two target records `0x93A1` and `0xA4A5` are not yet decoded to actual byte strings, and no CDN URL segment is claimed.


### Run72: initialization order for the kind-8 stream parser

Further inspection of the local full disassembly confirms the parser's execution order:

- `0xB0DAF8` is the descriptor-processing coordinator. It invokes a sequence of preparation routines and then calls `0xB0F110`; the call to `0xB0F110` is at `0xB0DAB8`.
- Before that call, the coordinator invokes `0xB0F034` at `0xB0DAB0`. `0xB0F034` prepares a separate per-row/index structure from the earlier metadata stream; it is not the kind-8 string decoder itself.
- `0xB0F110` iterates `descriptor+0x1EC` rows, calling `0xB103E0` for each row. Thus `+0x1EC` is the row count consumed by this pass, while `+0x610`, `+0x1D8`, and `+0x1E0` are the column-descriptor pointer, row-data pointer, and row stride used by the helper.
- The same parser later consumes the raw source buffer at `descriptor+0x88`. The code at `0xB0E810` is an earlier preparation pass that also reads this source buffer and invokes the compact-integer decoder `0xB0BF58`; it builds 24-byte auxiliary records under `descriptor+0xBF8`.

This establishes that the raw source buffer and auxiliary metadata are prepared in earlier passes, before the kind-8 row pass. It narrows the next investigation to the input/descriptor construction feeding `0xB0DAF8` and the earlier preparation passes. A broad static search for stores to offsets `+0x1D8`, `+0x1E0`, and `+0x610` is not enough to identify the owner because those offsets occur in many unrelated native structures; no unrelated match is treated as the target descriptor's initializer.

No actual values for the target descriptor's row data or source buffer have yet been recovered. The URL components for tokens `0x93A1` and `0xA4A5` therefore remain unresolved.


### Run15: Android Java SDK predownload bridge is stubbed; no ZIP writer found in the exposed methods

Run15 completed the original APK Java decompilation (JADX scanned 11,807 Java files). The published report is `docs/analysis-results/run15/jadx-predownload-bridge-report.txt`. The relevant implementation is `sources/com/longtugame/rjsdk/BaseSDK.java`, around lines 1432-1470 in the decompiled source:

- `LT_BasegetPreDownloadlsSupport()` logs the call and unconditionally returns `false`.
- `LT_BasegetPreDownloadQueryList(String fileName, String fileMD5)` only logs the arguments and checks whether `fileName` is null/empty. It does not query a resource list or start a download.
- `LT_BaseOpenPreDownloadInputStream_begin(String json)` only parses the supplied JSON as a `JSONArray`, reads `fileUri` from element zero, calls `Uri.parse(fileStrUri)`, and logs. It does not open an `InputStream`, create a file, or write ZIP bytes.
- `LT_BasesubmitPreDownloadUpdateResult(int status, String fileName)` only logs and checks for an empty filename. No result is submitted by this Java method.
- `SDKJsonDefine.java` declares the keys `current_length`, `file_length`, `file_name`, `file_uri`, `MD5`, and `state`. These are constants only; their presence does not prove an active download/write implementation.

This is direct decompilation evidence that the exposed Android Java implementation of these four LT predownload entry points is stubbed/disabled. In particular, the Java method does not establish that `fileUri` is a local ZIP path: it merely parses it as an Android Uri. Do not infer an Android storage directory or a Java-side file writer from this bridge.

This does not invalidate the separately verified Unity IL2CPP path that accepts a `fileUri` string, MD5-checks it, queues it for unzip, and extracts into the Resources folder. It means the producer of that URI and the mechanism that supplies the bytes are still unresolved, or the path is inactive in this APK build. The next investigation must determine whether another SDK/native component implements the callback, whether the feature is disabled at runtime (consistent with the unconditional `false` support result), and which code path, if any, actually invokes the Unity callback. No server predownload endpoint should be implemented based only on these stubs.


### Run15 follow-up: separate WPSDK HTML/offline predownload is not the game's LT resource predownload

The same JADX report contains other methods with names such as `preDownloadHtmlResource` and an `OfflineManager` that downloads web/HTML resources to a caller-supplied path and checks an MD5. These belong to the separate `com.wpsdk.activity` subsystem:
- `ActivityUnityAgent.preDownloadHtmlResource(String)` parses a URL list and calls `ActivitySDK.preDownloadHtmlResource(...)`.
- `com.wpsdk.activity.offline` performs an HTTP download to a supplied file path and has its own MD5 check.
- `DfgaManager` records analytics events named `ActivityPreDownloadZip` and `ActivityPreDownloadResource`.

These names are not evidence that this subsystem implements the `com.longtugame.rjsdk.BaseSDK.LT_Base*` resource-update interfaces. No call chain linking WPSDK's HTML/offline downloader to the Unity `LTPreDownloadCallBack` or `unzipfileList` queue was found in the Run15 targeted report. Do not reuse its file path or downloader behavior as the game resource ZIP path.

Combined with the unconditional `false` from `LT_BasegetPreDownloadlsSupport()`, the current evidence indicates the game's LT predownload route is disabled/inactive in this Android Java build unless a separate native or dynamically loaded implementation overrides/bypasses these Java stubs. The normal Unity manifest/CDN download path remains the supported, directly traced resource update route.

A further key-name distinction from the same report:
- `BaseSDK.LT_BaseOpenPreDownloadInputStream_begin` reads the JSON-array property `fileUri` (camelCase).
- `SDKJsonDefine.KEY_FILEURL` is the separate constant `file_uri` (snake_case), alongside `file_name`, `file_length`, `current_length`, `MD5`, and `state`.
These spellings must not be treated as interchangeable without tracing the producer/consumer path. The Java stub's `fileUri` parser is not proof that the Unity callback JSON uses that key.


### Run15 cross-check: support probe result and the remaining branch boundary

- The APK Java source report directly shows `com.longtugame.rjsdk.BaseSDK.LT_BasegetPreDownloadlsSupport()` logs the query and unconditionally returns Java boolean `false` (`BaseSDK.java`, lines 1432–1435).
- The Unity `UpdateManager.CheckPreDownload()` method (RVA `0xEB8B98`) directly calls the SDK support-probe entry point and uses its returned boolean in a conditional branch. This establishes that the SDK support result is a real input to the Unity predownload decision, not just an unused declaration.
- Therefore, for the inspected APK's Java BaseSDK implementation, the support probe reports “unsupported”. This strongly indicates the normal LT predownload route is disabled for this Android build.
- Scope qualification: the IL2CPP method call is routed through the Android SDK implementation layer (`LTSDKImpl_Android`); the Java decompilation report exposes the BaseSDK static stub but does not fully resolve the generated bridge dispatch target or prove runtime execution of this exact Java method. Thus record the finding as “Java BaseSDK stub returns false; Unity branches on the support result; predownload appears disabled in this build”, not as a runtime-tested fact.
- The `CheckPreDownload()` method has additional branches and also calls `LT_BasesubmitPreDownloadUpdateResult(0,...)` on a separate path. Without the complete branch-condition disassembly, do not claim every execution path simply jumps to `LocalVersion` or that the callback queue is unreachable in all circumstances.
- Next target: recover the full `CheckPreDownload` branch disassembly and the exact managed-to-Java method binding for `LT_BasegetPreDownloadlsSupport`. This will settle whether the stub is the active implementation and which status is selected when it returns false.


### Run15 exact CheckPreDownload false branch and packaged filename shape (verified)

- The original APK's full updater disassembly is present in Run15 artifact `update-manager-exploratory.txt`. In `CheckPreDownload()` (RVA `0xEB8B98`), the SDK support probe is called at `0xEB8DB0` (`LT_BasegetPreDownloadlsSupport`, RVA `0x1895500`). The next instruction at `0xEB8DB4` is `tbz w0,#0,0xEB8E84`: a false return branches directly to the false-result block.
- In that false-result block (`0xEB8E84–0xEB8EAC`), the code performs its bookkeeping call, checks the Destroy state, loads immediate value `4`, and stores it to `UpdateManager+0x60`. The enum maps value 4 to `EResourceUpdateStatus.LocalVersion`. This confirms the inspected Android Java BaseSDK's unconditional false result leads this check to select `LocalVersion=4`, rather than the `StartUnZip=2` predownload path.
- The true-result path is separate and contains the conditional work that can set other states; do not generalize the false-path conclusion to SDK implementations that return true.
- The packaged `assets/filelist.txt` contains 2,294 text lines including the trailing empty line (2,293 resource records). A scan of every first-field filename found zero forward slashes and zero backslashes. Thus the packaged ordinary resource manifest uses flat filenames, not nested relative paths. This is evidence about the packaged snapshot only; future remote manifests could differ, so the server should preserve the observed flat-name convention unless another client build proves otherwise.
- Run15 artifact source: `update-manager-exploratory.txt` (CheckPreDownload disassembly), `packaged-filelist.txt` (original packaged manifest), and `update-string-literals.txt` (updater log/status strings).


### Run15: local resource index loading and post-download bookkeeping

- `UpdateManager` declares `localFileList` at object offset `0x70`, `packageFileList` at `0x68`, and `remoteFileList` at `0x78`. These are separate dictionaries; do not treat the packaged manifest, persisted local index, and freshly downloaded remote index as the same object.
- `ReadLocalFileList()` (RVA `0xEBDBD4`) obtains `FolderMod.GetFolder(5)` (`FolderType.Resources`) and performs file/directory access there. Its control flow reaches `ParseFileList(text, ref localFileList)` at `0xEBDEF8`/call target `0xEC124C`. This confirms that the local resource index is loaded from the Resources storage area and parsed with the same pipe-delimited parser used for resource records.
- `ReadLocalFileList()` also checks/handles the local index file's existence and read path before parsing; however the current symbol/string export does not yet let us identify its exact persisted filename with sufficient confidence. Do not invent a name such as `filelist.txt` for the local saved index: the packaged asset is definitely `assets/filelist.txt`, but the runtime local-index filename remains unresolved.
- `SaveLocalVersion()` (RVA `0xEC0BA8`) is called from the normal download-finish path before the state changes to `DynamicDownload=11`. The method accesses the local resource-list field and performs record/dictionary and file operations; its full persistence target and exact write format still need a narrower call-target/string cross-reference. Therefore the safe confirmed statement is that local-version bookkeeping is performed before dynamic loading, not that a particular file is overwritten.
- The updater maintains three distinct lists: packaged baseline (`packageFileList`), local installed-resource index (`localFileList`), and remote manifest (`remoteFileList`). The existence of a dedicated `CalculationDownloadList()` and `ParseRemoteFileList()` indicates a separate comparison phase; exact deletion/reconciliation policy is not yet proven by the current report.
- Next investigation target: resolve the string passed to the local-index file API in `ReadLocalFileList()`, identify the concrete file write target in `SaveLocalVersion()`, and trace `CalculationDownloadList()`/ `ClearInvalidAsset()` to establish how obsolete resources are handled.


### Run15: additional local-index and cleanup evidence

- The string table contains two distinct temporary-list filenames: `temp_down_load_file_list.u3d` and `temp_back_down_load_file_list.u3d` (string addresses `0x3399338` and `0x3399330`). They are evidence that the updater has temporary download-list artifacts, but the current disassembly pass has not yet established which method opens each name, their exact directory, or whether either is the authoritative persisted local resource index. Do not substitute either name for the unresolved local-index filename.
- The method map confirms dedicated routines `CalculationDownloadList()` (RVA `0xEC000C`), `DeleteLocalFileList()` (RVA `0xEC15EC`), `ClearInvalidAsset()` (RVA `0xEB9920`), and `ParseRemoteFileList()` (RVA `0xEBF5D4`). This confirms the updater has distinct calculation, list-deletion, invalid-asset cleanup, and remote-list parsing stages; method names alone do not establish the exact deletion policy.
- The current `DeleteLocalFileList()` body performs filesystem/list-related operations and reaches `ReadInsideFileList()` at RVA `0xEBDA64` near its exit. The precise target file(s) and whether resource payload files are removed versus only list metadata are not yet sufficiently resolved from this pass.
- No service API or server route has been changed. The remote manifest contract must remain provisional until the list comparison and persistence targets are mapped to exact file operations.


### Run15: cleanup entry-point control flow refinement

- `ClearInvalidAsset()` (RVA `0xEB9920`) is not a simple one-shot filename deletion routine. Its entry checks the updater state and normalizes the state field when it is not `Destory=19`; it then performs internal update/asset bookkeeping and reaches `ReadLocalFileList()` at `0xEBDBD4`, followed by `ReadPackageFileList()` at `0xEBDF6C`. This establishes that the invalid-asset stage refreshes/reloads both local and packaged resource indexes.
- `DeleteLocalFileList()` (RVA `0xEC15EC`) ends by calling `ReadInsideFileList()` (RVA `0xEBDA64`). This is consistent with a list/index reset or reload workflow, but the present disassembly evidence does not yet prove that it deletes every installed resource payload. Keep metadata deletion and payload deletion as separate unresolved questions.
- `CalculationDownloadList()` (RVA `0xEC000C`) is a substantial routine (through approximately `0xEC0BA8`) rather than a trivial filename loop. The current symbolized report identifies the routine boundary but does not provide managed call names for all indirect generic collection and file operations. Consequently, exact comparison keys, version handling, and removal rules remain unconfirmed.
- The two temporary filenames `temp_down_load_file_list.u3d` and `temp_back_down_load_file_list.u3d` are present in the IL2CPP string table, but no reliable call-site association has yet been established. They remain candidate transient artifacts, not confirmed names for the persistent local index.


### Run15: CalculationDownloadList comparison keys (direct AArch64 control-flow evidence)

- `CalculationDownloadList()` (RVA `0xEC000C`) iterates resource records and queries the `localFileList` dictionary (`UpdateManager` field offset `0x70`) using the record's name field (`DownloadFile` object offset `0x10`). The dictionary lookup is visible at `0xEC033C–0xEC0350`: load dictionary from `this+0x70`, pass the candidate record's `name`, and call the generic dictionary lookup helper.
- When a matching local record is found, the code compares the two records' size fields (`+0x18`) at `0xEC035C–0xEC0364`; if equal, it compares their MD5 string fields (`+0x20`) at `0xEC036C–0xEC0378`. A size or MD5 mismatch follows a different branch from the identical-record path.
- This establishes a concrete comparison rule for the matched-name case: filename/name lookup, then size equality, then MD5 equality. It is stronger than inferring comparison behavior from method names. It does not yet establish the complete policy for records absent from the local dictionary, the exact download-queue insertion point for every mismatch branch, or the role of the version fields.
- In a separate branch (`0xEC03C4–0xEC03E0)), the code copies several metadata fields from the candidate record into an existing record, including offsets `+0x28`, `+0x38`, `+0x2C`, and `+0x30`; the exact semantic names should be interpreted using the `DownloadFile` class declaration, not guessed from offsets alone.
- Practical implication for a compatible server manifest: changing a resource's size or MD5 while retaining its filename is sufficient to make the local-vs-candidate comparison take the changed-record path. The exact queue and persistence effects still need tracing before implementing server behavior.


### Run15: CalculationDownloadList matched-record branches refined

- The routine first ensures `localFileList` (`this+0x70`) is initialized by calling `ReadLocalFileList()` when needed (`0xEC020C–0xEC0248)).
- For a candidate record, it performs a local dictionary lookup by `DownloadFile.name` (`+0x10`). On a found record it compares size (`+0x18`) and then MD5 (`+0x20`). If both match, execution takes the identical-record branch; if either differs, execution takes the changed-record branch.
- In the changed-record branch, the code copies candidate metadata into the existing local record: `tpe` (`+0x28)), `verStr` (`+0x38)), `ver` (`+0x2C)), and `index` (`+0x30)). It then resolves `FolderMod.GetFolder(Resources=5)` and performs a file/dictionary operation using the record name. This is evidence that changed metadata is reconciled against the Resources storage area; it does not by itself prove the old payload is immediately deleted.
- The later branch for records that are not found in `localFileList` checks another resource dictionary (`this+0x68`, the packaged baseline list) and compares the candidate record's size and MD5 against the packaged record. This means absence from the installed-local list is not by itself sufficient to conclude that a payload must be downloaded: the packaged baseline is also consulted. The complete queue action for each sub-branch remains under review.
- A further candidate-record path checks the record's type field (`+0x28`) against value `1` before performing additional bookkeeping. Do not infer that this means a particular file extension or update mode until the enum/value mapping is independently recovered.
- Strong current conclusion: the updater uses filename-keyed local lookup and size+MD5 equality, and also consults the packaged baseline when no local entry is found. Exact download-queue insertion, file deletion, and version-field semantics are still not fully established.


### Run15: download-queue and resource type evidence — conservative result

- The candidate/local/package reconciliation in `CalculationDownloadList()` is filename-keyed. For local matches, equality is based on size and MD5; changed records update local metadata fields. For candidates absent from the local list, the packaged baseline dictionary (`this+0x68`) is consulted.
- The routine's disassembly includes multiple generic dictionary/list operations and branches, but the currently exported method report does not yet provide enough reliable managed-call labels at every insertion site to state a complete enqueue rule. In particular, it would be unsafe to claim that every size/MD5 mismatch is immediately appended to `downloadList`, or that a package-baseline match always suppresses downloading, without resolving the relevant collection receiver and branch target.
- `DownloadFile` field mapping remains: `name +0x10`, `size +0x18`, `md5 +0x20`, `tpe +0x28`, `ver +0x2C`, `index +0x30`, `verStr +0x38`, `isDownload +0x40`. The comparison routine copies `tpe`, `verStr`, `ver`, and `index` from the candidate into an existing local record on a changed-record path.
- The observed comparison of `tpe` with literal value `1` is not enough to name the enum or infer whether it means patch/full/resource/streaming. The enum definition or call-site consumers must be recovered before assigning a semantic label.
- Server-compatibility guidance remains limited to confirmed fields: preserve filename, byte size, and MD5 accurately; retain optional version/type metadata in the manifest parser's supported field positions. Do not change server routes or invent type meanings based on the numeric value alone.


### Run15: downloadList insertion rule and package-baseline branches (field declarations cross-checked)

- The class declaration maps `UpdateManager.downloadList` to object offset `0x80`; `packageFileList`, `localFileList`, and `remoteFileList` are at `0x68`, `0x70`, and `0x78), respectively. This resolves the receiver used by the relevant collection-add calls in `CalculationDownloadList()`.
- In the local-record-found path, after comparing size and MD5, a changed record has its metadata refreshed from the candidate. If the candidate's `tpe` field (`DownloadFile+0x28`) equals numeric `1`, the code adds the candidate to `downloadList` (call sequence at `0xEC0460–0xEC047C`, receiver `this+0x80`). This is direct evidence for a queue insertion on that changed-local-record/type-1 path.
- When no local record is found, the routine consults `packageFileList` (`this+0x68`). If a packaged record is found and size+MD5 match, the candidate follows the already-satisfied path and is not added by that branch. If it differs, the routine reaches a type check and adds the candidate to `downloadList` only when `tpe == 1` (the no-local/package-mismatch path around `0xEC06EC–0xEC0720)).
- When no matching packaged record is found, a separate no-package-match path also checks `tpe == 1` and adds that candidate to `downloadList` (around `0xEC0864–0xEC0880`). Thus the observed ordinary download queue is gated by `tpe == 1` in these branches; other type values are not shown being added by these paths.
- These findings narrow the practical rule: the updater uses local installed content first, then the APK packaged baseline as fallback; for the examined candidate branches, a candidate is queued for ordinary download when it is not already satisfied by matching size+MD5 and its `tpe` equals 1. This does not establish the meaning of other type values, nor does it prove all update modes use this same queue.
- No reliable evidence yet maps the two temporary `.u3d` strings to the persistent local index. The exact local-index filename and `SaveLocalVersion()` output target remain unresolved; do not substitute the packaged asset name `filelist.txt` without call-site proof.


## Consolidated protocol status — Run15 full-report recheck

### Confirmed end-to-end update flow

1. Android SDK predownload capability probe returns false in this APK's Java BaseSDK implementation; the Unity false branch sets updater state `LocalVersion=4`.
2. The updater reads the installed local resource index from the Resources storage area and parses records with the same pipe-delimited `ParseFileList` routine.
3. It downloads/parses the remote `update.txt` manifest using the candidate CDN path plus configured CDN/version components.
4. `CalculationDownloadList()` reconciles candidates by filename against local records; for matching names it compares byte size then MD5. When no local record is found it also checks the packaged baseline.
5. In the examined ordinary-download branches, candidates that are not already satisfied are added to `downloadList` only when `DownloadFile.tpe == 1`.
6. Ordinary resource downloads are written under `FolderMod.GetFolder(Resources=5)`; the downloader supports byte-range continuation and final MD5/size verification.
7. After the ordinary download batch, `OnDownloadFinish()` calls `SaveLocalVersion()` and then transitions to `DynamicDownload=11`.

### Important corrections and limits after rechecking the complete Run15 report

- The exported report contains complete AArch64 function bodies but not the original ELF/metadata files needed to reliably resolve every indirect generic/runtime call and static string reference. Therefore it is not enough to identify the exact persisted local-index filename or conclusively map the two `.u3d` temporary strings to their call sites.
- `SaveLocalVersion()` is substantially larger than a simple write helper. It traverses local resource records, performs metadata/version-related processing, and includes Resources-folder operations. The report alone does not safely establish a single exact output filename or a simple text serialization format. The local-index persistence filename and exact serialized bytes remain unresolved.
- `DeleteLocalFileList()` performs list/index-related processing and calls `ReadInsideFileList()`; this does not prove bulk deletion of resource payload files. The exact payload deletion policy remains unresolved.
- The manifest parser accepts the first four pipe-delimited fields as name/size/MD5/type and an optional fifth version-string field. The packaged `filelist.txt` sample uses a different observed field ordering in its raw asset lines; do not assume every manifest file has identical column order without checking the parser input path.
- The configured `CDN_LIST` field and SDK-returned candidate CDN list are distinct values. Remote manifest URL construction is confirmed, but the final ordinary resource URL's exact concatenation still needs a call-site-to-runtime-value trace.
- The meaning of all `tpe` values is not recovered; only the observed ordinary-download queue gate `tpe == 1` is established for the examined branches.
- No server endpoints, routes, or response schemas have been changed. Implementation must wait for the remaining URL, persisted-index, and deletion-policy questions to be resolved or explicitly designed as compatibility assumptions.


### Run15 artifact recheck: raw manifest column order clarified

- Rechecked the actual packaged files in the Run15 artifact. Both `packaged-filelist.txt` and `packaged-update.txt` use raw row order `filename|MD5|size|type`; `update.txt` additionally begins with a `#version ...` header. The extracted resource-index snapshots also use this same row order.
- Important clarification to the earlier parser description: `ParseFileList()` reads the MD5 as a string from raw field 2 and parses raw field 3 as the integer size, then passes the values to the typed `DownloadFile` constructor in its constructor-argument order (name, size, MD5, type). Thus the raw manifest order is not `name|size|MD5|type`; do not implement the server output in that mistaken order.
- The packaged baseline sample contains 2,293 resource rows (excluding header/blank-line accounting); the additional extracted `resource_indexes` snapshots contain 1,890 rows each. The two snapshots labelled original indexes are byte-identical, while one apply snapshot differs; these are analysis-side extracted index datasets, not proof of the live Android app's persisted local-index filename or path.
- The Run15 recheck still does not prove the exact persistent local-index filename. The literal `filelist.txt` exists and is used as an asset/list name, but a string literal's presence alone does not prove it is the runtime file written by `SaveLocalVersion()`.


### Run15: persistent local index filename resolved by string relocation + both read/write call sites

- The ELF relocation table maps the static string slot at `0x328E740` to the IL2CPP literal at `0x3395940`, whose decoded value is exactly `filelist.txt`.
- In `ReadLocalFileList()` (RVA `0xEBDBD4`), the code calls `FolderMod.GetFolder(5)` at `0xEBDD24`, loads that relocated `filelist.txt` string at `0xEBDD28–0xEBDD34`, and passes the Resources-folder path plus that filename to the path-construction helper at `0xEBDD38`. The resulting path is then checked/opened and its contents are passed to `ParseFileList()` at `0xEBDEF8`.
- In `SaveLocalVersion()` (RVA `0xEC0BA8`), the same sequence appears again: `FolderMod.GetFolder(5)` at `0xEC0F18`, the same relocated `filelist.txt` string at `0xEC0F1C–0xEC0F2C`, and the resulting path is passed through the save/write path. This independently confirms the same persistent target for both reading and saving.
- Therefore the persistent local resource index is `Resources/filelist.txt`, i.e. under the directory returned by `FolderMod.GetFolder(FolderType.Resources)`. With the previously recovered FolderMod path rule, the expected Android app-specific location is `/storage/emulated/0/Android/data/com.pwrd.zxback.laohu/files/Resources/filelist.txt`; this absolute path is a derived path, not a device-runtime observation.
- This resolves the local-index filename. It does not by itself establish the exact serialization bytes/newline convention or prove that every save branch atomically replaces the file.
- The `temp_down_load_file_list.u3d` literal is also referenced in `OnDownloadFinish()` (RVA `0xEBB798`): the code constructs a path under `FolderType.Resources=5` using that filename at `0xEBB944–0xEBB960`, then performs an existence/cleanup-style branch before calling `SaveLocalVersion()`. This confirms its Resources-folder association and finish-stage role, but its full contents/semantic role remain unresolved.
- The separate `temp_back_down_load_file_list.u3d` literal is present in the ELF relocation table, but this pass has not established a trustworthy updater call site for it. Keep its exact role unresolved.


### Run15: ordinary resource URL construction narrowed to base directory + filename argument

- In `OnDownloadStart()` (RVA `0xEBA9DC`), the updater loads `cdnDownloadURL` from object offset `0x88`, loads the current `DownloadFile.verStr` from record offset `0x38`, and passes both plus the same static separator string twice to a four-string construction helper at `0xEBB1E4` (helper target `0x1EB3FB8`).
- The resulting string is then passed as the remote/base URL argument to `MtWebClient.DownloadFileAsync` at `0x12BFE54`; the resource's `DownloadFile.name` is passed as a separate filename argument. Thus the updater constructs a version-scoped remote base from `cdnDownloadURL` and `verStr`, while the filename is supplied separately to the downloader. This is more precise than claiming the complete final URL is directly concatenated in `OnDownloadStart()`.
- The static separator's literal bytes have not yet been decoded in the current trace artifact, and the downloader's internal URL+filename composition still needs to be resolved. Therefore record the confirmed structure as `base(cdnDownloadURL, verStr, separator)` plus a separate filename argument; do not yet hardcode a complete URL template in the server.
- `OnDownloadStart()` passes `FolderMod.GetFolder(Resources=5)` as the local output directory to the download call. The name and output directory are independent arguments.

### Run15: DeleteLocalFileList payload-file deletion branch narrowed

- `DeleteLocalFileList()` (RVA `0xEC15EC`) iterates records from the package-side list (`this+0x68`) and looks up same-name entries in the local list (`this+0x70`).
- For a same-name local entry, it compares size (`+0x18`) and then MD5 (`+0x20`). If the local and package-side records match, the loop continues without entering the file-removal branch. If a same-name entry is found but its size or MD5 differs, control reaches a branch that builds a path under `FolderMod.GetFolder(Resources=5)` using the record name and invokes file-existence/removal helpers before continuing.
- This is direct evidence that this method can remove a resource payload file from the Resources directory when a same-name local record conflicts with the package-side record. It is not evidence that every resource absent from the remote manifest is deleted, nor that all obsolete resources are purged. Keep the broader stale-resource cleanup policy unresolved.
- The method finishes by calling `ReadInsideFileList()`; this refreshes the inside/package-side list after the reconciliation/deletion loop.


### Run15 follow-up: exact argument order at ordinary resource URL callsite

- Rechecked the `OnDownloadStart()` callsite around `0xEBB1CC–0xEBB204`.
- Immediately before helper call `0x1EB3FB8` at `0xEBB1E4`, registers are prepared as:
  - `x0 = UpdateManager.cdnDownloadURL` (field offset `0x88`)
  - `x1 = separator string`
  - `x2 = current DownloadFile.verStr` (record offset `0x38`)
  - `x3 = the same separator string`
  - `x4 = null`
- The helper result is passed as the `Url` argument to `DownloadFileAsync(Url, FileName, OutPathName, SpeedLimite)`; the resource `name` is passed separately as `FileName`, and the Resources folder as `OutPathName`.
- This confirms the base-URL construction order is `cdnDownloadURL + separator + verStr + separator` at the callsite. The separator's actual literal value and the later HTTP request's exact URL composition still require confirmation. Do not yet claim the final request URL is exactly this base plus a slash plus filename until the downloader's request method is traced.


### Run15: downloader combines the supplied base URL and file name into the request URL

- Traced the full `MtWebClient.DownloadFileAsync()` setup and its worker-side `LoadW3File()` path in `mt-web-client-exploratory.txt`.
- `DownloadFileAsync(Url, FileName, OutPathName, SpeedLimite)` stores the supplied `Url` and `FileName` as separate fields in a `MtDownFileInfo` queue item; the output directory is stored separately as well.
- In the worker's `LoadW3File()` routine (RVA `0x12C0BA8`), the queued item is read back. Two string-valued properties are obtained from that item, and a three-string concat helper at `0x1EB3B4C` is called with:
  1. the queued base-URL string,
  2. a static separator string,
  3. the queued file-name string.
- The concatenated result is passed to the subsequent request/length-check path. This closes the previously open architectural question: the final request URL is constructed inside the downloader from the supplied base URL, a separator, and the filename; the filename is not merely a local-only output name.
- The exact bytes/value of the separator literal are not yet decoded in this report, so retain the structural template `baseUrl + separator + fileName` rather than asserting a specific slash or path-normalization behavior. The caller's base URL is already confirmed as `cdnDownloadURL + separator + verStr + separator`.
- The output path remains independent and is used for local file creation/append. This distinction matters when reproducing the protocol: remote URL assembly and local output path assembly are separate operations.

### Evidence precedence note

- Some earlier exploratory paragraphs in this document explicitly marked the persistent index path and payload deletion policy as unresolved. Those statements predate the later relocation/read-write callsite proof for `Resources/filelist.txt` and the later `DeleteLocalFileList()` payload-removal branch analysis. The later, specifically evidenced sections in this document supersede those earlier provisional statements.


### Run15: caller-side resource URL separators resolved as forward slashes

- Rechecked `OnDownloadStart()` (RVA `0xEBA9DC`) at `0xEBB1CC–0xEBB1E4`.
- The separator argument is loaded from GOT slot `0x325BB98`; the ELF relocation/string map resolves that slot to the literal `/` at `0x3380670`.
- The same resolved string is passed twice to the four-string URL helper. Therefore the caller-side base URL is now confirmed exactly as:
  `cdnDownloadURL + "/" + DownloadFile.verStr + "/"`.
- This confirms only the two separators used by `OnDownloadStart()`. The downloader-side separator used when combining this base URL with the file name is loaded through a different static slot (`0x32472C8`) and has not yet been decoded to a literal in the available trace. Do not silently assume it is also `/`, even though that is a plausible convention.
- The final request URL structure is therefore `cdnDownloadURL + "/" + verStr + "/" + downloaderSeparator + fileName`; the remaining unresolved value is specifically `downloaderSeparator`.


### Run16: current packaged manifests do not reveal additional tpe values; backup-list filename remains unresolved

- Counted the fourth pipe-delimited field in all three packaged snapshots available in the analysis artifacts:
  - `assets/filelist.txt`: 2,293 records, all `tpe=1`.
  - `assets/insidelist.txt`: 2,294 records, all `tpe=1`.
  - `assets/update.txt`: 24 resource records, all `tpe=1` (excluding the version header).
- This confirms only that the packaged baseline/update sample uses type 1 throughout. It does not establish the meaning or behavior of other possible `tpe` values.
- The literal `temp_back_down_load_file_list.u3d` is present at `0x3399330`, and its static relocation slot `0x32967C8` points to that literal. The current extracted updater call-site traces do not yet identify a reliable reference/use site for it. Its name alone is insufficient to claim that it is a backup, restore, or rollback file.
- The downloader-side separator remains unresolved. The static slot at `0x32472C8` relocates to `0x337E298`, but the available data-section dump at that address is not a decoded managed-string value. No literal character is asserted from this evidence.


### Run17: downloader separator slot is a metadata-usage indirection, not a directly readable string object

- Re-examined `LoadW3File()` at `0x12C0EE8–0x12C0F04`. The code loads the slot at `0x32472C8`, then passes its value through the runtime metadata/string resolver at `0xB5FEE0` before using the returned object as the middle argument to the three-part concat helper at `0x1EB3B4C`.
- The relocation target `0x337E298` contains values shaped like `0xA0000035`, `0xA0000037`, etc., matching an encoded metadata-usage table region rather than an IL2CPP string object's UTF-16 payload. Therefore reading those bytes as a string or inferring a separator character from them would be incorrect.
- This narrows the remaining task: decode the metadata-usage entry at `0x337E298` through the runtime metadata-usage resolver and map its encoded token/index to the corresponding string literal. Until that mapping is completed, the downloader-side separator remains explicitly unknown.
- No new reliable call-site reference to `temp_back_down_load_file_list.u3d` was found in the current updater disassembly. Its exact read/write semantics remain unproven.


### Run18: precise encoded metadata pair behind the downloader separator identified

- The downloader callsite is now pinned down to `0x12C0EE8–0x12C0F04`: it loads the static slot at `0x32472C8`, calls the metadata-usage resolver thunk `0xB5FEE0` (which branches via `0xA694E8` to `0xA612F0` with usage-kind argument `1`), then passes the returned managed string as the middle argument to `String.Concat(string,string,string)` at `0x1EB3B4C`.
- The relocation target `0x337E298` contains two 32-bit encoded entries, `0xA0000035` and `0xA0000037`, not a managed string object. This confirms the slot is a metadata-usage indirection. The literal still cannot be asserted until the encoded entry is resolved against the matching metadata usage/string-literal tables.
- The downloader-side separator is therefore still unknown; the caller-side separators remain independently confirmed as `/`.
- The available disassembly/xref artifacts still do not establish a reliable read/write callsite for `temp_back_down_load_file_list.u3d`. Its semantics remain unresolved.


### Run19: downloader metadata operand pair and backup-name xref limits

- Re-read the encoded pair at `0x337E298`: the two 32-bit words are `0xA0000035` and `0xA0000037`; the low 26-bit payloads are `0x35` and `0x37`. These are operands consumed by the runtime metadata-usage machinery, not direct IL2CPP string-literal addresses. They must not be treated as literal indexes without first resolving the usage-kind encoding and its table.
- The downloader callsite uses the resolved value returned by `0xB5FEE0` as the middle string argument to `String.Concat(string,string,string)`. The callsite and operand pair are confirmed, but the exact text value remains unproven.
- For `temp_back_down_load_file_list.u3d`, the current evidence establishes its literal at `0x3399330` and a relocation-backed pointer slot at `0x32967C8`. A search of the available updater/client disassembly excerpts does not reveal a direct code reference to that slot or literal. This is consistent with a metadata-mediated reference, but does not prove one; no read/write behavior or backup/restore semantics can yet be assigned.
- Next decoding step is to trace the metadata usage record for payloads `0x35` and `0x37` through the runtime usage-kind dispatch and associated usage table, rather than interpreting the raw data bytes as a managed string.


### Run20: downloader separator metadata usage kind decoded to string-literal index 26

- Decoded the resolver's actual bit operations at `0xA612F0–0xA613CC` and the usage-kind dispatch at `0xA61318–0xA6133C`.
- The 32-bit encoded value `0xA0000035` has usage-kind bits `(value >> 29) & 7 = 5`; the resolver extracts the low-28-bit payload after shifting right one, yielding `0x1A` (decimal 26). Dispatch kind 5 follows the string-literal path (cache at global +0xC0; on cache miss it constructs the managed string from the metadata string-literal table).
- The adjacent 32-bit word `0xA0000037` similarly encodes kind 5 and payload `0x1B` (decimal 27). The pair at `0x337E298` therefore contains two adjacent string-literal usage tokens, indexes 26 and 27. The downloader callsite's resolver receives the address of this pair and its first token resolves through the kind-5 string-literal path.
- This establishes the metadata category and literal index used by the downloader separator lookup. However, the raw `global-metadata.dat` file (or a dump of its string-literal entry/data tables) is not present in the current working artifacts, so the text at string-literal index 26 cannot yet be independently decoded from bytes. Do not claim the character is `/` until that literal's metadata entry/data is available or an independent runtime/string xref confirms it.
- The caller-side `OnDownloadStart()` separators remain separately proven as literal `/`; that does not substitute for decoding this distinct downloader-side literal.


### Run21: recovered original global metadata; correction to separator-string conclusion

- Recovered the original `global-metadata.dat` from the earlier `client-cdn-provider-trace` workflow artifact (8,? MB; metadata version 27). The file is now available for direct offline parsing.
- Confirmed the native slot `0x32472C8` relocates to `0x337E298`, whose raw ELF bytes are the encoded metadata-usage token `0xA0000035` followed by `0xA0000037`. Runtime dispatch at `0xA61318–0xA6133C` selects usage kind 5 and extracts payload `0x1A` (26) from the first token. The adjacent token extracts payload 27.
- Important correction: payloads 26 and 27 are runtime string-literal cache indices, but the available `metadata-stringliteral.json` cannot be used as a direct index-to-value map: its address field `0x337E298` points at the encoded usage-token storage itself (the raw bytes above), not at a managed string object. Its displayed value for that address (newline) is therefore not valid evidence of the resolved literal's contents.
- The metadata v27 header identifies the string-literal table at file offset `0x100` (size `0x1DFD8`) and string-literal data at `0x1E0D8` (size `0x6CA88`). Entry 26 is `offset=1,length=217`; entry 27 is `offset=2,length=218`. The referenced bytes are not directly readable as ordinary UTF-8 text in this dump, so the literal payload appears to require the game's metadata/string decoding path or a corrected metadata parser. The separator character remains unconfirmed.
- Consequently, the previous statement that indexes 26/27 themselves were fully decoded as string-literal indices was only partially correct: the runtime cache indices are confirmed, but their textual contents are not. The caller-side separators in `OnDownloadStart()` remain independently confirmed as `/`.
- `LoadW3File()` callsite `0x12C0EE8–0x12C0F04` still proves a three-string concatenation; the concatenated result is subsequently passed at `0x12C0F94–0x12C0FA0` into helper `0x1E0D06C`. Until that helper's exact managed signature and the resolved literal are established, describe this as an internal concatenation feeding the request-processing path, not as proof of the final HTTP URL's separator character.


### Run22: metadata literal bytes decoded; downloader concat is not proven to be URL-path joining

- Parsed the recovered metadata v27 string-literal table directly using header offsets: literal table at file offset `0x100`, data table at `0x1E0D8`; each entry is `(length, dataIndex)`.
- Entry 26 is `length=1, dataIndex=217`; its exact payload is byte `0x0A` (LF, newline).
- Entry 27 is `length=2, dataIndex=218`; its exact payload is bytes `0x0A 0x09` (LF followed by TAB).
- Therefore the earlier metadata-resolution result is now textually decoded, but it does **not** produce a slash separator. This contradicts the prior assumption that the `LoadW3File()` concat at `0x12C0F04` was necessarily the final URL assembly.
- The callsite proves a three-string concat of values returned by virtual calls (x27, metadata literal 26, x26). Since literal 26 is LF, the concatenation may be an internal record/key/diagnostic string or another non-URL value. Its result is later passed to helper `0x1E0D06C`, whose exact managed signature and semantics are not yet established. Do not describe this as the final HTTP request URL until the receiver types and downstream helper are resolved.
- The caller-side URL construction in `UpdateManager.OnDownloadStart()` remains independently proven as `cdnDownloadURL + "/" + verStr + "/"`. The downloader's final filename-joining behavior remains unresolved; this is a correction to the earlier interpretation, not evidence that the final URL contains a newline.


### Run23: LoadW3File newline concat located in exception-handling path

- Re-examined the full `MtWebClient.LoadW3File()` disassembly around `0x12C0D54–0x12C0FA0`, rather than interpreting the isolated concat call.
- Control flow at `0x12C0D54` compares the native exception landing-pad state, enters `__cxa_begin_catch@plt` at `0x12C0D58`, obtains the caught exception object, and runs catch-specific processing. The later block beginning at `0x12C0D7C` continues handling that caught exception.
- The concat at `0x12C0EE8–0x12C0F04` is reached inside this exception-handling sequence. Its middle operand is metadata literal index 26, whose exact payload is LF (`0x0A`). Thus this concat is not evidence of ordinary URL/path joining and must not be used to infer the HTTP download URL.
- The result is passed to helper `0x1E0D06C` at `0x12C0FA0`, but this does not establish that the helper builds or sends a request. Its managed identity/semantics remain unconfirmed.
- Correction to Run22 wording: the concat does occur within `LoadW3File()`, but its control-flow context is an exception/catch path, not the normal request-construction path. The final URL filename-joining behavior remains unresolved. The caller-side base URL in `UpdateManager.OnDownloadStart()` remains independently confirmed as `cdnDownloadURL + "/" + verStr + "/"`.


### Run24: precise exception-handler boundary in LoadW3File

- Re-read the complete native control flow from `0x12C0BA8`, including the landing pads and normal loop.
- Normal worker loop starts around `0x12C0C68`. It iterates while the work collection at `this+0x58` remains nonempty; the current item is obtained from `this+0x50` and processed before control returns to the loop at `0x12C1030 -> 0x12C0C5C`.
- The block containing the newline concat is reached only through the C++ exception landing-pad/catch sequence:
  - `0x12C0D74` enters the catch path with `__cxa_begin_catch`.
  - `0x12C0D7C–0x12C0DDC` extracts exception-related object/string data and builds a diagnostic string.
  - `0x12C0E0C–0x12C0E68` performs exception/object state checks.
  - `0x12C0E68–0x12C0F04` invokes two virtual methods, resolves metadata literal 26 (LF), and concatenates the returned strings with LF.
  - `0x12C0F08–0x12C0FA0` processes the resulting diagnostic/error object; then increments the worker error counter at `this+0x64`, marks the error flag at `this+0x60`, and applies the retry/termination branch around `0x12C0FBC–0x12C1030`.
- This makes the interpretation decisive: the LF concat is part of exception reporting/recovery, not normal HTTP URL construction. It must be excluded from URL reconstruction.
- The normal worker path at `0x12C0C68–0x12C0D30` remains the next target for identifying request creation/response handling. The fields at `this+0x50` and `this+0x58` and the calls at `0x12C0C84` / `0x12C0CC8` still need managed-type/signature mapping before assigning them HTTP semantics.
- The existing positive findings remain unchanged: `DownloadFileAsync()` stores the supplied URL and filename in a queued work item; `FindLoadCnt()` / `GetFileLength()` handle remote length and resume offset; and `OnDownloadStart()` constructs the base URL `cdnDownloadURL + "/" + verStr + "/"`. The final filename append point is still not proven.


### Run25: identify normal worker-loop collection operations

- Revisited the normal loop at `0x12C0C68–0x12C0D30` and resolved two previously opaque calls by examining their native implementations and other callsites.
- `0x24B1CE0` is a managed generic-list removal implementation: it decrements the list count, shifts remaining elements when needed, clears the vacated final slot, and updates the list version. At `0x12C0CC8` it is called with `x0 = [this+0x58]` and `w1 = 0`, so the worker removes element zero from this collection after processing the current iteration.
- The collection layout is consistent with a managed `List<T>` (`items` at +0x10, `size` at +0x18); the loop reads its first backing-array element through the array data at +0x20. This is strong structural evidence that `this+0x58` is a queue-like `List<T>` of pending work items, though the exact generic element type is not yet proven.
- `0x1EB3ED8` is used in many unrelated callsites including `GameConfig.ParseConfig` where a candidate string key is compared against known config-key strings. In the worker loop it receives a candidate string from the current list element and another string argument, returning a boolean. This is consistent with a string equality/comparison helper, not an HTTP request factory.
- `0x14AF810` and `0x14AF8AC` are paired with a one-byte state output in several worker-like routines; their exact managed names are still not mapped. They should be treated as state/cancellation helper wrappers rather than HTTP calls until their metadata identity is recovered.
- Consequence: the calls at `0x12C0C84` and `0x12C0CC8` do not create the HTTP request. The first participates in state checking; the second removes the processed queue head. The actual per-item processing path is reached through the current work-item data and the branches around `0x12C0CF4–0x12C0D20` / `0x12C0FDC`. Continue tracing those branches and the work-item type to identify the request construction site.
- No final file URL pattern is added by this run; the filename-joining point remains unconfirmed.


### Run26: correct worker-loop interpretation; lock object and queue item

- Further inspection of `LoadW3File()` around `0x12C0C68–0x12C0D30` shows that the two helper calls previously described generically as state/cancellation checks are lock operations:
  - `0x14AF810` is called with `x0 = this+0x50`, `x1 = &stack_bool`, `x2 = null`. This calling pattern matches `System.Threading.Monitor.Enter(object, ref bool lockTaken)`.
  - `0x14AF8AC` is called with the same object and a null second argument after the protected operation; this matches `Monitor.Exit(object)`.
  - The lock is acquired before accessing the collection and released after the queue-head removal. This interpretation is supported by the method's exact argument shape and the protected critical section; managed method metadata naming is still not independently recovered.
- Correct field/collection mapping from the loop:
  - `this+0x50` is the synchronization object (`lock` target), not the current work item.
  - `this+0x58` is the pending-work `List<T>`; its `size` is read at +0x18, backing array at +0x10, and first element at array data offset +0x20.
  - `x25` receives the first queued element (the work item) from that backing array.
  - `0x24B1CE0` removes index 0 from the list while the lock is held.
- This corrects the earlier Run25 description: the worker is not merely removing a generic “current collection item”; it explicitly locks `this+0x50`, reads the first item from the pending list at `this+0x58`, and removes that head element under the lock.
- After leaving the critical section, branch `0x12C0CF4–0x12C0D20` decides whether to process the dequeued work item. The non-null work item is passed as `x1` to `0x12C11AC` at `0x12C0FF0`. This is the strongest current lead for the per-item download operation.
- `0x12C11AC` is a substantial per-item routine. Its early path calls `0x12C1B6C`, then calls `0x12C1D38` to obtain a remote length, compares that result with the stored expected/known length, and proceeds through request/response operations. Later it explicitly accepts HTTP status `200` and `206` before reading the response stream. This confirms that `0x12C11AC` is the core per-item HTTP download routine; it is the next target for exact request URL and filename argument mapping.
- The normal-loop URL is still not reconstructed by this run. Do not infer a final filename separator from the catch-path LF literal. The independently confirmed base URL remains `cdnDownloadURL + "/" + verStr + "/"`.


### Run27: prove the URL operand order in the per-file worker

- Reconciled the `DownloadFileAsync()` argument registers with the queued item layout:
  - At `0x12BFE70–0x12BFE80`, the method saves `x1` (Url) in `x23`, `x2` (FileName) in `x22`, and `x3` (OutPathName) in `x20`.
  - At `0x12BFEF8–0x12BFF04`, the paired store `stp x23,x22,[item,#16]` writes the two pointer fields: `item+0x10` = Url and `item+0x18` = FileName. `OutPathName` is stored separately at `item+0x20`.
- In `LoadW3File()` / per-item routine `0x12C11AC`:
  - `0x12C12A4` loads the two string references from the queued item: `x20 = item+0x10 (Url)` and `x22 = item+0x18 (FileName)`.
  - `0x12C12C0–0x12C12D8` passes FileName through helper `0x120FD80`, then calls the confirmed two-string `String.Concat` implementation at `0x1EB391C` with Url as the first operand and the helper result as the second operand.
  - `0x12C12DC–0x12C12E4` passes the concatenated string to `GetFileLength()` (`0x12C1D38`). That method creates a `WebRequest` from its string argument, applies a 5000 ms timeout, and calls `GetResponse()`. Thus this concat is positively on the normal remote-length/request path, unlike the LF concat in the catch handler.
- This proves the operand order and the effective pattern `Url + Transform(FileName)` for the URL used by the remote-length request. The `String.Concat` call itself inserts no slash or other separator. The helper `0x120FD80` performs a nontrivial platform/service-mediated transformation of the filename; its exact managed identity and output rules are not yet established. Therefore do not yet reduce the expression to a literal `baseUrl + filename` or claim how special characters are escaped.
- `OutPathName` is a separate work-item field at `+0x20`. It is not included in the URL concat. The local output path is assembled later by the file-write path and remains a separate analysis item.
- Practical implication for the already-confirmed caller: `OnDownloadStart()` supplies a base URL ending in `/` (`cdnDownloadURL + "/" + verStr + "/"`) and passes the manifest filename as the separate `FileName` argument. The worker then concatenates that base URL with the transformed filename. This strongly supports a base-path-plus-file-name URL, while the exact transformation performed by `0x120FD80` remains open.


### Run28: confirm the per-file URL filename transform is System.Net.WebUtility.UrlEncode

- Recovered the still-valid GitHub Actions artifact `client-cdn-provider-trace` (artifact ID `16945278392`, created 2026-12-16) instead of redownloading the 2 GB APK. The artifact contains the original `libil2cpp.so`, `dump.cs`, and `global-metadata.dat`; the analysis was performed against those preserved inputs.
- The managed method map identifies RVA `0x120FD80` exactly as `System.Net.WebUtility.UrlEncode(string value)`. This resolves the previously opaque `Transform(FileName)` helper.
- The caller in `MtWebClient.LoadW3File()` at `0x12C12C0–0x12C12D8` passes the queued work item's `FileName` field (`item+0x18`) to `WebUtility.UrlEncode`, then concatenates the returned string after the queued `Url` field (`item+0x10`). The result is passed to `GetFileLength()` and therefore to the normal HTTP request path. This confirms the actual URL expression:
  `Url + WebUtility.UrlEncode(FileName)`.
- The string overload at `0x120FD80` obtains `Encoding.UTF8`, converts the input string to UTF-8 bytes, invokes the byte-array URL encoder at `0x120F828`, then converts the encoded bytes back with UTF-8. This is not an arbitrary platform-specific filename transform.
- The byte encoder's confirmed behavior:
  - ASCII letters `A-Z`, `a-z`, digits `0-9`, and `!()*-._` remain unchanged.
  - A space byte (`0x20`) becomes `+`.
  - Other bytes become percent-encoded `%HH` using uppercase hexadecimal digits. Thus UTF-8 non-ASCII characters are encoded byte-by-byte; `/`, `+`, `~`, and other non-safe characters are percent-encoded rather than preserved.
- Therefore the confirmed per-file request URL is the caller-supplied base URL followed by the UTF-8 form-urlencoded-style encoding of the manifest filename. The caller's base URL is already built as `cdnDownloadURL + "/" + verStr + "/"`; the worker does not insert another separator between the base URL and encoded filename.
- This resolves the filename transformation, but it does not yet recover the two unresolved CDN-provider URL segments used to construct the candidate CDN base, nor prove whether every manifest filename is a plain filename or contains directory separators. Do not modify server routes based only on this finding.


#### Run28 follow-up: check the actual packaged manifest names

- Checked all 2,293 entries in `docs/analysis-results/run15/packaged-filelist.txt`.
- None of the 2,293 manifest filename fields contains `/`; the filenames are flat names, not directory paths. Therefore URL-encoding the entire filename does not collapse an intended directory hierarchy in this packaged manifest.
- 834 of the 2,293 names contain characters outside the encoder's safe ASCII set, primarily Chinese characters. Those names are encoded as UTF-8 bytes followed by uppercase `%HH` escapes. No manifest filename contains a space or plus sign in this list, so the encoder's space-to-`+` behavior does not affect these 2,293 packaged names.


## Run29：IL2CPP kind8 数据解析阶段的进一步确认

本轮从恢复的原始 `libil2cpp.so` 直接反汇编以下地址：
- `0xB0D9DC`：解析器阶段入口/调度代码
- `0xB0DAF8`：主记录初始化与解析调度
- `0xB0E810`：kind8 记录辅助索引准备
- `0xB0F034`：另一组记录索引准备
- `0xB0F110`：kind8 行记录解析器

可确认的事实：
1. `0xB0D9DC` 先调用 `0xB0DAF8`，随后按顺序调用多个准备/解析阶段，其中包括 `0xB0E810`、`0xB0F034` 和 `0xB0F110`。这些阶段属于同一个 descriptor 对象的构建流程，而不是三个互不相关的字符串函数。
2. `0xB0E810` 从 descriptor 的 `+0x88` 缓冲区读取 kind8 数据。它调用 `0xB0BF58` 解码压缩整数，并以解码器返回的 consumed-byte count 推进源缓冲区位置；随后把解析结果与 `+0xB80` lookup array、`+0xB68` 的 0x30-byte kind8 records 关联。
3. `0xB0E810` 为 kind8 records 建立辅助索引/引用记录；它本身不把两个目标 token 直接转换成 URL 字符串。
4. `0xB0F034` 读取 descriptor 的 `+0x324` 条目，并调用 `0xB11944` 取得带标记的解析结果，再更新 `+0xD18`（0x38-byte records）及 `+0xD30`（0x20-byte records）中的索引字段。它是索引准备阶段，不是 CDN URL 字符串解码器。
5. 因此，`0x2000A4A5` 与 `0x200093A1` 必须沿 descriptor 的记录引用/嵌套解析关系继续追踪；不能把 token 低位当成 `global-metadata.dat` 文件偏移，也不能把 `0xB0E810` 的 lookup index 直接当作字符串索引。

当前未确认：descriptor `+0x88` 原始缓冲区的装载来源、两个 kind8 token 最终指向的字符串对象，以及它们在 `DownloadRemoteFileList` 中对应的实际 URL path。故本轮不修改服务端路由或猜测 CDN 地址。


## Run30：确认 descriptor 缓冲区由前置阶段提供

本轮重新反汇编并核对了 `0xB0D9DC`、`0xB0DAF8`、`0xB0E810`、`0xB0F034` 和 `0xB0F110` 的实际控制流，补充并澄清：

1. `0xB0D9DC` 是 descriptor 后处理/解析流程的编排入口。它先调用 `0xB0DAF8`，随后依次调用多个阶段，包括 `0xB0E810`、`0xB0F034`、`0xB0F110` 等。
2. `0xB0DAF8` 主要根据 descriptor 已存在的计数和记录数组分配/初始化后续结构，并调用上述阶段；它不是把原始 `+0x88` 数据缓冲区读入内存的入口。
3. `0xB0E810` 明确从 descriptor `+0x88` 取数据基址；对每个 kind8 记录，它调用 `0xB09830` 取得记录 token/源位置，再调用 `0xB0BF58` 解码源缓冲区中的紧凑整数，并把解码后的源位置与引用记录关联。
4. `0xB0F034` 对 descriptor `+0x324` 项目调用 `0xB11944`，按返回标志更新 `+0xD18`（0x38-byte）和 `+0xD30`（0x20-byte）记录的关联索引。
5. 这确认了 `+0x88` 缓冲区在进入 `0xB0E810` 前已经由更早的输入/构造阶段准备好。本轮尚未锁定该字段的写入者，因此不把任何候选函数认定为其加载入口。

下一步应从 descriptor 的创建者和传入原始 buffer 的调用链入手，定位 `+0x88` 的首次赋值，再还原两条 kind8 引用最终关联的字符串对象。实际 CDN path 仍未确认。


## Run31：确认 descriptor 的原始输入缓冲区解析入口

本轮从原始 `libil2cpp.so` 重新反汇编 `0xB07DDC`、`0xB0821C` 和 `0xB075E4`，确认以下调用链：

1. `0xB07DDC` 分配大小为 `0xD48` 的 descriptor 对象，初始化注册编号 `+0xA60` 和多组内部区域，然后将原始输入指针及长度传给 `0xB0821C`。
2. `0xB0821C` 首次进入时检查 descriptor `+0xA50`；首次解析会置位该标志，并跳转调用 `0xB075E4`，传入的是 descriptor 内嵌区域 `descriptor+0x8`。
3. `0xB075E4` 把传入的原始 buffer 指针、长度及结束指针写入内嵌 reader 状态，并从 buffer 中检查头部/版本标记，随后按 header 中的偏移解析多组子区段和记录。
4. 这建立了明确的数据入口链：原始 buffer → `0xB07DDC` → `0xB0821C` → 内嵌 reader `0xB075E4`。因此 kind8 parser 使用的内容来自这套已解析的输入数据结构，而不是直接把 token 当作 metadata 文件偏移。
5. 本轮尚未证明 descriptor `+0x88` 的首次写入指令，也没有恢复两个 kind8 token 的最终字符串。虽然 `0xB0E810` 会从该字段读取缓冲区基址，但不能据此把 `0xB075E4` 的 reader 指针直接等同于 descriptor `+0x88`。

下一步需沿 `0xB075E4` 建立的子区段/记录引用，定位把解析结果写入 descriptor `+0x88` 的具体赋值点，并继续解析两个 token 对应的 kind8 引用链。实际 CDN URL path 仍未确认。


## Run32：复核 descriptor +0x88 与 reader 输入结构的关系

本轮直接核对了原始反汇编中的 `0xB07DDC`、`0xB0821C`、`0xB075E4` 和 `0xB08254`：

1. `0xB07DDC` 分配 `0xD48` 字节对象，并显式初始化 `+0xA50`、`+0xA58)、`+0xA60) 及多个较高偏移的内部区域；这段构造代码没有显式写入 descriptor `+0x88`。
2. 首次调用 `0xB0821C` 时，代码将 descriptor 的 `+0x8` 地址传给 `0xB075E4`，并把原始输入指针和长度传入。因而 `0xB075E4` 的 reader base 是 descriptor 内嵌区域，而不是 descriptor 本身。
3. `0xB075E4` 将输入 buffer、长度和结束地址保存到 reader 状态，检查输入头部标记 `SBJB`，再通过头部描述的偏移/宽度读取多个子区段。它属于格式化二进制容器的 reader/parser。
4. `0xB08254` 生成引用记录时，从 descriptor `+0x88` 读取基址，再加上 reader 解析得到的偏移，写入引用记录的 `+0x28`。这证实 `+0x88` 是后续 token/引用解析使用的一个独立数据区基址。
5. 本轮仍未找到对 descriptor `+0x88` 的首次写入。由于构造函数未显式初始化它，赋值应发生在构造后续解析阶段或由被调用的通用子区段解析函数间接完成；目前不能把 reader 原始输入指针直接等同于该数据区基址。

下一步应继续检查 `0xB075E4` 解析头部时调用的通用读取函数，以及 reader 后续阶段对 descriptor 字段的写回路径。两个目标 kind8 token 的最终字符串和完整 CDN URL path 仍未确认。


## Run33：直接确认 kind8 引用记录如何使用 descriptor +0x88

本轮重新核对 `0xB0821C`、`0xB075E4`、`0xB08254` 的连续指令，得到更精确的引用关系：

1. `0xB0821C` 检查 descriptor `+0xA50`。首次进入时置位该标志，并将 `descriptor+0x8` 作为 reader/context 参数传给 `0xB075E4`，随后返回；这确认首次解析只发生一次。
2. `0xB08254` 的参数为 descriptor（`x0`）和新建引用记录（`x1`）。它先在引用记录中写入类型标志 `0x20000001)，并把 descriptor 的注册编号写入高 6 位。
3. `0xB08254` 调用 `0xB07934` 从 descriptor 的解析记录中取出若干字段。该 helper 返回的 stack 字段中，`[sp+0x10]` 被符号扩展为 64 位偏移。
4. 最关键的两条指令是 `0xB082C0`–`0xB082C8)：从 `[descriptor+0x88]` 读取基址，将上一步的偏移加到基址上，并把结果写入引用记录 `+0x28)。因此，引用记录 `+0x28` 是指向 descriptor `+0x88` 数据区内部的指针，而不是直接保存 token 字符串或 global-metadata 文件偏移。
5. 同一函数还从 descriptor `+0x58` 取另一基址，分别加上另外两个解析偏移，写入引用记录 `+0x18` 和 `+0x20`。这说明一个引用记录同时保存多个不同数据区的定位结果。

本轮只确认了引用记录的地址计算方式，尚未确认 descriptor `+0x88` 的首次赋值函数、该数据区内容格式，以及两个目标 token 对应的最终字符串。不能据此构造 CDN URL。


## Run34：定位 +0x88 数据区的后续校验消费者

本轮从原始 `libil2cpp.so` 直接反汇编 `0xB1458C`（由 reader 解析流程调用），确认：

1. `0xB1458C` 接收 reader/context 指针。它读取 context `+0x80` 作为一段字节流的基址，读取 context `+0x88` 作为该字节流长度。
2. 由于 `0xB075E4` 的调用者把 `descriptor+0x8` 作为 context 传入，因此这里的 context `+0x80` 正好对应 descriptor `+0x88)，context `+0x88` 对应 descriptor `+0x90)。
3. `0xB1458C` 遍历这段数据流，循环调用 `0xB0BF58` 解码紧凑整数，并分别累计/写回多组计数（context `+0xC0)、`+0xC4)、`+0xC8`）。这说明 descriptor `+0x88` 指向的是供后续记录解析使用的编码数据区，而 descriptor `+0x90` 保存其长度。
4. 该函数只读取并验证数据区，不负责写入 `+0x80/+0x88)；因此它是消费者而非赋值者。此前对 `+0x88` 的结论应理解为“解析数据区基址”，而不是字符串本身或 global-metadata 文件偏移。
5. 当前仍未在 `0xB075E4` 本体中找到这两个字段的直接写入指令；需要继续追踪 reader 初始化之前的外层容器解析/分配过程，找出 descriptor `+0x88/+0x90` 的实际赋值者。

本轮没有恢复两个目标 token 的字符串值，也没有确认 CDN URL path。


## Run35：复核 SBJB 容器内部 stream 目录解析（直接反汇编）

本轮对 `0xB075E4` 从入口到返回重新核对，确认并细化了容器解析行为：

1. `0xB075E4` 的前三个参数分别用于 reader/context、原始输入 buffer 和长度。入口把 buffer、长度、结束指针写入 reader 的 `+0x00/+0x08/+0x10)。
2. 它先检查输入偏移 `0x3C) 处的四字节标记；随后解析 header 中的版本/标志及多个偏移字段，并将若干定位结果写入 reader 的 `+0x20/+0x28/+0x30/+0x38/+0x40)。
3. 在 `0xB07720) 后，函数读取 SBJB 主区段中的目录记录。每条记录含索引/长度/名称等字段；名称通过固定长度比较与多个内置 stream 名称匹配，匹配后把记录信息存入 reader 内不同的 stream descriptor 槽位。
4. 解析目录后调用 `0xB1458C` 验证若干 stream 的边界，并统计其中紧凑整数记录数量；随后调用 `0xB146B4` 做进一步格式/标志校验。
5. 重要边界：`0xB075E4` 本身没有直接写入 reader/context `+0x80/+0x88) 的指令。它解析的是 stream 目录并把匹配项放进多个 reader descriptor 槽位；因此，不能仅凭函数名或 `0xB1458C` 对 `+0x80/+0x88) 的读取，就认定 `+0x80) 一定是字符串 stream。必须先确认对应 stream 名称与槽位映射。

本轮尚未锁定 descriptor `+0x88/+0x90) 的写入者，也未确认目标 kind8 token 对应的具体 stream 名称/字符串内容。完整 CDN URL path 仍未确认。


## Run36：确认 SBJB 容器 stream 名称与 reader 槽位映射

本轮根据 `0xB075E4` 的逐条比较指令及 ELF 中对应常量，恢复了六个实际比较的 stream 名称。比较常量位于 `0x29292AF` 起始处，原始字节依次为标准元数据 stream 名称：

- `#~`
- `#Strings`
- `#US`
- `#GUID`
- `#Blob`
- `#Pdb`

函数对每条目录记录比较固定的 16 字节名称，并将匹配记录写入不同 reader 槽位。根据比较分支及其目标地址，槽位对应关系为：

| Stream 名称 | reader/context 槽位（相对 context） |
|---|---:|
| `#~` | `+0xA8` |
| `#Strings` | `+0x48` |
| `#US` | `+0x60` |
| `#GUID` | `+0x90` |
| `#Blob` | `+0x78` |
| `#Pdb` | `+0x20` |

每个槽位保存一个 0x18-byte stream descriptor（名称指针、数据区指针、长度/标志等字段）。因此 `0xB1458C` 读取 context `+0x80)（即 `#Blob` 槽位的 data pointer）和 context `+0x88)（即该 stream 的长度）这一点可以解释：kind8 的压缩数据读取路径实际落在元数据容器的 `#Blob` heap，而不是普通 `#Strings` heap。

这也解释了之前的字段偏移：reader/context 是 descriptor `+0x8)，所以 context `+0x78) 对应 descriptor `+0x80) 的 `#Blob` stream descriptor，context `+0x80) 对应 descriptor `+0x88) 的 blob data pointer，context `+0x88) 对应 descriptor `+0x90) 的 blob length。

当前新确认的是 stream 类型/槽位映射；尚未从实际容器中解出两个 token 对应的 blob 内容，也尚未把它们转换成最终 CDN URL 字符串。后续应以 `#Blob` heap 的实际数据及 kind8 引用偏移继续解析，不能把 blob heap offset 当作 UTF-8 字符串偏移而跳过 blob 项目的长度前缀。


## Run37：找到 descriptor +0x88/+0x90 的实际赋值指令（直接反汇编确认）

本轮重新逐条检查 `0xB075E4` 的 stream-directory 循环，发现并纠正此前“该函数没有写入 +0x88/+0x90”的判断。此前只检查了对 context 固定偏移的直接写入，遗漏了通过 stream-slot 指针间接写入的情况。

在 `0xB07724–0xB07874`：
1. `x19` 保存 reader/context 指针；`[x19+0x40]` 保存已定位的 SBJB 容器主区段基址。
2. 每条目录记录的名称指针在 `x27)，相对数据偏移在 `w22)，记录长度在 `[x21+4])。
3. `0xB07840–0xB07858` 对匹配的 stream slot 执行：
   - `[slot+0x00] = name pointer`
   - `[slot+0x08] = SBJB data base + directory offset`
   - `[slot+0x10] = directory record length/flags field`
4. 对 `#Blob` 名称的比较分支，slot 指针为 `context+0x78`。因此其 data pointer 写入 `context+0x80)，长度/记录字段写入 `context+0x88)。由于 reader/context 参数是 `descriptor+0x8)，换算为 descriptor 绝对偏移即：
   - `descriptor+0x88` = SBJB 主区段基址 + #Blob 目录偏移
   - `descriptor+0x90` = #Blob 目录记录的长度/字段
5. 这就是此前寻找的赋值点：并非由 `0xB1458C` 写入，而是由 `0xB075E4` 的 stream-directory 匹配循环经 slot 指针间接写入。该结论由具体的 `str x9,[x8,#8]` 和 `str w9,[x8,#0x10]` 指令及 #Blob 分支的 slot 地址共同支持。

这将下一步缩小为：从 SBJB 目录中取得 #Blob 的真实 offset/length，并按 #Blob heap 的条目编码解析目标引用。两个 token 的最终 URL 字符串仍未恢复。


## Run38：核对当前恢复的原始文件，确认 SBJB 容器输入尚未包含在分析包中

本轮直接检查当前工作目录中的全部已恢复文件，并核对原始字节：

1. 当前分析包实际包含 `dump.cs`、`global-metadata.dat`、`libil2cpp.so`、方法地址索引和此前导出的函数汇编；没有 APK 本体，也没有独立的 SBJB 容器文件。
2. `global-metadata.dat` 文件大小为 9,068,280 bytes，文件头为 `AF 1B B1 FA`，符合 Unity IL2CPP global metadata 的 magic；文件内未发现 `SBJB`、`#Blob` 或 `#Strings` 这些容器/stream 标记。因此它不是 `0xB075E4` 正在解析的 SBJB 输入容器，不能拿它冒充该容器来提取 #Blob heap。
3. 对当前恢复目录做原始字节搜索，也没有找到包含 `SBJB` 标记的文件。GitHub 仓库代码搜索 `SBJB` 未找到已提交的容器样本。
4. 由此，Run37 已经确认的是解析器如何把 SBJB 目录中的 `#Blob` 数据区地址/长度写入 descriptor；但当前证据包缺少被解析的那份实际容器数据，所以无法据此计算真实 #Blob offset/length，也无法解出两个 kind8 token 对应的 blob 项内容。
5. 本轮不对 `global-metadata.dat` 做错误的 #Blob heap 解析，不猜测目标字符串或 CDN URL。

下一步必须取得 APK 中实际传给 `0xB07DDC` 的 SBJB 输入文件，或从 APK 的 assets / StreamingAssets / 其他资源目录中定位该文件。拿到该样本后，才能按已确认的 SBJB 目录格式提取 #Blob 并继续解析两个目标引用。当前不需要重新上传 2GB APK；如果能从 APK 解包结果中单独取出包含 `SBJB` 的那个文件，上传该文件即可。


## Run39：在 APK 资源清单中找到待验证的 SBJB 候选文件

本轮检查了新的 GitHub Actions 产物 `original-client-resource-update-pipeline`，并从其中的 `packaged-resource-inventory.txt` 找到一条此前未纳入分析的资源记录：

- 路径：`assets/zlsioh.dat`
- APK 内记录大小：`56,524 bytes`

这使 `assets/zlsioh.dat` 成为当前最优先检查的 SBJB 容器候选文件，但目前只有资源清单记录，没有该文件的实际字节内容。因此尚不能确认它的文件头是否为 `SBJB`，也不能认定它就是传入 `0xB07DDC` 的输入。

本轮另外重新从 `libil2cpp.so` 反汇编核对 `0xB075E4` 的目录分支，确认六个 stream 名称及槽位对应关系：
- `#~` → context `+0xA8`
- `#Strings` → context `+0x48`
- `#US` → context `+0x60`
- `#GUID` → context `+0x90`
- `#Blob` → context `+0x78`
- `#Pdb` → context `+0x20`

其中 `#Blob` 分支将其数据指针写入 context `+0x80)，长度字段写入 context `+0x88)。在传入 context 为 `descriptor+0x8` 的情况下，对应 descriptor 字段分别为 `+0x88) 和 `+0x90)。

已检查的 `original-client-runtime-config-assets` 产物只包含 config bundle 和 config 文本，没有 `zlsioh.dat` 原始内容；`original-client-analysis` 产物也只包含 IL2CPP 元数据、dump 和索引文件，没有该资源。尝试下载完整 2GB 级 APK 分析 artifact 未成功，故没有声称已提取该文件。

下一步需要取得 `assets/zlsioh.dat` 的原始 56,524 bytes，先验证 SBJB magic，再读取其目录中的 `#Blob` heap，追踪两个 kind8 token。文件内容未取得前，目标 URL 字符串仍未知。


## Run40：成功提取 assets/zlsioh.dat，并验证它不是 SBJB parser 的直接输入

本轮修改并运行 GitHub Actions 工作流，从原始 APK release asset 中单独提取 `assets/zlsioh.dat`。提取任务成功完成（workflow run `49722422434`），产物 artifact `16964832861`，文件实际大小为 56,524 bytes。

对实际字节内容的检查结果：
1. 文件开头 4 bytes 为 `01 06 03 00)，不是 `SBJB`。
2. 文件偏移 `0x3C) 的 little-endian uint32 为 `0x12D8`。
3. `0xB075E4` 的汇编明确从输入 buffer 的 `+0x3C` 读取该偏移，定位到 `buffer+0x12D8`，并比较该处 4 bytes 与立即数 `0x424A4253`（little-endian ASCII `SBJB`）。
4. 在 `zlsioh.dat` 的 `0x12D8` 处实际字节为 `62 59 E1 95`，不匹配 `SBJB`。因此可以排除“zlsioh.dat 原样直接传入 `0xB075E4`”这一假设；尚不能排除它经过解密/解包后成为 parser 输入。
5. 文件偏移 `0x60` 存在 zlib stream（以 `78 DA` 开始）；直接解压该 stream 得到 12,160 bytes，解压结果中也未发现 `SBJB`、`#Blob`、`#Strings` 或标准 stream 名称。故不能把这段解压结果认作目标 SBJB 容器。
6. 文件中其他 header 字段/区段可能描述加密或其他编码数据，但本轮尚未确认其算法或与 `0xB07DDC` 的调用关系。

因此，Run39 的“候选文件”目前只代表资源清单中最值得检查的 .dat 文件；Run40 已证明它不是 SBJB parser 的直接输入。接下来应沿 `0xB07DDC` 的真实调用者向上追踪，确认 parser 输入 buffer 在调用前经历了哪些解密、解压或转换，并验证是否由 `zlsioh.dat` 生成。两个 CDN 动态字段仍未还原，不能据此改写服务端 URL。


## Run41：反向追踪 SBJB parser 创建函数的直接调用者

本轮对 arm64 `.text` 指令做了静态 BL immediate 目标扫描，并用反汇编复核：

1. 对目标 `0xB07DDC` 的直接 BL 引用只找到 `0xB07DA0`。该位置位于小型包装函数 `0xB07D90` 内，包装函数先调用 `0xB07DDC`，再对返回对象执行后续处理。
2. 对包装函数入口 `0xB07D90` 的直接 BL 引用只找到 `0xA6933C`。
3. `0xA6933C` 调用前明确设置 `x0=x20`、`x1=x19)、`w2=1)，然后调用 `0xB07D90`。因此真正需要继续向上追的是 `0xA6933C` 所在的运行时解析流程，而不是假设文件名 `zlsioh.dat` 就是它的输入。
4. 对 `0xB0821C` 的直接 BL 引用只发现 `0xB07F64`，与 descriptor 构造函数内部传入的原始 buffer/长度一致。
5. 目前静态调用链只说明 descriptor 构造/解析函数被一个更高层的运行时解析流程使用；没有证据证明 `zlsioh.dat` 会进入这条链。Run40 已证明该文件原样不满足 SBJB magic 检查。

下一步应从 `0xA6933C` 所在函数的上游对象/缓冲区来源继续追踪，并识别在调用 `0xB07D90` 前的输入构造步骤。除非能在该路径中找到 `zlsioh.dat` 的读取/解码引用，否则不把该文件与 SBJB parser 绑定。两个 CDN path 字段仍未恢复。


## Run42：纠正 SBJB parser 的调用场景，并完成 config.bundle 的实际解包检查

本轮从 `dump.cs` 中找到 `HybridCLR.RuntimeApi` 的正式方法声明，并与原始机器码调用约定逐项比对：

1. `dump.cs` 明确声明：
   - `HybridCLR.RuntimeApi.LoadMetadataForAOTAssembly(byte[] dllBytes, HomologousImageMode mode)`
   - 原生重载：`LoadMetadataForAOTAssembly(byte* dllBytes, int dllSize, int mode)`
2. 原生代码 `0xA69334–0xA6933C` 将外层函数的 `x0/x1` 参数原样传递给 `0xB07D90)，并设置 `w2=1)。这与原生重载的 (dllBytes, dllSize, mode) 参数形态一致。
3. `0xB07D90` 再调用 `0xB07DDC` 创建/解析 descriptor。因此，`0xB07DDC`、`0xB075E4`、`#Blob` stream 这一整条解析链至少明确服务于 HybridCLR AOT metadata assembly 的解析流程。此前把这条链直接当作 CDN URL 字段的来源，证据不足；Run31–41 中关于它们与 CDN 字段的直接关联应视为未证实，不能用来推导 CDN URL。
4. 这并不否定 `#Blob` heap 是该 AOT metadata parser 的输入组成部分；但要证明两个 kind8 token 属于哪个实际 AOT metadata assembly，仍需找到 `LoadMetadataForAOTAssembly` 的真实输入来源和加载文件。
5. 同时，本轮成功按 UnityFS 格式解包了原 APK 的 `assets/config.bundle`：
   - UnityFS 版本 8，Unity 2020.3.40f1；
   - block-info 位于文件尾，289 个 LZ4 压缩块；
   - 解压后的 CAB serialized payload 为 37,874,400 bytes；
   - 在 payload 偏移 `0xAE0` 找到 SQLite 数据库，提取后包含 527 张配置表。
6. SQLite 配置库包含游戏业务表（例如 `conf_Surver`、`conf_ServerGroup`），但当前检查的 `conf_Surver.url` 是问卷 URL，不是 CDN 更新配置。实际更新 CDN 仍由 `assets/config.txt` 中的 `CDN_LIST` 提供；远程清单 URL 拼接的两个动态字段仍未解出。

下一步应回到真正的资源更新路径：查明 `DownloadRemoteFileList` 中两个 kind8 静态字段的运行时初始化来源，并且在确认它们所属的 AOT metadata image 后再解释其内容。不要继续把所有 HybridCLR parser 内部结构自动等同于 CDN 协议字段。


## Run43：确认 CDN 候选列表的运行时字段归属，并区分两种配置来源

本轮复核了原生实现与 dump.cs 字段声明，得到以下可复核结论：

1. `GOEGame.PlatformSDK.GetCDNPath()`（RVA `0x1257094`）最终从 `PlatformSDK` 单例对象的实例字段偏移 `0x150` 读取字符串并返回；dump.cs 将该字段明确声明为 `public string CDNList`。
2. `UpdateManager.DownloadRemoteFileList()`（RVA `0xEBE704`）调用该 getter，随后将返回字符串按逗号拆分，作为候选 CDN 地址集合，再逐个尝试远程清单请求。因此，这个字段是“CDN 候选列表”的直接运行时来源，不是清单路径的两个后缀字段。
3. `GameConfig.CDN_URL` 是另一处静态配置字段（dump.cs offset `0x88`）；原 APK 的 `assets/config.txt` 中确实包含 `CDN_LIST`。目前只能确认两套配置字段并存，不能据此断言 `PlatformSDK.CDNList` 一定直接复制自 `GameConfig.CDN_URL`；两者赋值/回退关系仍需继续追踪。
4. 远程清单 URL 的两个动态路径段仍来自不同对象链，和上面的 `CDNList` 字段是不同数据。当前没有可靠证据恢复它们的具体字符串，因此不写入猜测值。
5. 这次分析把后续追踪重点缩小为：找到 `PlatformSDK.CDNList` 的所有写入点，以及这两个路径段所对应的对象字段在哪些初始化/SDK配置回调中赋值。应优先检查 `PlatformSDK` 的 SDK 初始化/回调流程及 `GameConfig.ParseConfig` 的赋值链，而不是继续追 HybridCLR SBJB parser。


## Run44：确认 PlatformSDK.CDNList 的真实赋值点

本轮对照 dump.cs 方法 RVA 与 libil2cpp.so 原生指令，找到直接写入点：

1. `dump.cs` 将 `PlatformSDK.CDNList` 声明为实例字段，偏移 `0x150`；`Main.OnSDKCDNResult(bool result, string domainlist)` 的 RVA 为 `0x10CC57C`。
2. 在 `Main.OnSDKCDNResult` 原生代码中，`w21` 保存 bool result，`x19` 保存 domainlist 字符串。指令 `0x10CC680` 检查 result；只有 result 为 true 才进入成功分支。
3. 成功分支在 `0x10CC690` 取得 `PlatformSDK` 单例对象，`0x10CC698` 执行 `str x19, [x0, #0x150]`。这与字段偏移完全吻合，直接证明 SDK 回调的 domainlist 被写入 `PlatformSDK.CDNList`。
4. 因此 `GetCDNPath()` 后续读取的候选 CDN 列表，来自 SDK 成功回调参数，而不是已证实直接读取 `GameConfig.CDN_URL`。若 SDK 回调失败，该分支不会更新该字段；失败时字段是否保留旧值或为空，取决于更早初始化状态，尚未确认。
5. `Main.SendGetUpdateCDNPath()` RVA `0x10CC418` 与回调处理位于同一主流程附近；下一步需要继续核实它发起的 SDK 请求、Android bridge 的实际方法，以及 SDK 返回 JSON 中 `CDNList/domainList` 的上游生成来源。还要继续追两个清单路径段的对象字段初始化。


## Run45：补全 SDK 请求发起与回调返回链

本轮结合 `dump.cs` 方法名与原生 AArch64 调用点，确认了从游戏更新流程到平台 SDK 的请求路径：

1. `Main.SendGetUpdateCDNPath()`（RVA `0x10CC418`）在 `0x10CC528` 调用 `GameSDK.GetUpdateCDNPath()`（RVA `0x1891B74`），该调用不传入 CDN URL 或路径参数。
2. `GameSDK.GetUpdateCDNPath()` 通过平台 SDK 实例的虚方法分发进入具体平台实现；本 APK 的 Android 实现为 `LTSDK.GetUpdateCDNPath()`（RVA `0xDEAB10`），它再转入 `LTSDK.LT_GetUpdateCDNPath()`（RVA `0xDEAB68`）的静态平台桥接逻辑。
3. 因此，游戏本体在此处发起的是一个“向 LT 平台 SDK 请求更新 CDN 列表”的动作；本次反汇编没有发现游戏本体在该方法中直接拼接或请求一个 HTTP CDN 接口。具体网络请求由平台 SDK/桥接实现负责，当前 APK 的这段 Unity IL2CPP 代码尚未暴露服务端 URL。
4. 返回侧：`GameSDKListener.OnSDKGetUpdateCDNPathFinish(string json)`（RVA `0x18A1300`）负责解析平台 SDK 返回的 JSON；此前已确认其读取外层 `Result`、`CDNList` 等字段，并从内层对象提取 `domainList`。
5. `OnSDKGetUpdateCDNPathFinish2(bool result, string domainList)`（RVA `0x1891BE0`）把解析后的 bool 和 domainList 交给注册回调；`Main.OnSDKCDNResult`（RVA `0x10CC57C`）在 result 为 true 时，将 domainList 写入 `PlatformSDK.CDNList`（字段偏移 `0x150`）。
6. 这意味着 CDN 列表的实际提供者是平台 SDK 返回值。若要找其上游网络 URL，需要继续分析 APK 内 Android Java SDK/DEX 或 SDK 自带 native 库，而不能只在 Unity 的 `libil2cpp.so` 中寻找一个并不存在于该调用路径的 HTTP URL。
7. 当前还未获得 Android SDK 内部请求 URL、响应原始样例或服务端接口参数；也未解出清单 URL 的两个动态路径段。不得将官方版本接口 `getVersion` 与 SDK 的 CDN 列表请求混为一谈。


## Run46：恢复已有 APK 深度分析产物，确认 Android SDK 静态检查范围

本轮没有重新下载 2GB 原始压缩包，而是从既有 GitHub Actions 成功运行中恢复了小型分析 artifact：
- workflow run：`49623455366`（Analyze APK Deeply，success）
- artifact：`16919053596`（`apk-deep-analysis.zip`，约 269 KB）
- 原始 APK 包名仍为 `com.pwrd.zxback.laohu`，版本 `0.1.40`，versionCode `3`。

从 artifact 的 APK 文件清单确认：
1. APK 含有 `classes.dex` 至 `classes13.dex`，共 13 个 DEX 文件；其中 `classes3.dex`、`classes11.dex` 体积较大，后续应优先检查。
2. APK 含有 `assets/ltgame.cfg`。这是后续检查 LT 平台 SDK 配置的优先文件，但当前 artifact 只记录路径/清单，没有保存该文件原始字节，故尚未读取其内容。
3. APK 含有多组原生 SDK/网络库，包括 `libclient.so`、`libprimekit.so`、`libprimekitjni.so`、`libtapsdkcore.so`、`libtcpcore-master.so`、`libtcpdownloadproxy.so` 和 `libtcpthirdparties-master.so`。目前仅确认文件存在，不能据名称断言它们负责 CDN 请求。
4. 自动字符串扫描中出现候选主机 `sysdk.cl2009.com`、`fs.cl2009.com`、`sylogs.cl2009.com`，以及 `cdn-content.longtugame.cn`、`cdn1-20000052.longtugame.cn`、`cdn2-20000052.longtugame.cn`。这些是 APK 中发现的候选字符串，尚未证明由 `LTSDK.GetUpdateCDNPath` 使用，也不能当作已确认的 CDN 列表接口。
5. 自动扫描文本出现 `GET UPDATE CDN PATH` 字样，但当前 artifact 未提供 DEX 的 smali/反编译源码，也没有方法调用上下文，因此该字符串不能单独证明具体请求 URL、HTTP 方法或参数。

本轮结论：已经确认下一阶段可用的静态检查对象和优先级：先解出 `assets/ltgame.cfg`，再从 13 个 DEX 中定位 LT SDK 的 Java 类/桥接方法，最后检查相关 JNI 库。现有 artifact 不包含 DEX 原始文件或 smali，因此尚未获得真实请求地址、请求方法、参数或原始响应样例。不得把候选域名直接配置到自有服务端。


## Run47：复核最新运行时配置提取产物

本轮从成功运行的 `Extract Original Client Runtime Config Assets` 工作流（run `49722422434`）恢复 artifact `16964832861`（约 9.1 MB），并实际检查压缩包内容。

确认包含：
- `assets/config.txt`（342 bytes）
- `assets/config.txt-e`（332 bytes）
- `assets/config.bundle`（7,116,099 bytes）及 `.bak`（5,078,236 bytes）
- `assets/Android_laohu_v4.7.31_1314.config`（640 bytes）
- `assets/zlsioh.dat`（56,524 bytes）

其中 `config.txt` 明确包含：
- `SERVER_LIST_HOST = https://lb.zxgl.net/game/`
- `VERSION_CODE = 0.1.251`
- `CDN_LIST = https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ`
- `SERVICE_ID = 4001`
- `CHANNEL = intl`
- `PlatformPath = android`

`Android_laohu_v4.7.31_1314.config` 内容为 640 字节的非明文编码数据；本轮没有识别其加密/编码算法，不能将其内容解释为接口参数。

边界说明：该 artifact 是运行时配置资源提取包，不包含 APK 的 DEX 原始文件，也不包含上一轮报告提到的 `assets/ltgame.cfg` 原始字节。因此它可以确认静态配置值，但不能解出 `LT_GetUpdateCDNPath` 的 Java 实现或实际网络请求。下一步仍需取得 APK 原始文件或一个包含 DEX/smali 的分析 artifact，优先分析 `classes3.dex`、`classes11.dex` 和 `assets/ltgame.cfg`。


## Run48：恢复完整 CDN/IL2CPP 追踪产物并确认 Android 原生桥接边界

本轮恢复并检查了既有 workflow artifact `client-cdn-provider-trace`（artifact `16945278392`，约 28.6 MB）。它包含此前缺失的分析输入：
- `analysis-inputs/dump.cs`（约 21.3 MB）
- `analysis-inputs/global-metadata.dat`（约 9.1 MB）
- `analysis-inputs/libil2cpp.so`（约 55.2 MB）
- `cdn-method-asm/` 下的 CDN 相关函数反汇编，包括 `LTSDKImpl_Android_GetUpdateCDNPath.asm`、`LTSDKNative_Android_LT_GetUpdateCDNPath.asm`、`GameSDKListener_OnSDKGetUpdateCDNPathFinish.asm`、`Main_OnSDKCDNResult.asm`、`UpdateManager_DownloadRemoteFileList.asm` 等。

### 新确认的 Android SDK 调用边界

`dump.cs` 将调用链明确为：
1. `LTSDKImpl.GetUpdateCDNPath()`（RVA `0xDE4C18`）是抽象 SDK 基类接口。
2. Android 实现 `LTSDKImpl_Android.GetUpdateCDNPath()`（RVA `0xDEAB10`）转入 Android 原生入口。
3. `LTSDKNative_Android.LT_GetUpdateCDNPath()`（RVA `0xDEAB68`）是原生桥接方法。
4. 该 native 方法最终跳转到 JNI/native 实现区域；当前 artifact 没有 Java/Kotlin DEX、SDK jar/aar 或其 Java 侧实现，因此在现有静态材料中看不到真正发出 HTTP 请求的 URL、HTTP 方法、请求参数或签名算法。

这比单纯的域名字符串扫描更明确：**请求实现位于 Android 原生 SDK 桥接侧，不能仅凭 Unity IL2CPP 反汇编恢复出具体接口地址。**

### 额外确认的配置字段

`GameConfig` 的静态字段布局已由 `dump.cs` 确认：`CDN_LIST` 位于静态字段偏移 `0x58`，`CDN_URL` 位于 `0x88`；`PlatformSDK.CDNList` 则是实例字段偏移 `0x150`。它们是不同配置存储位置，不应混为同一个字段。

### 对产物完整性的复核

另一份 `apk-deep-analysis` artifact（`16920556071`）与 Run46 的产物相比，仅报告文本大小不同，仍然没有原始 DEX 或 smali；因此不能用它来还原 Java SDK。Run48 的 provider-trace artifact 含 IL2CPP 输入和函数反汇编，但同样不含 DEX/Java SDK 包。

### 当前结论与下一步

已确认 Unity/IL2CPP 侧调用确实交给 Android 原生 SDK 的 `LT_GetUpdateCDNPath`；具体 HTTP 请求在原生 SDK 的 Java/JNI/so 侧。下一步应检查原 APK 的 `libclient.so`、`libprimekit.so`、`libprimekitjni.so` 等 SDK 原生库及其 JNI 注册/字符串引用，或取得对应 SDK 的 Java/Kotlin DEX/jar/aar。尚未确认的 URL 不作猜测，也不修改服务端路由。


## Run49：精确定位 Unity 到 Java 的静态调用

本轮直接复核 Run48 artifact 中的 ARM64 反汇编和 `dump.cs`，对上一节“Java/JNI 或 so 侧”的表述作进一步收窄：

- `LTSDKNative_Android` 明确持有静态字段 `s_JavaClass : AndroidJavaClass`（dump.cs TypeDefIndex 9858）。
- 其静态构造函数 RVA `0xDF8848` 创建并保存该 AndroidJavaClass 实例。
- `LTSDKNative_Android.LT_GetUpdateCDNPath()` RVA `0xDEAB68` 的尾部无条件分支目标是 RVA `0x2520584`。
- `dump.cs` 将 RVA `0x2520584` 明确标记为 `UnityEngine.AndroidJavaObject.CallStatic(string methodName, object[] args)`。

因此，当前可确认的真实边界不是“Unity 直接调用一个独立 native C++ HTTP 函数”，而是：**Unity C# 通过缓存的 AndroidJavaClass 对象，调用 Java 类上的静态方法**。真正请求实现应优先从该 AndroidJavaClass 对应的 Java 类及其静态方法追踪；其类名和方法名的字符串参数仍需从 IL2CPP 字符串/GOT 映射或 APK 的 DEX 中恢复，当前还未可靠读出。

这也修正了 Run48 的措辞：JNI 是 Unity AndroidJavaClass/CallStatic 的运行桥接机制，不等于已证明 HTTP 请求代码位于 `libclient.so` / `libprimekitjni.so`。本轮没有获得这些 APK SDK so 文件或 DEX，因此不对它们的内部实现作结论。

### 下一步

优先恢复 `LTSDKNative_Android` 静态构造函数中传给 `AndroidJavaClass(string className)` 的类名字符串，以及 `LT_GetUpdateCDNPath` 传给 `CallStatic` 的方法名字符串；拿到类名后，再从 APK DEX 中定位该 Java 类的实现和网络请求。接口 URL、参数、签名仍未确认。


## Run50：检查 AndroidJavaClass 初始化函数

本轮重新对照 `LTSDKNative_Android` 的静态构造函数反汇编（RVA `0xDF8848`）与 `dump.cs`：

- 构造函数先从 GOT 取出一个静态字符串对象，再调用 RVA `0x25164F4`。
- `dump.cs` 将 `0x25164F4` 明确标记为 `UnityEngine.AndroidJavaClass..ctor(string className)`。
- 随后把构造出的对象写入 `LTSDKNative_Android.s_JavaClass` 静态字段。
- `LT_GetUpdateCDNPath` 尾部调用 RVA `0x2520584`，而 `dump.cs` 将其标记为 `UnityEngine.AndroidJavaObject.CallStatic(string methodName, object[] args)`。

因此，初始化参数确实是 Java 类名字符串，而调用参数确实是 Java 静态方法名字符串。当前已从 metadata 的字符串池中找到候选类名 `com.longtugame.rjsdk.BaseSDK`，但尚未将它与构造函数所取的特定字符串 literal index 完成一一映射，所以暂列为候选，不能作为已确认类名。类似地，C# 包装方法名 `LT_GetUpdateCDNPath` 也不能直接等同于传入 Java `CallStatic` 的方法名。

本轮没有 DEX/Java 源码，故尚不能确认 Java 静态方法名、类实现和 HTTP 请求。下一步需解开该构造函数使用的 metadata string literal index（对应 GOT/relocation 指针表），并把 `CallStatic` 的 methodName literal 独立解析出来；之后再从 APK DEX 找到实际 Java 类。没有证据前不改写接口 URL。


## Run51：静态构造函数参数指针复核（尚未解出类名）

本轮用 LLVM ARM64 反汇编重新检查了 `LTSDKNative_Android..cctor`（RVA `0xDF8848`）。确认指令序列：
- 从 GOT slot `0x3295068` 取出指针；该 slot 的 `R_AARCH64_RELATIVE` relocation 指向 `0x33946D8`。
- 随后从该指针指向的位置取第一个 64 位值，作为参数传给 RVA `0x25164F4`（`AndroidJavaClass..ctor(string className)`）。
- 构造完成后写入 `LTSDKNative_Android.s_JavaClass`。

同时，`LT_GetUpdateCDNPath` 使用 GOT slot `0x327E630`，其 relocation 指向 `0x3389598`；该位置的首个 32 位值为 tagged token `0xA0006D61`。这表明方法名参数也需要按 IL2CPP metadata literal/token 规则继续解码，不能把 C# 包装函数名直接当成 Java 方法名。

**重要限制：** `0x33946D8` 当前呈现为一组指针项，而其首项指向的地址在 ELF 文件映射中落在代码区；本轮尚未证明该项如何转换为托管字符串对象，也未能从中恢复出类名。因此上一轮提到的 `com.longtugame.rjsdk.BaseSDK` 仍然只是 metadata 字符串池候选，不是已确认的构造参数。方法名同样未解出。

下一步应把上述 tagged token 与 metadata literal 表、运行时字符串对象注册表对应起来；在完成映射前不推断 Java 类名/方法名，也不声称已找到 HTTP 接口。


## Run52：成功解出 Java 类名与静态方法名（直接地址映射）

本轮使用 Run48 artifact 中的 `libil2cpp.so`、`metadata-stringliteral.json` 和 ELF relocation 表，完成了前两轮尚未闭合的字符串映射：

### Java 类名

`LTSDKNative_Android..cctor`（RVA `0xDF8848`）从 GOT slot `0x3295068` 取字符串对象指针。ELF relocation 明确记录：
- relocation slot：`0x3295068`
- relocation type：`R_AARCH64_RELATIVE`
- addend / target：`0x33946D8`

`metadata-stringliteral.json` 中地址 `0x33946D8` 对应的字符串精确为：
- `com.longtugame.rjsdk.BaseSDK`

因此该 Java 类名已由“候选”提升为**已确认**。

### Java 静态方法名

`LTSDKNative_Android.LT_GetUpdateCDNPath`（RVA `0xDEAB68`）从 GOT slot `0x327E630` 取方法名字符串对象指针。ELF relocation 明确记录：
- relocation slot：`0x327E630`
- relocation type：`R_AARCH64_RELATIVE`
- addend / target：`0x3389598`

`metadata-stringliteral.json` 中地址 `0x3389598` 对应字符串精确为：
- `LT_GetUpdateCDNPath`

因此传入 `AndroidJavaObject.CallStatic(methodName, args)` 的 Java 静态方法名也已**确认**。

### 已闭合的调用

Unity C# 侧实际调用可明确写为：

`com.longtugame.rjsdk.BaseSDK.LT_GetUpdateCDNPath()`

这确认了 Java 桥接目标，但尚未确认该 Java 方法内部的 HTTP URL、HTTP method、请求参数或签名逻辑。下一步应在 APK DEX 中查找类 `com.longtugame.rjsdk.BaseSDK` 及静态方法 `LT_GetUpdateCDNPath`，或检查 SDK AAR/JAR / 对应 Java 源码。当前 artifact 不含 DEX，因此不虚构网络请求细节。


## Run53：新增 DEX / LTGame 配置提取流程

当前已确认 Java 桥接调用为 `com.longtugame.rjsdk.BaseSDK.LT_GetUpdateCDNPath()`，但现有 artifacts 没有 APK DEX。为取得下一段证据，本轮修改了 `.github/workflows/analyze-apk.yml`：

- APK 解包从仅解资源模式改为完整 smali 解码（移除 apktool 的 `-s` 参数）。
- 新增提取所有 `classes*.dex` 的步骤。
- 新增提取 `assets/ltgame.cfg` 与 `assets/config.txt` 的步骤。
- 新增收集 `com/longtugame/rjsdk/` 相关 smali，以及包含 `LT_GetUpdateCDNPath` 的 smali 文件。
- 新增 DEX/配置/smali 文件清单，随 artifact 一并上传。

修改已提交：`2c8c4396d1132d448b1f45edde5d8d32d2be56ba`。
GitHub Actions 已自动触发新的 `Analyze APK Deeply` 运行：run `49732755403`，本次记录时状态为 `queued`，尚未完成。必须等运行成功并检查 artifact 后，才能确认是否提取到目标类和配置内容。

本轮没有修改游戏服务端，也没有推断 CDN API URL。下一步检查 run `49732755403` 的执行结果及 artifact；如果 smali 中存在目标 Java 类，直接追踪其静态方法实现。


## Run57：官方版本响应与 Android SDK Java stub 复核（2026-12-16）

Run `49736672847` completed successfully; artifact `16969883335` (`apk-deep-analysis`, 11,405,497 bytes) was downloaded and inspected.

### Official version endpoint

The request `https://lb.zxgl.net/game/getVersion?serviceId=4001&version=0.1.251` returned HTTP 200 and JSON:

```json
{
  "ret": 0,
  "ts": false,
  "updateUrl": "https://4007151206.cdn.123clouddisk.com/4007151206/ZZ",
  "version": "0.1.270"
}
```

This is direct evidence that the official version endpoint currently returns the `.com` update root and resource version `0.1.270` for the queried embedded version `0.1.251`. It is distinct from the APK's static `CDN_LIST` value, which uses the `.cn` host.

### Manifest probes

The workflow tested `filelist.txt`, `insidelist.txt`, and `update.txt` at the root of both the `.com` and `.cn` bases (six requests). All six returned HTTP 403 with JSON body `{"code":1023,"message":"文件不存在"}`. This is evidence that these exact root-level paths were not served by those requests; it does not prove that the CDN is globally inaccessible or that the files do not exist under a different client-constructed subpath.

### DEX/smali finding: Java bridge method is a stub

The Run57 artifact contains all 13 DEX files and extracted smali for `com.longtugame.rjsdk.BaseSDK`. The exact method:

```smali
.method public static LT_GetUpdateCDNPath()V
    .locals 2
    const-string v0, "BaseSDK"
    const-string v1, "LT_GetUpdateCDNPath"
    invoke-static {v0, v1}, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
    return-void
.end method
```

It only writes a debug log and returns. It does not invoke `LTBaseSDK`, perform HTTP, or call a callback. `LTBaseSDK.smali` also contains no CDN/update-path implementation references. In the extracted DEX set, the `GetUpdateCDNPath` / `OnSDKGetUpdateCDNPathFinish` strings are confined to the expected SDK bridge/constants in `classes3.dex`; no second implementation was found by this string scan. Therefore the earlier hypothesis that this Java method performs the CDN-list request is disproven for this APK build. The IL2CPP-to-Java bridge target is real, but its Java implementation is inert.

The `ltgame.cfg` still contains `cdnDomains=http://cdn1-20000052.longtugame.cn,http://cdn2-20000052.longtugame.cn`; these remain configuration candidates only. No evidence ties them to an active request in this APK.

### Next steps and limits

1. Trace the IL2CPP `GameSDKListener` callback registration and all call sites to determine whether any other provider can populate `PlatformSDK.CDNList`.
2. Resolve the two dynamic string fields in `DownloadRemoteFileList` and the exact root/subpath construction before probing more manifest URLs.
3. Inspect the remaining native SDK libraries / runtime behavior only if the static call graph identifies an active path; do not assume a library is responsible based on its name.

No server routes or resource paths were changed. The official update root is confirmed, but manifest paths and the active CDN-list producer remain unresolved.

## Run 49711431684：恢复安装包内置资源清单样本（2026-12-16）

Artifact `original-client-resource-update-pipeline` (ID `16960496508`, 1,112,710 bytes) was downloaded and inspected. This artifact includes the packaged `filelist.txt`, `insidelist.txt`, `update.txt`, and resource-index snapshots extracted from the original APK.

### Packaged manifest samples

- `packaged-filelist.txt`: 2,293 records; every record has four pipe-separated fields.
- `packaged-insidelist.txt`: 2,294 records; every record has four pipe-separated fields.
- `packaged-update.txt`: begins with `#version 0.1.251`, followed by resource records; the resource records have the same four-field pipe-separated shape.
- The packaged update description contains entries such as `config.bundle` and `bundlemap.map.txt`, each with an MD5-looking field, a byte-size field, and a final numeric field. This corroborates the four-column local manifest shape; it does not alone prove that remote responses are byte-for-byte identical or establish every column's semantic enum.

### Resource-index snapshot comparison

Four embedded `resource_indexes_*` snapshots were compared. The two `original_indexes` snapshots are byte-identical (1,890 records; SHA-256 `a6bad63417c224afabc92b401e68b982e243accd873b4104d8b47a53f5852dce`). Comparing the later `apply` snapshot with its `original_indexes` counterpart shows only two changed records: `config.bundle` (MD5 and size) and `bundlemap.map.txt` (MD5). This is useful evidence that the packaged index tracks resource-content changes, but it is not evidence of a remote CDN path.

### Limits and next use

These files are local APK-bundled samples, not successful HTTP responses from the official CDN. They should be used to validate the IL2CPP `ParseFileList` / `ParseRemoteFileList` field mapping and version handling, not to invent the remote URL. The six root-level CDN manifest probes from Run57 still returned the CDN JSON 403 response indicating the exact requested file path was not found.

The next trace should focus on the exact parser field assignment and the two unresolved dynamic URL-builder object fields, while checking whether `PlatformSDK.CDNList` is populated anywhere other than the inert Java bridge method. No server route or resource URL template was changed.

## Run48 IL2CPP field-owner correction (2026-12-16)

A focused re-read of the preserved dump.cs and disassembly resolves an important ownership detail:

- PlatformSDK is GOEGame.PlatformSDK : Singleton<PlatformSDK> (TypeDefIndex 10696).
- PlatformSDK.CDNList is an instance field at object offset 0x150, not a static GameConfig field.
- PlatformSDK.GetCDNPath() is at RVA 0x1257094. Its disassembly obtains the singleton instance, reads the string pointer at instance + 0x150, and returns it. This confirms the getter is only a field accessor; it does not construct a CDN URL or make a request.
- Main.SendGetUpdateCDNPath() (RVA 0x10CC418) and Main.OnSDKCDNResult(bool,string) (RVA 0x10CC57C) are separate methods. GameSDKListener also exposes both JSON and (bool,string) callback variants. The Java BaseSDK.LT_GetUpdateCDNPath() remains a stub in the inspected APK, so the managed callback chain alone does not prove a runtime CDN value is delivered.
- GameConfig.CDN_LIST and GameConfig.CDN_URL remain separate static config fields (offsets 0x58 and 0x88); do not conflate either with the PlatformSDK.CDNList instance field.

Next proof required: locate all writes to PlatformSDK instance offset 0x150, identify the setter/JSON decode path and its caller, and establish whether this field is populated in the target build despite the Java bridge stub. Until then, no CDN domain list or URL template is considered confirmed.

## Run58：确认 PlatformSDK.CDNList 的直接写入点（2026-12-16）

复核 Run48 保留的原始 dump.cs 与 libil2cpp.so 后，已找到此前缺失的直接写入指令：

- Main.OnSDKCDNResult(bool result, string domainlist)，RVA 0x10CC57C。
- 当参数 result 为 true 时，函数取得 PlatformSDK 单例；若实例非空，在 RVA 0x10CC698 执行 str x19, [x0, #0x150]。
- 函数入口把第二个参数 domainlist 保存到 x19，所以这条写指令将回调传入的 domainlist 写入 PlatformSDK.CDNList（实例偏移 0x150）。
- 因此，PlatformSDK.CDNList 的直接写入者已确认是 Main.OnSDKCDNResult，不是 GameConfig.CDN_LIST 的配置解析器，也不是 GetCDNPath() getter。

调用侧也已确认：Main.SendGetUpdateCDNPath()（RVA 0x10CC418）调用 GameSDK.GetUpdateCDNPath()（RVA 0x1891B74）。GameSDKListener.OnSDKGetUpdateCDNPathFinish2(bool,string) 的方法 RVA 为 0x1891BE0，属于 SDK CDN 回调路径。还需要继续闭合 listener 到 SDKEvents.OnSDKCDNResult / Main handler 的事件订阅和分发关系，并确认回调是否能在目标 APK 的实际运行环境触发。

**关键限制仍然存在：** Java com.longtugame.rjsdk.BaseSDK.LT_GetUpdateCDNPath() 在当前 APK DEX 中仍是只打印日志后返回的空实现。因此，静态 IL2CPP 中存在“请求—回调—写入”代码链，不等于 Android 运行时一定会产生成功回调。不能把这条静态链误写成已验证的实际 CDN 请求，也不能据此推断 domainList 的具体内容或 HTTP 接口。

本轮仅确认字段写入者和参数来源，没有更改服务器路由、资源路径或客户端配置。下一步追踪 SDKEvents.OnSDKCDNResult 的注册/触发点，并检查 Android 运行时是否有另一条 SDK 实现提供回调。


## Run58 补充：启动版本请求与资源更新流程（2026-12-16）

根据本轮恢复的 IL2CPP 方法索引、ARM64 反汇编和原生字符串池，用户提出的“启动 App 后请求服务器取得资源信息，再下载资源”与客户端代码结构一致。当前可确认的流程骨架如下：

1. **读取远程版本信息。** Main.LoadRemoteVersion(bool reSend) 位于 RVA 0x10CBC64。该方法调用 GameConfig.GetVersionUrl()（RVA 0xF4B220）生成版本查询地址，并将 URL 与回调参数交给后续网络请求路径。
2. **解析版本响应。** Main.OnLoadVersionCallback(string version) 位于 RVA 0x10CBE98。它调用 GameConfig.ParseVersionConfig(string jsonStr)（RVA 0xF4ABD8）解析响应；解析成功后继续后续启动/更新处理。GameConfig.GetVersionUrl 使用的字符串模板为 `{0}getVersion?serviceId={1}&version={2}`。
3. **取得更新 CDN / 资源地址。** 代码中另有 Main.SendGetUpdateCDNPath()（RVA 0x10CC418）和 Main.OnSDKCDNResult(bool,string)（RVA 0x10CC57C）。成功回调会把 domainlist 写入 PlatformSDK.CDNList；这是与版本查询分开的 SDK CDN 地址获取路径。但目标 APK 中 Java BaseSDK.LT_GetUpdateCDNPath() 是空 stub，因此这条路径的运行时触发情况仍未证实。
4. **下载并解析资源清单。** UpdateManager 包含 CheckUpdate()（RVA 0xEBE204）、DownloadRemoteFileList(object)（RVA 0xEBE704）、DownloadUpdateFileList()（RVA 0xEBA138）、ParseRemoteFileList(string,ref Dictionary...)（RVA 0xEBF5D4）和 ParseFileList(...)（RVA 0xEC124C）。这确认存在独立的资源清单检查、下载和解析阶段。
5. **下载具体资源。** UpdateManager.OnDownloadStart()（RVA 0xEBA9DC）以及 MtWebClient 下载实现负责后续文件下载；此前已确认下载支持 HTTP Range 续传，并在完成后检查 MD5 和文件长度。

### 额外的资源 URL 线索

原生字符串池中直接存在以下完整或部分路径（均以 APK 字符串池内容为证，不代表本轮已成功请求）：

- `https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ/version.json`
- `https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ/recommend.json`
- `https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ/servers-`
- 根目录 `https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ/`

这说明客户端至少内置了一个以 .cn 域名为基础的远程配置/服务器列表资源路径；它与此前 version API 返回的 .com updateUrl 不是同一条证据链。字符串池本身不能证明这些 URL 在当前版本启动时一定会被请求，也不能证明 filelist/update 清单就在根目录。

### 当前流程判断与未闭合点

用户描述的主流程可作为当前工作模型：启动后先读取版本/启动配置，再获取更新地址，随后下载清单、比较本地资源并下载缺失或变化的文件。现有静态证据支持“版本查询”和“资源清单更新”是不同阶段，但仍需通过 Main.Start / GameStart 的完整调用图、ParseVersionConfig 字段赋值、UpdateManager.CheckUpdate 的调用者，以及资源清单 URL 拼接点，最终确认严格先后顺序和每一步的真实 URL。

没有修改服务端路由、资源路径或 APK 配置；未将字符串池中的候选路径冒充成已验证的网络请求。


## Run58 深化：启动回调进入资源更新管理器（2026-12-16）

继续对 Run58 的 Main / UpdateManager ARM64 反汇编逐条核对，得到更明确的启动阶段衔接：

- `Main.Start()` RVA `0x10C8E18` 后续进入初始化流程；`Main.startInit()` RVA `0x10CBA00` 是初始化阶段的方法之一。
- `Main.LoadRemoteVersion(bool)` RVA `0x10CBC64` 构造版本查询 URL：调用 `GameConfig.GetVersionUrl()` RVA `0xF4B220`，随后把 URL 和回调交给网络请求路径。
- `Main.OnLoadVersionCallback(string)` RVA `0x10CBE98` 调用 `GameConfig.ParseVersionConfig(string)` RVA `0xF4ABD8`。解析返回成功后，反汇编在 `0x10CC080` 跳转到 `UpdateManager.StartUpdate(Action)` RVA `0xEBD74C`；解析失败则走失败处理分支。
- `UpdateManager.CheckRemoteVersion()` RVA `0xEB9AE0` 内部存在版本比较，检测到远端版本高于本地版本时调用 `CheckUpdate()` RVA `0xEBE204`。
- `CheckUpdate()` 与 `DownloadRemoteFileList(object)` RVA `0xEBE704`、`DownloadUpdateFileList()` RVA `0xEBA138` 构成清单更新路径。随后由 `OnDownloadStart()` RVA `0xEBA9DC` 启动具体资源下载。
- 清单解析方法分别为 `ParseRemoteFileList(string,...)` RVA `0xEBF5D4` 和 `ParseFileList(string,...)` RVA `0xEC124C`。

因此，当前最有证据支持的主链是：

`App启动/初始化 → LoadRemoteVersion → getVersion 请求 → OnLoadVersionCallback → ParseVersionConfig → UpdateManager.StartUpdate → CheckRemoteVersion/CheckUpdate → 下载远端资源清单 → 比较资源记录 → 下载需要更新的文件`

这里的“主链”来自静态调用和分支反汇编，不等于我们已经用运行时抓包验证每一步实际发生；具体清单 URL 的完整拼接式仍未闭合。尤其 SDK 的 `GetUpdateCDNPath` 回调链在 Java 层仍有空 stub 问题，不应把 SDK domainList 当作已经成功获取。

### 两组 URL 目前应分开处理

1. **业务版本接口**：由 `GameConfig.GetVersionUrl()` 的格式串确认，基础 host 来自 `GameConfig.SERVER_LIST_HOST`，接口路径为 `getVersion?serviceId={1}&version={2}`。此前实测官方接口返回过 JSON 字段 `updateUrl` 与 `version`。
2. **资源 CDN / 静态启动资源**：APK 字符串池包含 `.cn/4007151206/ZZ/version.json`、`recommend.json`、`servers-` 等路径线索；另有 `filelist.txt`、`/update.txt` 常量。它们属于不同的资源访问线索，不能据此认定清单就在 CDN 根目录，也不能与版本接口返回的 `.com` updateUrl 合并成一个固定地址。

下一步需要追 `ParseVersionConfig` 对 JSON 字段 `updateUrl` 的具体赋值目标，以及 `UpdateManager.DownloadRemoteFileList/DownloadUpdateFileList/OnDownloadStart` 如何消费该字段并构造清单与文件 URL；同时查明 `CheckRemoteVersion` 是从哪里被调用。没有修改任何服务端路由或 APK 配置。


## Run58 复核补充：清单下载器确实读取运行时 CDNList（2026-12-16）

本轮直接检查 `UpdateManager_ebe704.asm`（`DownloadRemoteFileList(object)`, RVA `0xEBE704`），确认此前关键疑问中的一段：

- 方法在 RVA `0xEBE830` 调用 `PlatformSDK.GetCDNPath()`。
- 返回值保存在寄存器 `x24`，随后作为字符串处理。
- 方法入口附近将字符常量 `0x2c`（逗号）载入 `w23`，后续通过字符串/数组处理路径把域名列表拆成候选项。
- 生成的候选 URL 列表保存到 UpdateManager 实例偏移 `0xF0`，与 dump.cs 中 `cdnURLList` 字段一致；当前 CDN 索引保存在偏移 `0xF8`（`cdnIdx`）。
- 这说明 `PlatformSDK.CDNList` 不只是一个闲置 getter：资源清单下载器确实读取它，并把它用于候选 CDN 列表准备。

这条证据把两个先前分开的静态事实连接起来：`Main.OnSDKCDNResult` 成功时写入 `PlatformSDK.CDNList`，而 `UpdateManager.DownloadRemoteFileList` 随后从 `PlatformSDK.GetCDNPath()` 读取它。**但这仍不能消除 Java `BaseSDK.LT_GetUpdateCDNPath()` 空 stub 带来的运行时疑点**：当前静态分析证明了“如果字段被填充，清单下载器会消费它”，还没有证明 Android 运行时成功填充了该字段。

### 资源更新器的关键字段与职责

- `UpdateManager.cdnDownloadURL`：实例偏移 `0x88`。
- `UpdateManager.fileListText`：实例偏移 `0xC8`。
- `UpdateManager.cdnURLList`：实例偏移 `0xF0`。
- `UpdateManager.cdnIdx`：实例偏移 `0xF8`。
- `UpdateManager.isCDNChange`：实例偏移 `0xFC`。

### 尚未确认的内容

- `GameConfig.ParseVersionConfig(string)` 会解析版本 JSON，但目前尚未可靠确认 JSON 的 `updateUrl` 字段是否赋值给 `GameConfig.UpdateUrl`、`GameConfig.CDN_URL` 或其他字段；不把字段名相似当作证明。
- `DownloadRemoteFileList` 已证实读取 `PlatformSDK.CDNList` 并准备逗号分隔的 CDN 候选列表，但每个候选的清单文件名、目录前缀和完整 URL 格式仍需从后续调用及回调参数中逐项还原。
- `GameConfig.CDN_LIST`（静态配置）、`GameConfig.CDN_URL`、`GameConfig.UpdateUrl` 和 `PlatformSDK.CDNList`（运行时字段）是四个不同字段，不应互相替代。

本轮没有发起新的猜测性 CDN URL 探测，也没有修改服务器路由或客户端配置。

## Run58 再核：updateUrl 字段赋值与 CDN 候选列表处理（2026-12-16）

对 Run58 的 GameConfig.ParseVersionConfig（RVA 0xF4ABD8）和 UpdateManager.DownloadRemoteFileList（RVA 0xEBE704）做了指令级复核：

### updateUrl 的落点

- GameConfig 静态字段布局明确列出 UpdateUrl 位于静态字段偏移 0x48（十进制 72）。
- ParseVersionConfig 在 RVA 0xF4AFA8 执行 str x19, [x9, #72]；在此前的 JSON/字典取值路径中，x19 保存取回的字符串值。
- 同一方法的字符串池包含 JSON key updateUrl（地址 0x3399A28）。结合静态字段布局与赋值偏移，证据支持：解析版本 JSON 时，updateUrl 值被写入 GameConfig.UpdateUrl。
- 这与 GameConfig.CDN_URL（静态偏移 0x88）和 GameConfig.CDN_LIST（静态偏移 0x58）不是同一个字段。不能将三个字段视为别名。

### DownloadRemoteFileList 如何消费 CDNList

- DownloadRemoteFileList 在 RVA 0xEBE830 调用 PlatformSDK.GetCDNPath()。
- 随后在 RVA 0xEBE8D8 调用字符串分割相关运行库方法；分隔符由前面的 mov w23, #0x2c 指定，即逗号（,）。
- 该方法把拆分结果按数组处理，准备 CDN 候选项；UpdateManager 的 cdnURLList 字段偏移为 0xF0，当前索引 cdnIdx 偏移为 0xF8。
- 后续候选选择/失败回退逻辑仍需结合 OnErrorCDN、OnDownloadFileListFailed 及调用参数确认；不能仅从字符串分割就断言候选 URL 的完整拼接格式。

### 当前能与不能确认的结论

现在可确认版本 JSON 中的 updateUrl 有独立落点 GameConfig.UpdateUrl，而清单下载器又单独读取 PlatformSDK.CDNList。因此版本接口返回的更新根地址与 SDK CDN 域名列表在客户端代码中是两条独立数据路径。

仍未确认 GameConfig.UpdateUrl 如何参与资源更新流程（例如是否作为某个回退/静态资源入口），以及清单下载实际使用的路径前缀/文件名如何拼接。尤其当前 APK Java SDK bridge 的空实现问题仍在，尚不能声称 SDK CDNList 在实际运行时一定获得了有效值。

没有对任何 CDN 地址做猜测性补全，也没有修改服务端路由、客户端配置或 APK。
## Run58 补充：核对“直接修改更新服务器地址”这一假设（2026-12-16）

用户提出可能是直接修改更新服务器地址，导致一直追 SDK CDN 回调走偏。对该假设进行字段赋值与消费端交叉核对后，结论需要更精确地区分：

1. ParseVersionConfig 确实将 JSON 的 updateUrl 写入 GameConfig.UpdateUrl（静态字段偏移 0x48）。因此版本服务器可以通过响应下发一个更新根地址；这条机制是真实存在的。
2. 但当前已导出的 UpdateManager.DownloadRemoteFileList（RVA 0xEBE704）机器码在 0xEBE830 明确调用 PlatformSDK.GetCDNPath()，把返回字符串按逗号分割，并将拆分数组写入 UpdateManager.cdnURLList（偏移 0xF0）。这条清单下载入口直接消费的是 PlatformSDK.CDNList，而不是在该方法内直接读取 GameConfig.UpdateUrl。
3. 所以“服务端改 updateUrl 就能控制资源清单下载”目前尚无直接证据；同样，也不能排除 updateUrl 被其他更新/补丁/预下载路径使用。当前样本中尚未完成 GameConfig.UpdateUrl 全部 native xref 和其他消费点的闭合。
4. 另一个可能被误称为“更新服务器地址”的字段是 GameConfig.SERVER_LIST_HOST：它是 getVersion 等业务 API 的基础 host。修改它改变的是版本/业务 API 请求入口，不等于自动改变 CDN 资源文件下载主机。

因此，当前最稳妥判断：服务端响应确实可动态下发 UpdateUrl，但主资源清单下载器已证实读取 PlatformSDK.CDNList。下一步要枚举 UpdateUrl 的所有 native 交叉引用（包括静态字段 backing storage 的 GOT 引用），并核对 GameConfig.CDN_URL / CDN_LIST 的消费点，再决定原版究竟通过哪个字段控制资源服务器。未找到消费点前不修改服务器地址、不改路由，也不构造猜测 URL。

## Run59：GameConfig xref 扫描结果校验（2026-12-16）

Run59 的完整工作流成功结束，生成 artifact `original-client-resource-update-pipeline`（3,364,510 bytes）。本轮新增了 GameConfig 静态字段交叉引用扫描，但对输出做人工校验后，**该扫描不能作为 UpdateUrl 消费点证据**：脚本扫描的地址 `0x3252850`（`ADRP 0x3252000 + LDR #2128`）是 GameConfig 的 Il2CppClass 元数据槽，不是已确认的静态字段 backing-storage 地址。输出中大量命中只是访问/初始化 GameConfig 类型元数据，例如类初始化和静态方法调用；不能据此声称这些方法读取了 UpdateUrl。另一个 `platformsdk-cdnlist-field-xrefs.txt` 为空，也不能解读为 CDNList 没有消费者，因为当前扫描没有正确定位其字段存储地址。

本轮可复核的直接指令证据仍是：

- `GameConfig.ParseVersionConfig`（RVA `0xF4ABD8`）在 `0xF4AFA8` 执行 `str x19, [x9, #72]`；结合 dump.cs 静态字段布局（UpdateUrl 偏移 `0x48`）及 JSON key `updateUrl`，支持该值写入 UpdateUrl。
- `UpdateManager.DownloadRemoteFileList`（RVA `0xEBE704`）调用 `PlatformSDK.GetCDNPath()` 并拆分逗号分隔字符串，之后保存候选列表。这仍是主清单下载器消费 PlatformSDK.CDNList 的直接证据。
- `GameConfig.UpdateUrl` 的全部读取点仍未闭合；Run59 的 xref 扫描没有解决这个问题。下一轮应从 Il2CppClass 对象的静态字段数据指针（而非类元数据槽）出发，先在已知写入点反推实际 storage 地址/寄存器来源，再扫描精确的 backing-storage load/store 指令，并逐个反汇编命中函数。

因此本轮不改变此前判断：版本接口可下发 UpdateUrl，但不能据此认定它控制主资源清单 CDN；主清单下载器明确读取 PlatformSDK.CDNList。没有修改 APK、客户端配置或服务端路由。


## Run60：PlatformSDK.CDNList 双写入路径校正（2026-12-16）

本轮对 Run60 artifact `original-client-resource-update-pipeline`（artifact ID `16972080976`）的 ARM64 反汇编做了人工复核，补充并修正 Run58 的结论：

- **运行时回调写入**仍然成立：`Main.OnSDKCDNResult(bool result, string domainlist)`（RVA `0x10CC57C`）在 `result == true` 分支取得 PlatformSDK 单例，并于 RVA `0x10CC698` 执行 `str x19, [x0, #336]`。函数入口把第二参数保存到 x19，因此该指令将 domainlist 写入 `PlatformSDK.CDNList`。
- **新增：构造函数初始化写入**：`PlatformSDK..ctor()`（RVA `0x125B50C`）在初始化实例时也执行 `str x9, [x19, #336]`（RVA `0x125B660`）。其源值来自构造函数读取的另一配置/单例字符串字段（反汇编链为从全局类/实例引用取对象，再从对象偏移 0xB8 取引用并解引用）。这说明 CDNList 并非只能由 SDK 成功回调填充；实例构造时存在预置/默认值路径。当前还没有把该源字段可靠映射到 GameConfig.CDN_LIST 或 CDN_URL，故不命名为其中任一字段。
- 反汇编中另外若干 `[xN,#336]` 写入来自 Main 或其他对象的方法，不能仅因偏移相同就算作 PlatformSDK.CDNList 写入；只有结合对象类型与字段布局后才纳入结论。
- `PlatformSDK.GetCDNPath()` 的 getter 读取实例偏移 0x150（336），而 `UpdateManager.DownloadRemoteFileList()` 消费该 getter 的返回值并按逗号分割。因而构造函数预置值与成功回调覆盖值，都会成为清单下载器的输入来源。

### 对 Android 空 bridge 疑点的影响

Java `BaseSDK.LT_GetUpdateCDNPath()` 仍是已检查 APK 中的空实现，因此“SDK 成功回调是否实际触发”仍未证实；但这不再意味着运行时 CDNList 必然为空。即使没有 SDK 回调，PlatformSDK 构造函数也会从一个配置/单例源字段初始化 CDNList。下一步应优先解析该构造函数源字段的确切 owner 和其上游赋值，再继续检查 SDK listener 的事件分发路径。

本轮没有更改服务器路由、客户端配置或 APK，也没有将构造函数源字段猜测成某个 GameConfig 字段。


### Run60 人工复核更正：构造函数写入不是已证实的 CDN 配置来源

进一步对 `PlatformSDK..ctor()` 的完整指令上下文进行复核：RVA `0x125B660` 的写入确实覆盖 `CDNList`（0x150），但同一源值也被连续写入相邻的 `clientIP`、`Deliver_URL`、`Extension` 字段（0x158、0x160、0x168）。因此，这组写入更像是多个字符串成员的共同默认初始化，而不是已经证明的 CDN 域名配置加载。

当前不能把构造函数写入解释为 CDNList 获得了有效 CDN 地址；源值的确切静态字段/运行时值仍需符号和静态字段交叉引用确认。结合 `GetCDNPath()` 对空值的检查，构造函数写入很可能只是空字符串初始化，但在完成精确映射前只标记为“共同默认字符串值”，不把 `String.Empty` 当作已证实事实。

因此，**当前唯一已确认会把回调参数 domainlist 写入 CDNList 的有效赋值路径，仍是 Main.OnSDKCDNResult(result=true)**。这也意味着 Android Java bridge 空 stub 的运行时问题依然关键；不能因为构造函数存在一条写入指令，就认为已找到了可用 CDN 地址来源。


## Run61：SDK 调用链与 Android bridge 最终确认（2026-12-16）

分析 Run61（Actions run `49750789984`，成功；artifact `16975823546`）的精确方法映射和 ARM64 反汇编后，补充以下可确认事实：

1. `Main.SendGetUpdateCDNPath()`（RVA `0x10CC418`）确实调用 `GameSDK.GetUpdateCDNPath()`（RVA `0x1891B74`），之后进入 SDK listener/delegate 调用链。不是单纯存在一个未被调用的方法名。
2. IL2CPP 中存在明确的 Android SDK 实现层：`LTSDK.LTSDKImpl_Android.GetUpdateCDNPath()`（RVA `0xDEAB10`）和 `LTSDK.LTSDKNative_Android.LT_GetUpdateCDNPath()`（RVA `0xDEAB68`）；通用实现 `LTSDK.LTSDKImpl.GetUpdateCDNPath()`（RVA `0xDE4C18`）也存在。方法映射确认这些入口均编入原 APK。
3. JADX 对应 Java 类 `com.longtugame.rjsdk.BaseSDK` 中的 `LT_GetUpdateCDNPath()` 仍只包含日志调用（`Log.d(LOG_TAG, "LT_GetUpdateCDNPath")`），没有可见的网络请求、域名列表构造或 JNI/Unity 回调。Java 常量 `SDKCallbackDefine.GET_UPDATE_CDN_PATH` 的值为 `OnSDKGetUpdateCDNPathFinish`，`SDKJsonDefine.CDN_LIST` 的 JSON key 为 `CDNList`。这些字符串只证明协议命名，不证明空方法会发出回调。
4. `GameSDKListener.OnSDKGetUpdateCDNPathFinish2(bool result, string domainList)`（RVA `0x1891BE0`）把参数传入后续 SDK 事件/委托分发路径；`Main.OnSDKCDNResult`（RVA `0x10CC57C`）在成功分支把 domainList 写入 `PlatformSDK.CDNList`（对象偏移 0x150）。
5. 当前最稳妥结论：原版客户端存在完整的 managed/native 调用和回调处理骨架，且 Java bridge 的可见实现是空壳。仅凭静态 APK 无法证明外部运行时注入、反射替换或其他 SDK 初始化机制是否会补足该实现；也没有发现足够证据证明此路径在普通 Android 运行时能产出有效 domainList。

本轮未更改 APK、服务器配置或路由。下一步将检查 `LTSDKImpl_Android.GetUpdateCDNPath` 与 `LTSDKNative_Android.LT_GetUpdateCDNPath` 的调用指令和 JNI method registration/映射，确认其究竟直接调用 Java 静态方法、通过 UnityPlayer/AndroidJavaObject 反射，还是存在另一层 native bridge；同时检查 GameSDKListener 的 JSON 回调如何解析 `CDNList`。


## Run61 补充：JSON 回调入口与真实 CDN 子目录探测

人工检查 Run61 artifact（Actions run `49750789984`，artifact `16975823546`）中的方法反汇编和网络探测报告，新增如下证据：

### 1. SDK 回调实际有两种格式

- `GameSDKListener.OnSDKGetUpdateCDNPathFinish(string json)`（RVA `0x18A1300`）是 JSON 入口；其后进入 JSON 解析和成功/失败处理分支。
- `GameSDKListener.OnSDKGetUpdateCDNPathFinish2(bool result, string domainList)`（RVA `0x1891BE0`）是直接参数入口，继续分发到事件/委托链。
- APK Java SDK 常量将回调名定义为 `OnSDKGetUpdateCDNPathFinish`，JSON key 定义为 `CDNList`。这些是命名约定；尚无证据表明空的 Java `BaseSDK.LT_GetUpdateCDNPath()` 会实际触发该回调。
- `LTSDKImpl_Android.GetUpdateCDNPath()` 的 ARM64 尾部将对象/方法信息和参数传给 IL2CPP 通用调用分发器（跳转目标 RVA `0x2520584`）。这不是可直接读出 Java 方法名的静态 JNI 符号；仍需结合该地址的 IL2CPP 方法元数据和注册表，确定实际被动态调用的 managed/native 目标。

### 2. 按 version API 返回的完整 updateUrl 子目录探测

Run61 对以下两个根地址分别探测 `filelist.txt`、`insidelist.txt`、`update.txt`、`version.json`、`recommend.json`：

- `https://4007151206.cdn.123clouddisk.com/4007151206/ZZ`
- `https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ`

结果在两个域名上一致：
- `version.json`：HTTP 200，返回版本 `0.1.270`，`updateUrl` 指向对应的 `.cn` 或 `.com` 子目录。
- `recommend.json`：HTTP 200，返回一个服务器列表，当前响应中的服务器 IP 为 `127.0.0.1`、端口 `18086`。
- `filelist.txt`、`insidelist.txt`、`update.txt`：均 HTTP 403，响应体明确为 `{"code":1023,"message":"文件不存在"}`。

解释边界：这确认 CDN 子目录和版本/推荐配置文件可访问，但这三个资源清单在被探测的确切路径下不存在。它不证明 CDN host 无效，也不证明清单永远不存在；文件可能由另一个 CDN 域名、SDK 回传的 domainList、不同资源子路径或另一套清单名提供。版本接口本身当时返回 `.com`，而 CDN 的 `version.json` 在 `.com` 和 `.cn` 各自返回对应域名；不能把这两者混为一谈。

### 3. 当前判断与后续

现阶段已经能确认：version API → updateUrl 子目录 → version/recommend JSON 这部分是可实际访问的；但真正的资源清单入口仍未命中。下一步应优先解析通用调用分发器 RVA `0x2520584` 的方法元数据/注册信息，及 JSON 回调 `OnSDKGetUpdateCDNPathFinish` 中的字段提取逻辑；同时在不猜测路径的前提下，从客户端配置/清单下载器的字符串和调用参数中继续还原真实清单 URL 模板。

本轮没有修改远端服务、客户端配置或 APK。


## Run62 静态复核更正：deab68 是 IL2CPP 运行时调用分发，不是可见的 JNI 调用

对 Run61 artifact 中 `LTSDKNative_Android_LT_GetUpdateCDNPath_deab68.asm` 做逐指令复核后，修正前文对该跳转的表述：

- `LTSDKImpl_Android.GetUpdateCDNPath`（`0xDEAB10`）本身只做初始化/取对象，随后尾跳到 `0xDEAB68`。
- `LTSDKNative_Android.LT_GetUpdateCDNPath`（`0xDEAB68`）在 `0xDEAC64–0xDEAC8C` 从对象/方法元数据取出接收对象、方法信息及参数，最后无条件分支到 `0x2520584`。
- 调用前寄存器传递形式为 `x0=目标对象`、`x1=方法信息`、`x2=参数指针`、`x3=null`。因此这个目标是 IL2CPP 通用运行时调用入口，而不是在此处直接看到 JNI `CallStaticVoidMethod` 或 Java 方法名。
- 所以不能仅凭这段汇编说“native wrapper 在这里调用了 Java BaseSDK.LT_GetUpdateCDNPath”。更准确的结论是：该 SDK native wrapper 通过 IL2CPP 方法元数据/运行时分发执行目标实现；目标最终是否落到 Java 桥接、托管代理或另一层 native 实现，仍要解析 `0x2520584` 对应的符号/方法元数据和初始化注册路径。
- 同时，Java 反编译中可见的 `BaseSDK.LT_GetUpdateCDNPath()` 仍只有日志输出；目前没有证据证明它会发起请求或主动回调。

本轮不改变 CDN 地址、服务端路由或 APK。Run62 workflow 已启动（run ID `49775054977`）；其新增任务将导出通用分发入口附近的方法映射及 Java 回调交叉引用，待 APK 下载与分析阶段完成后再据此定案。


## Run62 最终产物：SDK 调用已解析到 Unity AndroidJavaClass.CallStatic

Run62（Actions run `49775054977`，artifact `16986114303`）全部 20 个分析步骤成功完成。检查 artifact `original-client-resource-update-pipeline` 后，得到一个重要的定案：

### 1. `0x2520584` 的真实目标

Run62 的 IL2CPP 方法映射明确标注：
- `0x2520584` = `UnityEngine.AndroidJavaObject.CallStatic`
- 签名：`CallStatic(string methodName, object[] args)`
- `LTSDKNative_Android` 静态字段 `s_JavaClass` 类型为 `AndroidJavaClass`。
- `LTSDKNative_Android.LT_GetUpdateCDNPath`（RVA `0xDEAB68`）将 `s_JavaClass` 对象、静态方法名和参数数组传给上述 `CallStatic`。静态方法名字符串池中存在精确字符串 `LT_GetUpdateCDNPath`（literal RVA `0x3389598`）。

因此，前文“可能是托管代理层或 native 注册层”的不确定性已缩小：**这个 native wrapper 确实走 Unity 的 Android Java 静态方法调用路径，调用名为 `LT_GetUpdateCDNPath` 的 Java 静态方法。** 不是网络请求函数，也不是通用 managed callback 本身。

### 2. APK 中可见 Java 实现是空操作

JADX 对应源码 `com/longtugame/rjsdk/BaseSDK.java`：
```java
public static void LT_GetUpdateCDNPath() {
    Log.d(LOG_TAG, "LT_GetUpdateCDNPath");
}
```
方法体只有日志，没有联网、没有构造 CDN 域名列表，也没有 `UnityPlayer.UnitySendMessage` 回调。因此，静态 APK 可见的这条 SDK 实现不会为游戏产生 CDNList。

边界：`s_JavaClass` 的具体类名初始化来自 `LTSDKNative_Android..cctor`；本轮已确认其类型及被调用的方法名，但尚未单独导出该 cctor 汇编。因此，不能只凭字段名将类对象初始化类名写死为 `BaseSDK`。不过 APK 中唯一检索到的同名 Java 静态方法位于上述 BaseSDK，且实现为空。

### 3. 游戏侧回调格式及其处理

- Java 常量 `GET_UPDATE_CDN_PATH = "OnSDKGetUpdateCDNPathFinish"`。
- Java JSON key 常量 `CDN_LIST = "CDNList"`。
- IL2CPP 侧存在 `GameSDKListener.OnSDKGetUpdateCDNPathFinish(string json)`（RVA `0x18A1300`）、`GetPathSuccess(JsonData)`（RVA `0x18A7FB4`）和 `GetPathFail(int)`（RVA `0x18A8340`）。
- 成功回调最终可进入 `Main.OnSDKCDNResult(true, domainList)`，把域名列表写入 `PlatformSDK.CDNList`；但 Java 空实现没有触发这条链的证据。

### 4. 资源清单网络探测的最终结论

Run62 在 2026-12-16 对 version API 和两个已知 CDN 根目录重复探测：
- `getVersion?serviceId=4001&version=0.1.251` 返回 HTTP 200，`updateUrl=https://4007151206.cdn.123clouddisk.com/4007151206/ZZ`，`version=0.1.270`。
- 两个 CDN 域名的 `version.json` 和 `recommend.json` 都返回 HTTP 200。
- 两个 CDN 域名的 `filelist.txt`、`insidelist.txt`、`update.txt` 都返回 HTTP 403，JSON 错误码 1023（文件不存在）。
- `recommend.json` 当前返回的首区地址为 `127.0.0.1:18086`，看起来是测试/占位数据，不能当作可用公网服务器地址。

所以现在可以明确：**版本接口和 CDN 元数据端点可访问；但已知客户端清单文件名在 updateUrl 根目录下都不存在。** 尚未找到真实资源清单的可用远端 URL，也不能据此生成可用的客户端 CDN 配置。

### 5. 对方案 B 的影响与下一步

原 APK 中调用的 SDK 方法在可见 Java 层为空，而 CDNList 的实际消费链依赖该 SDK 回调。这说明“只改 APK 中的 CDN URL”可能不够：还必须确定如何让游戏获得有效的 `PlatformSDK.CDNList`，或确认 updater 是否存在独立于该回调的 CDN 配置入口。

下一轮优先做两件事：
1. 单独反汇编 `LTSDKNative_Android..cctor`（RVA `0xDF8848`），确定 `s_JavaClass` 实际绑定的 Java 类名。
2. 从 `UpdateManager.DownloadRemoteFileList`、`ParseRemoteFileList` 和 URL 拼接汇编继续追查清单路径的动态前缀/文件名来源；只按二进制已证明的路径探测，不枚举猜测路径。

本轮没有修改远端服务、客户端配置或 APK。


## Run63 最终产物：SDK 类初始化器与清单探测复核

Run63（Actions run `49776045891`，artifact `16987268047`）全部分析步骤成功。产物已下载检查。

### 1. `LTSDKNative_Android..cctor` 的新发现与边界

- RVA `0xDF8848` 的初始化代码先初始化若干运行时元数据，再通过 Android Java 类构造路径创建 Java 类对象，并把返回对象写入对应静态字段（与此前追踪到的 `s_JavaClass` 使用点相吻合）。
- `LT_GetUpdateCDNPath`（RVA `0xDEAB68`）从该静态字段取出 Java 类对象，调用 Unity `AndroidJavaObject.CallStatic`，方法名为字符串池中的 `LT_GetUpdateCDNPath`（literal RVA `0x3389598`）。
- 初始化器用于构造 Java 类对象的类名来自运行时元数据槽（GOT/metadata pointer `0x3295068`）。本轮导出的反汇编没有把该槽最终指向的字符串值解码出来，因此**Java 类全名仍未得到二进制级确认**。不能把它直接写成 `com.longtugame.rjsdk.BaseSDK`，尽管 APK 中 JADX 找到的同名 Java 方法确实位于 BaseSDK。

### 2. Java 方法与回调链核验

APK 的 JADX 源码仍显示：
```java
public static void LT_GetUpdateCDNPath() {
    Log.d(LOG_TAG, "LT_GetUpdateCDNPath");
}
```
其方法体没有可见网络请求、CDNList 生成或 `UnitySendMessage`。回调常量 `OnSDKGetUpdateCDNPathFinish` 和 JSON key `CDNList` 虽然存在，IL2CPP 侧也存在 JSON 回调解析、成功/失败分支及 `Main.OnSDKCDNResult` 写入 `PlatformSDK.CDNList` 的实现，但没有证据表明上述空 Java 方法会触发回调。

### 3. 更新资源探测复核

Run63 在 2026-12-16 再次请求版本 API 和两个已知 CDN 根目录，结果与 Run62 一致：
- 版本 API HTTP 200，当前响应版本为 `0.1.270`，updateUrl 指向 `https://4007151206.cdn.123clouddisk.com/4007151206/ZZ`。
- 两个根目录的 `version.json`、`recommend.json` 均 HTTP 200。
- `filelist.txt`、`insidelist.txt`、`update.txt` 在两个根目录均 HTTP 403，响应体为 `{"message":"文件不存在","code":1023}`。
- `recommend.json` 返回首区 IP `127.0.0.1`、端口 `18086`，不可作为公网可用游戏服地址。

这些结果仅证明列出的具体路径不存在；不能据此认定 CDN 主机整体失效，也不能据此猜测其它清单文件名或路径。

### 4. 当前结论与下一步

已确认 SDK bridge 通过 Unity AndroidJavaClass/CallStatic 路径调用 `LT_GetUpdateCDNPath`；已知 APK Java 方法实现只有日志。尚缺两项关键证据：
1. 解码初始化器使用的运行时元数据槽 `0x3295068`，拿到真正的 Java 类全名，并核对该类中静态方法实现。
2. 根据 `UpdateManager` 对 CDNList、版本 JSON 和文件清单的真实数据流，确定远端清单的实际完整路径/命名来源。

因此方案 B 暂不进入 APK 改包阶段。本轮未修改 APK、服务器配置或 CDN 文件。


## Run64 补充：Java 类名与用户上传的资源工作目录（2026-12-16）

### IL2CPP Java 类初始化器
- Run64 的 `script.json`（`ScriptString`）中确认存在完整类名字符串 `com.longtugame.rjsdk.BaseSDK`（地址 54085336），同时存在 `LT_GetUpdateCDNPath`（地址 54039960）。
- `LTSDKNative_Android..cctor` RVA `0xDF8848` 通过 AndroidJavaClass 构造路径初始化静态字段 `s_JavaClass`；与 Java 侧唯一同名静态方法相结合，确认该桥接类目标为 `com.longtugame.rjsdk.BaseSDK`。
- Java 方法 `BaseSDK.LT_GetUpdateCDNPath()`（JADX 行 488-489）仅调用 `Log.d`，没有请求 CDN 或发送 `OnSDKGetUpdateCDNPathFinish` 的实现。回调常量仍为 `OnSDKGetUpdateCDNPathFinish`，JSON 键为 `CDNList`。
- 因此，类名已解决，但原版 Java 入口仍未提供 CDN 列表；不能据此猜测 CDN URL，也不能将 `GameConfig.CDN_LIST` 与运行时 `PlatformSDK.CDNList` 混为一谈。

### 用户上传的 1.zip 内容核验
- 压缩包包含 `Metadata/global-metadata.dat`（9,068,280 bytes；SHA-256 `4f12715da172220099cec072cea98a36b8ba869b4c8af5d2a7d3dea2a64e88fd`，根目录副本哈希相同）、Unity `boot.config`、`WpSDKConfig.json`、资源索引快照和 `update.txt`。
- `update.txt` 标记版本 `0.1.251`，为四列管道分隔记录；其内容与当前分析客户端已有的打包更新清单格式相符。资源索引快照包含 `filelist.txt`、`insidelist.txt`、`bundlemap.map.txt`，另有一次 `config.bundle` 重建报告。
- `WpSDKConfig.json` 只显示 `wp_baseframework.useManufacturers=true`；上传内容未提供新的 CDN/服务器 URL 或 Android `classes*.dex`。
- 目录报告中的本机 Windows 路径指向 `zx-client-intl-0.1.40-9.27\\assets`，且版本标记为 `0.1.251`。据此，这份 ZIP 更像当前正在分析客户端的工作目录/资源索引片段，而不是可确认的另一套私服 APK；不能把它当作第二客户端的独立协议证据。
- 未修改 APK、远端服务或 CDN。


## 第二份上传文件 2.zip：私服客户端片段核验（2026-12-16）

### 文件组成与哈希
- ZIP 含 AndroidManifest.xml、classes.dex、classes2.dex、config.txt、config.xml、global-metadata.dat（9,068,280 bytes）、libil2cpp.so（48,045,134 bytes）及 wpsdk 版本清单。
- 其 `global-metadata.dat` SHA-256 为 `4f12715da172220099cec072cea98a36b8ba869b4c8af5d2a7d3dea2a64e88fd`，与用户此前上传的 1.zip 中两个 metadata 副本逐字节相同。
- 2.zip 的 `config.txt` 内容仍是 `SERVER_LIST_HOST=https://lb.zxgl.net/game/`、`SERVER_FOLDER=test`、`VERSION_CODE=0.1.251`、`CDN_LIST=https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ`、`SERVICE_ID=4001`，并含 `GM=true`。这与当前分析客户端已知配置一致，不是另一组独立的服务器/CDN 地址。
- ZIP 中的 `WpSDKConfig.json` 未提供新的 CDN URL。SDK 版本文件标注老虎 SDK 4.350.0、BaseFramework 1.5.2。

### libil2cpp.so 静态字符串
- 找到硬编码字符串：
  - `https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ/recommend.json`
  - `https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ/servers-`
  - `https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ/version.json`
  - `https://lb.zxgl.net/game/`
- `servers-` 仅是二进制中的 URL 前缀字符串；当前尚未确定其后缀生成规则、完整请求路径、用途或是否为当前运行时实际请求，不能据此猜文件名。
- 两个 dex 的简单 ASCII 字符串扫描未找到 `BaseSDK`、`LT_GetUpdateCDNPath` 或 `OnSDKGetUpdateCDNPathFinish`；这不是完整 dex 反编译结论，需后续用 JADX/smali 对类和调用点确认。

### 结论
- 2.zip 确实比 1.zip 多提供了完整的 `libil2cpp.so` 和 dex 文件，可用于继续比较原生代码与 Android SDK；但其 metadata 与配置值都与此前样本一致。因此目前不能确认它是协议不同的独立私服客户端，更不能说它提供了新的可用 CDN。
- 未修改 APK、远端服务或 CDN。


## 2.zip 二进制字符串簇复核（2026-12-16，直接检查上传原件）

对 `2/libil2cpp.so` 重新检查后，发现这些字符串不是孤立出现，而是在同一段只读数据中连续排列：

- `https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ/recommend.json`
- `false`, `sid`, `selectServerList?`, `serverLists`, `ip`, `null`, `serviceId=`, `&uid=`, `ret`, `updateUrl`, `true`, `recommendServerList?`, `version`, `port`, `&pageSize=10`
- `https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ/servers-`
- `https://lb.zxgl.net/game/`
- `https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ/version.json`
- `name`
- `https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ/`
- `&version=`, `&offset=`, `offset`, `getVersion?`

在 ELF 文件偏移中，相关字符串起始位置分别为 recommend URL `0x2DD1AC1`、servers 前缀 `0x2DD1B53`、version URL `0x2DD1BE0`。这些偏移是文件偏移，不是函数 RVA。

这组相邻字符串强烈表明该二进制包含服务器列表/推荐服务器列表与版本查询相关的请求参数和响应字段；但仅凭字符串邻接仍不能证明具体函数、参数拼接顺序、`servers-` 的动态后缀或实际运行时调用顺序。后续应以对这些字符串的代码交叉引用和调用点反汇编确认，不能把猜测的请求 URL 作为已验证地址。

### 两份上传包之间的精确比较
- 2.zip 的 `global-metadata.dat` SHA-256 与 1.zip 的副本相同：`4f12715da172220099cec072cea98a36b8ba869b4c8af5d2a7d3dea2a64e88fd`。
- 2.zip 的 `config.txt` 与此前记录的配置一致：同一 `SERVER_LIST_HOST`、`VERSION_CODE=0.1.251`、`CDN_LIST` 和 `SERVICE_ID=4001`。
- 2.zip 的两个 dex 的普通 ASCII 字符串扫描未命中 `BaseSDK`、`LT_GetUpdateCDNPath`、`OnSDKGetUpdateCDNPathFinish`；这不是完整 dex 类/方法反编译结果。


## 2.zip 配置文件逐项复核（2026-12-16）

### config.txt（确认为客户端配置）

SERVER_LIST_HOST = https://lb.zxgl.net/game/
SERVER_FOLDER = test
PHOTOURL = https://lb.zxgl.net/game/uploadFile?
VERSION_CODE = 0.1.251
DEF_LOG = true
LOW = false
SERVER_LIST_FROM_LOCAL = false
ZONE = 1
CHANNEL = intl
PlatformPath = android
CDN_LIST = https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ
SERVICE_ID = 4001
GM = true

- 这与此前样本的服务器/CDN 主配置一致；新增可见字段是 PHOTOURL、DEF_LOG、LOW、SERVER_LIST_FROM_LOCAL、ZONE、CHANNEL、PlatformPath、GM。
- SERVER_LIST_FROM_LOCAL=false 表明配置值选择非本地服务器列表来源；但尚未从对应代码确认其读取点和实际请求行为。
- SERVER_FOLDER=test 是配置字段，不应与 CDN 根目录下的 servers- 文件名后缀直接等同。

### config.xml 的性质
- 文件根元素为 mconfig，内容是 Mono mconfig 配置模板，列出 AJAX、DynamicData、SettingsMapProtection 等 .NET/Mono 配置 feature/block。
- 它不是游戏服务器或 CDN 配置文件；在该文件中没有找到可用于替换服务器的业务配置证据。

### ELF 与 DEX 核验
- libil2cpp.so 是 ELF32 / ARM（32-bit ARM EABI5，Android 19），文件大小 48,045,134 bytes，已剥离符号。
- 字符串地址所在 .rodata 的文件偏移与虚拟地址区间可对应；此前记录的字符串偏移为 ELF 文件偏移，不能当作函数 RVA。
- classes.dex（1,793,908 bytes）和 classes2.dex（2,327,532 bytes）中直接字节检索未命中 BaseSDK、LT_GetUpdateCDNPath、OnSDKGetUpdateCDNPathFinish、CDNList、recommendServerList、selectServerList；getVersion 有命中。普通字符串检索不等同于完整 DEX 反编译，不能据此断言 Java 层没有对应逻辑。
- ver_laohusdk.txt 标注老虎 SDK 4.350.0，ver_wp_BaseFramework.txt 标注 BaseFramework 1.5.2。

### 当前判断
- 2.zip 提供了可供后续反汇编的 ARM32 IL2CPP 二进制，但其 global-metadata.dat 与先前样本完全相同，且 config.txt 仍指向原有 lb.zxgl.net 与 123clouddisk.cn 主机。
- 目前证据支持“同一元数据/同一服务器配置体系的另一份 ARM32 构建或切片”，不足以认定为独立私服协议或新的 CDN 配置。
- 尚未从 servers- 字符串得到函数交叉引用；后续需对 ARM32/Thumb 指令中的 metadata/string literal 加载路径做专门分析，当前不推断其后缀。


## 用户补充的 64-bit libil2cpp.so（libil2cpp.zip，2026-12-16）

### 文件核验
- ZIP 仅含一个文件 `libil2cpp.so`，大小 55,188,186 bytes。
- ELF magic 与 header 确认 ELF64、little-endian、`e_machine=183`（AArch64/ARM64），类型 `ET_DYN`。
- SHA-256：`49890e50e57c22108d0ef760dbd02832af9d11e6e6833fd4aaf08225f6d3c954`。
- ELF 内嵌构建路径字符串含 `.../android/cbt/client/Release/Client/Android/0.1.29D0/...`。

### 与 ARM32 样本的协议字符串对照
- 64-bit 文件同样含有以下完整字符串：
  - `https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ/recommend.json`（文件偏移 `0x34A1918`）
  - `selectServerList?`（`0x34A1966`）
  - `updateUrl`（`0x34A19A1`）
  - `recommendServerList?`（`0x34A19B0`）
  - `https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ/servers-`（`0x34A19DF`）
  - `https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ/version.json`（`0x34A1A37`）
  - `https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ/`（`0x34A1A7E`）
  - `getVersion?`（`0x34A1ACE`）
- 这些偏移是该 ELF 文件偏移，不是函数 RVA。字符串簇与此前 ARM32 `libil2cpp.so` 内容一致，说明两种架构构建都包含同一组服务器列表/版本查询协议常量。
- 当前 ZIP 没有附带对应 `global-metadata.dat`、APK 或 DEX；因此本轮只能确认架构与字符串，不可据此解析字符串的精确方法交叉引用、`servers-` 后缀规则或运行时调用。

### 结论
- 这是一份真正的 ARM64/AArch64 `libil2cpp.so`，补齐了此前 ARM32 样本的 64-bit 对照。
- ARM32 与 ARM64 都包含相同 CDN 根、recommend/version 路径、服务器列表请求键及 `servers-` 前缀；尚无证据表明 ARM64 使用了不同 CDN 或不同更新协议。


## ARM64 元数据复用与字符串交叉引用初查（2026-12-16）

- 用户确认只有一份 `global-metadata.dat`。已有样本 SHA-256 `4f12715da172220099cec072cea98a36b8ba869b4c8af5d2a7d3dea2a64e88fd`，且 1.zip 与 2.zip 中副本一致。IL2CPP metadata 本身不按 ARM32/ARM64 指令集拆分；可作为 ARM64 分析输入，但是否与某个特定 ARM64 build 完全匹配仍需由版本/metadata 注册结构或运行时验证确认。
- 对 ARM64 ELF 的程序头重新核对：文件偏移 `0x34A0000` 映射到虚拟地址 `0x36D0000`，故协议字符串文件偏移 `0x34A1918`、`0x34A19DF`、`0x34A1A37` 分别映射到 VA `0x36D1918`、`0x36D19DF`、`0x36D1A37`。先前记录的十六进制位置均为文件偏移，不是函数 RVA。
- 在主要 `il2cpp` 代码段进行静态反汇编初查，未找到对这些字符串 VA 的直接 `ADRP`/`ADD` 形式引用，也未找到直接存储的 64-bit 绝对指针。故暂不能从本轮结果指定调用函数。
- 代码中存在一处位于 `0xEE2278` 的无条件分支跳转到 `0x36D0000`，即该额外可执行 LOAD 段起始地址；这表明该段可能参与特殊控制流/跳板，但其目标段字节与字符串数据的关系尚未解析，不能将此分支认定为服务器列表函数。
- 下一步需要按 AArch64 ELF 的额外 LOAD 段、动态重定位/相对地址表和 IL2CPP metadata usage 继续还原引用关系；当前结论仍仅为“协议常量存在”，没有确认 `servers-` 后缀或完整请求 URL。


## ARM64 `servers-<number>.json` 文件名生成逻辑：机器指令确认（2026-12-16）

### ELF 映射与代码段
- ARM64 ELF 有一个无 section header 映射的额外可执行 LOAD：文件偏移 `0x34A0000`、虚拟地址 `0x36D0000`、大小 `0x1ADA`。此前报告提到的跳转 `0xEE2278 -> 0x36D0000` 进入该段。
- 将该 LOAD 原样提取为 AArch64 代码后反汇编，确认该段并非单纯数据区；协议字符串也位于这段代码尾部（约 `0x36D1918` 起），因此常规 section-only 反汇编会漏掉这段。

### 动态文件名的直接证据
- 代码 `0x36D00C4` 对 `0x36D19DF`（字符串 `https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ/servers-`）取地址。
- 循环将该前缀的字符逐字复制到栈缓冲区；随后从栈偏移 `+0x6C` 读取一个 32-bit 数值，执行十进制数字转换并追加到缓冲区；最后从 `0x36D1956` 复制 6 字节 `.json\0`。
- 因而此处实际构造的格式是 `https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ/servers-<decimal integer>.json`。这是由机器指令直接证明的，不是按字符串猜测。
- 同一额外段中的解析辅助代码会比较 `https://lb.zxgl.net/game/`、`getVersion?`、`recommendServerList?`、`selectServerList?`、`serviceId=`、`&uid=`、`&version=`、`&offset=`、`&pageSize=10` 等 URL 片段，并通过数值解析 helper 处理参数。
- 结合 `serviceId=` 参数识别和文件名构造时读取的整数，动态整数**很可能**是 serviceId；但当前还没有完整还原该整数从请求参数到 `sp+0x6C` 的所有数据流，也未能将此函数映射到托管方法名，因此语义仍标记为“高度怀疑 serviceId，待数据流确认”。

### 交叉引用限制
- 主代码段直接分支 `0xEE2278 -> 0x36D0000`；在已检查的 AArch64 `B/BL` 指令中没有发现直接跳到 `0x36D00BC` 的分支，说明文件名构造片段可能通过间接调用、异常/共享代码路径或该自定义段的内部控制流进入。当前不把它归属到未经确认的 C# 方法名。
- ARM64 ELF 的该段代码反汇编和文件名构造规律已经确认；尚未确认该请求实际在线上被触发、服务器是否部署了相应 `servers-N.json` 文件，或该文件返回内容的 schema。
