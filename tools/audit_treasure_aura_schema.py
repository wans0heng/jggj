#!/usr/bin/env python3
import sqlite3, struct, json, collections, pathlib
p=pathlib.Path("original-client-config.sqlite")
db=sqlite3.connect(f"file:{p}?mode=ro",uri=True)
db.row_factory=sqlite3.Row
def cols(t): return [r["name"] for r in db.execute(f'PRAGMA table_info("{t}")')]
def arr(b):
    if not b: return []
    n=struct.unpack_from("<I",b)[0]
    if len(b)!=4+n*4: raise ValueError((n,len(b)))
    return list(struct.unpack_from("<"+"i"*n,b,4))
for t in ("conf_Aura","conf_AuraEffect","conf_EffectCommon","conf_Magic"):
    print("TABLE_SCHEMA",t,json.dumps(cols(t),ensure_ascii=False))
aura_ids=set(); effect_ids=set(); examples=[]
for w in db.execute("SELECT sn,skillId,level FROM conf_MagicWrapper WHERE skillType=5 ORDER BY skillId,level"):
    m=db.execute("SELECT * FROM conf_Magic WHERE sn=?",(w["sn"],)).fetchone()
    if not m: continue
    for i in range(1,15):
        eid=int(m[f"effectId{i}"] or 0)
        et=int(m[f"effectType{i}"] or 0)
        if not eid: continue
        c=db.execute("SELECT * FROM conf_EffectCommon WHERE sn=?",(eid,)).fetchone()
        if not c: continue
        for field in ("hitAura","casterAura"):
            ids=arr(c[field])
            if ids:
                aura_ids.update(ids)
                examples.append({"skillId":w["skillId"],"level":w["level"],"magicSn":w["sn"],"slot":i,"effectType":et,"effectId":eid,"field":field,"auraIds":ids})
print("AURA_REFERENCES",json.dumps(examples,ensure_ascii=False))
print("AURA_IDS",sorted(aura_ids))
for aid in sorted(aura_ids):
    a=db.execute("SELECT * FROM conf_Aura WHERE sn=?",(aid,)).fetchone()
    print("AURA_ROW",aid,json.dumps(dict(a) if a else None,ensure_ascii=False,default=lambda x:{"blob_hex":x.hex()}))
    if a:
        # discover possible foreign-key columns by checking actual integer-valued columns
        for col in cols("conf_Aura"):
            val=a[col]
            if isinstance(val,int) and val>0:
                ae=db.execute("SELECT * FROM conf_AuraEffect WHERE sn=?",(val,)).fetchone()
                if ae:
                    effect_ids.add(val)
        for i in range(1,15):
            col=f"effectId{i}"
            if col in a.keys() and a[col]:
                effect_ids.add(int(a[col]))
print("AURA_EFFECT_IDS",sorted(effect_ids))
for eid in sorted(effect_ids):
    e=db.execute("SELECT * FROM conf_AuraEffect WHERE sn=?",(eid,)).fetchone()
    print("AURA_EFFECT_ROW",eid,json.dumps(dict(e) if e else None,ensure_ascii=False,default=lambda x:{"blob_hex":x.hex()}))
print("TABLE_COUNTS",json.dumps({t:db.execute(f'SELECT COUNT(*) FROM "{t}"').fetchone()[0] for t in ("conf_Aura","conf_AuraEffect")}))

# Exhaustive effect semantics inventory: do not infer meanings from numeric IDs.\n# This report is retained as a text file on the audit branch for direct review.
all_effects = db.execute("SELECT * FROM conf_AuraEffect ORDER BY type,triggerStage,sn").fetchall()
groups = collections.defaultdict(list)
for row in all_effects:
    key = (int(row["type"] or 0), int(row["triggerStage"] or 0), int(row["tickTime"] or 0))
    groups[key].append(row)
print("AURA_EFFECT_DISTRIBUTION")
for (typ, stage, tick), rows in sorted(groups.items()):
    print("AURA_EFFECT_GROUP", json.dumps({
        "type": typ, "triggerStage": stage, "tickTime": tick, "count": len(rows),
        "samples": [{
            "sn": int(x["sn"]), "desc": x["desc"],
            "lvMod": x["lvMod"], "params": [x[f"param{i}"] for i in range(1,13)],
            "opaque": [x[k].hex() for k in x.keys() if isinstance(x[k], bytes)]
        } for x in rows[:8]]
    }, ensure_ascii=False))
