# Quest lifecycle synchronization unification

## Change

Commit: a8a1bf21e07e635271e5d4e60ba936d68d1dc21d

The initial scene-entry bootstrap previously sent the full quest snapshot in this order:

1. SCUpdateQuestChain (32814)
2. SCQueryQuestList (32802)
3. SCUpdateQuest (32807), when an active quest exists
4. SCUpdateQuestGoal (32806), when an active quest exists

The quest-submit transition previously sent only 32807 and 32806 for the next quest. This meant the first quest was initialized with a fuller client-facing state than later quests.

A shared sendQuestSnapshot() routine now emits the same sequence both during initial scene entry and after a successful quest handoff. The current task's type, goal, and progress remain sourced from QuestCatalog and the persisted quest state; objective types are not rewritten.

## Scope and limits

- This aligns server-to-client quest state synchronization across initial entry and every main-quest transition.
- It does not change task prerequisites, goal definitions, rewards, NPC matching, or the database state machine.
- It does not establish that the user's live-client issue is fixed. Device-side confirmation is still required.
- The change was committed to server-0.5.17-protocol-repair only; main was not modified.

## Verification

- Source inspection confirmed the previous asymmetry between initial bootstrap and submit transition.
- A GitHub Actions run for this new commit was not yet visible when this note was written. Do not treat earlier runs for commit 3f07d77ca34d28e7e7a0d008216d1bd5f48aa2f8 as validation of this change.
