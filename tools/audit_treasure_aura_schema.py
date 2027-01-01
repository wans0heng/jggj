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
