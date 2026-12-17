# TCP session-state gate and sensitive-log redaction patch v1

Date: 2026-12-18
Source baseline: original `源码.zip` already supplied in this project
Patch bundle: `zx-session-gate-patch-v1.zip`

## Files changed

- `ZxGame/Program.cs`
- `ZxGame/Login.cs`
- `ZxGame/AutoSave.cs`
- `ZxGame/Scene.cs`
- `ZxGame/GatewayHost.cs`
- `ZxGateway/Program.cs`

## Implemented changes

### Explicit session lifecycle state

Added:
- `IsAccountBound`
- `IsDevelopmentCompatibilitySession`
- `HasSelectedRole`

These flags are deliberately not named or described as authenticated state. Existing HTTP login still issues a fake token and TCP login/reconnect do not verify its cryptographic authenticity.

### Central TCP dispatch gate

Before account binding, only CSLogin (30101), account reconnect (30103), and ping (30311) are admitted.

After account binding but before role selection, only login bootstrap messages are admitted: 30101/30103/30311/30201/30203/30207/30221. Other gameplay/domain messages are rejected at the central dispatcher.

Duplicate CSLogin on an already-bound session and reconnect on an already role-bound session are rejected.

### Correct role activation boundary

- CSLogin marks only development-compatibility account binding.
- Character creation does not mark a role selected.
- CSCharacterLogin marks the role selected only after existence, deletion-window, and ownership checks and state restoration.
- Reconnect marks account/role state only after role lookup, owner check, and state restoration. The reconnect token remains unvalidated.

### Lifecycle isolation

- Disconnect broadcast/persistence/unregister only run for selected roles.
- Autosave excludes sessions without selected roles.
- AI tick excludes sessions without selected roles.

This prevents placeholder RoleId=500 or a just-created but not-yet-selected role from being treated as a live gameplay session.

### Sensitive-log redaction

- CSLogin field 4 is redacted in the protocol dump; the raw token is no longer printed.
- In-process and standalone Gateway logs omit query strings entirely.

## Static validation

13 source assertions passed, including both dispatch gates, lifecycle flags, token redaction, reconnect compatibility labeling, selected-role autosave/AI guards, and query-string redaction. The ZIP archive integrity check passed (10 entries).

The included `session-gate-matrix.json` records expected message admission examples for unauthenticated, account-bound/no-role, and role-selected states. It is a static decision matrix, not an executed C# test.

## Not yet validated

- No .NET SDK/compiler is available in this environment; no build or runtime test is claimed.
- No Android arm64 runtime test has been run.
- The patch has not been merged into the repository's source project tree; it is supplied as a clean six-file patch bundle.
- Real account/password authentication and cryptographic token validation remain unimplemented. Do not expose this development compatibility server publicly.
