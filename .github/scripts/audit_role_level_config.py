#!/usr/bin/env python3
"""Inspect authoritative role-level and quest requirement fields in the original client SQLite."""
import json
import pathlib
import sqlite3
import sys

path = pathlib.Path(sys.argv[1])
db = sqlite3.connect(f"file:{path}?mode=ro", uri=True)
db.row_factory = sqlite3.Row
assert db.execute("PRAGMA integrity_check").fetchone()[0] == "ok"

tables = [r[0] for r in db.execute(
    "SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%' ORDER BY name"
)]
report = {"levelTable": None, "questLevelTables": []}
print("=== conf_Levelup schema and all rows ===")
if "conf_Levelup" not in tables:
    raise SystemExit("authoritative conf_Levelup table is missing")
columns = [dict(r) for r in db.execute('PRAGMA table_info("conf_Levelup")')]
report["levelTable"] = {"columns": columns}
print(json.dumps(columns, ensure_ascii=False))
rows = [dict(r) for r in db.execute('SELECT * FROM "conf_Levelup" ORDER BY 1')]
report["levelTable"]["rows"] = rows
print(json.dumps(rows, ensure_ascii=False))
print("=== possible quest-level requirement schemas ===")
for table in tables:
    cols = [dict(r) for r in db.execute(f'PRAGMA table_info("{table}")')]
    names = [str(c["name"]) for c in cols]
    lower = [n.lower() for n in names]
    level_cols = [names[i] for i, n in enumerate(lower)
                  if "level" in n or n in {"lv", "needlv", "minlv"}]
    quest_cols = [names[i] for i, n in enumerate(lower)
                  if "quest" in n or n in {"sn", "id"}]
    if level_cols and (quest_cols or "quest" in table.lower()):
        count = db.execute(f'SELECT COUNT(*) FROM "{table}"').fetchone()[0]
        entry = {"table": table, "count": count, "columns": names, "levelColumns": level_cols}
        report["questLevelTables"].append(entry)
        print(json.dumps(entry, ensure_ascii=False))
output = pathlib.Path("role-level-config-audit.json")
output.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\\n", encoding="utf-8")
print(f"Wrote {output} ({output.stat().st_size} bytes)")
