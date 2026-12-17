# 2026-12-17 Client character-create and inventory request evidence

Branch: `server-0.5.2-client-test-gateway`
Evidence sources: local matching client IL dump `loginmod_il_dump.txt`, ClientPatch decompiled source `ClientPatch.Login.CharacterSelectionClient.cs` and `ClientPatch.DiagnosticPatch.cs`.

## 1. Confirmed CSCharacterCreate construction

In `LoginMod_OnCSCharacterCreate` (RVA `0x1b9b34`, IL body 183 bytes), the client:
1. constructs `GOEGame.Message.CSCharacterCreate`;
2. assigns `Name` from argument 1;
3. assigns `CharacterSn` from argument 2;
4. assigns `CharacterDiy` from argument 3;
5. assigns `FaceId` from argument 4;
6. assigns `HairId` from argument 5;
7. passes the message to `GOEGame.Functions.Net.Send`.

The method then reads the selected server data and builds a local `roleCreateBegin` telemetry object with `uid` and `serverid`. That telemetry object is not the TCP character-create message.

The message class is `GOEGame.Message.CSCharacterCreate`; its response type is `SCCharacterCreate`. The known message IDs from the existing protocol analysis are request 30203 and response 30204. The current Android server's 30203 handler still calls `ensureDefaultRole`, so it does not yet honor these five client-supplied values.

Important naming detail: the hot-update message property is spelled `FaceId`; a separate IL2CPP runtime model uses `FaceID`. Do not normalize these names without checking the protobuf property-to-field mapping.

## 2. Confirmed item-use request fields

The decompiled ClientPatch diagnostic handler constructs `CSItemUse` with:
- `Id = item.Info.ItemId`
- `Num = 1`

This is direct evidence for the client-side property values when that diagnostic handler uses an item. It does not by itself establish protobuf field numbers, the message ID, server validation rules, response type, or whether the handler represents every normal gameplay item-use path.

## 3. Character-selection behavior

The decompiled `CharacterSelectionClient.ResolveIndex`:
- consumes and resets the previously selected role ID;
- reads `LoginMod.Inst.CharacterList`;
- preserves a valid incoming list index;
- otherwise selects the matching requested role ID if present;
- otherwise chooses a non-deleted role with the greatest `LastLoginTime`;
- falls back to index 0 if no non-deleted role qualifies.

This reinforces that the server must return stable role IDs and accurate deletion/last-login fields in `SCCharacterQuery`.

## 4. What is not yet established

The inspected material does not expose the protobuf wire field numbers or full serialized schema for `CSCharacterCreate` or `CSItemUse`. It also does not establish:
- name validation/duplicate-name error semantics;
- whether `CharacterDiy` is a scalar, packed structure, or nested message;
- whether `FaceId` and `HairId` are required or optional;
- authoritative message IDs and success/failure response mapping for `CSItemUse`;
- a generic role-save packet.

Do not implement guessed protobuf fields. Next step is to map the hot-update message property accessors/serializer metadata to protobuf field tags, then update the Android parser and transactional DB writes.

## 5. Safe implementation order

1. Extract the protobuf field tags and types for the five create properties.
2. Parse 30203 into a typed create request.
3. Validate name/config/appearance using client configuration evidence.
4. Insert the role and appearance data in one SQLite transaction.
5. Return 30204 only after commit; return the protocol-defined error for invalid/duplicate names.
6. Add item-use handling only after its message ID, field tags, item ownership/quantity checks, and response semantics are proven.
7. Test duplicate requests, account isolation, and restart persistence.

This report records static client evidence only. It does not claim that custom character creation or item persistence has been implemented or runtime-tested.
