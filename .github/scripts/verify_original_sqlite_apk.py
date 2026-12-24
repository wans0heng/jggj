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
