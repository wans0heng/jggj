# 2026-12-21 main quest successor-chain regression

## Scope
Branch: `server-0.5.17-protocol-repair`

## Code change
- Extracted the main-quest successor index construction into `QuestCatalog.buildNextMainQuestIndex`.
- The rule remains source-order first-child-wins, matching the existing documented source-dictionary behavior. Main quest rows only (`type == 1`) participate; rows without a positive `preQuest` are ignored.
- Runtime `nextOf(sn)` continues to read the same index. No quest IDs or target types are hard-coded into runtime behavior.

## Regression coverage
- Added a synthetic consecutive chain test for 10001 -> 10002 -> 10003 -> 10004, while confirming a side quest is excluded.
- Added a bundled-asset test that reads the actual `quests.tsv.gz.b64` and `quest_rewards.tsv.gz.b64` files, decodes Base64 + GZIP, parses the source rows, and asserts the configured successor chain.
- The bundled-asset test is the authoritative check for the packaged source configuration. Its result must be taken from the GitHub Actions run below; it has not been treated as passed before CI completes.

## Current validation
Commit: `2cd5e30a2bb8b36b8ccc691db1d3b3b24777e97e`

- Android Test Server CI: queued — https://github.com/wans0heng/jggj/actions/runs/50718242347
- Signed APK build: queued — https://github.com/wans0heng/jggj/actions/runs/50718242337
- Android test server validation: queued — https://github.com/wans0heng/jggj/actions/runs/50718242361

## Limits
This is source-configuration and unit-test validation only. It does not prove a real client session completes the quest handoff; device-side logs and gameplay confirmation remain required.
