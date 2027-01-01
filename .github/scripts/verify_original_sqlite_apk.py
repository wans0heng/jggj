#!/usr/bin/env python3
"""Verify the exact original client SQLite database embedded in the APK and audit initial skill wrappers."""
import hashlib
import pathlib
import sqlite3
import sys
import zipfile

APK = pathlib.Path(sys.argv[1])
ASSET = "assets/data/original-client-config.sqlite"
EXPECTED_SIZE = 37_871_616
EXPECTED_SHA256 = "beb71af2fc40ce7a349567740abc30b589da4842d622831d1ad5a0784c342092"

with zipfile.ZipFile(APK) as archive:
    try:
        info = archive.getinfo(ASSET)
    except KeyError:
        raise SystemExit(f"FAIL: APK is missing {ASSET}")
    if info.file_size != EXPECTED_SIZE:
        raise SystemExit(
            f"FAIL: packaged SQLite size={info.file_size}, expected={EXPECTED_SIZE}"
        )
    digest = hashlib.sha256()
    size = 0
    database_bytes = bytearray()
    with archive.open(info) as source:
        while True:
            chunk = source.read(1024 * 1024)
            if not chunk:
                break
            size += len(chunk)
            digest.update(chunk)
            database_bytes.extend(chunk)

actual = digest.hexdigest()
if size != EXPECTED_SIZE or actual != EXPECTED_SHA256:
    raise SystemExit(
        f"FAIL: packaged SQLite bytes={size}, sha256={actual}; "
        f"expected bytes={EXPECTED_SIZE}, sha256={EXPECTED_SHA256}"
    )
print(
    f"PASS: APK embeds exact original client SQLite: {size} bytes, "
    f"SHA-256 {actual}; ZIP compression={info.compress_type}, "
    f"compressed_size={info.compress_size}"
)

# Read the exact verified client DB from the APK. This exposes the source-of-truth
# initial wrapper level/type so server-side seed/sync behavior is not guessed.
db = sqlite3.connect(":memory:")
db.row_factory = sqlite3.Row
db.deserialize(bytes(database_bytes))
columns = (
    "sn, skillId, level, maxLevel, requireLevel, requireSkill, "
    "needLastJobLevelTotalPoint, job, jobLevel, isInitUnlock, skillType"
)
initial_rows = db.execute(
    f"SELECT {columns} FROM conf_MagicWrapper "
    "WHERE isInitUnlock != 0 OR sn = 101 ORDER BY sn"
).fetchall()
print("MAGIC_WRAPPER_INITIAL_UNLOCK_AUDIT_BEGIN")
print(f"initial_unlock_rows={len([row for row in initial_rows if row[9] != 0])}")
for row in initial_rows:
    print("wrapper=" + repr(row))
print("MAGIC_WRAPPER_INITIAL_UNLOCK_AUDIT_END")
skill12_rows = db.execute(
    f"SELECT {columns} FROM conf_MagicWrapper WHERE skillId = 12 ORDER BY level"
).fetchall()
print("MAGIC_WRAPPER_SKILL_12_AUDIT_BEGIN")
for row in skill12_rows:
    print("wrapper=" + repr(row))
print("MAGIC_WRAPPER_SKILL_12_AUDIT_END")

# Audit the exact source skill and Aura rows implicated by the runtime logs.
def render_row(row):
    result = {}
    for key in row.keys():
        value = row[key]
        if isinstance(value, bytes):
            result[key] = {"blob_bytes": len(value), "hex_prefix": value[:96].hex()}
        else:
            result[key] = value
    return result

for table in ("conf_MagicWrapper", "conf_Magic", "conf_Aura", "conf_AuraEffect"):
    print(f"ORIGINAL_CONFIG_SCHEMA_{table}_BEGIN")
    schema = db.execute(f'PRAGMA table_info("{table}")').fetchall()
    print("columns=" + repr([(row[1], row[2]) for row in schema]))
    print(f"ORIGINAL_CONFIG_SCHEMA_{table}_END")

for table in ("conf_MagicWrapper", "conf_Magic"):
    columns = {row[1] for row in db.execute(f'PRAGMA table_info("{table}")')}
    print(f"ORIGINAL_SKILL_ROWS_{table}_BEGIN")
    if "sn" in columns:
        for row in db.execute(f'SELECT * FROM "{table}" WHERE sn IN (10000101,100001,1013) ORDER BY sn'):
            print("by_sn=" + repr(render_row(row)))
    if "skillId" in columns:
        for row in db.execute(f'SELECT * FROM "{table}" WHERE skillId=100001 ORDER BY level'):
            print("by_skillId=" + repr(render_row(row)))
    print(f"ORIGINAL_SKILL_ROWS_{table}_END")

# Search 1013 across integer fields without assuming it is an Aura ID or skill ID.
for table in ("conf_Magic", "conf_MagicWrapper", "conf_Aura", "conf_AuraEffect"):
    schema = db.execute(f'PRAGMA table_info("{table}")').fetchall()
    integer_columns = [row[1] for row in schema if "INT" in (row[2] or "").upper()]
    for column in integer_columns:
        try:
            rows = db.execute(f'SELECT * FROM "{table}" WHERE "{column}"=1013 LIMIT 20').fetchall()
        except sqlite3.Error:
            continue
        for row in rows:
            print(f"VALUE_1013_{table}_{column}=" + repr(render_row(row)))

