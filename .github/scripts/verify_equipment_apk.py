#!/usr/bin/env python3
"""Verify the complete equipment TSV is present in an APK as an uncompressed asset."""
import hashlib
import sys
import zipfile

APK = sys.argv[1]
ASSET = "assets/data/equipment_attributes.tsv"
EXPECTED_BYTES = 231931
EXPECTED_SHA256 = "9954cefab7dfad285198dda57412ead22844fb13115219952e5d39093328ac29"
EXPECTED_ROWS = 17756
EXPECTED_SNS = 16693
EXPECTED_HEADER = "# item_sn\tpanel_key\tbonus"

with zipfile.ZipFile(APK) as archive:
    try:
        info = archive.getinfo(ASSET)
    except KeyError:
        raise SystemExit(f"FAIL: missing APK asset {ASSET}")
    if info.compress_type != zipfile.ZIP_STORED:
        raise SystemExit(f"FAIL: TSV is compressed (ZIP method {info.compress_type}), expected STORED")
    payload = archive.read(info)

if len(payload) != EXPECTED_BYTES:
    raise SystemExit(f"FAIL: TSV size {len(payload)}, expected {EXPECTED_BYTES}")
digest = hashlib.sha256(payload).hexdigest()
if digest != EXPECTED_SHA256:
    raise SystemExit(f"FAIL: TSV SHA-256 {digest}, expected {EXPECTED_SHA256}")

try:
    lines = payload.decode("utf-8").splitlines()
except UnicodeDecodeError as exc:
    raise SystemExit(f"FAIL: TSV is not UTF-8: {exc}")
if not lines or lines[0] != EXPECTED_HEADER:
    raise SystemExit("FAIL: TSV header mismatch")
rows = lines[1:]
if len(rows) != EXPECTED_ROWS:
    raise SystemExit(f"FAIL: TSV row count {len(rows)}, expected {EXPECTED_ROWS}")
sns = set()
pairs = set()
for line_no, line in enumerate(rows, start=2):
    fields = line.split("\t")
    if len(fields) != 3:
        raise SystemExit(f"FAIL: malformed TSV line {line_no}")
    sn, key, bonus = fields
    pair = (sn, key)
    if pair in pairs:
        raise SystemExit(f"FAIL: duplicate SN/panel key pair at line {line_no}: {pair}")
    pairs.add(pair)
    sns.add(sn)
    try:
        if int(sn) <= 0 or int(key) < 0 or int(bonus) < 0:
            raise ValueError
    except ValueError:
        raise SystemExit(f"FAIL: invalid numeric value at line {line_no}")
if len(sns) != EXPECTED_SNS:
    raise SystemExit(f"FAIL: unique equipment SN count {len(sns)}, expected {EXPECTED_SNS}")
print(f"PASS: {ASSET}: {EXPECTED_BYTES} bytes, {EXPECTED_ROWS} rows, {EXPECTED_SNS} SNs")
print(f"PASS: SHA-256 {digest}; ZIP method STORED (uncompressed)")
