# 2027-01-01 Attribute 3160 / Bagua Palm / passive-job audit

## Verified source evidence

- `conf_Attribute` row `sn=3160` is named `tsWanwutongda`, described as `万物通达，鬼王，天书`. Its `valueId=3161` and `percentId=3162`.
- The original `conf_Formula` row `sn=10000101` (八卦神掌 main hit) explicitly reads `attacker.attr(3160)` in the damage formula. This is a combat-attribute reference, not a visual-effect identifier.
- The original `conf_Magic` rows `10000101` through `10000105` use `castActName=fqc_baguashenzhang_fb.act.txt` (and ride variant `qc_baguashenzhang_fb.act.txt`). The first hit uses effect `10000101`, delayed second effect `10000121`; these are the visual/combat effect chain, separate from attribute 3160.
- The original `conf_MagicWrapper` row for the treasure skill `10000101` has `skillType=5`, `job=0`, and no passive skills. This is consistent with a cross-job treasure skill wrapper.
- The original `conf_MagicPassiveEffect` rows `460201/460202/460203` each have `type=0`, `attrId=[3161]`, values 1/2/3. Their wrapper rows are for skill `4602`, `job=4`. This is a job-specific passive, not a generic treasure-skill effect.

## Server implementation status

- `GameTcpProtocolServer.roleAttributes()` currently does NOT call `MagicPassiveAttributeCatalog.bonuses`. It contains an explicit guard comment explaining that job-specific passive projection is disabled until ownership is verified. Therefore the 4602/job-4 passive is not currently being merged into every character's combat snapshot by this path.
- The eight-trigram damage formula currently reads `attackerAttributes[3160] ?: 0f`. The current role-attribute base list does not populate key 3160, and equipment attribute mapping does not map 3161. Therefore the server-side Bagua formula currently receives 0 for the Wanwutongda term. This is a known incomplete part, not a verified working bonus.
- `MagicPassiveAttributeCatalog` can decode passive arrays and resolve learned wrappers, but its current API has no role-job argument. It must remain unused until job ownership and the correct character/job mapping are verified. Do not wire it globally.
- No evidence links attribute 3160 to the Bagua Palm cast animation. The cast animation and formula attribute are distinct config fields/domains.

## Safe next steps

1. Establish the authoritative mapping from role `characterSn/profession` to `conf_MagicWrapper.job` and verify it against original `conf_Character` / client code.
2. Only then project passives whose wrapper `job` is either 0 (source-defined universal) or exactly the current role's verified job; never aggregate other-job passives.
3. Confirm how the client represents `conf_Attribute.valueId=3161` in the runtime EProp accessor before mapping it to formula key 3160.
4. Add parity tests for a job-4 character, a non-job-4 character, and a universal treasure skill. Until then leave passive projection disabled and keep the Bagua formula's missing Wanwutongda contribution explicit in diagnostics.

No production behavior or APK version was changed by this audit.
