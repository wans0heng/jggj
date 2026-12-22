# 2026-12-22 — Build provenance and release-tag verification

## Successful build run

Workflow run 50979635335 completed successfully:
- workflow: Build Android Test Server App
- branch: `server-0.5.17-protocol-repair`
- head SHA: `2d2d55abb06af0b27fe881d7113821861db0ab6c`
- build/signing, equipment projection verification, versioned APK naming, and release publishing steps all succeeded.
- CI run 50979635246 also completed successfully and uploaded artifact `zx-server-1020` (2,181,070 bytes).
- validation run 50979635266 completed successfully.

## Critical provenance discrepancy

The branch build configuration currently declares:
- versionCode 100
- versionName 0.5.48

However, GitHub ref `refs/tags/testserver-v0.5.48` still resolves to commit:
`80385e8f6719aac6ed9471ce919396eb6bda156d`

It does **not** resolve to the successful build's source commit:
`2d2d55abb06af0b27fe881d7113821861db0ab6c`.

The release metadata also reports target_commitish `main`. Therefore the successful workflow proves an APK was built from the feature branch, but the human-facing version tag does not reliably identify that source commit. Do not present the existing v0.5.48 release URL as a provenance-verified artifact for this fix.

## Safe next action

Before distributing a permanent-signed APK, publish it under a unique version/tag or immutable asset identity tied to the feature-branch commit. Do not move or rewrite the existing tag, and do not modify `main`. The CI artifact `zx-server-1020` is a separate debug-signed test artifact and must not be confused with the permanent-signed release APK.

## Runtime status

Build and automated tests passed. No evidence yet that a device installed this build or that the client-side 203310 transfer gate has been resolved. No runtime code changes are made by this report.
