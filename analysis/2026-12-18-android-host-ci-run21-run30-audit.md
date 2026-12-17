# Android standalone host CI status (2026-12-18)

## Confirmed successful build

Workflow run **50098375420** (Build #21) completed successfully on commit
`c3bf88972caa381ef6608223032a40d410bfb9e4`.

The job steps confirm that the following all completed:
- Checkout
- .NET 10 setup
- Java 17 setup
- Android workload installation
- Restore
- arm64 APK publish
- signed APK discovery
- GitHub Release asset publication

Release: https://github.com/wans0heng/jggj/releases/tag/zx-android-server-0.1.0-build-21

Asset:
- `net.zxgl.gameserver-Signed.apk`
- Size: 3,815,850 bytes
- SHA-256: `56fee003086e429795359bc75f32fed313c60836d91059c09e84daf743d0e006`

This proves that the earlier Host-only revision could be packaged as an arm64 APK. It does **not** prove that the app starts on a physical device or that the game server core is integrated.

## Later failed run

Workflow run **50100130321** (Build #30), commit
`f5db93245c88cf980b0cae8884957b2beae3cd5f`, attempt 2, completed with failure.

Observed metadata:
- Job conclusion: failure
- Job started: 2026-12-17T16:25:39Z
- Job completed: 2026-12-17T16:25:41Z
- GitHub check run reports one annotation.
- The Actions job endpoint returned `steps: null`.
- The available job-log fetch did not return a usable log.
- No Release with tag `zx-android-server-0.1.0-build-30` exists.

The approximately two-second interval and missing step data are consistent with a failure before ordinary workflow steps were recorded, but do not establish its cause. Do not label this a C# compile failure without the annotation or runner log.

## Workflow configuration check

At branch `zx-android-server-standalone`, the workflow file
`.github/workflows/build-zx-android-server.yml` already declares:
- push trigger for app/workflow changes on this branch
- pull_request trigger
- `workflow_dispatch`
- `ubuntu-latest`
- .NET 10, Java 17, Android workload
- arm64 APK publish and GitHub Release upload

Therefore adding `workflow_dispatch` is not a missing fix. The next diagnostic should retrieve the single check-run annotation for check ID `154471184687` or inspect the raw Actions attempt logs in the GitHub UI. Avoid speculative source edits or repeated blind reruns.

## Current branch state and limitations

The branch head observed during this audit is
`e14a0de975f16fd4c206da984dec8cda67cbf747`, a documentation commit whose parent is the Build #30 commit.

The Build #21 APK is a historical build from commit `c3bf889...`; it is not a build of the current branch head. The current app remains a Host shell. The actual `ZxProtocol` and `ZxGame` source projects are not present in this branch, and no real login/character/world-entry runtime test has been demonstrated.
