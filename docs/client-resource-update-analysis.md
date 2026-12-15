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
- Whether the SDK returns one CDN domain or a list of mirrors, and the exact JSON/string format.
- Exact mapping from the returned CDN base to `update.txt`, `filelist.txt`, `insidelist.txt`, and individual resource files.
- Whether `SERVER_FOLDER` or another version/channel component is appended by the client.
- Complete official remote file-list retrieval path.

Do not start a bulk downloader until these path rules and the remote list format are confirmed. The earlier trace workflow's declaration report had escaped newline characters; its workflow source has now been corrected, but a fresh successful run is still needed to validate the corrected report.
