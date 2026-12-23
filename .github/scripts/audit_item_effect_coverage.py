#!/usr/bin/env python3
"""Audit every original conf_Item useEffect against verified server handlers."""
import collections, json, pathlib, sqlite3, struct, sys
DB = pathlib.Path(sys.argv[1])
EXPECTED_ROWS = 4562

def decode_string_array(blob):
    if blob is None: return []
    data = memoryview(blob)
    if len(data) < 4: raise ValueError("short string-array header")
    count = struct.unpack_from("<i", data, 0)[0]
    if count < 0: raise ValueError("negative string-array count")
    pos, values = 4, []
    for _ in range(count):
        if pos >= len(data): raise ValueError("truncated string-array length")
        size = data[pos]; pos += 1
        if pos + size > len(data): raise ValueError("truncated string-array value")
        values.append(bytes(data[pos:pos + size]).decode("utf-8")); pos += size
    if pos != len(data): raise ValueError("trailing string-array bytes")
    return values

# Conservative labels: partial does not imply every item using that effect is enabled.
STATUS = {
    "*do_hp_increase": ("implemented", "Aura-backed HP recovery handler"),
    "*do_mp_increase": ("implemented", "Aura-backed MP recovery handler"),
    "*do_hp_full": ("implemented", "Full HP recovery handler"),
    "*do_mp_full": ("implemented", "Full MP recovery handler"),
    "do_award": ("partial", "Only deterministic fixed-item awards are accepted"),
    "addTitle": ("partial", "Only source-verified title mappings are accepted"),
    "*addAura": ("partial", "Only mapped Aura rows and supported conflict rules"),
    "*do_nrg_full": ("implemented", "Equipped slot-311 magic weapon; source-verified energy and level cap; transactional consume/update"),
}
db = sqlite3.connect(f"file:{DB}?mode=ro", uri=True)
db.row_factory = sqlite3.Row
integrity = db.execute("PRAGMA integrity_check").fetchone()[0]
if integrity != "ok": raise SystemExit(f"SQLite integrity failure: {integrity}")
rows = db.execute('SELECT sn, itemDirectlyUse, useEffect FROM conf_Item ORDER BY sn').fetchall()
if len(rows) != EXPECTED_ROWS:
    raise SystemExit(f"conf_Item row count mismatch: {len(rows)} != {EXPECTED_ROWS}")
counts, samples = collections.Counter(), collections.defaultdict(list)
direct_use = effect_rows = 0
for row in rows:
    if int(row["itemDirectlyUse"] or 0) == 1: direct_use += 1
    effects = decode_string_array(row["useEffect"])
    if not effects: continue
    effect_rows += 1
    root = effects[0].strip() or "<empty-root>"
    status, note = STATUS.get(root, ("unimplemented", "No verified server handler"))
    key = (root, status, note); counts[key] += 1
    if len(samples[key]) < 12: samples[key].append(int(row["sn"]))
print(f"ITEM_EFFECT_AUDIT rows={len(rows)} directUse={direct_use} nonEmptyUseEffect={effect_rows}")
summary = collections.Counter()
for (root, status, note), count in sorted(counts.items()):
    entry = {"effect": root, "status": status, "items": count, "sampleItemSn": samples[(root,status,note)], "note": note}
    print("ITEM_EFFECT", json.dumps(entry, ensure_ascii=False, sort_keys=True))
    summary[status] += count
print("ITEM_EFFECT_SUMMARY", json.dumps(dict(sorted(summary.items())), ensure_ascii=False))
