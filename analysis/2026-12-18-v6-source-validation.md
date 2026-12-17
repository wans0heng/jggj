# v6 source validation — 2026-12-18

## Local source package

- Archive: `zx-android-server-integration-resource-update-v6.zip`
- Size: approximately 7.6 MiB
- Archive entries: 2,794
- Extracted workspace files: 2,239
- SHA-256: `2fdc600d8cff2bf9b1369be472cb3ac698aa61e5f82b94747c738e838d665b80`

## Static validation

Executed `python tests/branch_integration_static_checks.py` from the extracted local workspace.

Result: **26/26 checks passed**.

The checks cover login/session gates, ticket validation, role ownership, persisted role listing, Android shutdown behavior, ARM64 packaging configuration, resource update aliases, HTTP HEAD/range behavior, path traversal/symlink rejection, and real-file manifest hashing.

## Build status and limitation

No .NET SDK or Android SDK is available in the local build environment, so this validation is not a C# compilation or APK build.

The complete local integration source archive is not yet present in the GitHub branch `zx-android-server-standalone`. The branch's current Android host project remains a shell without a `ZxGame` project reference. The previous Actions run `50135843030` failed before executing any steps (job had no runner assignment and no step logs).

Therefore no new v6 APK is claimed or published by this report.
