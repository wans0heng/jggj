# 2026-12-18 — Character protocol evidence boundary and server implementation review

Branch: `server-0.5.17-protocol-repair`

## Why this review exists

The repository contains protocol findings from an earlier repaired ILProject assembly and a separate analysis of the currently configured original Android APK. These are not yet proven to be the same client build. Findings from the earlier assembly must not automatically be attributed to the current APK.

## Earlier ILProject evidence (not yet tied to current APK)

The prior static IL review recorded the following message IDs and schemas:

| Message | ID | Earlier IL evidence |
|---|---:|---|
| CSCharacterQuery / SCCharacterQuery | 30201 / 30202 | empty request; response field 1 repeated nested character |
| CSCharacterCreate / SCCharacterCreate | 30203 / 30204 | request fields 1 name, 2 character SN, 3 DIY nested, 4 face, 5 hair; response fields 1 result, 2 character |
| CSCharacterLogin / SCCharacterLogin | 30207 / 30208 | request field 1 role ID; response fields 1 result, 2 ban end time, 3 timezone |
| SCInitRoleBaseData | 30209 | field 1 nested human; fields 2–3 int64; 4–9 int32; 10 repeated int32; 11 string |
| SCInitRoleDetailData | 30210 | non-empty schema with nested/repeated role inventory and detail data |

Related prior records:
- `analysis/2026-12-17-character-login-message-ids-and-schema-audit.md`
- `analysis/2026-12-17-character-list-create-login-and-role-base-audit.md`
- `analysis/2026-12-17-client-message-schema-compatibility.md`

The last record explicitly notes that these older findings were not proven against the currently configured APK.

## Current Android server implementation

The current `GameTcpProtocolServer.kt` dispatches:
- 30201 query: requires an authenticated account, ensures a default role, then sends 30202.
- 30203 create: reads protobuf fields 1–5 and sends 30204.
- 30207 login: reads role ID from field 1 and sends 30208, followed by role initialization messages on success.
- 30209 base data: emits nested human and time/world fields.
- 30210 detail data: current code has a dedicated builder; its actual emitted bytes and required fields still need to be checked against the same client build's parser/handler.

The server's IDs and outer field assumptions match the earlier ILProject notes. This is useful cross-checking, but it is not proof of compatibility with the APK now being re-analyzed.

## Current APK analysis workflow

Run 50225827104 is analyzing the APK configured in the GitHub workflow. At the time of this review it was still installing tools; APK download and IL2CPP extraction had not started. The new extractor adds a focused index of IL2CPP method names/signatures from `script.json`, targeting message classes, parser/registration, TCP networking, role messages and server-data parsing.

## Conclusions and guardrails

1. Keep the earlier ILProject schema evidence and current APK evidence in separate buckets until package/version/hash or assembly provenance proves they match.
2. Do not alter 30201–30210 wire behavior solely from the old schema notes.
3. A successful Actions run or generated method index is not runtime login evidence.
4. The 30210 response is a critical role-initialization checkpoint; verify the exact client parser, required-field checks and handler consumption before calling role login/game entry compatible.
5. Do not treat HTTP gateway endpoint coverage as proof that the TCP login and scene-entry sequence works.

## Next verification

When run 50225827104 completes:
- inspect its generated method index for actual class/method names and signatures;
- compare assembly/version identity with the earlier ILProject source;
- locate current-build message ID accessors or parser registration;
- only then compare exact request/response schemas with the Android server.
