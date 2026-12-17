# TCP stream accumulation layer

Date: 2026-12-18

## Change

Added `zx-android-server-app/Protocol/TcpFrameAccumulator.cs`.

The frame codec parses one complete frame. A real TCP socket may deliver a frame in several reads or several frames in one read, so the accumulator provides the missing stream-boundary layer:

- `Append(ReadOnlySpan<byte>)` accepts arbitrary receive chunks.
- `TryReadFrame` yields one complete message at a time and retains incomplete bytes.
- Consumed bytes are compacted so coalesced frames remain available for subsequent reads.
- The receive buffer is bounded to two maximum-size frames (524288 bytes) to prevent unbounded accumulation.

The standalone test project now links both production protocol files and covers fragmented headers/bodies and coalesced frames in addition to the existing codec tests.

## Scope and safety

This is not a socket client or listener. It does not establish a connection, perform asynchronous reads, dispatch message IDs, parse Protobuf payloads, authenticate accounts, or implement game handlers. The two-frame accumulation cap is a defensive implementation limit and should be revisited against observed server/client batching behavior before production socket integration.

## Validation

The tests are wired into the GitHub Android workflow. Local execution was unavailable in this environment because the .NET SDK is not installed. CI status must be checked separately; a workflow job that fails before runner steps execute does not validate or invalidate this code.
