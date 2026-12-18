# Client send framing and role-schema follow-up — Run 27

Date: 2026-12-18
Workflow: Run 27 (50230060539)
Branch: `server-0.5.17-protocol-repair`

## Run status

Run 27 completed successfully. The role/schema extraction, targeted ARM64 disassembly, TCP/Protobuf helper indexing, and report commits completed. Private analysis artifact upload was skipped by workflow configuration.

## Outbound send path: direct evidence

In `GOEGame.TcpClient$$Send` (RVA `0x0fad044`):

- The serialized byte array is copied into the socket send buffer starting at destination offset 8.
- The copy length is derived from the serialized byte array length at object offset `+24`, minus 8.
- A helper called with the send-buffer stream object and zero returns a value retained in `w23`.
- The message ID is obtained through a virtual/interface call and retained in `w24`.
- The code computes `w25 = w23 + 8` and checks that value against `0x40000`.
- It writes `w23` at buffer offset 0 and `w24` at offset 4 using `setBufferInt`.
- It calls `BeginWrite(this, buffer, 0, w23)`.

The receive path independently reads the first 32-bit field as a frame length, then consumes 8 header bytes and `frameLength - 8` payload bytes.

## Important unresolved length detail

The Send call sequence now narrows the uncertainty, but the exact meaning of `w23` must not be guessed:

- `w23` is written to the first header field.
- `w23` is also passed as the EndWrite range argument.
- The send path separately checks `w23 + 8` against the maximum.
- The serialized byte array copy uses its length minus 8.

These observations are consistent with an 8-byte header and payload copied at offset 8, but the helper at `0x1e00914` that produces `w23`, plus the actual BeginWrite body at `0xfad550`, must be decoded to establish whether the field represents total frame length, payload length, or a stream cursor convention. The earlier receive-side interpretation is direct evidence for inbound frames, not sufficient by itself to resolve this outbound field's producer. Do not alter server framing until this is closed.

## BeginWrite thunk

The symbol entry `0xfad540` is a branch thunk to `0x969060`, which then branches into the main implementation at `0xfad550`. The prior window confirmed the main method performs asynchronous write preparation, but the complete body and final socket write range need a larger targeted window.

## Role/login schema inventory

The current extracted `GOEGame.Message` namespace still contains 18 generated types and 193 message methods, but no direct current-dump hits for:

- `CSCharacterQuery` / `SCCharacterQuery`
- `CSCharacterCreate` / `SCCharacterCreate`
- `CSCharacterLogin` / `SCCharacterLogin`
- `DHuman`

Some searched identifiers such as `LoginCallback`, `PreLoginCallback`, `GetRoleInfoListCallback`, `WMOneLoginSuccessResult`, and `WMOneUserRoleInfo` do appear in `dump.cs`. Their visible contexts are associated with Android/plugin login callback classes and SDK-side role-list data, not proof of the game's Protobuf character messages. The broad substring `DCharacter` also produces unrelated false positives (for example, `ReadCharacters`); it is not a type hit.

This reinforces the need to separate platform-account login callbacks from the game's TCP character query/create/login protocol. Missing names do not prove absence: hot-update assemblies, alternate namespaces, or runtime registration remain possible.

## Next targets

1. Disassemble `0x1e00914` to identify the exact value returned as `w23`.
2. Disassemble the complete BeginWrite implementation at `0xfad550` and its asynchronous write helpers, including the actual socket write count.
3. Inspect `0x1e006c8` (buffer copy helper) and the stream/buffer methods used around it.
4. Continue tracing the game UI/network callbacks for role-list and character entry separately from the platform SDK callbacks.
5. Keep server protocol changes and role message IDs/schema unchanged until the current APK provides direct evidence.
