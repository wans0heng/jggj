# Android host integration contract — login and character selection

Date: 2026-12-18
Branch: zx-android-server-standalone
Status: design contract derived from the existing protocol field map; not an implementation or wire-compatibility claim.

## Current verified boundary

The Android project is currently a host shell. `ServerRuntime.StartAsync` only marks the runtime as running and logs that the game core is not integrated. The project file targets `net10.0-android` and declares only `android-arm64`. The repository does not currently contain the `ZxGame` or `ZxProtocol` source projects on this branch.

The existing field map records these source-inspected message IDs:
- `CSLogin` 30101 / `SCLogin` 30102
- `CSCharacterQuery` 30201 / `SCCharacterQuery` 30202
- `CSCharacterCreate` 30203
- `CSCharacterLogin` 30207 / `SCCharacterLogin` 30208

These IDs and protobuf fields are not sufficient by themselves to implement a compatible TCP server. Frame/header encoding, message dispatch, response ordering, nested message types, and real handler behavior still need to be recovered from the actual source and validated against client traffic.

## Required integration seams

Keep Android-specific lifecycle code outside the game domain:

1. **IHostRuntime** — asynchronous start/stop with CancellationToken; owns listener lifetimes and awaits shutdown.
2. **IPathProvider** — supplies private data/config paths; no game subsystem may assume `AppContext.BaseDirectory` is writable.
3. **IAccountAuthenticator** — validates the login token server-side and returns an account identity. Device metadata and client-reported IP are not authentication.
4. **IProtocolTransport** — owns TCP framing, message ID dispatch, serialization, and connection cancellation. Do not infer framing from protobuf message IDs.
5. **IGameSessionRegistry** — binds an authenticated account to a connection and then binds the selected character to that session. Reject character IDs that do not belong to the authenticated account.
6. **ICharacterService** — query/create/login operations backed by the imported game core and database; avoid placeholder success replies.
7. **IServerDataInitializer** — validates required TSV/JSON data and protocol maps before opening listeners.

## Login and selection state machine

```text
Stopped
  -> InitializingPathsAndData
  -> OpeningDatabase
  -> StartingGatewayAndGameListeners
  -> AcceptingConnections
  -> AuthenticatedAccount (30101 -> 30102 success)
  -> CharacterListRequested (30201 -> 30202)
  -> CharacterCreated (30203, optional)
  -> CharacterSelected (30207 -> 30208)
  -> InWorld (scene/bootstrap messages; separate integration milestone)
  -> Stopping (cancel listeners, close sockets, await connection tasks, flush DB)
  -> Stopped
```

Every transition must be tied to a real handler result. A transport connection is not an authenticated session; an authenticated account is not a selected character; a successful character-login reply is not proof that scene entry works.

## First implementation milestones

### M1 — import protocol source safely
- Import the complete `ZxProtocol` project, including all generated `Messages`, `ProtoRuntime`, `MessageBase.cs`, and `AotDataTypes.cs` dependencies.
- Preserve original namespaces, message IDs, required/optional-field semantics, and serialization behavior.
- Exclude build outputs, databases, logs, private keys/certificates, and machine-specific configuration.
- Build protocol project independently on the Android target before importing the game project.
- Add golden-byte tests for 30101 and 30207 and decode tests for 30102 and 30208. Golden bytes must come from captured/known-good client payloads, not invented fixtures.

### M2 — import and make game core hostable
- Import `ZxGame` and its data/config dependency graph.
- Replace hard-coded `zx.db` and read-only base-directory assumptions with injected paths.
- Convert blocking accept loops and infinite background loops into cancellation-aware hosted services.
- Track active sockets and connection tasks; shutdown must stop accepting, close active sockets, await handlers, then flush persistence.
- Keep the admin listener loopback-only until an authenticated remote-admin design exists.

### M3 — persistence and Android smoke test
- Verify SQLite native provider loads on arm64 Android.
- Verify schema creation/open, transactional write/read, backup/restore, and process restart persistence.
- Confirm backups are exported to the user-visible Download/备份 directory; live database copies must use SQLite's backup mechanism or a safe stopped-state snapshot.

### M4 — end-to-end client flow
- Verify HTTP account login and role-list endpoint separately from TCP.
- Verify TCP login, character query, create, and character login in sequence.
- Then validate scene bootstrap (including 60001/60002/60003/60026) as a separate milestone.
- Record packet captures, server logs, DB state, and client result for each step.

## Current blockers (do not silently paper over)

- The original uploaded source archive is not present in the current working file area; the existing branch contains analysis reports, not the `ZxProtocol` or `ZxGame` source trees.
- The exact TCP framing/dispatch implementation has not been established by the field map alone.
- Android SQLite native loading has not yet been smoke-tested.
- No successful APK build or real-device login test is established by this document.

## Acceptance criteria

A milestone is complete only when its source is committed, CI build/test evidence is available, and the corresponding runtime test is recorded. UI status text, a listening socket, or a generic protocol reply must not be represented as a completed login/character feature.
