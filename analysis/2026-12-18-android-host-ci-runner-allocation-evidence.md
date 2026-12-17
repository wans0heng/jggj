# Runner allocation evidence for Android Host CI failure (2026-12-18)

This supplements `2026-12-18-android-host-ci-run21-run30-audit.md`.

## Direct API evidence

For workflow run `50100130321` (Build #30), the attempt-specific Jobs API was queried separately:

- Attempt 1: `/actions/runs/50100130321/attempts/1/jobs`
  - Job ID: `154469238335`
  - `steps: []`
  - `runner_id: 0`
  - `runner_name: ""`
  - `runner_group_id: 0`
  - `runner_group_name: ""`
  - Started: `2026-12-17T16:23:10Z`
  - Completed: `2026-12-17T16:23:31Z`

- Attempt 2: `/actions/runs/50100130321/attempts/2/jobs`
  - Job ID: `154471184687`
  - `steps: []`
  - `runner_id: 0`
  - `runner_name: ""`
  - `runner_group_id: 0`
  - `runner_group_name: ""`
  - Started: `2026-12-17T16:25:39Z`
  - Completed: `2026-12-17T16:25:41Z`

Both attempts have no recorded runner identity and no workflow steps. This is substantially stronger evidence for a failure before runner allocation/step execution than the elapsed time alone. It still does not identify the underlying GitHub-side cause.

The associated check run `154471184687` reports exactly one annotation and links to:
`https://api.github.com/repos/wans0heng/jggj/check-runs/154471184687/annotations`.

The current GitHub connector rejects that annotations endpoint as not allowlisted, so the annotation contents remain unavailable from this session. The normal Actions UI job page is the best remaining place to inspect the annotation.

## Conclusion

Do not modify app source or blame .NET/Android compilation based on this failure. Both attempts failed before any runner or step was recorded. The next useful diagnostic is the check annotation / GitHub Actions service-side failure reason. A new build should be triggered only after this is inspected or via an authorized manual workflow dispatch; this session currently has no dedicated workflow-dispatch action.

