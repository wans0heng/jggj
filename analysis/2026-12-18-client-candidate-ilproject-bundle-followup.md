# Candidate ILProject AssetBundle Follow-up

Date: 2026-12-18
Branch: `server-0.5.17-protocol-repair`

## Finding

The original APK runtime payload index contains:

- `assets/a9902510919229aa1a20578c3c96d037.bundle`
- Size: 6,433,532 bytes
- Compressed size: 4,656,299 bytes
- Header: UnityFS, Unity 2020.3.40f1

The basename matches the identifier of the previously examined legacy repair assembly `a9902510919229aa1a20578c3c96d037_ILProject`.

This is a strong candidate for targeted inspection, but the filename and UnityFS header alone do not establish that the bundle contains the ILProject DLL or the legacy protocol classes.

## Existing APK extraction results

The analysis workflow successfully downloaded the original APK, extracted client configuration, decompiled DEX code, dumped IL2CPP metadata, generated protocol/symbol/disassembly indexes, and completed all analysis steps in run 50302828638.

The run ended successfully. Its commit steps reported no new tracked analysis changes, and its private artifact-upload step is disabled. The generated summary was therefore not available as a workflow artifact.

## Targeted static inspection added

Workflow commit: `5b8b87157ec5a06d9725643556e79eddea5b2937`

The workflow now has a targeted UnityPy inspection step for the matching bundle. It is designed to:

1. Enumerate Unity serialized object types and names.
2. Inspect TextAsset byte contents for legacy protocol/type markers.
3. Identify embedded DLL-like payloads by filename or PE header.
4. Record hashes and metadata without executing any embedded code.
5. Commit only the textual inspection report; extracted candidate binaries remain in the ephemeral runner workspace.

The workflow is active, but a run for this commit has not yet been confirmed. Do not treat the targeted bundle inspection as completed until the new report exists.

## Protocol implications

If static inspection finds the legacy ILProject assembly and the known message names, that would connect the legacy protocol evidence to an asset shipped inside the current APK. It would still be necessary to establish that the client actually loads that asset at runtime (for example through a loader/catalog/manifest path) before treating the old message IDs and flow as definitive for the current client.

Do not change server message IDs or handlers solely on the basis of the matching bundle filename.


## Result from the existing all-bundle static scan

The committed `analysis/client-runtime-payload-inspection.md` includes the exact candidate bundle:

- `assets/a9902510919229aa1a20578c3c96d037.bundle`
- Size: 6,433,532 bytes
- SHA-256: `79beb5e5f71f0fa3820bdb35736a94e9bdf86c101bf065cb49054591853c5f50`
- UnityPy objects: 2 total — one AssetBundle and one TextAsset.
- The only TextAsset has an empty name and zero bytes; no ILProject/protocol marker is present.

This targeted evidence does **not** support the hypothesis that this APK bundle directly contains the legacy ILProject assembly. The matching basename remains only a naming coincidence/correlation unless a loader or external catalog proves otherwise. This candidate bundle is not a source of the missing login/role message classes based on its current serialized-object contents.

The workflow's broad bundle-inspection step is currently disabled because the previous static scan found no useful TextAsset payloads. Future effort should prioritize tracing runtime assembly loading/catalog references and the message registry's FieldInfo[] producer rather than repeatedly scanning this same bundle.
