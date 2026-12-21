# 2026-12-21 main quest successor-chain regression

## Scope
Branch: `server-0.5.17-protocol-repair`

## Code change
- Extracted the main-quest successor index construction into `QuestCatalog.buildNextMainQuestIndex`.
- The rule remains source-order first-child-wins, matching the existing source-dictionary behavior. Main quest rows only (`type == 1`) participate; rows without a positive `preQuest` are ignored.
- Runtime `nextOf(sn)` continues to read the same index. No quest IDs or target types are hard-coded into runtime behavior.

## Regression coverage
- Synthetic consecutive-chain test: 10001 -> 10002 -> 10003 -> 10004; a side quest is excluded.
- Bundled-asset regression test reads the actual `quests.tsv.gz.b64` and `quest_rewards.tsv.gz.b64`, decodes Base64 + GZIP, parses the source rows, and asserts:
  - `next[10001] == 10002`
  - `next[10002] == 10003`
  - `next[10003] == 10004`

## CI results
All three workflows completed successfully for code commit `2cd5e30a2bb8b36b8ccc691db1d3b3b24777e97e`.

- Android Test Server CI — success; full unit test suite, including the bundled-asset successor-chain test, passed; debug APK build and equipment-data verification passed: https://github.com/wans0heng/jggj/actions/runs/50718242347
- Android test server validation — success; unit tests and debug APK assembly passed: https://github.com/wans0heng/jggj/actions/runs/50718242361
- Signed APK build and release publication — success: https://github.com/wans0heng/jggj/actions/runs/50718242337

## Conclusion
The checked-in bundled quest configuration does contain the expected main-quest successor chain 10001 -> 10002 -> 10003 -> 10004. The suspected missing `preQuest` link from 10002 to 10003 is not reproduced by the source-asset regression test.

This confirms the catalog configuration and successor-index logic under unit tests. It does not prove a real client session completes the quest handoff; device-side gameplay and server logs are still required to validate the runtime protocol exchange.
