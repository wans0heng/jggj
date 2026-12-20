# Android TCP accept-loop hardening (2026-12-18)

## Scope
Reviewed the current Android test-server service lifecycle and TCP accept loop on branch `server-0.5.17-protocol-repair`.

## Finding
`GameTcpProtocolServer` declares `MAX_CLIENTS = 8` and creates its worker pool with `Executors.newFixedThreadPool(MAX_CLIENTS)`. A fixed thread pool uses an unbounded work queue. Before this change, the accept loop accepted every socket and submitted every handler to that queue without enforcing the declared connection limit. If many clients connected, excess sockets could remain queued while retaining file descriptors and socket resources.

## Change
The accept loop now:
- Adds the accepted socket to the tracked set, then rejects and closes it when the active/queued socket count would exceed `MAX_CLIENTS`.
- Logs the connection-limit rejection.
- Handles `RejectedExecutionException` by removing and closing the socket instead of leaving a stale tracked socket.

The accept loop is single-threaded, so the size check and add operation are serialized with respect to other accepts. Handler threads may concurrently remove closed sockets, which only frees capacity.

## Validation
- Source change committed as `d289ddd3f224ffd075f0e1b220ad07952b3e992b`.
- The branch file was fetched again and its blob SHA matched the updated content.
- GitHub Actions run `50220585722` (run 319) was triggered by the push. At the time of this note, dependency setup and signing-key restore had succeeded; the Gradle APK build was still in progress.
- No local Android device test was performed. Connection-limit behavior has not yet been exercised against a live client.

## Remaining validation
After the workflow completes, verify APK build and release publication. On-device testing should confirm that eight simultaneous clients are accepted, the next connection is closed with a log entry, and a slot becomes available after a client disconnects.
