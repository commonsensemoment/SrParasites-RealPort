import os,re,json,glob
A='/home/claude/port/src/main/resources/assets/srparasites/'
src=open('/home/claude/port/src/main/java/com/example/scapeandrunparasites/init/SRPBlocks.java').read()
regs=re.findall(r'registerWithItem\("([a-z0-9_.]+)",\s*\(\) -> new (\w+)',src)
def load(n):
    f=A+'blockstates/'+n+'.json'
    return json.load(open(f)) if os.path.exists(f) else None
def first(v): return v[0] if isinstance(v,list) else v
def dump(n,j): json.dump(j,open(A+'blockstates/'+n+'.json','w'),indent=2)
miss=[]; c={'slab':0,'wall':0,'button':0,'item':0}
for n,cls in regs:
    if 'Slab' in cls:
        j=load(n) or load(n.replace('slabhalf','slab')) or load(n.replace('_slab','_slabhalf'))
        d=load(n+'_double') or load(n.replace('slabhalf','slabdouble')) or load(n.replace('slabhalf','slab_double'))
        if not j or 'variants' not in j: miss.append(n); continue
        if any(k.startswith('type=') for k in j['variants']): continue
        v=j['variants']; bot=next((x for k,x in v.items() if 'half=bottom' in k),first(list(v.values()))); top=next((x for k,x in v.items() if 'half=top' in k),bot)
        dbl=first(list(d['variants'].values())) if d and 'variants' in d else bot
        dump(n,{'variants':{'type=bottom':bot,'type=top':top,'type=double':dbl}}); c['slab']+=1
    elif 'Wall' in cls:
        j=load(n)
        if not j or 'multipart' not in j: miss.append(n); continue
        for part in j['multipart']:
            w=part.get('when',{})
            for k in ('north','south','east','west'):
                if w.get(k)=='true': w[k]='low|tall'
        dump(n,j); c['wall']+=1
    elif 'Button' in cls:
        j=load(n)
        if not j or 'variants' not in j: miss.append(n); continue
        if any('face=' in k for k in j['variants']): continue
        out={}
        for k,v in j['variants'].items():
            p=dict(x.split('=') for x in k.split(',') if '=' in x); f=p.get('facing'); pw=p.get('powered','false')
            if f in ('up','down'):
                face='floor' if f=='up' else 'ceiling'
                for d_,y in (('north',0),('east',90),('south',180),('west',270)):
                    nv=dict(first(v)); 
                    if y: nv['y']=y
                    out[f'face={face},facing={d_},powered={pw}']=nv
            elif f: out[f'face=wall,facing={f},powered={pw}']=v
        dump(n,{'variants':out}); c['button']+=1
for n,cls in regs:
    f=A+'models/item/'+n+'.json'
    if not os.path.exists(f) and os.path.exists(A+'models/block/'+n+'.json'):
        json.dump({'parent':'srparasites:block/'+n},open(f,'w')); c['item']+=1
nobs=[n for n,_ in regs if not os.path.exists(A+'blockstates/'+n+'.json')]
noitem=[n for n,_ in regs if not os.path.exists(A+'models/item/'+n+'.json')]
print(c,'unconvertible',len(miss),miss[:4]); print('blocks without blockstate',len(nobs),nobs[:8]); print('without item model',len(noitem))
made=0; still=[]
for n in nobs:
    cands=[n,n.replace('slabhalf','slab'),n+'_0']
    m=next((c_ for c_ in cands if os.path.exists(A+'models/block/'+c_+'.json')),None)
    if m:
        dump(n,{'variants':{'':{'model':'srparasites:block/'+m}}}); made+=1
        f=A+'models/item/'+n+'.json'
        if not os.path.exists(f): json.dump({'parent':'srparasites:block/'+m},open(f,'w'))
    else: still.append(n)
print('simple blockstates added',made,'still without',len(still),still[:10])
