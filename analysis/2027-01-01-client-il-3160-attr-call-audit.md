# 2027-01-01 Client IL audit: 3160 lookup and treasure-skill UI path

## Confirmed client-side formula use

Artifact: `original-scriptlib-martial-skill-il`, Actions run 53131654262, artifact 18398740941.

- `GOEGame.Function_10000101` (method token `0x06000ffb`) pushes integer `3160`, then calls `GOEGame.Attr` (token `0x06000306`). The numeric result is multiplied by `0.03` and added into the 八卦神掌 main-hit damage expression.
- The same `Attr(3160)` lookup is present in `Function_10000102` through `Function_10000106`, and in several other formula families.
- Original config audit independently found `conf_Attribute.sn=3160` named `tsWanwutongda`, with valueId=3161 and percentId=3162.
- This establishes 3160 as a combat attribute lookup key in these formula methods. It does not establish that the UI label “乾坤之伤 +1” uses this same namespace.

## Treasure UI/config structures found in the client IL

- Client data class `GOEGame.ConfMagicTreasure` has fields `sn`, `name`, `skillPool`, `skillDisplayLv`, `baseAttrId`, `baseAttrMin`, `baseAttrMax`, `attrRateId`, and related fields.
- Separate data classes exist for `ConfMagicTreasureSkillPool`, `ConfMagicTreasureLevel`, `ConfMagicTreasureEnchant`, `ConfMagicTreasureBloodRef`, and `ConfMagicTreasureTime`.
- Client cultivation panel class `GOEGame.SkillCultivate.UIInfo_SkillMagicTreasure` builds nine skill-cell entries. Its `SetMagicTreasureSkillInfo` method iterates the nine entries and uses the configured skill IDs/levels to initialize and bind each cell. This is the UI path for the nine cultivation entries, not proof of the separate intrinsic-effect label mapping.
- The treasure detail UI class `GOEGame.MagicTreasure.UI_MagicTreasure` is separate from the cultivation panel; the detail rendering still needs a deeper field-to-label trace.

## Conclusions and limits

The client has separate treasure configuration structures and a distinct combat attribute accessor. Do not equate `ConfMagicTreasure.skillDisplayLv`, a special-effect level shown in UI, `ConfMagic.effectId/effectDelay`, and `Attr(3160)` until the actual UI getter and configuration rows connect them.

No server formula or 3160 mapping was changed on the basis of this audit. In particular, do not globally map 3160 to a treasure-specific effect or to job passive 4602.

## Next required work

1. Extract/parse the Unity config bundle so actual `ConfMagicTreasure`, `ConfMagicTreasureSkillPool`, `ConfMagic`, `ConfEffectCommon`, and `ConfFormula` rows can be joined.
2. Trace the detail UI's skill/effect label getter to identify the exact config field behind “乾坤之伤 +1”.
3. Compare at least two treasure skills and their `effectId/effectDelay` chains to determine whether effects are per-skill.
