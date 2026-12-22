# Source ZIP comparison: equipment refresh and map transfer

Date: 2026-12-22
Repository: wans0heng/jggj
Branch: server-0.5.17-protocol-repair
Scope: uploaded `源码.zip` compared with Kotlin server implementation. No changes to main.

## Source archive inspected

The uploaded archive contains the decompiled C# server and protocol sources, including:
- `源码/ZxProtocol/Messages/CSPutOnEquipment.cs`
- `源码/ZxProtocol/Messages/SCPutOnOrTakeOffEquipment.cs`
- `源码/ZxProtocol/Messages/DEquipCommon.cs`
- `源码/ZxProtocol/Messages/CSTransfer.cs`
- `源码/ZxProtocol/Messages/TransferType.cs`
- `源码/ZxGame/Build60001.cs`
- `源码/ZxGame/Scene.cs`

The source archive's C# server implementation is treated as a comparison reference, not as proof that every gameplay behavior is authoritative or complete.

## Equipment refresh finding and fix

The Kotlin put-on path resolves the requested client slot (for example 11) through `EquipmentPositionCatalog`, persists that client slot ID, and later serializes the human model.

The model serializer previously applied `slotId * 10 + 1` again. This is inconsistent with the Kotlin persistence contract: persisted client slot 11 became model slot 111, while the model template uses 11, 21, 31, 41, 51, 61, 62, and the other explicit client slot IDs.

The C# `Build60001.HumanModelBytes` multiplies by 10 + 1 because that implementation's `EquipSnapshot` keys are equipment position types (1..6), not already-resolved client slot IDs. The two implementations therefore have different internal key contracts. Copying that conversion literally into Kotlin was incorrect.

Fix committed:
- `f47e60ecaf177a5b9df7fddb081d6a6f9aefdb2d`
- Human-model lookup now keys directly by persisted client slot ID.

This addresses the identified empty-model-slot bug. It still requires a new APK and in-game verification for immediate model refresh, take-off, and relog restoration.

## Transfer finding and fix

The uploaded C# protocol enum defines:
- 1 = `WORLD_MAP_TRANSFER`
- 2 = `TELEPORTER_TRANSFER`
- 4 = `SWITCH_LINE_TRANSFER`
- 5 = `SPECIAL_SCENE`
- 6 = `KEEP_ON_SCENE`
- 7 = `COUPLE_WEDDING`
- 10 = `TREASURE_TRANSFER`
- 11 = `PAID_TRANSFER`
- 12 = `FOLLOW_TEAM_LEADER`

The C# `Scene.HandleTransfer` explicitly documents and reads `TargetList[0]` as target scene SN for both world-map transfer (1) and teleporter transfer (2). It does not establish that switch-line type 4 uses the same layout. Type 4 must not be treated as a scene SN.

The Kotlin policy previously accepted only type 1, so a valid teleporter transfer type 2 was rejected before scene validation. Updated policy accepts types 1 and 2, while continuing to reject 4/5/etc. Both accepted types still require a supported target scene and verified spawn data before switching.

Fix commits:
- `6e8db94ca09a3c0337ef9bff6d8244c0a6837c55` — accept teleporter transfer target
- `93027acf95e572a2ff551238f6a4c7e1d3b92191` — tests for type 1/2 acceptance and type 4/5 rejection

This removes one known false rejection. It does not prove every map-transfer item uses type 2 or that every target scene is currently supported. Verify with a fresh client log showing request type, target list, and server response.

## CI and test status

At report creation, no GitHub Actions runs were returned for push commit `93027acf95e572a2ff551238f6a4c7e1d3b92191`. The new tests have been committed but are not yet CI-verified. Do not install this as a confirmed fixed build until Actions succeeds and a fresh APK is produced.

## Scope boundaries

- Only branch `server-0.5.17-protocol-repair` was changed.
- `main` was not modified.
- No task, item catalog, or unrelated equipment gameplay logic was changed.
