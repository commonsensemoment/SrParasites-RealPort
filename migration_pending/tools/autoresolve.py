import os,re,sys,difflib,collections
sys.path.insert(0,'/home/claude/tools'); from merge3 import _norm
ROOT='/home/claude/port/src/main/java'
only=sys.argv[1] if len(sys.argv)>1 else ''
stat=collections.Counter(); left=collections.Counter()
def ratio(a,b): return difflib.SequenceMatcher(None,a,b).ratio()
for r,_,fs in os.walk(ROOT):
    for f in fs:
        p=os.path.join(r,f)
        if not f.endswith('.java') or only not in p: continue
        t=open(p).read()
        if 'apply manually' not in t: continue
        L=t.split('\n'); out=[]; i=0
        # first pass: collect hunks
        hunks=[]
        while i<len(L):
            if '<<<<<<< SRP-1.10.9' in L[i]:
                j=i
                while '>>>>>>>' not in L[j]: j+=1
                blk=L[i+1:j]; sep=next(k for k,x in enumerate(blk) if '======= new' in x)
                hunks.append((i,j,[x[5:] for x in blk[:sep] if x.startswith('// - ')],blk[sep+1:])); i=j+1
            else: i+=1
        remove=set(); inserts={}; resolved_hunks=set()
        for hi,(a,b,old,new) in enumerate(hunks):
            cand=[k for k in range(max(0,a-100),min(len(L),b+160)) if not L[k].startswith('//') and L[k].strip() and k not in remove]
            matched=[]; used=set()
            for o in old:
                no=_norm(o)
                if len(no)<4: continue
                best=None;br=0
                for k in cand:
                    if k in used: continue
                    r_=ratio(no,_norm(L[k]))
                    if r_>br: br=r_;best=k
                if best is not None and br>=0.74: matched.append(best); used.add(best)
            need=len([o for o in old if len(_norm(o))>=4])
            if old and need and (len(matched)/need<0.7 or (need>8 and len(matched)/need<0.85)): left[os.path.relpath(p,ROOT)]+=1; continue
            for k in matched: remove.add(k)
            pos=min(matched) if matched else a
            inserts.setdefault(pos,[]).extend(new)
            remove.update(range(a,b+1)); resolved_hunks.add(hi); stat['resolved']+=1
        if not resolved_hunks: continue
        res=[]
        for k,l in enumerate(L):
            if k in inserts: res.extend(inserts[k])
            if k in remove and not (a_b:=None): continue
            if k in remove: continue
            res.append(l)
        # hunks resolved but whose marker lines were removed; unresolved remain intact
        # handle inserts anchored at removed/marker positions that were skipped by 'continue' above
        open(p,'w').write('\n'.join(res))
        stat['files']+=1
print(dict(stat),'unresolved hunks',sum(left.values()),'in files',len(left))
