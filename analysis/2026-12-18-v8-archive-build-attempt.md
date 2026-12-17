# v8 archive-based Android build attempt

- Date: 2026-12-18
- Source package: `zx-android-server-integration-resource-update-v8.zip`
- Source package size: approximately 7.3 MiB
- Workflow update commit: `02eb5a68caa16dc6d0252edc4f2357478dc73dfa`
- Workflow run: [50142132187](https://github.com/wans0heng/jggj/actions/runs/50142132187)

## Changes

Updated `.github/workflows/build-zx-android-server.yml` on branch `zx-android-server-standalone` to extract the uploaded v8 archive into the checkout before .NET restore/build. The workflow verifies the Android app, game core, and protocol project files are present after extraction. The archive path is included in push path filters.

## Verification

- Local static integration checks: 32/32 passed.
- Workflow was triggered by the workflow-file commit.
- GitHub Actions run completed with failure before any job steps were reported. The job has an empty steps list, so there is no compiler output and no evidence that a runner executed the build.
- No APK was produced. This is not a C# compile failure and must not be reported as one.

## Next action

Resolve GitHub Actions runner allocation/availability for this private repository, then rerun the workflow. Once a runner executes, address any actual restore, test, or Android packaging errors from its logs.
