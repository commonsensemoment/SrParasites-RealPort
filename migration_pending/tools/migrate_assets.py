#!/usr/bin/env python3
"""Migrate resource changes (1.9.21 -> 1.10.9) from the 1.12.2 jar-dump into the 1.16.5 port resources."""
import subprocess, json, os, re, sys, hashlib, collections
SRC='/home/claude/srp12'; RES='/home/claude/port/src/main/resources'
OLD='e96c4bb'; NEW='64c3c4a'; NS='srparasites'; A='assets/'+NS+'/'
DRY='--dry' in sys.argv
warn=collections.defaultdict(list); stats=collections.Counter()

def git(*a, text=False):
    r=subprocess.run(['git','-C',SRC]+list(a),capture_output=True)
    return r.stdout.decode('utf8','replace') if text else r.stdout

def dest(p):
    """old repo path -> port resource path (relative) or None"""
    if not p.startswith(A): return None
    s=p[len(A):]
    if s=='logo2.png': return None
    for a,b in (('textures/blocks/','textures/block/'),('textures/items/','textures/item/'),('textures/effect/','textures/mob_effect/')):
        if s.startswith(a): s=b+s[len(a):]; break
    if s.startswith('recipes/') or s.startswith('advancements/') or s.startswith('loot_tables/') or s.startswith('structures/'):
        return 'data/'+NS+'/'+s
    if s.startswith('lang/'):
        return A+s.replace('.lang','.json')
    return A+s

def fix_tex(t):
    t=t.replace(NS+':blocks/',NS+':block/').replace(NS+':items/',NS+':item/')
    t=re.sub(r'"(blocks|items)/',lambda m:'"'+m.group(1)[:-1]+'/',t) if False else t
    return t

def conv_model(path,b):
    t=b.decode('utf8')
    return fix_tex(t).encode()

def conv_blockstate(path,b):
    j=json.loads(b.decode('utf8'))
    name=os.path.basename(path)[:-5]
    out={}
    if 'multipart' in j: 
        j=fix_model_refs(j); return json.dumps(j,indent=2).encode()
    defaults=j.get('defaults',{}); variants=j.get('variants',{})
    def mref(m):
        if m is None: return m
        if ':' in m: ns,n=m.split(':',1)
        else: ns,n=NS,m
        if ns==NS and not n.startswith('block/'): n='block/'+n
        return ns+':'+n
    def flat(v):
        if isinstance(v,list): return [flat(x) for x in v]
        d=dict(defaults); d.update(v) if isinstance(v,dict) else None
        d={k:val for k,val in d.items() if k in('model','x','y','uvlock','weight')} | {'__tex':d.get('textures')}
        if 'model' not in d: d['model']=name
        tex=d.pop('__tex')
        d['model']=mref(d['model'])
        if tex:
            h=hashlib.md5(json.dumps(tex,sort_keys=True).encode()).hexdigest()[:6]
            mn=d['model'].split(':',1)[1]+'_'+h
            tex={k:fix_tex(str(v)) for k,v in tex.items()}
            mdl={'parent':d['model'],'textures':tex}
            extra_models[ 'assets/'+NS+'/models/'+mn+'.json']=json.dumps(mdl,indent=2)
            d['model']=NS+':'+mn
        return d
    extra_models.clear()
    for k,v in variants.items():
        if k=='inventory': continue
        nk='' if k=='normal' else k
        if isinstance(v,dict) and 'submodel' in v: warn['submodel'].append(name); continue
        # property-keyed groups like {"facing": {"north": {...}}} are forge style
        if isinstance(v,dict) and v and all(isinstance(x,dict) and not ('model' in x or 'x' in x or 'y' in x) for x in v.values()) and 'model' not in v:
            warn['forge-property-group'].append(name); out[nk]=flat({}); continue
        out[nk]=flat(v)
    if not out: out['']=flat({})
    return json.dumps({'variants':out},indent=2).encode()
extra_models={}
pending={}
def fix_model_refs(j):
    s=json.dumps(j); s=re.sub(r'"model": ?"(?:'+NS+r':)?(?!block/)([^"]+)"',lambda m:'"model": "'+NS+':block/'+m.group(1)+'"',s); return json.loads(s)

