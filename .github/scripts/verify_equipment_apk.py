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


# The equipment-position table is a separate, required runtime asset. The old
# 20k-row equipment resource archive is intentionally no longer packaged.
POSITION_ASSET = "assets/all_conf/conf_EquipmentPos.tsv"
EXPECTED_POSITION_HEADER = "# sn\tequipType\tprofession\tpic\tnameText"
EXPECTED_POSITION_ROWS = 22
EXPECTED_POSITION_SLOTS = {
    "11": "1", "21": "2", "31": "3", "41": "4", "51": "5",
    "61": "6", "62": "6", "211": "21", "221": "22",
    "231": "23", "241": "24", "251": "25", "311": "31",
    "321": "32", "331": "33", "411": "41", "421": "42",
    "431": "43", "441": "44", "451": "45", "461": "46", "511": "51",
}
with zipfile.ZipFile(APK) as archive:
    try:
        position_info = archive.getinfo(POSITION_ASSET)
    except KeyError:
        raise SystemExit(f"FAIL: missing APK asset {POSITION_ASSET}")
    if position_info.compress_type != zipfile.ZIP_STORED:
        raise SystemExit(
            f"FAIL: equipment-position TSV is compressed (ZIP method "
            f"{position_info.compress_type}), expected STORED"
        )
    position_payload = archive.read(position_info)
try:
    position_lines = position_payload.decode("utf-8").splitlines()
except UnicodeDecodeError as exc:
    raise SystemExit(f"FAIL: equipment-position TSV is not UTF-8: {exc}")
if not position_lines or position_lines[0] != EXPECTED_POSITION_HEADER:
    raise SystemExit("FAIL: equipment-position TSV header mismatch")
position_rows = position_lines[1:]
if len(position_rows) != EXPECTED_POSITION_ROWS:
    raise SystemExit(
        f"FAIL: equipment-position row count {len(position_rows)}, "
        f"expected {EXPECTED_POSITION_ROWS}"
    )
position_slots = {}
for line_no, line in enumerate(position_rows, start=2):
    fields = line.split("\\t")
    if len(fields) != 5:
        raise SystemExit(f"FAIL: malformed equipment-position TSV line {line_no}")
    sn, equip_type, profession, pic, name_text = fields
    if sn in position_slots:
        raise SystemExit(f"FAIL: duplicate equipment-position SN {sn}")
    if not sn.isdigit() or not equip_type.isdigit() or not profession.isdigit() or not name_text.isdigit() or not pic:
        raise SystemExit(f"FAIL: invalid equipment-position data at line {line_no}")
    position_slots[sn] = equip_type
if position_slots != EXPECTED_POSITION_SLOTS:
    missing = sorted(set(EXPECTED_POSITION_SLOTS) - set(position_slots))
    extra = sorted(set(position_slots) - set(EXPECTED_POSITION_SLOTS))
    wrong = {sn: (position_slots.get(sn), expected)
             for sn, expected in EXPECTED_POSITION_SLOTS.items()
             if position_slots.get(sn) != expected}
    raise SystemExit(
        f"FAIL: equipment-position mapping mismatch; missing={missing}, "
        f"extra={extra}, wrong={wrong}"
    )
print(
    f"PASS: {POSITION_ASSET}: {EXPECTED_POSITION_ROWS} unique slots; "
    "SN 311 maps to equipType 31; ZIP method STORED"
)
