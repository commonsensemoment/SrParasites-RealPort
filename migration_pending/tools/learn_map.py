import subprocess,re,os,sys,json,collections,difflib
SRC='/home/claude/srp12'; O='com/dhanantry/scapeandrunparasites/'; P='/home/claude/port/src/main/java/com/example/scapeandrunparasites/'
tok=re.compile(r'[A-Za-z_][A-Za-z_0-9]*|\d+\.?\d*[FfDdLl]?|\S')
files=subprocess.run(['git','-C',SRC,'ls-tree','-r','--name-only','e96c4bb','--',O],capture_output=True,text=True).stdout.split()
srg=collections.defaultdict(collections.Counter); cls=collections.defaultdict(collections.Counter)
n=0
for f in files:
    if not f.endswith('.java') or '/client/model/' in f: continue
    rel=f[len(O):]; pf=P+rel
    if not os.path.exists(pf): continue
    old=subprocess.run(['git','-C',SRC,'show','e96c4bb:'+f],capture_output=True,text=True).stdout
    new=open(pf).read()
    old=re.sub(r'^(import|package) .*$','',old,flags=re.M); new=re.sub(r'^(import|package) .*$','',new,flags=re.M)
    a=tok.findall(old); b=tok.findall(new)
    if len(a)>12000 or len(b)>12000: continue
    sm=difflib.SequenceMatcher(None,a,b,autojunk=False)
    for tag,i1,i2,j1,j2 in sm.get_opcodes():
        if tag=='replace' and i2-i1==j2-j1:
            for x,y in zip(a[i1:i2],b[j1:j2]):
                if re.match(r'(func|field)_\d+_',x) and re.match(r'[A-Za-z_]\w*$',y): srg[x][y]+=1
                elif re.match(r'[A-Z]\w+$',x) and re.match(r'[A-Z]\w+$',y) and x!=y: cls[x][y]+=1
    n+=1
print('files aligned',n)
sm_={k:v.most_common(1)[0][0] for k,v in srg.items()}
conf={k:(v.most_common(1)[0][1],sum(v.values())) for k,v in srg.items()}
json.dump({'srg':sm_,'conf':conf,'cls':{k:v.most_common(1)[0][0] for k,v in cls.items() if v.most_common(1)[0][1]>=2}},open('/home/claude/tools/learned_map.json','w'),indent=0)
print('learned srg ids',len(sm_),' class renames',sum(1 for v in cls.values() if v.most_common(1)[0][1]>=2))
