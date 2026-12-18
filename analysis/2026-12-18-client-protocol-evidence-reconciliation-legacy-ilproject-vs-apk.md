# Client protocol evidence reconciliation: legacy ILProject versus current ARM64 APK

Date: 2026-12-18
Repository: `wans0heng/jggj`
Branch: `server-0.5.17-protocol-repair`

## Why this reconciliation was needed

Two sets of repository analysis reports appear to disagree:

1. Earlier reports on branch `server-0.5.2-client-test-gateway` describe a repaired ILProject/hot-update assembly and give concrete login/character message IDs and schemas.
2. The current `server-0.5.17-protocol-repair` analysis inspects the original Android APK's ARM64 IL2CPP binary and its extracted metadata. The focused schema scan did not recover those same concrete message declarations.

These are not automatically contradictory: the reports name different evidence inputs and analysis surfaces. They must not be merged into one unconditional claim until build identity and runtime loading are correlated.

## Legacy assembly evidence already recorded

The earlier report `analysis/2026-12-17-cslogin-sc-login-id-and-protobuf-schema-confirmed.md` records direct IL method-body constants from repaired assembly `a9902510919229aa1a20578c3c96d037_ILProject`:

- CSLogin / SCLogin: 30101 / 30102
- CSCharacterQuery / SCCharacterQuery: 30201 / 30202
- CSCharacterCreate / SCCharacterCreate: 30203 / 30204
- CSCharacterLogin / SCCharacterLogin: 30207 / 30208
- SCInitRoleBaseData / SCInitRoleDetailData: 30209 / 30210

That report also records CSLogin and SCLogin protobuf field schemas and a LoginMod handler path which, on successful SCLogin, immediately starts character query.

The earlier report `analysis/2026-12-17-character-login-message-ids-and-schema-audit.md` records character query/create/login schemas and explicitly warns that the empty SCInitRoleDetailData response is not proof of valid game-entry initialization.

The earlier report `analysis/2026-12-17-client-character-create-and-item-use-protocol-evidence.md` records the client construction of CSCharacterCreate and its five values: Name, CharacterSn, CharacterDiy, FaceId, HairId.

## Current original-APK evidence

The current branch's static analysis records:

- Original Android APK package `com.pwrd.zxback.laohu`, versionName `0.1.40`, versionCode `3`.
- ARM64 `libil2cpp.so`, Unity IL2CPP metadata v27.
- The current focused schema extraction found 18 `GOEGame.Message`-related types and 193 methods, mainly data/value messages.
- Exact legacy names such as `CSCharacterQuery`, `SCCharacterQuery`, `CSLogin`, and related character messages were not recovered by that focused extraction.
- The extraction is bounded and incomplete; this is not evidence that the messages do not exist in the shipped client.
- Current native evidence confirms the TCP receive path passes a numeric message ID and protobuf stream into a parser, and `PushPackage(int msgid, object msg)` receives an ID separately from the serialized object. The registry's actual contents and initializer remain unresolved.

## Reconciliation and confidence

| Claim | Evidence source | Current assessment |
|---|---|---|
| 30101/30102 CSLogin/SCLogin | Repaired ILProject method bodies | Strong for that assembly; not yet tied conclusively to current APK runtime |
| 30201–30210 character flow IDs | Repaired ILProject method bodies | Strong for that assembly; not yet independently recovered from current APK metadata |
| Current APK contains an equivalent login/role protocol | Current ARM64 parser/transport plus legacy assembly reports | Plausible, but concrete class mapping is not yet proven |
| Current APK uses exactly the legacy schemas | No build/runtime linkage yet | Unconfirmed |
| Current test server's matching numeric IDs guarantee login | Static protocol evidence only | Not proven; device test required |
| Empty SCInitRoleDetailData is enough to enter game | Legacy schema report explicitly warns against this | Not supported |

## Safe server decision

Do not remove or renumber the server's existing 30101/30102 and 30201–30210 handlers solely because the current focused IL2CPP extraction missed their names. The legacy reports provide direct method-body evidence for those IDs in a repaired assembly.

At the same time, do not claim the current APK is fully compatible merely because the server IDs match the older assembly. Keep server changes conservative until the build relationship is established.

## Next concrete analysis steps

1. Inspect the original APK's assets and streaming assets for hot-update assemblies, encrypted bundles, addressable catalogs, patch manifests, or remote ILProject payloads.
2. Compare hashes, assembly names, version metadata, and class/method signatures between the legacy repaired ILProject and any payload recovered from the current APK or its configured update source.
3. If the hot-update assembly is not embedded, trace the client update/bootstrap code and identify which package/version supplies it. Do not download or execute untrusted remote code automatically.
4. Once the exact runtime assembly is identified, re-run message-type, ID, WriteTo/MergeFrom schema, and LoginMod flow extraction against that exact build.
5. Then compare all request/response fields with the Kotlin server encoders and test the full path on a device, including 30209 and 30210 plus subsequent scene-entry messages.

## Status

- Legacy ILProject login/character IDs: documented in earlier reports.
- Exact linkage of legacy ILProject to current APK v0.1.40: unresolved.
- Current APK native TCP framing/parser: partially confirmed.
- Current APK's concrete generated login/role message map: unresolved.
- Server changes in this reconciliation: none.
- APK rebuilt or device-tested: no.
