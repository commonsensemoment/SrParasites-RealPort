"""Class-member level 3-way merge: unchanged members keep the port's code, changed/new members take 1.10.9."""
import re,difflib,javalang,collections
import merge3
stats=collections.Counter()
def mask(src):
    def blank(m): return re.sub(r'[^\n]',' ',m.group(0))
    return re.sub(r'//[^\n]*|/\*.*?\*/|"(?:\\.|[^"\\\n])*"|\'(?:\\.|[^\'\\\n])*\'',blank,src,flags=re.S)
def split_class(src):
    m=mask(src)
    cm=re.search(r'\b(class|interface|enum)\s+\w+',m)
    if not cm or cm.group(1)=='enum': return None
    b=m.index('{',cm.end()); d=0; end=None
    for i in range(b,len(m)):
        if m[i]=='{': d+=1
        elif m[i]=='}':
            d-=1
            if d==0: end=i; break
    if end is None: return None
    members=[]; st=b+1; d=0; pd=0; i=b+1
    while i<end:
        c=m[i]
        if c=='{': d+=1
        elif c=='(': pd+=1
        elif c==')': pd-=1
        elif c=='}':
            d-=1
            if d==0 and pd==0:
                rest=m[i+1:end].lstrip()
                if not rest.startswith((';',',',')','.')):
                    members.append(src[st:i+1]); st=i+1
        elif c==';' and d==0 and pd==0:
            members.append(src[st:i+1]); st=i+1
        i+=1
    tail=src[st:end]
    return src[:b+1], members, tail, src[end:]
def key(mem):
    m=mask(mem)
    m=re.sub(r'@\w+(\((?:[^()]|\([^()]*\))*\))?','',m).strip()
    head=m.split('{',1)[0]
    p=head.find('('); eq=head.find('=')
    cl=re.search(r'\b(class|interface|enum)\s+(\w+)',head)
    if cl: return ('class',cl.group(2),'')
    if p>=0 and (eq<0 or p<eq):
        name=re.findall(r'(\w+)\s*$',head[:p]); name=name[0] if name else '?'
        d=0
        for j in range(p,len(head)):
            d+=(head[j]=='(')-(head[j]==')')
            if d==0: break
        params=re.sub(r'<[^<>]*(?:<[^<>]*>)?[^<>]*>','',head[p+1:j])
        types=[re.sub(r'\bfinal\b','',x).split()[0] for x in params.split(',') if x.strip()]
        return ('method',name,','.join(types))
    if head.strip() in ('static',''): return ('static','',str(hash(re.sub(r'\s','',mem))%97))
    nm=re.findall(r'(\w+)\s*(?:\[\])?\s*(?:=|;|$)',m)
    return ('field',nm[0] if nm else m[:30],'')
def norm(t): return '\n'.join(merge3._norm(l) for l in t.split('\n') if l.strip() and l.strip()!='@Override' and not l.strip().startswith('//'))
def parses(member):
    try: javalang.parse.parse('class X {\n'+member+'\n}'); return True
    except Exception: return False
def merge_member(o,b,t):
    no,nb=norm(o),norm(b)
    if no==nb or difflib.SequenceMatcher(None,no,nb,autojunk=False).quick_ratio()>0.97 and difflib.SequenceMatcher(None,no,nb,autojunk=False).ratio()>0.93:
        stats['took-1.10.9']+=1; return t
    O,edits=merge3.plan(o,b,t)
    if merge3.plan.skipped==0:
        r=merge3.apply_edits(O,edits)
        if parses(r): stats['line-merged']+=1; return '\n'+r.strip('\n') if not r.startswith('\n') else r
    stats['diverged-took-1.10.9']+=1
    return t
def index(mems):
    d=collections.OrderedDict()
    for x in mems:
        k=key(x); n=0
        while k+(n,) in d: n+=1
        d[k+(n,)]=x
    return d
def merge_class(ours,base,theirs):
    """ours/base/theirs are full sources without imports. returns merged text or None if not splittable"""
    so,sb,st=split_class(ours),split_class(base),split_class(theirs)
    if not so or not sb or not st: return None
    om,bm,tm=index(so[1]),index(sb[1]),index(st[1])
    claimed=set(om)
    # match renamed-signature members by name
    alias={}
    for k in bm:
        if k not in om and k[0]=='method':
            c=[q for q in om if q[0]=='method' and q[1]==k[1] and q not in bm and q not in alias.values()]
            if len(c)==1: alias[k]=c[0]
    rev={v:k for k,v in alias.items()}
    out=collections.OrderedDict()
    for k,v in om.items():
        bk=rev.get(k,k)
        if bk in bm:
            if bk not in tm:
                if norm(v)==norm(bm[bk]): stats['removed']+=1; continue
                out[k]=v
            elif norm(bm[bk])==norm(tm[bk]): out[k]=v
            else: out[k]=merge_member(v,bm[bk],tm[bk])
        else: out[k]=v
    order=list(out)
    tkeys=list(tm)
    for i,k in enumerate(tkeys):
        if k in out or k in alias: continue
        is_new = k not in bm
        changed = (not is_new) and norm(bm[k])!=norm(tm[k])
        if is_new or changed:
            prev=next((alias.get(q,q) for q in reversed(tkeys[:i]) if alias.get(q,q) in out),None)
            pos=order.index(prev)+1 if prev in order else len(order)
            order.insert(pos,k); out[k]=tm[k]; stats['added']+=1
    head=so[0]
    hb,ht=sb[0],st[0]
    def clause(h):
        m=re.search(r'\b(?:class|interface)\s+\w+(?:<[^{]*?>)?(\s+(?:extends|implements)\b[^{]*)?\{\s*$',h)
        return (m.group(1) or ' ').strip() if m else ''
    if clause(hb)!=clause(ht) and clause(ht):
        head=re.sub(r'(\b(?:class|interface)\s+\w+)(\s+(?:extends|implements)\b[^{]*)?\{\s*$',lambda m:m.group(1)+' '+clause(ht)+' {',head)
    body=''.join(out[k] if out[k].startswith('\n') else '\n'+out[k] for k in order)
    return head+body+so[2]+so[3]
