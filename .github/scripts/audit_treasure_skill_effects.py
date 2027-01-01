#!/usr/bin/env python3
"""Extract every treasure skill's level-specific effect chain from original client SQLite."""
import collections
import json
import pathlib
import sqlite3
import struct
import sys

db_path = pathlib.Path(sys.argv[1])
db = sqlite3.connect(f"file:{db_path}?mode=ro", uri=True)
db.row_factory = sqlite3.Row
assert db.execute("PRAGMA integrity_check").fetchone()[0] == "ok"

tables = {r[0] for r in db.execute("SELECT name FROM sqlite_master WHERE type='table'")}
required = {"conf_MagicWrapper", "conf_Magic", "conf_EffectCommon", "conf_Formula"}
missing = required - tables
if missing:
    raise SystemExit(f"missing config tables: {sorted(missing)}")

def decode_int_array(blob):
    if not blob:
        return []
    if len(blob) < 4:
        raise ValueError(f"invalid int array header: {len(blob)} bytes")
    count = struct.unpack_from("<I", blob)[0]
    if len(blob) != 4 + count * 4:
        raise ValueError(f"invalid int array size: count={count} bytes={len(blob)}")
    return list(struct.unpack_from("<" + "i" * count, blob, 4))

wrappers = db.execute(
    "SELECT * FROM conf_MagicWrapper WHERE skillType=5 ORDER BY skillId, level, sn"
).fetchall()
effect_type_counts = collections.Counter()
effect_count = 0
missing_magic = []
all_chains = []
for wrapper in wrappers:
    magic = db.execute("SELECT * FROM conf_Magic WHERE sn=?", (wrapper["sn"],)).fetchone()
    if magic is None:
        missing_magic.append(int(wrapper["sn"]))
        continue
    effects = []
    for slot in range(1, 15):
        effect_type = int(magic[f"effectType{slot}"] or 0)
        effect_id = int(magic[f"effectId{slot}"] or 0)
        delay = int(magic[f"effectDelay{slot}"] or 0)
        if effect_type == 0 and effect_id == 0:
            continue
        effect_type_counts[effect_type] += 1
        effect_count += 1
        common = db.execute("SELECT * FROM conf_EffectCommon WHERE sn=?", (effect_id,)).fetchone() if effect_id else None
        formula = None
        aura = {}
        if common:
            formula_id = int(common["damageFormula"] or 0)
            if formula_id:
                formula = db.execute("SELECT * FROM conf_Formula WHERE sn=?", (formula_id,)).fetchone()
            for field in ("hitAura", "casterAura"):
                aura_ids = decode_int_array(common[field])
                if aura_ids and "conf_Aura" in tables:
                    resolved = []
                    for aura_id in aura_ids:
                        a = db.execute("SELECT * FROM conf_Aura WHERE sn=?", (aura_id,)).fetchone()
                        aura_effects = []
                        if a and "conf_AuraEffect" in tables:
                            for effect_slot in range(1, 7):
                                aura_effect_id = int(a[f"effectId{effect_slot}"] or 0)
                                if aura_effect_id:
                                    ae = db.execute("SELECT * FROM conf_AuraEffect WHERE sn=?", (aura_effect_id,)).fetchone()
                                    aura_effects.append(dict(ae) if ae else {"missingAuraEffectSn": aura_effect_id})
                        resolved.append({"auraSn": aura_id, "aura": dict(a) if a else None,
                                         "auraEffects": aura_effects})
                    aura[field] = resolved
        effects.append({
            "slot": slot, "effectType": effect_type, "effectId": effect_id, "delayMs": delay,
            "effectCommon": dict(common) if common else None,
            "formula": dict(formula) if formula else None,
            "auras": aura,
        })
    all_chains.append({
        "wrapper": dict(wrapper), "magic": dict(magic), "effects": effects
    })

print("TREASURE_SKILL_AUDIT",
      json.dumps({"wrapperCount": len(wrappers), "chainCount": len(all_chains),
                  "effectCount": effect_count, "effectTypeCounts": dict(effect_type_counts),
                  "missingMagicRows": missing_magic}, ensure_ascii=False))
for chain in all_chains:
    w = chain["wrapper"]
    print("TREASURE_SKILL",
          json.dumps({"skillId": w["skillId"], "level": w["level"], "wrapperSn": w["sn"],
                      "job": w["job"], "nameId": w["nameId"],
                      "effects": [{"slot": e["slot"], "type": e["effectType"],
                                   "id": e["effectId"], "delayMs": e["delayMs"],
                                   "formulaId": (e["effectCommon"] or {}).get("damageFormula"),
                                   "formula": (e["formula"] or {}).get("formula"),
                                   "hitAura": decode_int_array((e["effectCommon"] or {}).get("hitAura")),
                                   "casterAura": decode_int_array((e["effectCommon"] or {}).get("casterAura"))}
                                  for e in chain["effects"]]}, ensure_ascii=False))
out = pathlib.Path("treasure-skill-effect-audit.json")
out.write_text(json.dumps(all_chains, ensure_ascii=False, indent=2, default=lambda x: {"blob_hex": x.hex()}), encoding="utf-8")
print("TREASURE_SKILL_AUDIT_FILE", out, "bytes", out.stat().st_size)
if missing_magic:
    raise SystemExit("Some treasure skill wrappers have no matching conf_Magic rows")
