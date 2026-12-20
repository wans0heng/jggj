# 2026-12-17 Item configuration database cross-check

## Source inspected

Local extracted configuration database:
`netmod-analysis/unity-analysis/exports/config_ConfData`

File identification: SQLite 3 database.

## Confirmed schema

The database contains table `conf_Item`. Its schema includes:

- `sn` (INTEGER PRIMARY KEY)
- `useEffect` (BLOB)
- `itemDirectlyUse` (INTEGER)
- `itemPromptUse` (INTEGER)
- other item metadata/configuration columns

This is consistent with the ClientPatch diagnostic handler reading `item.ItemConfig.useEffect` before deciding whether to send `CSItemUse` or delegate to treasure-box/bottle handlers.

## Important limitation

The `useEffect` column is stored as BLOB, not plain TEXT. A direct SQL text search for `acceptQuest` did not identify a row. A raw strings scan of the database shows the literal `acceptQuest` and nearby text/numeric strings (including `26002`), but this does not establish a row-level relationship or prove that 26002 is the item ID for that effect.

Therefore:
- do not assign `acceptQuest` to a specific item ID yet;
- do not assume the BLOB encoding is UTF-8 or a simple string array;
- do not implement item consumption or quest acceptance based on the raw strings scan.

## Next technical step

Identify the serialization format used for BLOB columns in `config_ConfData` (likely through the client config loader and its array/list decoding routines), then decode `conf_Item.useEffect` row-by-row and correlate confirmed item IDs with quest configuration.

No server code or APK was changed.
