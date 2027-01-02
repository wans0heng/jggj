# 2027-01-02 — Player-target DOT gate and session ownership

## Confirmed source state

- `GameTcpProtocolServer.handle()` owns mutable per-connection role state: `currentHp`, `currentMp`, `maxHp`, `maxMp`, `isDead`, `stateLock`, and that connection's `output`.
- `onlinePeers` contains published snapshots (`OnlinePeerState`), not authoritative mutable HP/MP state.
- The monster-AI damage path applies player damage inside the owning session closure, under `stateLock`, then sends `SC_UPDATE_HP` and `SC_MAGIC_EFFECT` to the target and broadcasts to nearby peers. Lethal damage additionally sends `SC_ROLE_DEATH`.
- The player-target guard in the skill handler rejects an `onlinePeers` role target before MP consumption and intrinsic treasure cast EXP, with reason `player_target_requires_explicit_pvp_validation`.
- Scene role serialization currently writes `EPKMode.PEACE` (field 13, value 1) for every role.
- `broadcastPeerMessage` uses the target role's current published scene/line/position and sends to nearby peers; it does not itself authorize PvP.

## Consequence

The current protocol server advertises PEACE mode and deliberately rejects player targets. Implementing player Aura DOT now would bypass the existing PvP gate. It is not correct to treat an arbitrary role ID as a legal combat target or to mutate another session's `OnlinePeerState` snapshot.

## Safe implementation boundary

Before player DOT:
1. Identify the original client's authoritative PK-mode configuration and wire update/request message.
2. Persist or otherwise authoritatively track each role's PK mode on the server.
3. Add a target authorization predicate that checks scene, line, range, self-targeting, party/faction rules and both roles' PK states before MP cost, cast EXP or damage.
4. Dispatch damage to the target's owning session state; mutate HP/MP and death state only there (under that session's state lock), then publish a fresh `OnlinePeerState` and send the same HP/effect/death messages used by the existing monster-AI player damage path.
5. Add two-client tests for PEACE rejection, legal PK damage, lethal DOT, disconnect during DOT, and Aura begin/end delivery.

## Explicit non-claim

This is a source audit only. No player-target DOT implementation or two-client device test is claimed. Monster-target type-8 DOT remains separate. Type 42 remains disabled until its client execution path is proven.

## Original client PK-mode protocol confirmation (2027-01-02)

The extracted original-client protocol map resolves the exact message IDs:

- `CSChangePkmode`: client-to-server ID **61304**, response ID **61305**.
- `SCChangePkmode`: server-to-client ID **61305**.
- Request payload: field 1 `pkModeSelected` (int32).
- Response payload: field 1 `result` (int32), field 2 `pkModeSelected` (int32).
- Scene role structure separately carries `pkMode` and `pkModeSelected`; these are not interchangeable.
- The protocol-map row is high-confidence same-name/same-module mapping: `61304 61305 CSChangePkmode SCChangePkmode`.

The server's `SourceProtocolContract` now records IDs 61304/61305 and their field numbers/names, with a dedicated `PkModeProtocolContractTest`.

The actual PK enum values, server-side change eligibility rules, cooldown/scene restrictions, and whether the mode change updates nearby observers are not yet verified. Do not accept arbitrary int32 values or enable player damage until those semantics are extracted from the original client and server behavior.

## Original SQLite PK configuration tables (2027-01-02)

A read-only audit of the original client SQLite found:

- `conf_PkMode`: `sn` values are bit flags, not a dense zero-based enum: **1, 2, 4, 8, 16, 32, 64**. Each row also has name/secondary-name text IDs, icon and color.
- `conf_PKModeSelected`: rows 1–8 map a selection SN to a `pkSn` bit flag and three eligibility flags: `isSect`, `isWhite`, `isRed`.
  - (1,1,1,1,1), (2,1,0,1,1), (3,16,1,0,1), (4,4,1,1,0),
    (5,32,0,0,1), (6,4,0,1,0), (7,2,1,0,0), (8,64,0,0,0).
