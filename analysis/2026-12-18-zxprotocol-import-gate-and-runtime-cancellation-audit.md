# ZxProtocol import gate and runtime cancellation audit

Date: 2026-12-18
Branch: zx-android-server-standalone
Source: uploaded `源码.zip`

## ZxProtocol source inventory

The archive was extracted selectively to a temporary working directory for inspection only. The selected project content excludes `Excluded/**` and `Class1.cs`, matching the project file's Compile Remove rules.

- 1,954 C# files total in the selected project.
- 1,942 files under `Messages/`.
- 5,568,080 bytes of selected project files (approximately 5.3 MiB).
- Project target: `net8.0`.
- `ImplicitUsings=enable`, `Nullable=disable`.
- No PackageReference appears in `ZxProtocol.csproj`.
- Top-level support files are `MessageBase.cs`, `AotDataTypes.cs`, and the project file.
- Namespace used by shared message base/types: `GOEGame.Message`.
- The project file explicitly excludes `Excluded/**`; do not import those files accidentally.

## Protocol transport evidence

`ZxGame/Net.cs` writes an 8-byte frame header:
1. 4-byte big-endian total frame length (header + payload).
2. 4-byte big-endian unsigned message ID.
3. Payload bytes.

The sender loops until the full frame is written and serializes writes per socket. The receive path in `ZxGame/Program.cs` reads the same two big-endian header values and rejects body lengths below zero or above 16 MiB.

## Runtime lifecycle blockers confirmed in source

- `Program.RunServerCore()` binds TCP 14001, performs DB/config initialization, starts AdminTool, starts GatewayHost, starts AI loop, then enters a blocking `AcceptSocket()` loop.
- The accept loop and AI loop are `while(true)`; AI uses `Task.Delay(500)` without cancellation.
- Each client handler blocks in `Socket.Receive()` until disconnect.
- `GatewayHost.Start()` starts a detached Task, binds 38880, and has another `while(true)` blocking accept loop. There is no public Stop/cancellation API in this implementation.
- Both Program and GatewayHost derive log/config paths from `AppContext.BaseDirectory`, which is not a suitable writable-data contract for an Android app.
- GatewayHost selects the client-facing IP by environment variable or desktop network-interface heuristics and defaults to emulator alias `10.0.2.2`; this must be replaced by explicit host configuration for physical Android devices/LAN use.

## Safe next implementation sequence

1. Import ZxProtocol into a separate integration branch using only selected source files; do not alter the old v0.5.16 branch or the Android host branch until the import is validated.
2. Add a protocol-only build and golden-byte tests for representative login, character-query, character-create, character-login, and scene-entry messages. Keep MessageID separate from payload serialization.
3. Then refactor ZxGame startup into an owned runtime object with a CancellationToken, explicit listener ownership, deterministic socket/session shutdown, and an Android path/config provider.
4. Add an explicit Gateway bind/client-advertised address configuration instead of network-interface guessing.
5. Verify SQLite native assets and DB open/write on arm64 Android before claiming runtime compatibility.

## Validation status and limitations

- Static source inventory and source inspection completed.
- No .NET SDK is installed in this execution environment, so this inspection did not compile the project.
- The source has not yet been committed/imported into GitHub. The GitHub connector can create repository blobs/trees, but the local archive bytes are not directly exposed to that connector in this execution context; no source upload is claimed.
- No Android APK build or device test was performed from these source files.
