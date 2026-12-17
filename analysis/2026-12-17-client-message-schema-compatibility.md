# Client message schema compatibility check

## Source examined

The analysis workflow downloaded the largest APK from private release asset `885431640` in this repository. It extracted:
- `assets/bin/Data/Managed/Metadata/global-metadata.dat` (9,068,280 bytes)
- `lib/arm64-v8a/libil2cpp.so`
- IL2CPP Dumper completed with exit code 0.
- Resulting IL2CPP files included `dump.cs` (21,328,354 bytes), `il2cpp.h` (41,963,847 bytes), `script.json` (57,329,182 bytes), and `stringliteral.json` (1,308,870 bytes).

## Protocol name comparison

The dump does **not** contain the expected concrete message/data type names:
- `SCInitRoleDetailData`: not found
- `DHuman`: not found
- `DCharacter`: not found
- `SCLogin` message type: not found (the text `OnSCLogin` occurs as a handler/event name)
- `SCCharacterQuery`: not found
- `SCCharacterLogin`: not found

`SCInitRoleBaseData` appears in the dump as an event/handler name (`OnSCInitRoleBaseData`), not as a concrete message class declaration. The dump does contain a generic `MessageBase` type (TypeDefIndex 10754) and a set of `D*` data types, but this pass did not establish the expected 30101/30201/30207 message classes from this APK.

## Consequence

The previously documented 30101/30102 and 30201–30210 message IDs/schema findings must not be assumed to have been verified against this particular release APK. The APK may be a different client build from the user's previously supplied `sjkwj.zip`, or its message classes may be generated/registered through another path. The current report does not prove which explanation is correct.

The 0.5.5 server's TCP responses remain experimental. In particular, the empty 30210 response is not a validated substitute for a complete role-detail initialization message. Do not claim that this APK can complete character initialization or enter the game.

## Next analysis

1. Preserve the existing known-good 0.5.0 baseline.
2. Use the exact client build that produced the earlier protocol findings before treating the test TCP responses as compatible.
3. Continue tracing the current APK's `MessageBase`, message registration and parser path only as a separate compatibility investigation.
4. Keep HTTP gateway and TCP protocol test results distinct; an HTTP 200 response or a TCP handshake is not proof of game entry.
