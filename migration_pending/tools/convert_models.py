import subprocess,re,sys,os
sys.path.insert(0,'/home/claude/tools'); import conv_model
SRC='/home/claude/srp12'; O='com/dhanantry/scapeandrunparasites/'; P='/home/claude/port/src/main/java/com/example/scapeandrunparasites/'
def git(*a): return subprocess.run(['git','-C',SRC]+list(a),capture_output=True,text=True).stdout
def norm(s):
    s=re.sub(r'^import .*\n','',s,flags=re.M); s=re.sub(r'@\w+(\([^)]*\))?','',s)
    s=re.sub(r'<[\w, ?]+>','',s); s=re.sub(r'(setupAnim|prepareMobModel)\(\w+ ',r'\1(X ',s)
    s=re.sub(r'\b0\.0F\+','',s); s=re.sub(r'[\s()]','',s); return s
ch=[l.split('\t') for l in git('diff','--name-status','-M','e96c4bb','64c3c4a','--',O+'client/model').splitlines()]
stats={'new':0,'modified':0}; manual=[]
for c in ch:
    st=c[0][0]
    if st=='D':
        rel=c[1][len(O):]
        if os.path.exists(P+rel): os.remove(P+rel)
        continue
    rel=c[-1][len(O):]; old_rel=c[1][len(O):]
    if not rel.endswith('.java'): continue
    new_src=git('show','64c3c4a:'+O+rel)
    out,flags=conv_model.conv(new_src)
    if flags: manual.append((rel,'; '.join(flags)[:100])); continue
    pf=P+rel
    if st=='R' and os.path.exists(P+old_rel): os.remove(P+old_rel)
    if os.path.exists(pf):
        old_src=git('show','e96c4bb:'+O+old_rel); oo,of=conv_model.conv(old_src)
        port=open(pf).read()
        if of or norm(oo)!=norm(port): manual.append((rel,'port-customized')); continue
        # keep port's generic typing
        m=re.search(r'extends (\w+)<(\w+(?:<[^>]*>)?)>',port); 
        if m: out=re.sub(r'(extends '+m.group(1)+r')<[^>]*>',r'\1<'+m.group(2)+'>',out,1)
        for meth in ('setupAnim','prepareMobModel'):
            mm=re.search(meth+r'\((\w+) ',port)
            if mm: out=re.sub(meth+r'\(\w+ ',meth+'('+mm.group(1)+' ',out,1)
        stats['modified']+=1
    else: stats['new']+=1
    os.makedirs(os.path.dirname(pf),exist_ok=True); open(pf,'w').write(out)
print(stats,'manual',len(manual))
open('/home/claude/tools/manual_models.txt','w').write('\n'.join(f'{a}\t{b}' for a,b in manual))
import collections; print(collections.Counter(b.split(':')[0][:30] for a,b in manual).most_common(8))