print("AURA_EFFECT_TYPE_TOTALS", json.dumps(dict(sorted(collections.Counter(int(x["type"] or 0) for x in all_effects).items()))))
print("AURA_EFFECT_STAGE_TOTALS", json.dumps(dict(sorted(collections.Counter(int(x["triggerStage"] or 0) for x in all_effects).items()))))
# Explicit Aura -> effect links, using only the six configured effectId columns.
print("AURA_EFFECT_LINKS")
for aid in sorted(aura_ids):
    a = db.execute("SELECT * FROM conf_Aura WHERE sn=?", (aid,)).fetchone()
    if not a: continue
    for i in range(1,7):
        eid = int(a[f"effectId{i}"] or 0)
        if not eid: continue
        e = db.execute("SELECT * FROM conf_AuraEffect WHERE sn=?", (eid,)).fetchone()
        print("AURA_EFFECT_LINK", json.dumps({
            "auraSn": aid, "auraName": a["name"], "slot": i, "effectSn": eid,
            "effect": dict(e) if e else None
        }, ensure_ascii=False, default=lambda x: {"blob_hex": x.hex()}))

# Follow numeric AuraEffect parameters that exactly match another AuraEffect SN.
# This is a referential audit only: a matching value is reported, not assumed to
# have a particular runtime meaning. It exposes chained damage/tick definitions.
print("AURA_EFFECT_PARAM_REFERENCES")
for source_id in sorted(effect_ids):
    source = db.execute("SELECT * FROM conf_AuraEffect WHERE sn=?", (source_id,)).fetchone()
    if not source: continue
    for index in range(1, 13):
        value = source[f"param{index}"]
        if not isinstance(value, int) or value <= 0: continue
        target = db.execute("SELECT * FROM conf_AuraEffect WHERE sn=?", (value,)).fetchone()
        if target:
            print("AURA_EFFECT_PARAM_LINK", json.dumps({
                "sourceEffectSn": source_id,
                "sourceDescription": source["desc"],
                "param": index,
                "targetEffectSn": value,
                "target": dict(target)
            }, ensure_ascii=False, default=lambda x: {"blob_hex": x.hex()}))

# Resolve terminal numeric/config references across every table that has an SN key.
# This reports matching source rows without assigning undocumented semantics.
print("AURA_EFFECT_CROSS_TABLE_SN_REFERENCES")
# Resolve every positive numeric AuraEffect parameter, not a hand-picked subset.
# This is essential for effects such as 万毒噬天 where Param1 points to 10000461+
# and those terminal IDs were previously omitted from the candidate set.
candidate_ids = set(effect_ids)
for source_id in effect_ids:
    source = db.execute("SELECT * FROM conf_AuraEffect WHERE sn=?", (source_id,)).fetchone()
    if not source: continue
    for index in range(1, 13):
        value = source[f"param{index}"]
        if isinstance(value, int) and value > 0:
            candidate_ids.add(value)
print("AURA_EFFECT_CANDIDATE_IDS", json.dumps(sorted(candidate_ids)))
for table_row in db.execute("SELECT name FROM sqlite_master WHERE type='table' ORDER BY name"):
    table = table_row["name"]
    table_columns = cols(table)
    if "sn" not in table_columns: continue
    # SQLite builds may cap bound variables at 999; query in small deterministic chunks.
    ordered_ids = sorted(candidate_ids)
    for offset in range(0, len(ordered_ids), 500):
        chunk = ordered_ids[offset:offset + 500]
        placeholders = ",".join("?" for _ in chunk)
        try:
            matches = db.execute(
                f'SELECT * FROM "{table}" WHERE sn IN ({placeholders}) ORDER BY sn',
                tuple(chunk)
            ).fetchall()
        except sqlite3.Error:
            continue
        for match in matches:
            print("AURA_EFFECT_CROSS_TABLE_ROW", json.dumps({
                "table": table, "row": dict(match)
            }, ensure_ascii=False, default=lambda x: {"blob_hex": x.hex()}))
