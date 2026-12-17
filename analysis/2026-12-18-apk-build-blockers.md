# APK build attempt and blocking evidence — 2026-12-18

## Actions taken

1. Added `.github/workflows/build-zx-android-server.yml` to the repository default branch so GitHub exposes the manual `workflow_dispatch` control. Commit: `b6b7587270c95e861b91288d6fc5f890f31c53e2`.
2. Triggered workflow run #69 on `zx-android-server-standalone`: run `50135843030`.
3. Re-ran the failed job once (attempt 2).

Run URL: https://github.com/wans0heng/jggj/actions/runs/50135843030

## Runner result

Both attempts ended before any workflow step ran. The GitHub Jobs API returned:
- `steps: []`
- `runner_id: 0`
- `runner_name: ""`
- `runner_group_id: 0`

The job log endpoint returned no log object. This is not evidence of a source compilation error; GitHub did not assign a runner. A fresh build could not start.

## Critical source mismatch discovered

The `zx-android-server-standalone` branch currently contains only the Android host shell. Its `ServerRuntime.cs` explicitly reports:

`Host service active — game core not integrated`

and logs that the game core is not integrated. Its `Zx.Android.Server.App.csproj` has no `ProjectReference` to `ZxGame`, and the branch tree has no `ZxGame` project.

The current C# game server and resource-update integration are in the local integration workspace/archive `zx-android-server-integration-resource-update-v5.zip`, not in the GitHub build branch. Therefore, even if the current branch built successfully, that APK would be only a host shell, not the integrated game server. Do not distribute it as the requested game-server APK.

## Local build environment

The current build container has Java but no `dotnet`, Android SDK, Gradle, or ADB. Network DNS is unavailable, so installing .NET/Android workloads from this container is not possible.

## Next required steps

1. Transfer the complete local integration source tree (including `ZxGame`, `ZxProtocol`, `ZxGateway`, `ZxTools`, tests, and Android app) into a buildable GitHub branch or another connected CI build context.
2. Ensure the app project references `../ZxGame/ZxGame.csproj` and packages the actual server data assets.
3. Run CI on an available GitHub runner, verify the APK contents and SHA-256, and only then publish the APK.
4. Run an Android device/emulator smoke test before claiming game login/selection works.

## Existing APK releases

Older release assets exist, but their source/version relationship to the current local integration has not been verified. They are not presented as a build of the v5 integration.