- `conf_PkModeSet`: 14 rows with `available`, `initial`, `leaveSet`, `recorEvil`, `showEvil`, `evilPunish`, `protect`, `foeList`, `reduceEvilKilled`, `enemySearch`. `available` is also a bitmask (e.g. 15, 127, 111), not a boolean.
- `conf_PkEvilStrafe` defines evil/penalty bands and their related penalties.

Final correction after tracing the complete protection-settings UI path: `CSChangePkmode.pkModeSelected` is the `conf_PKModeSelected.sn` row ID (1–8), not the `conf_PkMode.sn` bit flag. `UI_MainProtectSetting.OnClickBtn_QueDingBtn` looks up `conf_PKModeSelected` from the three `isSect/isWhite/isRed` toggles and passes that row's `sn` to `HeroPKMod.OnCSChangePkmode`, which serializes it into request field 1. The row's `pkSn` is the actual PK-mode bit flag to apply to `DSceneRoleStruct.pkMode`. `UIItem_PKMode` separately displays the `conf_PkMode.sn` bit flags; do not confuse those display rows with the request's selected-row ID.

Still unresolved: the server's authoritative source and persistence for the selected protection row, the precise mapping of result message IDs to server rejection cases, the server-side PK switch cooldown and scene restrictions, and the complete player-target authorization checks. Keep player damage disabled until those are implemented and tested.

## Client runtime behavior and scene PK configuration (2027-01-02)

The extracted client IL adds the following behavior:

- `HeroPKMod.OnCSChangePkmode` sends `CSChangePkmode` with the selected `conf_PKModeSelected.sn` row ID (1–8); the row's `pkSn` supplies the actual mode bitmask. It refuses a no-op selection and enforces a local switch cooldown before sending (unless its internal force argument is set).
- `HeroPKMod.OnSCChangePkmode` treats a positive `result` as a localization/message ID to display; on zero it updates the local `pkModeSelected` and refreshes the local actor's `pkMode` from the role model. Thus response result is not a boolean success flag.
- `HeroPKMod.IsCanChangePKMode` consults the current scene's `ConfPkModeSet`, filters `conf_PkMode` rows by bitwise intersection with `ConfPkModeSet.available`, and blocks switching when the scene offers only one available mode. The server must enforce this too; client cooldown/UI checks are not authorization.
- `HeroPKMod.OnEnterScene` recalculates and sets `HeroMod.IsCanChangePkMode` from the scene configuration.
- `DSceneRoleStruct` field 13 is `pkMode`; field 24 is `pkModeSelected`. They are distinct values.

Original SQLite scene/config cross-reference:

- `conf_Scene.pkmode` is the key into `conf_PkModeSet`; `conf_Scene.hasPkLine` is a separate field.
- Public scenes 301–311 have `pkmode=11, hasPkLine=1`. Their `conf_PkModeSet.sn=11` row has `available=127`, `initial=1`.
- PK test scene 300 has `pkmode=4, hasPkLine=1`; config row 4 has `available=64`, `initial=64`.
- Instanced scenes such as 1003+ and 2001+ have `pkmode=2, hasPkLine=0`.

The current server scene-role serializer hardcodes `pkMode=1` (PEACE), and currently omits field 24 `pkModeSelected`. It also serializes faction as 1 and evil as 0 for every role. Before enabling non-peace modes, it must load the scene's PK set, persist both selected SN and resulting bitmask, populate fields 13 and 24, and represent the role's sect/white/red eligibility correctly. A generic "accept any selection" handler would be unsafe.


## Corrected request-value mapping from the PK UI call chain

The complete client call chain distinguishes two related but different values:

- `UIItem_PKMode.SetInfo` copies `ConfPkMode.sn` (mode bit flag) into the visible mode-list item; `UI_PkMode.GetScenePkModeList` filters these rows with `(conf_PkMode.sn & conf_PkModeSet.available) != 0`.
- `UI_MainProtectSetting.SetPKModeSelected` reads the three protection toggles and resolves a `ConfPKModeSelected` row.
- `UI_MainProtectSetting.OnClickBtn_QueDingBtn` passes that row's `sn` (field token `0x04002FD0`) to `HeroPKMod.OnCSChangePkmode`.
- `HeroPKMod.OnCSChangePkmode` serializes its argument into `CSChangePkmode.pkModeSelected` field 1.
- `ConfPKModeSelected.pkSn` (field token `0x04002FD1`) is the actual mode bit flag; `isSect/isWhite/isRed` are the three target-protection toggles.

