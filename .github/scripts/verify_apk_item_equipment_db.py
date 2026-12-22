#!/usr/bin/env python3
"""Validate original APK SQLite item/equipment catalogs without consulting server catalogs."""
import argparse
import json
import sqlite3
import hashlib
import struct
from pathlib import Path

def decode_string_array(blob):
    if blob is None:
        return []
    if len(blob) < 4:
        raise ValueError("string-array blob shorter than count header")
    count = struct.unpack_from("<I", blob, 0)[0]
    pos, values = 4, []
    for _ in range(count):
        if pos >= len(blob):
            raise ValueError("string-array truncated before element length")
        size = blob[pos]
        pos += 1
        if pos + size > len(blob):
            raise ValueError("string-array truncated in UTF-8 payload")
        values.append(blob[pos:pos+size].decode("utf-8"))
        pos += size
    if pos != len(blob):
        raise ValueError("string-array has trailing bytes")
    return values

def decode_int32_array(blob):
    if blob is None:
        return []
    if len(blob) < 4:
        raise ValueError("int32-array blob shorter than count header")
    count = struct.unpack_from("<I", blob, 0)[0]
    if len(blob) != 4 + count * 4:
        raise ValueError(f"int32-array byte length mismatch count={count} bytes={len(blob)}")
    return list(struct.unpack_from("<" + "i"*count, blob, 4)) if count else []

def rows(db, table):
    return db.execute(f'SELECT * FROM "{table}"').fetchall()

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("database", type=Path)
    ap.add_argument("--output", type=Path, required=True)
    args = ap.parse_args()
    raw = args.database.read_bytes()
    if not raw.startswith(b"SQLite format 3\x00"):
        raise SystemExit("input is not a SQLite database")
    db = sqlite3.connect(f"file:{args.database}?mode=ro", uri=True)
    db.row_factory = sqlite3.Row
    integrity = db.execute("PRAGMA integrity_check").fetchone()[0]
    if integrity != "ok":
        raise SystemExit(f"SQLite integrity_check failed: {integrity}")
    report = {
        "source": str(args.database),
        "sha256": hashlib.sha256(raw).hexdigest(),
        "bytes": len(raw),
        "integrity_check": integrity,
        "tables": {},
        "checks": {},
        "use_effect_counts": {},
        "errors": [],
    }
    for table in ("conf_Item", "conf_Equipment", "conf_EquipmentPos",
                  "conf_EquipmentAttribute", "conf_EquipmentAttributeSet",
                  "conf_EquipmentElementN", "conf_EquipmentElementAttrN",
                  "conf_EquipmentRefineN", "conf_EquipmentSlotN",
                  "conf_EquipmentProduce", "conf_ItemExchangeAward",
                  "conf_Aura", "conf_AuraEffect", "conf_Award",
                  "conf_Drugs", "conf_Magic", "conf_MagicWrapper",
                  "conf_MagicPassiveEffect", "conf_ProduceItem"):
        exists = db.execute("SELECT 1 FROM sqlite_master WHERE type='table' AND name=?", (table,)).fetchone()
        if exists:
            report["tables"][table] = len(rows(db, table))
    items = rows(db, "conf_Item")
    item_columns = [x[1] for x in db.execute('PRAGMA table_info("conf_Item")')]
    report["checks"]["conf_Item_columns"] = item_columns
    effects = {}
    bad_item_blobs = 0
    for row in items:
        data = dict(row)
        sn = data.get("sn")
        try:
            decoded = decode_string_array(data.get("useEffect"))
            if decoded:
                effects[str(sn)] = decoded
                report["use_effect_counts"][decoded[0]] = report["use_effect_counts"].get(decoded[0], 0) + 1
            if data.get("itemName") is not None:
                decode_string_array(data["itemName"])
        except Exception as exc:
            bad_item_blobs += 1
            report["errors"].append(f"conf_Item sn={sn}: {exc}")
    report["checks"]["item_blob_decode_errors"] = bad_item_blobs
    equipment = rows(db, "conf_Equipment")
    columns = [x[1] for x in db.execute('PRAGMA table_info("conf_Equipment")')]
    report["checks"]["conf_Equipment_columns"] = columns
    duplicate_sns = []
    seen = set()
    equipment_blob_errors = 0
    equipment_array_fields = [c for c in columns if c.lower().endswith(("attr", "attrn", "sectionmin", "sectionmax", "attribute"))]
    for row in equipment:
        data = dict(row)
        sn = data.get("sn")
        if sn in seen:
            duplicate_sns.append(sn)
        seen.add(sn)
        for field in equipment_array_fields:
            value = data.get(field)
            if isinstance(value, bytes):
                try:
                    decode_int32_array(value)
                except Exception as exc:
                    equipment_blob_errors += 1
                    report["errors"].append(f"conf_Equipment sn={sn} field={field}: {exc}")
    report["checks"]["equipment_duplicate_sn_count"] = len(duplicate_sns)
    report["checks"]["equipment_array_blob_decode_errors"] = equipment_blob_errors
    report["checks"]["equipment_array_blob_fields"] = equipment_array_fields
    report["checks"]["nonempty_use_effect_items"] = len(effects)
    report["checks"]["use_effect_total"] = sum(report["use_effect_counts"].values())
    report["checks"]["status"] = "pass" if not report["errors"] and not duplicate_sns else "fail"
    db.close()
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(report["checks"], ensure_ascii=False, indent=2))
    if report["checks"]["status"] != "pass":
        raise SystemExit("APK catalog validation failed; see JSON report")

if __name__ == "__main__":
    main()
