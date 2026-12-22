import re, difflib
def _norm(l):
    l=l.strip(); l=re.sub(r'\((?:double|float|int|long)\)\s*(?=[-\d(])','',l); l=re.sub(r'(\d\.\d+)[fFdD]\b',r'\1',l); l=re.sub(r'\b(\d+)[fFdD]\b',r'\1',l); l=re.sub(r'(\d\.\d+)[dD]\b',r'\1',l); l=re.sub(r'\b(\d+)[dD]\b',r'\1',l); l=re.sub(r'\s+',' ',l); return re.sub(r'\s*([(){},;=+\-*/<>!&|?:])\s*',r'\1',l)
def _prep(text):
    lines=text.split('\n'); idx=[i for i,l in enumerate(lines) if l.strip() and l.strip()!='@Override']
    return lines,idx,[_norm(lines[i]) for i in idx]
def merge3(ours,base,theirs):
    O,oi,on=_prep(ours); B,bi,bn=_prep(base); T,ti,tn=_prep(theirs)
    sm_bo=difflib.SequenceMatcher(None,bn,on,autojunk=False)
    bmap={}
    for a,b,n in sm_bo.get_matching_blocks():
        for k in range(n): bmap[a+k]=b+k
    # fuzzy-map unmapped base lines to ours lines lying between mapped neighbours
    def ratio(a,b):
        return difflib.SequenceMatcher(None,a,b).ratio() if a and b else 0
    used=set(bmap.values()); nb=len(bn); k=0
    while k<nb:
        if k in bmap: k+=1; continue
        s0=k
        while k<nb and k not in bmap: k+=1
        lo=(bmap[s0-1]+1) if s0>0 and (s0-1) in bmap else 0
        hi=bmap[k] if k<nb and k in bmap else len(on)
        cur=lo
        for q in range(s0,k):
            best=None;br=0.0
            for c in range(cur,min(hi,cur+40)):
                if c in used: continue
                r=ratio(bn[q],on[c])
                if r>br: br=r;best=c
            if best is not None and br>=0.80 and len(bn[q])>6:
                bmap[q]=best; used.add(best); cur=best+1
    sm_bt=difflib.SequenceMatcher(None,bn,tn,autojunk=False)
    edits=[]; conflicts=0
    for tag,i1,i2,j1,j2 in sm_bt.get_opcodes():
        if tag=='equal': continue
        new_lines=T[ti[j1]:(ti[j2-1]+1 if j2>j1 else ti[j1] if j1<len(ti) else len(T))] if j2>j1 else []
        if i2>i1:
            mapped=[bmap.get(k) for k in range(i1,i2)]
            ok=all(m is not None for m in mapped) and all(mapped[k+1]==mapped[k]+1 for k in range(len(mapped)-1))
            if ok:
                o1=oi[mapped[0]]; o2=oi[mapped[-1]]+1
                edits.append((o1,o2,new_lines,False)); continue
        else:
            prev=bmap.get(i1-1) if i1>0 else -1
            nxt=bmap.get(i1) if i1<len(bn) else len(on)
            if prev is not None and nxt is not None and nxt==(prev+1 if prev>=0 else 0) or (prev is not None and nxt is not None and nxt==prev+1):
                pos=(oi[prev]+1) if prev>=0 else 0
                edits.append((pos,pos,new_lines,False)); continue
        if all(('DataFixer' in x or 'registerFixes' in x or 'DataFixesManager' in x or 'FMLCommonHandler' in x or 'EntityList.func_191303' in x) or not x.strip() for x in (B[bi[i1]:(bi[i2-1]+1)] if i2>i1 else [])+new_lines) and (i2>i1 or new_lines): continue
        # conflict: anchor after last mapped base line before i1
        k=i1-1
        while k>=0 and bmap.get(k) is None: k-=1
        pos=(oi[bmap[k]]+1) if k>=0 else 0
        old_lines=B[bi[i1]:(bi[i2-1]+1)] if i2>i1 else []
        blk=['// <<<<<<< SRP-1.10.9 (apply manually): replaces/adds the following, previously:']+['// - '+x.strip() for x in old_lines]+['// ======= new:']+new_lines+['// >>>>>>>']
        edits.append((pos,pos,blk,True)); conflicts+=1
    out=O[:]
    for o1,o2,nl,c in sorted(edits,key=lambda e:(e[0],e[1]),reverse=True):
        out[o1:o2]=nl
    return '\n'.join(out),conflicts

def plan(ours,base,theirs):
    """return (ours_lines, edits) where each edit = (delete_index_set, insert_pos, new_lines)"""
    O,oi,on=_prep(ours); B,bi,bn=_prep(base); T,ti,tn=_prep(theirs)
    def ratio(a,b): return difflib.SequenceMatcher(None,a,b).ratio() if a and b else 0
    bmap={}
    for a,b,n in difflib.SequenceMatcher(None,bn,on,autojunk=False).get_matching_blocks():
        for k in range(n): bmap[a+k]=b+k
    edits=[]; used=set(); skipped=[0]
    for tag,i1,i2,j1,j2 in difflib.SequenceMatcher(None,bn,tn,autojunk=False).get_opcodes():
        if tag=='equal': continue
        new=T[ti[j1]:ti[j2-1]+1] if j2>j1 else []
        old=B[bi[i1]:bi[i2-1]+1] if i2>i1 else []
        if all(('DataFixer' in x or 'registerFixes' in x or 'DataFixesManager' in x) or not x.strip() for x in old+new) and (old or new): continue
        k=i1-1
        while k>=0 and bmap.get(k) is None: k-=1
        anchor=(oi[bmap[k]]+1) if k>=0 else 0
        if i2>i1:
            mapped=[bmap.get(q) for q in range(i1,i2)]
            if all(m is not None for m in mapped) and all(mapped[q+1]==mapped[q]+1 for q in range(len(mapped)-1)):
                dels=set(range(oi[mapped[0]],oi[mapped[-1]]+1)); pos=oi[mapped[0]]
            else:
                dels=set(); need=0
                lo=max(0,anchor-80); cand=[c for c in range(len(on)) if lo<=oi[c]<anchor+160]
                for q in range(i1,i2):
                    if len(bn[q])<4: continue
                    need+=1; best=None; br=0.0
                    if bmap.get(q) is not None: best=bmap[q]; br=1.0
                    else:
                        for c in cand:
                            if oi[c] in dels or oi[c] in used: continue
                            r=ratio(bn[q],on[c])
                            if r>br: br=r; best=c
                    if best is not None and br>=0.6: dels.add(oi[best])
                if need and (len(dels)/need<0.4 or (len(new)>40 and len(dels)/need<0.7)): skipped[0]+=1; continue
                pos=min(dels) if dels else anchor
        else:
            dels=set(); pos=anchor
        if dels & used: skipped[0]+=1; continue
        used|=dels
        edits.append((frozenset(dels),pos,new))
    plan.skipped=skipped[0]
    return O,edits

def apply_edits(O,edits):
    ins={}; rem=set()
    for d,p,n in edits:
        ins.setdefault(p,[]).extend(n); rem|=d
    out=[]
    for k in range(len(O)+1):
        if k in ins: out.extend(ins[k])
        if k<len(O) and k not in rem: out.append(O[k])
    return '\n'.join(out)
