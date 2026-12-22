# 2026-12-22 — Ordinary-line isolation CI verification

## Verified source revision

- Branch: `server-0.5.17-protocol-repair`
- Source commit: `900a3a5dc937377dc28ebfaccd9a2fcf89d0258d`
- No changes were made to `main`.

## CI results

All three workflows targeting the exact source commit above completed successfully:

| Workflow | Run ID | Result |
|---|---:|---|
| Android test server validation | 50967377807 | success |
| Build Android Test Server App | 50967377863 | success |
| Android Test Server CI | 50967377858 | success |

The validation workflow completed unit tests and assembled the debug APK. The main CI workflow passed protocol contract regression, web registration regression, the full unit test suite, debug APK build, equipment attribute projection verification, and functional item subset verification.

The signed APK workflow completed permanent-signature APK build, packaged equipment attribute projection verification, versioned APK naming, and Release asset publication. Actions artifact upload was skipped because repository artifact quota is exhausted; this did not prevent Release asset publication.

## APK artifact

- Version: `0.5.48`
- Version code: `100`
- Asset: `zx.server0.5.48.apk`
- Release: https://github.com/wans0heng/jggj/releases/tag/testserver-v0.5.48
- APK: https://github.com/wans0heng/jggj/releases/download/testserver-v0.5.48/zx.server0.5.48.apk
- SHA256: `afec9c8a2144566eafd543dea786e01b01472358a926b638ebf38c90f35b92ea`

## Current ordinary-line behavior

- 60043/60044 returns the current scene and a single ordinary line summary on page 0; lineCount is 1 and the requested page is echoed.
- 60099/60100 returns the single ordinary line summary.
- The summary reports lineNum=1 and LIGHT_LOAD=1. isPkLine is omitted and therefore defaults false.
- The server does not advertise configured subline capacity as live lines.
- No second ordinary line is activated.
- A selected-line request payload for the client's switch-line operation remains unverified; do not treat an unverified request as a successful line switch.
- Dungeon instance identity remains separate from ordinary line identity.

## Isolation coverage and limits

The source changes carry line identity through online peer visibility and enter/leave/message broadcasts, monster runtime lookups and combat broadcasts, and shared ground-drop visibility/persistence. Existing automated tests pass, including the line-scoped monster runtime and shared-drop isolation coverage.

This CI result is not a real-device proof of line switching, nor proof that a second ordinary line is safe to activate. The next verification should use a client log covering 60043, 60044, 60099, 60100 and scene entry, followed by real-device visibility/drop/combat checks on the currently supported line 1. Only after the client switch request layout and second-line lifecycle are established should line 2 be enabled.

## Scope

No task-system, item-system, or equipment business-logic changes were made as part of this line verification. The `main` branch was not modified.
