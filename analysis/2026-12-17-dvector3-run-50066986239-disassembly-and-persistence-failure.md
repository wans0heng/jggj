# 2026-12-17 DVector3 trace run 50066986239: disassembly succeeded, persistence failed

Branch: `server-0.5.2-client-test-gateway`

## Verified run result

Workflow run: https://github.com/wans0heng/jggj/actions/runs/50066986239

Job ID: `154352202433`

The job log confirms:

- The downloaded APK SHA-256 was `0dd75f7b196127c6557a594441510554f4e2e4b28f321254561dcbbc54af8d3f`.
- The ARM64 `libil2cpp.so` SHA-256 was `49890e50e57c22108d0ef760dbd02832af9d11e6e6833fd4aaf08225f6d3c954`.
- The detected GNU Build ID was `bae1389691c47de697b63f1f1108ba7e33892ecc`, matching the expected target.
- The three `llvm-objdump` commands for `DVector3.WriteTo`, `DVector3.MergeFrom`, and the accessor neighborhood completed successfully and wrote output files.

Therefore the Build ID parser fix worked, and the target binary's DVector3 disassembly was actually generated in the runner.

## Why the workflow still concluded failure

The persistence step created a local commit containing all seven output files, but `git push` was rejected because the remote branch had advanced after checkout (non-fast-forward).

The artifact upload step also ran, but GitHub rejected artifact creation because the repository's Actions storage quota was exhausted. The artifact is therefore not available as a fallback.

The disassembly text itself was redirected to files, not printed into the job log. Since the push and artifact upload both failed, the actual instruction listings were not retained in the repository or retrievable from the run logs. No protobuf field/wire-type conclusion is made from this run.

## Workflow correction committed

Updated `.github/workflows/trace-dvector3-protobuf.yml`:

- Added a concurrency group to prevent overlapping DVector3 trace runs on the same ref.
- Before pushing trace output, fetches the latest branch and rebases the generated commit.
- Retries the synchronized push up to three times.

Workflow fix commit: `0999a2aad9f323387cb537d6b875d15dd5981736`.

The GitHub connector available in this session can read workflow runs and logs but does not expose a workflow-dispatch action. The new workflow revision has not yet been executed. A fresh run is required to persist the actual disassembly output.

## Scope

No Android server source or APK was modified. No claim is made that the client has been tested at runtime or that the DVector3 protobuf schema is now known.
