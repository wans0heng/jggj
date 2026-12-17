# 2026-12-17 Decoded conf_Item.useEffect and linked item to quest

## Source and method

Inspected the local SQLite database:

`netmod-analysis/unity-analysis/exports/config_ConfData`

Table: `conf_Item`

The `useEffect` column is a compact binary array. The examined records show this layout:

- first 4 bytes: little-endian element count;
- then, for each element: one-byte UTF-8 byte length followed by that many UTF-8 bytes.

For example, the BLOB for item 203981 is:

`02 00 00 00 0b "acceptQuest" 05 "26002"`

This decodes to a two-element array:
1. `acceptQuest`
2. `26002`

The interpretation is corroborated by other rows with different element counts and strings in the same column.

## Confirmed item-to-quest link

### Item row: conf_Item.sn = 203981

- `itemName` BLOB decodes to: 天界榜文
- `itemText`: 使用后接取天界榜文任务：击杀18个修罗云游天将，奖励1个天界圣器。135级可使用
- `itemQuality`: 4
- `type`: 3
- `useEffect`: [`acceptQuest`, `26002`]

### Quest row: conf_Quest.sn = 26002

The row exists and contains:
- `name`: 天界榜文
- `type`: 2
- `acceptCondition`: 920204
- `acceptMode`: 2

This establishes a direct configuration link from item 203981 to quest 26002. The item description and quest name also agree.

## What this proves and what it does not

Proven:
- `useEffect` is not opaque arbitrary binary; at least the inspected rows use a count + length-prefixed UTF-8 string-array encoding.
- Item 203981 is configured with `acceptQuest` and quest parameter 26002.
- Quest 26002 is the 天界榜文 quest in `conf_Quest`.

Not yet proven:
- whether every `useEffect` BLOB in every table/version uses exactly this encoding;
- the server-side CSItemUse handler behavior and response;
- whether the server should consume item 203981 on successful quest acceptance;
- whether acceptance conditions, duplicate acceptance, level checks, and inventory mutation are enforced server-side.

## Implementation guidance

Do not yet add a generic CSItemUse handler or hardcode this item/quest pair. First recover the original `OnSCItemUse` handler and server message semantics, then implement quest acceptance as a transaction that validates ownership, item count, quest eligibility, and duplicate state before applying the verified consumption rule.

No Android server code or APK was changed.
