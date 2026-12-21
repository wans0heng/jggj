# 2026-12-21 transfer CI and opening quest-chain audit

## Scope
Branch: `server-0.5.17-protocol-repair`
Audited source head: `39b96347c37848c8cfbc94a2510556781973d9d1`

## World-map transfer
- The original client contract is `CSTransfer` message 30366; `WORLD_MAP_TRANSFER=1` carries the target scene SN as the first repeated int32 in field 2.
- `MapTransferPolicy` only reads field 2 for type 1. Types 2, 4 and 5 are not reinterpreted as world-map transfers.
- Supported destination scenes remain 301-306 and must also have verified monster spawn data loaded.
- The server now checks role existence and a configured entry point before broadcasting peer leave or mutating session/database scene state. A missing prerequisite returns 30367 without changing the scene.
- Destination entry coordinates are still not independently verified against the original `conf_Scene.enterPoint` blob. Do not treat them as proven source coordinates.
- Device-side evidence is still required to establish whether a map click sends 30366 and whether the client accepts the resulting 60001 scene-enter message.

## Opening main quest
- The checked original-client report establishes 61201 NPC dialog fields (NPC spawn ID, plot ID, step), with END step 2 required for NPC-dialogue progression.
- Quest 10001 is auto-started as UNDERWAY; its configured NPC is 30111001.
- The source quest/reward TSV parser and tests are present. QuestCatalog includes source rows and rewards, while the first opening main-quest chain evidence covers 10001 onward.
- The current `scUpdateQuestChain()` emits fields 1..6 and 8 with hard-coded values (field 1 = 1001; field 8 = 1). The inspected repository analysis material does not establish the original values or full schema for this packet. No replacement values should be guessed. This remains an explicit protocol gap.

## CI result for transfer fix
GitHub Actions run: 50714313437
Commit: `39b96347c37848c8cfbc94a2510556781973d9d1`
- `Run unit tests and assemble debug APK`: success
- `Upload debug APK`: success
- Artifact: `zx-test-server-debug`
- Artifact size: 1,741,400 bytes
- Artifact SHA-256: `616a8868cd3ced535d63fe2b25a7f1e9545a8d82bd012f457b15a408e5b7b961`
- Artifact URL: https://api.github.com/repos/wans0heng/jggj/actions/artifacts/17401637620
- At audit time, the final post-checkout cleanup step was still running; the build/test and artifact upload steps had completed successfully.

## Remaining verification
1. Capture server logs from an actual world-map click: confirm inbound 30366, type, target scene, and acceptance/rejection reason.
2. Confirm client-side transition after server 60001.
3. Recover the exact original `SCUpdateQuestChain` payload/schema before changing the current hard-coded chain packet.
4. Verify scene 301 entry coordinates against a trustworthy decoded source or device-side behavior.
