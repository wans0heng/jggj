#!/usr/bin/env python3
"""Verify the exact original client SQLite database is embedded in the APK."""
import hashlib
import pathlib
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
    with archive.open(info) as source:
        while True:
            chunk = source.read(1024 * 1024)
            if not chunk:
                break
            size += len(chunk)
            digest.update(chunk)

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
