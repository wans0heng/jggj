# Teleport popup localization and client-side gate audit

Date: 2026-12-22
Branch: server-0.5.17-protocol-repair

## New evidence from uploaded source.zip

Searching all C#/TSV source files for the literal phrase "副本内不能传送" returned no exact match. The original localization table contains key 121146 with Chinese text "当前场景不能传送" ("Cannot teleport in the current scene"). It also contains distinct keys for swimming (3003) and team-following (3038).

Therefore the user's paraphrase "副本内不能传送" should not be treated as the exact client string. The observed warning is more accurately investigated as the generic current-scene teleport restriction.

## Scene config evidence

The original conf_Scene.tsv has separate columns for type, gameplayType, enterDungeon and isTransfer. Scene 301 (河阳城) has type=1, gameplayType=0, enterDungeon=1 and isTransfer=1. Scene 1003 (首领挑战1003) has type=2, gameplayType=6, enterDungeon=0 and isTransfer=0.

This proves enterDungeon is not a reliable proxy for "currently in a dungeon". Scene 301's source row explicitly marks it transferable.

## Kotlin server evidence

The current GameTcpProtocolServer 30366 handler:
- reads field 1 as transferType and repeated field 2 as target scene list;
- validates the target scene against SUPPORTED_MONSTER_SCENE_SNS and sceneMonsterSpawnIndex;
- sends 30367 on rejection;
- does not check the current scene's conf_Scene.isTransfer value.

Consequently, the current-scene warning may be raised client-side before 30366 is sent. If 30366 is sent, the server can reject for unsupported target/spawn data; that is a separate failure and must be distinguished by logs.

## Important original-source limitation

The archive contains the decompiled C# game server, protocol definitions and configuration tables. It does not contain the Unity client implementation of the teleport UI gate. Searching for the localized message yields the localization key but not the code that decides when to show it. No client-side condition can responsibly be patched from this archive alone.

## Next decisive diagnostic

Capture a log from immediately before tapping the teleport item until after the popup:
- No outgoing 30366: local client gate; investigate the client scene state and config loading for current scene 301.
- Outgoing 30366 plus incoming 30367: server target validation; inspect type, target scene, supported-scene membership and spawn index.
- Outgoing 30366 followed by 60001: server transfer succeeded; investigate client-side transition/UI state.

No server bypass was added. Real dungeon restrictions remain intact.
