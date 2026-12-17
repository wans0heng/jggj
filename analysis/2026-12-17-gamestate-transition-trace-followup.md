# GameState transition trace follow-up

Date: 2026-12-17
Repository: `wans0heng/jggj`
Workflow run: `50049477813`
Job: `154291919868`
Commit: `cd21aaadc39afce0124c38cd5412a80453e1a528`

## Execution result

The ARM64 extraction and disassembly steps completed. The final artifact upload did not complete: GitHub Actions reported that the artifact storage quota had been hit. The workflow step used `continue-on-error: true`, so the run is marked successful despite the missing artifact. The job log is therefore the only surviving output for this run.

## Call-site counts visible in the job log

- `EnterState` at RVA `0x18ac2f0`: 2 direct call sites.
- `OnStateChange` at RVA `0x18ac3d8`: 0 direct call sites.
- `IsState` at RVA `0x18ac560`: 6 direct call sites.

The log includes disassembly context for these call sites. It does not establish any new login message IDs, Protobuf fields, gateway endpoint, or server IP/port. In particular, the state helper call sites alone are insufficient to infer a complete login-state transition graph.

## Existing protocol evidence to use as the authoritative baseline

The detailed report `analysis/2026-12-17-login-server-selection-protocol.md` already contains recovered ILProject/ClientPatch findings, including:

- Base TCP login IDs and schemas: `CSLogin 30101`, `SCLogin 30102`, `CSCharacterQuery 30201`, `SCCharacterQuery 30202`, `CSCharacterLogin 30207`, `SCCharacterLogin 30208`, `SCInitRoleBaseData 30209`, and `SCInitRoleDetailData 30210`.
- The 8-byte TCP frame header: big-endian total frame length followed by big-endian message ID.
- The split HTTP routing: directory/server-list requests use `SERVER_LIST_HOST` (the local config uses port 8787); login/version/maintenance requests are rewritten to port 19011.
- Server JSON keys and `ServerData` mapping, plus the `roleList[].role` structure.
- The matching API-18 `ClientPatch` behavior, including gateway UID propagation into directory URLs and the optional post-entry `CSClientPatchTest 65001` / `SCClientPatchTest 65002` diagnostic exchange.

Do not regress to the earlier assumption that message IDs and schemas are still wholly unknown; use the detailed protocol report as the current evidence baseline.

## Next work

1. Continue with the detailed protocol report and focus on the remaining unverified transition: maintenance response -> selected server data -> TCP connect -> first `CSLogin` send.
2. Recover the exact maintenance response branches and verify which server fields are actually required versus optional.
3. Trace the direct caller of the native TCP connect method and correlate it with the selected `ServerData.ip/port` object.
4. Avoid relying on Actions artifacts until storage quota is available. Prefer committing small text reports directly to the repository; keep large binary artifacts out of the workflow unless necessary.

## Evidence boundary

No new protocol IDs, fields, or gateway values were recovered by this GameState helper trace. The counts above are direct-call counts from the disassembly log only.
