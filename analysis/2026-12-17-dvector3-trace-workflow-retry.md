# 2026-12-17 — DVector3 trace workflow retry and evidence boundary

## First attempt

Workflow run `50065216153` completed with failure.
- Download of the original APK and extraction of `lib/arm64-v8a/libil2cpp.so` succeeded.
- The verification/disassembly step failed before producing a disassembly artifact.
- GitHub reports no uploaded artifact for the run.
- The job step summary alone does not expose the detected Build ID or exact shell error. Therefore this report does not claim the failure was conclusively a Build ID mismatch; it records that the failure occurred in the combined identity-check/disassembly step.

## Retry correction

The workflow was adjusted in commit `5f4a61577a200fe1b8580898451a95cd4f98b336`:
- A Build ID mismatch is now recorded as a non-fatal verification result.
- RVA disassembly is skipped on mismatch, avoiding interpretation of addresses against an unverified binary.
- The identity report and hashes are still uploaded, allowing the actual asset identity to be inspected.

Retry:
- Run ID: `50065534402`
- URL: https://github.com/wans0heng/jggj/actions/runs/50065534402
- Initial state: queued

## Evidence boundary

No DVector3 field tag or wire type has been newly confirmed. The current server's X/Y/Z encoding remains a static hypothesis until a disassembly from the exact matching Build ID is available. Do not change the server encoding based on the failed first run.
