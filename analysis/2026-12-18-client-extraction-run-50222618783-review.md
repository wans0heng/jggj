# 2026-12-18 original client extraction status

## Run status

- Workflow run: 50222618783
- URL: https://github.com/wans0heng/jggj/actions/runs/50222618783
- APK download, JADX decompilation, IL2CPP dump, and schema-extraction steps completed successfully.
- The final report-commit step failed. The job logs endpoint was not available through the current GitHub connector, so the exact push error is not confirmed.
- The private analysis artifact step remains disabled/skipped.

## What the persisted outputs actually establish

### JADX

- JADX processed 11,807 Java files and generated `analysis/client-jadx-relevant.txt`.
- The relevant hits are predominantly the Laohu platform SDK and LongTu SDK, including platform login callback/state classes.
- This is Android DEX/platform-SDK evidence; it does not by itself establish the Unity game's own HTTP gateway request sequence or game TCP protocol.

### IL2CPP

- Il2CppDumper produced `dump.cs`, `il2cpp.h`, `script.json`, and `stringliteral.json`.
- The existing extraction report found the callback symbol `OnSCInitRoleBaseData` and `GOEGame.ServerTimeMod.OnSCLogin`.
- Exact requested type names such as `SCInitRoleDetailData`, `SCCharacterQuery`, `SCCharacterLogin`, `MessageBase`, and `DVector3` were not found as type declarations.
- The broad substring search for `DCharacter` and `TcpClient` contains false positives (Unity XML parser methods and generic collection references). Those hits must not be treated as proof of the game protocol classes.
- The current type-declaration extraction block produced `TYPE DECLARATION NOT FOUND` for every configured target. The generated output also contains literal escaped newline markers in section headings, making it harder to inspect.

## Next extraction improvements

1. Parse `script.json` as structured JSON and filter exact method names/signatures, rather than searching the whole JSON text around every substring.
2. Search game-specific symbols including `NetMod`, `TcpClient`, `MsgParser`, `MessageID`, `ServerDataMgr`, `UI_LoginServer`, and gateway callbacks; retain namespaces and full signatures.
3. Match class declarations using the actual Il2CppDumper dump.cs format and validate each match against a known TypeDefIndex before saving.
4. Limit report size and make the report commit step resilient to branch movement; keep artifact upload disabled until repository artifact quota is available.

## Compatibility status

No server protocol behavior was changed from this run. No real client login, server selection, role creation, or in-game session was tested. The current evidence is static extraction only.
