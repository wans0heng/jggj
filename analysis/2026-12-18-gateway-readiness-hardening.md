# Gateway readiness hardening — 2026-12-18

## Finding

In the local v5 integration workspace, `ZxGame/Program.cs` starts the game TCP listener and then calls `GatewayHost.Start()`. The previous `GatewayHost.Start()` implementation deferred creation and binding of the HTTP listener into a fire-and-forget `Task.Run`. Consequently, the host-ready signal could be completed before the gateway had bound its configured port; a bind failure was only logged asynchronously and could leave the Android service appearing ready while the client-facing gateway was unavailable.

## Change made in the local integration workspace

- Create the gateway `TcpListener` and call `Start()` synchronously.
- Store the bound listener and log the listening endpoint before returning from `GatewayHost.Start()`.
- Keep only the accept loop on the background task.
- A bind failure now propagates to the host startup path rather than being swallowed as a gateway-only warning.

## Validation

Ran `tests/branch_integration_static_checks.py` in the local integration workspace after the change: **26/26 checks passed**.

This is a static source check only. No .NET compilation, Android APK build, emulator test, or device test has been completed.

## Source synchronization status

This note documents the local integration workspace change. The complete v5 integration source tree has not yet been synchronized to this GitHub branch, so this commit does not claim that the branch's APK workflow contains this fix or the complete game core.
