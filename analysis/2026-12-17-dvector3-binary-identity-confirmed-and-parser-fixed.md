# DVector3 trace: confirmed client binary identity and workflow parser defect

Date: 2026-12-17
Branch: `server-0.5.2-client-test-gateway`

## Evidence recovered from run 50065959262

The full GitHub Actions job log is now available and establishes the following:

- Release asset ID: `885431640`
- APK SHA-256: `0dd75f7b196127c6557a594441510554f4e2e4b28f321254561dcbbc54af8d3f`
- ARM64 `libil2cpp.so` SHA-256: `49890e50e57c22108d0ef760dbd02832af9d11e6e6833fd4aaf08225f6d3c954`
- Detected GNU Build ID: `bae1389691c47de697b63f1f1108ba7e33892ecc`
- Expected GNU Build ID: `bae1389691c47de697b63f1f1108ba7e33892ecc`

**The downloaded client binary is the exact intended build.** The earlier uncertainty about a possible Build ID mismatch is resolved.

## Why the third run skipped disassembly

The workflow used:

```bash
grep -i 'Build ID' output/build-id.txt | head -1 | awk '{print $3}'
```

The first matching line was the ELF note description containing `NT_GNU_BUILD_ID`, not the actual `Build ID: <hex>` line. The parser therefore extracted the wrong token. In addition, markdown backticks inside a double-quoted shell string were interpreted as command substitution. The workflow then took its intentional mismatch/skip branch even though the binary itself matched.

The same run also logged:
`Failed to CreateArtifact: Artifact storage quota has been hit.`

Thus the upload failure was a GitHub Actions storage quota issue, separate from the parser bug.

## Workflow corrections committed

- `c92bc97839db9d60f7053fb99df64fe0b60e280c`: parse the exact 40-hex Build ID line, fail if it cannot be extracted, and avoid shell backtick substitution.
- `5b9ac5b16b8a3adb4b7b1d07b7e6760640b29104`: clean the persistence-step YAML and printf formatting.
- Added repository checkout with persisted credentials.
- The workflow now commits `output/*` into `analysis/dvector3-run-<run_id>/` before attempting artifact upload, so artifact quota exhaustion should not destroy the trace evidence.

## Current status

- Client binary identity: **confirmed exact match**.
- DVector3 WriteTo/MergeFrom disassembly: **not yet produced**; the previous run skipped it because of the parser bug.
- Protobuf field tags/wire types for X/Y/Z: **still unconfirmed**.
- v0.5.16 server APK: unchanged.

## Trigger limitation

The workflow file has been corrected in the repository. GitHub does not start new workflow runs for pushes made with the repository's `GITHUB_TOKEN`; therefore these commits alone do not prove the corrected workflow has executed. A new workflow-dispatch or user-originated push is needed to produce the disassembly. Once run, the workflow is configured to commit the output directly to the repository even if Actions artifact storage remains full.
