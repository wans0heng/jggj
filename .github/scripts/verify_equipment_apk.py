#!/usr/bin/env python3
"""Verify the packaged equipment attribute projection and functional item subset."""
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


# The functional item catalog is a required runtime asset. Verify the exact
# source-derived 2,991-row projection inside the APK, not only in the Git tree.
import base64
import gzip

ITEM_ASSET = "assets/data/items_functional.tsv.gz.b64"
ITEM_SHA256 = "1f67de24de8e7286d838c7c196f890d64339c88f6bfa560ae4e9f7be8bb6fc91"
ITEM_HEADER = "sn\toverlap\trecover_key\trecover_value\tquality\thp_heal"

with zipfile.ZipFile(APK) as archive:
    try:
        encoded = archive.read(ITEM_ASSET).decode("ascii").strip()
    except KeyError:
        raise SystemExit(f"FAIL: missing APK asset {ITEM_ASSET}")
try:
    item_payload = gzip.decompress(base64.b64decode(encoded, validate=True))
    item_text = item_payload.decode("utf-8")
except Exception as exc:
    raise SystemExit(f"FAIL: invalid functional item Base64/GZIP/UTF-8: {exc}")

item_digest = hashlib.sha256(item_payload).hexdigest()
if item_digest != ITEM_SHA256:
    raise SystemExit(f"FAIL: functional item TSV SHA-256 {item_digest}, expected {ITEM_SHA256}")
item_lines = item_text.splitlines()
if not item_lines or item_lines[0] != ITEM_HEADER:
    raise SystemExit("FAIL: functional item TSV header mismatch")
if len(item_lines) != 2992:
    raise SystemExit(f"FAIL: functional item TSV lines {len(item_lines)}, expected 2992 including header")
item_sns = set()
for line_no, line in enumerate(item_lines[1:], start=2):
    fields = line.split("\t")
    if len(fields) != 6:
        raise SystemExit(f"FAIL: malformed functional item TSV line {line_no}")
    sn, overlap, recover_key, recover_value, quality, hp_heal = fields
    try:
        values = [int(value) for value in fields]
        if values[0] <= 0 or values[1] <= 0 or any(value < 0 for value in values[2:]):
            raise ValueError
    except ValueError:
        raise SystemExit(f"FAIL: invalid functional item value at line {line_no}")
    if sn in item_sns:
        raise SystemExit(f"FAIL: duplicate functional item SN {sn}")
    item_sns.add(sn)
if len(item_sns) != 2991:
    raise SystemExit(f"FAIL: functional item unique SN count {len(item_sns)}, expected 2991")
print(f"PASS: {ITEM_ASSET}: 2,991 rows, 2,991 unique SNs")
print(f"PASS: functional item TSV SHA-256 {item_digest}")

# Verify the complete original equipment catalog is physically packaged in the APK.
EQUIPMENT_ASSET = "assets/all_conf/conf_Equipment.tsv"
EQUIPMENT_BYTES = 7923313
EQUIPMENT_SHA256 = "7906c156acb90848dc50388571ef35235a37837d89a7d98cab7eecb81121ac6e"
EQUIPMENT_ROWS = 20068

with zipfile.ZipFile(APK) as archive:
    try:
        equipment_info = archive.getinfo(EQUIPMENT_ASSET)
    except KeyError:
        raise SystemExit(f"FAIL: missing APK asset {EQUIPMENT_ASSET}")
    if equipment_info.compress_type != zipfile.ZIP_STORED:
        raise SystemExit(
            f"FAIL: original equipment TSV is compressed (ZIP method {equipment_info.compress_type}), expected STORED"
        )
    equipment_payload = archive.read(equipment_info)

if len(equipment_payload) != EQUIPMENT_BYTES:
    raise SystemExit(
        f"FAIL: original equipment TSV size {len(equipment_payload)}, expected {EQUIPMENT_BYTES}"
    )
equipment_digest = hashlib.sha256(equipment_payload).hexdigest()
if equipment_digest != EQUIPMENT_SHA256:
    raise SystemExit(
        f"FAIL: original equipment TSV SHA-256 {equipment_digest}, expected {EQUIPMENT_SHA256}"
    )
try:
    equipment_lines = equipment_payload.decode("utf-8").splitlines()
except UnicodeDecodeError as exc:
    raise SystemExit(f"FAIL: original equipment TSV is not UTF-8: {exc}")
if len(equipment_lines) != EQUIPMENT_ROWS + 1:
    raise SystemExit(
        f"FAIL: original equipment TSV rows {len(equipment_lines) - 1}, expected {EQUIPMENT_ROWS}"
    )
equipment_header = [column.strip() for column in equipment_lines[0].lstrip("#").split("\\t")]
required_columns = {"sn", "pos", "baseAttr", "baseAttrSectionMin", "baseAttrSectionMax"}
if not required_columns.issubset(set(equipment_header)):
    raise SystemExit(
        f"FAIL: original equipment TSV header missing columns {sorted(required_columns - set(equipment_header))}"
    )
equipment_sns = set()
for line_no, line in enumerate(equipment_lines[1:], start=2):
    fields = line.split("\\t")
    if len(fields) != len(equipment_header):
        raise SystemExit(
            f"FAIL: original equipment TSV column count mismatch at line {line_no}: {len(fields)}"
        )
    try:
        sn = int(fields[equipment_header.index("sn")])
        pos = int(fields[equipment_header.index("pos")])
    except ValueError:
        raise SystemExit(f"FAIL: invalid equipment SN/position at line {line_no}")
    if sn <= 0 or pos < 0:
        raise SystemExit(f"FAIL: invalid equipment SN/position at line {line_no}")
    if sn in equipment_sns:
        raise SystemExit(f"FAIL: duplicate original equipment SN {sn} at line {line_no}")
    equipment_sns.add(sn)
if len(equipment_sns) != EQUIPMENT_ROWS:
    raise SystemExit(
        f"FAIL: unique original equipment SN count {len(equipment_sns)}, expected {EQUIPMENT_ROWS}"
    )
print(
    f"PASS: {EQUIPMENT_ASSET}: {EQUIPMENT_BYTES} bytes, {EQUIPMENT_ROWS} rows, "
    f"{len(equipment_sns)} unique SNs"
)
print(f"PASS: original equipment TSV SHA-256 {equipment_digest}; ZIP method STORED (uncompressed)")
