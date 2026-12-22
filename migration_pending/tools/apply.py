#!/usr/bin/env python3
"""Apply 1.9.21->1.10.9 java changes to the port. usage: apply.py <path-prefix under scapeandrunparasites/> [--dry]"""
import sys,os,re,subprocess,tempfile,collections
sys.path.insert(0,'/home/claude/tools'); import jport, merge3, javalang, member_merge
SRC='/home/claude/srp12'; O='com/dhanantry/scapeandrunparasites/'; P='/home/claude/port/src/main/java/com/example/scapeandrunparasites/'
prefix=sys.argv[1] if not sys.argv[1].startswith('--') else ''; dry='--dry' in sys.argv
SKIP=['client/model/','init/','util/config/','proxy/','mixins/','api/','SRParasites.java','fluid/']+[x[7:] for x in sys.argv if x.startswith('--skip=')]
def split(t):
    m=re.match(r'(package [^\n]*\n)((?:\s*import [^\n]*\n|\s*\n)*)',t)
    if not m: return '',[],t
    imps=re.findall(r'import [^\n]*;',m.group(2)); return m.group(1),imps,t[m.end():]
def simple(i): return re.sub(r';$','',i).split('.')[-1]
REJ='/home/claude/port/migration_pending/unapplied'
def parses(t):
    try: javalang.parse.parse(t); return True
    except Exception: return False
def merge_file(ours,base,theirs,rel=''):
    op,oi,ob=split(ours); _,_,bb=split(base); tp,ti,tb=split(theirs)
    body=member_merge.merge_class(ob,bb,tb)
    if body is None: return theirs,1
    code='\n'.join(l for l in body.split('\n') if not l.lstrip().startswith('//'))
    have={simple(i) for i in oi}
    add=[i for i in ti if simple(i) not in have and re.search(r'\b'+simple(i)+r'\b',code)]
    out=(op or tp)+'\n'+'\n'.join(sorted(set(oi+add)))+'\n\n'+body.lstrip('\n')
    if not parses(out): return theirs,1
    return out,0
def git(*a): return subprocess.run(['git','-C',SRC]+list(a),capture_output=True,text=True).stdout
st=collections.Counter(); conflicts=[]; unres=collections.Counter(); left=collections.Counter(); newfiles=[]
for line in git('diff','--name-status','-M','e96c4bb','64c3c4a','--',O+prefix).splitlines():
    f=line.split('\t'); s=f[0][0]
    if not f[-1].endswith('.java') or any(('/'+x) in '/'+f[-1][len(O):] or f[-1][len(O):].startswith(x) for x in SKIP): continue
    if s=='D':
        r=f[1][len(O):]
        if os.path.exists(P+r) and not dry: os.remove(P+r)
        st['deleted']+=1; continue
    rel=f[-1][len(O):]; old_rel=f[1][len(O):]
    new_t,u,l=jport.conv(git('show','64c3c4a:'+O+rel))
    for x in u: unres[x]+=1
    for x in l: left[x]+=1
    dst=P+(rel if not rel.startswith('tileentity/') else 'entity/tile/'+rel.split('/')[-1])
    if s=='R' and os.path.exists(P+old_rel) and not dry: os.rename(P+old_rel,dst)
    if s in 'MR' and os.path.exists(dst) and s!='A':
        base_t,_,_=jport.conv(git('show','e96c4bb:'+O+old_rel))
        out,nc=merge_file(open(dst).read(),base_t,new_t,rel)
        if nc>0: conflicts.append((rel,nc)); st['conflict']+=1
        else: st['merged']+=1
        if not dry: open(dst,'w').write(out)
    else:
        st['new']+=1; newfiles.append(rel)
        if not dry:
            os.makedirs(os.path.dirname(dst),exist_ok=True); open(dst,'w').write(new_t)
print(dict(st))
print('members:',dict(member_merge.stats)); print('conflict files:',len(conflicts),'total hunks',sum(n for _,n in conflicts))
print('top unresolved classes:',[(k,v) for k,v in unres.most_common(40) if re.match(r'[A-Z][a-z]',k)][:25])
print('leftover srg uniq',len(left),'occ',sum(left.values()))
open('/home/claude/tools/last_conflicts.txt','w').write('\n'.join(f'{n}\t{r}' for r,n in conflicts))
