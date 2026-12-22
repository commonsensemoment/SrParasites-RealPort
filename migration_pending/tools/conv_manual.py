import sys,re,os,subprocess
sys.path.insert(0,'/home/claude/tools'); import conv_model, merge3
exec(open('/home/claude/tools/apply.py').read().split("def split")[0].split("import sys")[0]) if False else None
SRC='/home/claude/srp12'; O='com/dhanantry/scapeandrunparasites/'; P='/home/claude/port/src/main/java/com/example/scapeandrunparasites/'
g=lambda *a: subprocess.run(['git','-C',SRC]+list(a),capture_output=True,text=True).stdout
def split(t):
    m=re.match(r'(package [^\n]*\n)((?:\s*import [^\n]*\n|\s*\n)*)',t)
    if not m: return '',[],t
    return m.group(1),re.findall(r'import [^\n]*;',m.group(2)),t[m.end():]
done=[];still=[]
for line in open('/home/claude/tools/manual_models.txt').read().split('\n'):
    if not line: continue
    rel=line.split('\t')[0]
    new,fl=conv_model.conv(g('show','64c3c4a:'+O+rel))
    old=g('show','e96c4bb:'+O+rel)
    pf=P+rel
    if old and os.path.exists(pf):
        base,_=conv_model.conv(old)
        _,_,bb=split(base); tp,ti,tb=split(new); op,oi,ob=split(open(pf).read())
        body,nc=merge3.merge3(ob,bb,tb)
        imps=oi+[i for i in ti if i.split('.')[-1] not in {x.split('.')[-1] for x in oi}]
        out=op+'\n'+'\n'.join(sorted(set(imps)))+'\n\n'+body.lstrip('\n')
        if nc: out=new   # large divergence: take the fresh conversion
        os.makedirs(os.path.dirname(pf),exist_ok=True); open(pf,'w').write(out)
    else:
        os.makedirs(os.path.dirname(pf),exist_ok=True); open(pf,'w').write(new)
    (still if fl else done).append((rel.split('/')[-1],fl))
print('clean',len(done),'flagged',len(still))
for r,f in still: print(r,'; '.join(f)[:90])
