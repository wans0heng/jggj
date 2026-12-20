# Client protocol inventory review — Run 50296014333

## Run verification

Run 50296014333 completed with conclusion `success`. The following outputs were checked in the branch:

- `analysis/client-protocol-message-schemas.txt` — 595,655 bytes
- `analysis/client-login-role-symbols.txt` — 56,554 bytes
- `analysis/client-login-server-flow-disassembly.txt` — 697,466 bytes
- `analysis/client-login-role-stringliterals.txt` — 5,735 bytes

The schema report records the actual IL2CPP input sizes: dump.cs 21,328,354 bytes, il2cpp.h 41,963,847 bytes, script.json 57,329,182 bytes, and stringliteral.json 1,308,870 bytes.

## What the scan found

- The current focused generated-message namespace scan found 18 `GOEGame.Message` types and 193 methods. The types include `DExterior`, `DExteriorColor`, several key/value data messages, `DVector2`, `DVector3`, `MessageBase`, and `MsgParser`.
- The exact names `CSCharacterQuery`, `SCCharacterQuery`, `CSCharacterLogin`, `SCCharacterLogin`, `CSCharacterCreate`, `SCCharacterCreate`, and `DHuman` were not found in the current dump/schema scan.
- `SCInitRoleBaseData` appears as a static event name on a class, not as a confirmed generated protobuf message declaration.
- The report's generic type-declaration extraction for the login/role UI target list is malformed in this run: its regex was double-escaped, and the resulting sections contain placeholder-like fragments rather than usable class bodies. Those fragments must not be treated as evidence that the classes are absent.

## Workflow correction committed

The workflow source had two over-escaped regexes in the role/login UI declaration and method-hit extraction. They were corrected in commit:

`5926f02776f4e24b02669be0d0daff8fa3f8af78`

The correction is being checked by Run 39:

https://github.com/wans0heng/jggj/actions/runs/50296865200

## Interpretation

The exact-name misses do not prove that the game lacks character query/create/login messages. Possible explanations include different message names, another namespace, generated/obfuscated wrappers, or a protocol path loaded outside the scanned metadata. The 18-type inventory is a bounded scan result, not a complete protocol specification.

No server protocol IDs, protobuf schemas, or gateway response fields were changed based on this scan.

## Next steps

1. Validate Run 39's corrected UI class extraction and inspect its actual output.
2. Broaden the message inventory beyond the `GOEGame.Message` namespace and correlate message registry IDs with concrete generated types.
3. Trace `TcpClient.Connect` callers and the selected `ServerData` fields to confirm the game TCP host/port source.
4. Only then compare the client requests with the server's character query/create/login handlers.
