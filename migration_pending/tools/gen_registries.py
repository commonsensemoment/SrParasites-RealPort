import re,os,sys
sys.path.insert(0,'/home/claude/tools'); import jport
NEW='/tmp/new1109/com/dhanantry/scapeandrunparasites/'; PORT='/home/claude/port/src/main/java/com/example/scapeandrunparasites/'
paths={}
for root in (NEW,PORT):
    for r,_,fs in os.walk(root):
        for f in fs:
            if f.endswith('.java'): paths.setdefault(f[:-5],os.path.join(r,f))
def convexpr(e):
    for a,b in jport.CLS.items(): e=re.sub(r'(?<![\w.])'+re.escape(a)+r'\b',b,e)
    for rx,rep in jport.FIELD_RX: e=re.sub(rx,rep,e)
    e=re.sub(r'\b(?:func|field)_\d+_\w+',lambda m:jport.SRG.get(m.group(0),m.group(0)),e)
    return jport.regget(e)
def class_regname(cls):
    p=paths.get(cls)
    if not p: return None
    t=open(p,errors='replace').read()
    m=re.search(r'setRegistryName\((?:"srparasites", )?"([\w.]+)"',t) or re.search(r'super\([^;]*?"([a-z_0-9]+)"',t)
    return m.group(1) if m else None
def add_imports(target,body):
    have={i.split('.')[-1][:-1] for i in re.findall(r'import [\w.]+;',target)}
    pkg=re.search(r'package ([\w.]+);',target).group(1)
    imps=[]
    for n in sorted(set(re.findall(r'\b([A-Z]\w*)\b',re.sub(r'"[^"]*"','""',body)))):
        if n in have or n not in jport.IMP or jport.IMP[n]==pkg or n.isupper(): continue
        imps.append(f'import {jport.IMP[n]}.{n};')
    if imps: target=re.sub(r'\nimport ','\n'+'\n'.join(imps)+'\nimport ',target,1)
    return target
def emit(cls,kind):
    src=open(NEW+'init/'+cls+'.java').read(); tp=PORT+'init/'+cls+'.java'; tgt=open(tp).read()
    have=set(re.findall(r'RegistryObject<\w+(?:<\w+>)?> (\w+) =',tgt)); havenames=set(re.findall(r'(?:register|registerWithItem)\("([\w.]+)"',tgt))
    lines=[]; skipped=0
    if kind=='potion':
        rx=r'public static final Potion (\w+) = new (\w+)\((.*)\);'
    elif kind=='block':
        rx=r'SRPBlocks\.(\w+) = new (\w+)\((.*)\);'
    else:
        rx=r'^\s*(?:SRPItems\.)?(\w+) = new (Item\w*|Weapon\w*|Armor\w*)\((.*)\);'
    seen=set()
    for m in re.finditer(rx,src,re.M):
        name,c,args=m.groups()
        if name in have or name in seen: continue
        seen.add(name)
        s=re.search(r'"([a-z_0-9.]+)"',args)
        reg=s.group(1) if s else (class_regname(c) or name.lower())
        if kind=='item' and c in ('ItemMobSpawner',): reg='itemmobspawner_'+reg
        if reg in havenames: reg=name.lower()
        if reg in havenames: skipped+=1; continue
        havenames.add(reg)
        a=convexpr(args)
        if c=='BlockHarleskinnSlab':
            if args.startswith('true'): continue   # 1.16.5 slabs include the double state
            a=re.sub(r', \(SlabBlock\)SRPBlocks\.\w+(?:\.get\(\))?$','',a)
        if kind=='block':
            lines.append(f'    public static final RegistryObject<Block> {name} = registerWithItem("{reg}",\n            () -> new {c}({a}), true);')
        elif kind=='potion':
            lines.append(f'    public static final RegistryObject<Effect> {name} = EFFECTS.register("{reg}",\n            () -> new {c}({a}));')
        else:
            lines.append(f'    public static final RegistryObject<Item> {name} = ITEMS.register("{reg}", () -> new {c}({a}));')
    body='\n'.join(lines)
    i=tgt.rindex('}')
    tgt=tgt[:i]+'\n    // --- Added in SRP 1.10.9 ---\n'+body+'\n'+tgt[i:]
    tgt=add_imports(tgt,body)
    open(tp,'w').write(tgt)
    unresolved=sorted(set(re.findall(r'\b(?:func|field)_\d+_\w+',body)))
    print(cls,'added',len(lines),'dup-skipped',skipped,'srg-left',unresolved[:5])
import shutil
for r,_,fs in os.walk('/home/claude/tools/handwritten'):
    for f in fs:
        dst=PORT+os.path.relpath(os.path.join(r,f),'/home/claude/tools/handwritten')
        os.makedirs(os.path.dirname(dst),exist_ok=True); shutil.copy(os.path.join(r,f),dst)
emit('SRPPotions','potion'); emit('SRPBlocks','block'); emit('SRPItems','item')
# compat constructor for effects
p=PORT+'potion/SRPEffectBase.java'; t=open(p).read()
m=re.search(r'(\s*)public SRPEffectBase\(String (\w+), EffectType',t)
if m and 'boolean isBad' not in t:
    t=t[:m.start()]+'\n    public SRPEffectBase(String name, boolean isBad, int color, int iconX, int iconY) {\n        this(name, isBad ? EffectType.HARMFUL : EffectType.BENEFICIAL, color);\n    }\n'+t[m.start():]
    open(p,'w').write(t); print('effect compat ctor added')
