# 2026-12-17 — Test server v0.5.12 build and release verification

Branch: `server-0.5.2-client-test-gateway`
Build workflow run: 50021490263
Build commit: `d4597a08a59eb2bf17339f9c1fd2d8c47e20ff8f`
Workflow: `.github/workflows/build-test-server-app.yml`

## Build result

GitHub Actions completed successfully:
- checkout: success
- Java setup: success
- Gradle setup: success
- permanent signing key create/restore: success
- build APK with permanent signature: success
- versioned APK filename: success
- publish APK as Release asset: success
- Actions artifact upload: skipped because repository artifact quota is exhausted (not a build failure)

## Published APK

- Release tag: `testserver-v0.5.12`
- Asset: `zx-test-server-app-0.5.12.apk`
- Size: 901,826 bytes
- SHA-256 (GitHub Release asset digest): `9089be5708f3ce09eb0d50d1b783465d719861d730a03eb5d53263be0804bf5f`
- Download: https://github.com/wans0heng/jggj/releases/download/testserver-v0.5.12/zx-test-server-app-0.5.12.apk
- Release page: https://github.com/wans0heng/jggj/releases/tag/testserver-v0.5.12

Gradle config at the build commit declares:
- applicationId `net.zxgl.testserver`
- minSdk 26
- targetSdk 30
- versionCode 45
- versionName `0.5.12`

## Source-level inclusion checks

The source at the build branch was re-read after the build and confirms:
- CSLogin and role message handling remains in place.
- SCInitRoleDetailData 30210 now calls `scInitRoleDetail()`, which emits a non-empty bag at outer field 1 and UseInfo at outer field 10.
- Candidate configured item SN 203480 is encoded with required DItem SN/Num fields.
- CSGetMagicInfo 32901 is handled and returns SCGetMagicInfo 32902 using the candidate initial skill record.
- Explicit protobuf bool helper is present and role-enter hosting-server flag is written as false.

## Verification boundary

The build and Release asset publication are confirmed by GitHub Actions and Release metadata. The APK binary was not downloaded and independently unpacked in this verification pass; the digest above is the digest published by GitHub Release metadata.

No Android device runtime log has yet confirmed:
- server service starts and binds 8787/19011/19012;
- client HTTP login succeeds;
- TCP 30101/30201/30207 messages are received;
- client accepts 30210 and 32902;
- role enters scene and reaches playable state.

Next: install v0.5.12 alongside the original/patched client, start the test-server service first, then capture the server log for the first login attempt. Treat the first missing/unexpected message ID as the next protocol target.
