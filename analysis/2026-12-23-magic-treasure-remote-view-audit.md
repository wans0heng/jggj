# 2026-12-23 — Magic treasure attributes in remote character views

## Scope
Trace the current Kotlin scene-peer path and available server-side role-view evidence for whether another player receives a magic treasure's DMagicWeaponInfo, including BloodRefineList.

## Verified current-branch behavior

1. `GameTcpProtocolServer.scHumanModel(roleId)` serializes equipped model slots, including slot 311. Each slot entry contains field 1 model slot ID, field 2 occupied state, field 3 item instance ID, field 4 item SN, field 5 refine level, and field 6 slot setting type. This is a DHumanModel appearance/equipment-slot snapshot; it does not serialize a DItem or DMagicWeaponInfo.
2. `scRoleEnterScene(...)` places `scHumanModel(roleData.id)` into the entering role's scene-role structure. `ScenePeerProtocol.encodeRole(...)` does the same for 60003 peer enter-view snapshots.
3. `broadcastPeerEnter` and `sendScenePeers` only send `ScenePeerProtocol.enterView` payloads. No `dItemBytes`, `dMagicWeaponInfoBytes`, or item detail payload is appended.
4. The 60025 model refresh uses `scHumanModel(roleId)` too. It refreshes appearance, not magic treasure detail.
5. `dMagicWeaponInfoBytes(roleId, itemId)` builds the owner's own item detail snapshot. BloodRefineList lookup must use the item's owner role ID. The ownership guard in `GameDatabase.magicWeaponBloodRefine` is not inherently a viewer-ID restriction; the risk is a caller passing viewer ID instead of owner ID.

## Conclusion

- Other players receive magic treasure slot appearance and item identity in current 60001/60003/60025 model payloads.
- These model payloads do not contain BloodRefineList, so this path cannot show numerical blood-refine attributes.
- This does not prove the client lacks a separate inspect/detail request. No authoritative request/response schema or handler for separate role inspection has yet been located in the current branch.
- Do not append DMagicWeaponInfo to DHumanModel or invent a new message ID/field. That would be an unsupported wire-contract change.

## Transfer boundary

A scan of current `GameDatabase.kt` found no generic player-to-player inventory transfer implementation. It contains currency-only securities trade settlement and union-auction mail outbox handling; neither proves generic item transfer. No cross-role migration of `role_data.magic_weapon_blood_refine` is implemented or claimed.

If a verified item-transfer path changes owning role while preserving item instance ID, it must move the per-item BloodRefine JSON entry transactionally from old owner's role_data to new owner's role_data, with rollback, reconnect, and new-owner read tests.

## Required next evidence before implementation

1. Extract exact client message ID and protobuf schema for role inspection / inspect-equipment from client protocol registry and handler.
2. Trace the client consumer that reads inspected DItem and DMagicWeaponInfo.
3. Confirm whether inspect responses carry DItem.Info (including field 8 BloodRefineList) or use a separate item-detail response.
4. Implement exact server request/response using target role ID for ownership lookup, then add a two-role integration test.
5. Keep appearance synchronization (60003/60025) separate from item-detail synchronization.

## Validation

Source audit only. Remote numerical attribute display has not been fixed or tested in-game.


## Follow-up: current APK metadata and runtime-bundle cross-check

A second pass compared the checked-in current-APK extraction artifacts rather than relying on the legacy C# protocol source:

- `analysis/client-protocol-message-schemas.txt` reports `SCInitRoleDetailData` not found in the current APK dump/metadata.
- The same extraction has no declarations for `DItem`, `DItemBag`, `DMagicWeaponInfo`, `BloodRefineList`, `CSMagicWeapon*`, or `SCMagicWeapon*`. Its focused type inventory contains generic protobuf abstractions and unrelated data types, not the legacy item-detail protocol family.
- `analysis/client-runtime-payload-inspection.md` covers 2,247 Unity bundles. The magic-treasure UI bundles are present, but the inspected bundles expose no TextAsset/MonoScript/MonoBehaviour detail objects from which a role-inspect request or item-detail consumer can be recovered.
- The symbol `GetRoleInfoListCallback` found in metadata belongs to the `WMOnePlugin` Android Java bridge (redeem-code/user-role lookup); it is not evidence of the in-game inspect-player protocol.

This is stronger evidence that the current APK extraction does not contain the legacy C# message names, but it is still not proof that the live client has no inspect path: code may be supplied by another native/runtime component or a non-extracted asset. The current metadata does not provide a safe numeric request ID or response schema.

### Implementation gate

Do not implement remote blood-refine display by sending legacy `DMagicWeaponInfo` based only on the C# protocol source. First obtain a client-side runtime trace of the actual inspect action (outbound message ID and bytes, inbound message ID and bytes), or the exact generated message class/schema from the runtime component that owns it. Then bind the response's item instance to its owning role and read BloodRefineList under that owner ID. Keep peer appearance updates separate.

### Build validation update

For branch HEAD `6da74d345f71312e36817bd052e425585873713b`, the three workflows `51201707464`, `51201707446`, and `51201707410` all completed successfully. The versioned release `testserver-v0.5.63` was updated to that exact commit. This validates build/package and CI only; it does not validate remote inspect behavior in-game.