Therefore the request value is the selected-row ID (1–8), and the server must resolve it to `pkSn` before updating role `pkMode`. Persist both the selected row ID and the resulting bit flag. The UI mode list's `ConfPkMode.sn` must not be sent in place of that row ID.

## PK enum and selected-row mapping (verified from original client IL)

The client `GOEGame.Message.EPKMode` enum contains these bit flags:

| EPKMode | Value |
|---|---:|
| PEACE | 1 |
| UNION | 2 |
| EVIL | 4 |
| FREE | 8 |
| WHITE_ONLY | 16 |
| NO_RED | 32 |
| ALL | 64 |

The original `conf_PKModeSelected` rows map the request's selected-row ID to the actual `pkSn` mode bit and target-protection toggles:

| selected row SN | pkSn / EPKMode | isSect | isWhite | isRed |
|---:|---|---:|---:|---:|
| 1 | 1 / PEACE | 1 | 1 | 1 |
| 2 | 1 / PEACE | 0 | 1 | 1 |
| 3 | 16 / WHITE_ONLY | 1 | 0 | 1 |
| 4 | 4 / EVIL | 1 | 1 | 0 |
| 5 | 32 / NO_RED | 0 | 0 | 1 |
| 6 | 4 / EVIL | 0 | 1 | 0 |
| 7 | 2 / UNION | 1 | 0 | 0 |
| 8 | 64 / ALL | 0 | 0 | 0 |

This confirms the correct server-side resolution contract:

1. Parse request field 1 as selected-row SN (1–8).
2. Load `conf_PKModeSelected` by `sn`.
3. Take `pkSn` as the actual `EPKMode` bit flag.
4. Load the current scene's `conf_PkModeSet.available`; reject unless `(available & pkSn) != 0`.
5. Persist both selected-row SN and actual mode bit; populate `DSceneRoleStruct.pkModeSelected` (field 24) and `pkMode` (field 13).
6. Apply `isSect/isWhite/isRed` as target-protection policy only after their target category semantics and role faction/white/red state have been verified.

The public-scene policy `pkmode=11` allows all seven modes (`available=127`); scene 300's set allows only `ALL=64`. The instance scene set with `available=1` allows only `PEACE=1`.

## Player death protocol reuse for DOT (2027-01-02)

Original client IL confirms `GOEGame.Message.SCRoleDeath` is message **61320** and the client handles it in `HeroDieMod.OnSCRoleDeath`. Its wire fields are:

- 1 `killerId` (int64)
- 2 `killerName` (string)
- 3 `killerType` (int32)
- 4 `type2CountList` (repeated)
- 5 `isEnemy` (bool)
- 6 `killerUnionId` (int64)
- 7 `freeReviveTime` (int32)
- 8 `loseExp`
- 9 `loseCopper`
- 10 `loseWuxun`
- 11 `saveExp`
- 12 `deadCount` (int32)

The original server method `HostingServer.CommonRevive.BuildRoleDeathMsg` constructs this same message from the killer object and death context. The current test server's `scRoleDeath(spawn,count)` sends fields 1,2,3,7,12 and uses killerType=2 for monsters. A player killer should use the actual killer role ID/name and the HUMAN object type (1), but only after the PK authorization path is implemented. This gives us a verified death-notification route; it does not by itself authorize PvP.

Player HP/MP are mutable inside the target's own TCP session and are persisted by `database.saveRoleProgress` when that session is finally removed. Existing monster-AI player damage mutates them under that session's `stateLock`, sends `SC_UPDATE_HP` and `SC_MAGIC_EFFECT`, and on lethal damage sends `SCRoleDeath` (61320). A DOT worker must dispatch a command to the target session and reuse that same path; it must not mutate `OnlinePeerState` snapshots.

## PK mode switch cooldown source

