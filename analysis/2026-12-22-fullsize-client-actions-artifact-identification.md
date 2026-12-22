# 2026-12-22 — Locate the full-size original client in GitHub Actions

Branch: `server-0.5.17-protocol-repair`

## Corrected source identification

The full client is not the ~48 MiB `parsed-unity-client-script-bundles` artifact reviewed earlier. The full source is pinned to GitHub Release asset ID `885431640`:

- Release tag: `v1`
- Asset name: `ZZ-Perf227-Dual-test-1.zip`
- Compressed asset size: `2,012,170,185` bytes (about 1.87 GiB)
- The archive contains `ZZ-Perf227-Dual-test-1.apk`
- Extracted APK size, recorded by Actions: `2,154,747,945` bytes (about 2.01 GiB)
- APK SHA-256: `0dd75f7b196127c6557a594441510554f4e2e4b28f321254561dcbbc54af8d3f`

The Actions run `50563765179` (workflow `Client Analysis Preflight - Check APK and Live Resources`) downloaded this exact release asset, ran ZIP CRC verification, extracted the APK, ran APK internal CRC verification, and checked for `lib/arm64-v8a/libil2cpp.so`.

Its artifact `client-analysis-preflight-snapshot`:
- Artifact ID: `17340436674`
- Uploaded ZIP size: `4,036,139,444` bytes (about 3.76 GiB)
- Upload SHA-256: `1d5df513dd203335350bc9117306572e5c2d4ee9ca7527b8252bc300aa36c830`
- The workflow uploads `preflight/*`, specifically including both `source.zip` and the extracted `client.apk`, plus checksum/version files. Thus the ~4 GiB snapshot is a bundle containing the compressed source and extracted APK; it is not itself proof that a separately expanded APK filesystem is 4 GiB.

A separate `Analyze APK Deeply` workflow (run `49733673335`) also consumes the same Release asset ID `885431640`, extracts the APK, decodes it with apktool, and uploads the resulting analysis-output. Its artifact:
- Name: `apk-deep-analysis`
- ID: `16968923320`
- Size: `2,112,529,035` bytes
- Upload SHA-256: `726e3f8c84289e57e227ab02374b19952df94773f70d4bb8e255b9484542a629`

## Relevant workflow locations

- `.github/workflows/client-analysis-preflight.yml`: downloads and verifies the full source archive and extracted APK.
- `.github/workflows/analyze-apk.yml`: extracts the APK, enumerates its complete APK entry list, runs apktool, extracts DEX and IL2CPP native files, and scans Unity/network indicators.
- `.github/workflows/analyze-client.yml`: separately extracts/decompiles client code and IL2CPP metadata for static analysis.

## Map-transfer investigation implications

The correct full-size APK identity is now established by the Actions log and checksum. The previous ~48 MiB artifact is a derived Unity script-bundle analysis output, not the original client package. For transfer analysis, use the APK with SHA-256 above as the binary provenance anchor, and correlate any extracted/decompiled `TransferMod`, `ConfScene`, `SceneMod`, `PatchHost`, and `CSTransfer` files to this APK hash before drawing conclusions.

## Download limitation

An attempt to download the 4.036 GB Actions snapshot through the GitHub artifact-download connector failed. This report therefore records verified metadata and workflow log evidence; it does not claim that the entire 4 GiB artifact was locally downloaded in this session. No code or runtime behavior was changed.
