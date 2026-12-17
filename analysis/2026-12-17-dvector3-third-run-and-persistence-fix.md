# DVector3 trace workflow: third run and output persistence fix

Date: 2026-12-17
Branch: `server-0.5.2-client-test-gateway`

## Third run result

- Run: [50065959262](https://github.com/wans0heng/jggj/actions/runs/50065959262)
- Workflow commit: `de11ff364473197a7fa4545f16793aef9e9b41ea`
- Overall conclusion: success.
- Job: success.
- Download APK step: success.
- Verify/disassemble step: success.
- Upload step: success at the step level, but the run's artifacts API returned `total_count: 0`.

Important: the workflow deliberately exits 0 when the detected Build ID differs from the expected value. Therefore the successful verify step does NOT prove that the expected Build ID matched or that any disassembly was produced. The run's artifact list is empty, and the job summary/build identity values were not available through the current GitHub read interface. Consequently no detected Build ID or SHA256 values are asserted here.

## Output persistence adjustment

Committed workflow change:
- Commit: `392da80e3db8dec12aeb2e7d50c810725055c586`
- Workflow: `.github/workflows/trace-dvector3-protobuf.yml`
- Change: grant `contents: write` and add an always-run step to commit generated `output/*` files under `analysis/dvector3-run-<run_id>/`, so the trace evidence is stored in the repository rather than depending only on Actions artifact upload.

This workflow edit was made through the GitHub contents API. GitHub does not trigger new workflow runs from events caused by the repository's `GITHUB_TOKEN`, so this commit alone does not demonstrate that the new persistence step ran. A subsequent manually dispatched run or a normal user-originated workflow-file push is still needed.

## DVector3 conclusion

Still unresolved:
- Whether the downloaded client library Build ID equals `bae1389691c47de697b63f1f1108ba7e33892ecc`.
- SHA256 of the extracted APK and `libil2cpp.so`.
- Machine-code confirmation of DVector3 protobuf tags and wire types for X/Y/Z.
- Whether `WriteTo` and `MergeFrom` at the recorded RVAs belong to the exact intended client binary.

Do not treat inferred property order as confirmed protobuf field numbering. Do not change the v0.5.16 server APK based on this incomplete trace.

## Next action

Run the updated workflow once through a user-originated push or manual dispatch, then inspect the committed `analysis/dvector3-run-<run_id>/` files. Only disassemble the recorded RVAs if the Build ID matches.
