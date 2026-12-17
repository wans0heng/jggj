# 2026-12-17 — DVector3 trace second-run failure and diagnostics retry

## Run 50065534402

The second run completed with failure:
https://github.com/wans0heng/jggj/actions/runs/50065534402

Step results:
- Install tools: success
- Download client APK and extract ARM64 `libil2cpp.so`: success
- Verify binary / disassemble: success
- Upload disassembly artifact: failure

The workflow's verification step now exits successfully when the detected Build ID does not match the expected ID, so this run's green verification step does not mean the RVA disassembly was actually performed. The upload step failure prevented the artifact from being published. The available GitHub run/job metadata does not expose the step's detailed stderr or the detected Build ID, so no binary identity conclusion is drawn from this run.

## Diagnostic retry

Commit:
`de11ff364473197a7fa4545f16793aef9e9b41ea`

Changes:
- Print detected Build ID and both SHA-256 hashes into the Actions job summary.
- Make artifact upload non-blocking, so an artifact-service failure does not hide the identity result.
- Warn if the artifact path is empty.

Run:
- ID: `50065959262`
- URL: https://github.com/wans0heng/jggj/actions/runs/50065959262
- Initial state: queued

## Technical conclusion

DVector3 X/Y/Z protobuf field tags and wire types remain unconfirmed. The server encoding must not be changed until the exact Build ID is confirmed and `WriteTo` / `MergeFrom` machine code is available. The v0.5.16 APK remains untouched.