pending_flag=[]
def conv_recipe(path,b):
    pending_flag.clear()
    j=json.loads(b.decode('utf8')); name=os.path.basename(path)
    def ing(x):
        if isinstance(x,list): return [ing(i) for i in x]
        if isinstance(x,dict):
            d=dict(x)
            if d.get('type')=='forge:ore_dict':
                ore=str(d.pop('ore')); mm=re.fullmatch(r'dye([A-Z]\w*)',ore)
                if mm: return {'tag':'forge:dyes/'+re.sub(r'(?<!^)([A-Z])',r'_\1',mm.group(1)).lower()}
                warn['oredict-unmapped'].append(name+':'+ore); pending_flag.append(1); return {'tag':'srparasites:'+re.sub(r'(?<!^)([A-Z])',r'_\1',ore).lower()}
            if 'data' in d:
                if d['data'] not in (0,32767): warn['recipe-meta'].append(name+':'+str(d.get('item'))+'@'+str(d['data'])); pending_flag.append(1)
                d.pop('data')
            return d
        return x
    t=j.get('type','')
    if t=='forge:ore_shaped': j['type']='minecraft:crafting_shaped'
    if t=='forge:ore_shapeless': j['type']='minecraft:crafting_shapeless'
    if 'key' in j: j['key']={k:ing(v) for k,v in j['key'].items()}
    if 'ingredients' in j: j['ingredients']=[ing(i) for i in j['ingredients']]
    if 'ingredient' in j: j['ingredient']=ing(j['ingredient'])
    if isinstance(j.get('result'),dict):
        j['result']=ing(j['result'])
    out=json.dumps(j,indent=2).encode()
    if pending_flag: pending[os.path.basename(path)]=out
    return out

def conv_adv(path,b):
    j=json.loads(b.decode('utf8'))
    d=j.get('display',{})
    if isinstance(d.get('icon'),dict): d['icon'].pop('data',None)
    for c in j.get('criteria',{}).values():
        tr=c.get('trigger'); cond=c.setdefault('conditions',{}) if 'conditions' in c else {}
        if tr=='minecraft:player_killed_entity' and isinstance(cond.get('entity'),str): cond['entity']={'type':cond['entity']}
        if tr=='minecraft:inventory_changed':
            for it in cond.get('items',[]): it.pop('data',None)
    return json.dumps(j,indent=2).encode()

def conv_lang(path,b):
    out={}
    for l in b.decode('utf8','replace').splitlines():
        l=l.strip()
        if not l or l.startswith('//') or l.startswith('#') or '=' not in l: continue
        k,v=l.split('=',1); k=k.strip()
        if k.endswith('.name'): k=k[:-5]
        if k.startswith('tile.'): k='block.'+k[5:]
        elif k.startswith('mob_effect.'): k='effect.'+k[11:]
        elif re.match(r'^(splash_potion|lingering_potion|tipped_arrow|potion)\.',k): continue
        out[k]=v
    return json.dumps(out,indent=2,ensure_ascii=False).encode()

def convert(p,b):
    s=p[len(A):]
    if s.startswith('models/') and p.endswith('.json'): return conv_model(p,b)
    if s.startswith('blockstates/'): return conv_blockstate(p,b)
    if s.startswith('recipes/') and p.endswith('.json') and not s.startswith('recipes/_'): return conv_recipe(p,b)
    if s.startswith('advancements/') and p.endswith('.json'): return conv_adv(p,b)
    if s.startswith('lang/'): return conv_lang(p,b)
    return b

def write(rel,b):
    full=os.path.join(RES,rel)
    if os.path.exists(full) and (rel.endswith('/lang/en_us.json') or rel.endswith('lang/'+os.path.basename(rel)) and '/lang/' in rel or rel.endswith('/sounds.json')):
        try:
            base=json.load(open(full,encoding='utf8')); base.update(json.loads(b.decode('utf8'))); b=json.dumps(base,indent=2,ensure_ascii=False).encode()
        except Exception as e: warn['merge-fail'].append(rel)
    if not DRY:
        os.makedirs(os.path.dirname(full),exist_ok=True)
        open(full,'wb').write(b)

def main():
    ch=git('diff','--name-status','-M',OLD,NEW,'--','assets',text=True).splitlines()
    for line in ch:
        f=line.split('\t'); st=f[0][0]
        if st=='D':
            d=dest(f[1]); 
            if d and os.path.exists(os.path.join(RES,d)):
                stats['deleted']+=1
                if not DRY: os.remove(os.path.join(RES,d))
            continue
        if st=='R':
            d=dest(f[1]); 
            if d and os.path.exists(os.path.join(RES,d)) and not DRY: os.remove(os.path.join(RES,d))
            p=f[2]
        else: p=f[1]
        d=dest(p)
        if not d: stats['skipped']+=1; continue
        b=git('show',NEW+':'+p)
        try: b=convert(p,b)
        except Exception as e: warn['ERROR'].append(p+': '+str(e)[:80]); continue
        if d.startswith('data/srparasites/recipes/') and os.path.basename(d) in pending:
            if not DRY:
                os.makedirs('/home/claude/port/migration_pending/recipes',exist_ok=True)
                open('/home/claude/port/migration_pending/recipes/'+os.path.basename(d),'wb').write(b)
            stats['recipes_pending']+=1; continue
        write(d,b); stats['written']+=1
        for k,v in list(extra_models.items()):
            write(k.replace('assets/','assets/',1),v.encode()); stats['extra_models']+=1
        extra_models.clear()
    print(dict(stats))
    for k,v in sorted(warn.items()): print(f'WARN {k}: {len(v)} e.g. {v[:3]}')
main()