The client IL resolves `HeroPKMod.PKMODE_SWITCH_CD` through the original config key `PKMODE_SWITCHE_CD` (the source spelling includes the extra “E”). The original SQLite `conf_Param` row is `('PKMODE_SWITCHE_CD','10')`. The client uses this value in its local mode-switch cooldown, so the server-side enforcement should use **10 seconds / 10,000 ms**, not an invented default.

## PK switch eligibility rules from client runtime

`HeroPKMod.IsCanChangePKMode` applies two source-verified gates before presenting the mode choices:

1. If `conf_PkModeSet.protect` is enabled, require `roleLevel > ActorParams.ProtectLv`; otherwise return message ID **109910**. `ActorParams.ProtectLv` is loaded from a global client config key (being resolved separately); it is not proven to be `conf_Scene.levelLimit`.
2. Build the scene's allowed mode list from the `conf_PkModeSet.available` bitmask. If the resulting list has exactly one entry, switching is unavailable and the client uses message ID **109911**.

The 10-second cooldown is a separate gate in `HeroPKMod.OnCSChangePkmode`; if active, the client uses message ID **109917**. The server must enforce all three independently. For currently supported public scenes 301–306, `conf_PkModeSet.protect=1` and the scene mode set exposes seven choices. Scene 300 only exposes `ALL=64`; instanced scenes such as 1003/2001 expose only `PEACE=1`. The global protection-level value is 10; a level-1 test role cannot switch modes.

The client IL resolves `ActorParams.ProtectLv` from the global key `RROTECT_LEVEL` (source spelling exactly as shown). The original SQLite value is **10**. `PKMODE_LEVEL_LIMIT=25` is a separate parameter and is not used by this client property. Protected scenes 301–306 have `conf_PkModeSet.protect=1`, so the strict `roleLevel > 10` gate applies: the minimum eligible role level is **11**. The scene 300 config has `protect=0` but exposes only the single `ALL=64` mode, so the client still blocks mode switching there.


The source-backed catalog helper now reads `RROTECT_LEVEL` (not `PKMODE_LEVEL_LIMIT`) and `PKMODE_SWITCHE_CD`, and its unit tests cover the 10-second cooldown and strict level-11 threshold.

## Original server PK mode implementation discovered in client IL bundle

The original bundle includes `HostingServer.ModCombat.TryChangePkMode` and `ChangePkMode`, so server semantics are now directly inspectable:

- `TryChangePkMode` returns **38004** when the stored cooldown deadline is still in the future.
- It reads the current scene's `conf_PkModeSet.protect`; when enabled, it requires role level strictly greater than `ActorParams.ProtectLv`. Failure returns **38002**.
- It delegates to `ChangePkMode`; same-mode requests and modes unsupported by the scene's `available` bitmask also return **38002**.
- On success it stores the previous mode, applies the new mode to the role, and sets the next allowed switch time to `now + PKMODE_SWITCHE_CD * 1000` (10 seconds).
- `ChangePkMode` can additionally send `SCTeamLeaderChangePkMode` when its team-notification argument is true; the normal `TryChangePkMode` path passes false.

These are server result codes, distinct from the client's local toast IDs 109910/109911/109917. The remaining critical trace is the inbound `CSChangePkmode` handler: confirm exactly how its selected-row ID is resolved through `conf_PKModeSelected` to the `pkSn` bit before calling `TryChangePkMode`.

## Client replication path for PK mode changes

The original client `ActorMgr.OnSCSceneRoleUpdate` handler explicitly checks `DSceneRoleStruct.HasPkMode` and `HasPkModeSelected`; when present, it updates the remote actor's PK mode and selected-row state. Thus a server-side mode change can be replicated to nearby observers using `SCSceneRoleUpdate` with field 1 = role ID and field 2 containing a partial `DSceneRoleStruct` with field 13 = actual mode bit and field 24 = selected-row ID. The local player separately receives `SCChangePkmode` (61305), whose field 2 is the selected-row ID; the client looks up `conf_PKModeSelected.pkSn` and updates its own actor.

The original `HostingServer.WorldObject.SerializeRoleInfo` body in this client bundle is a stub, so it does not reveal the original server's exact broadcast implementation. The client-side update contract is nevertheless confirmed. The test server can use its existing `SC_SCENE_ROLE_UPDATE` broadcast path once the PK state is persisted and validated.
