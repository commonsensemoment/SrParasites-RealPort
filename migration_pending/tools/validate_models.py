import subprocess,re,sys,os,collections
sys.path.insert(0,'/home/claude/tools'); import conv_model
O='com/dhanantry/scapeandrunparasites/'; P='/home/claude/port/src/main/java/com/example/scapeandrunparasites/'
files=subprocess.run(['git','-C','/home/claude/srp12','ls-tree','-r','--name-only','e96c4bb','--',O+'client/model'],capture_output=True,text=True).stdout.split()
def norm(s):
    s=re.sub(r'^import .*\n','',s,flags=re.M); s=re.sub(r'@Override','',s); s=re.sub(r'\b0\.0F\+','',s); return re.sub(r'\s+','',s)
ok=0;bad=[];fl=collections.Counter();flf=[]
for f in files:
    rel=f[len(O):]; pf=P+rel
    if not os.path.exists(pf): continue
    src=subprocess.run(['git','-C','/home/claude/srp12','show','e96c4bb:'+f],capture_output=True,text=True).stdout
    out,flags=conv_model.conv(src)
    if flags:
        flf.append(rel.split('/')[-1])
        for x in flags: fl[x[:60]]+=1
        continue
    if norm(out)==norm(open(pf).read()): ok+=1
    else: bad.append(rel)
print('match',ok,'mismatch',len(bad),'flagged',len(flf)); print('flagged:',flf[:14]); print(fl.most_common(8)); print('mismatch:',bad[:8])
if len(sys.argv)>1 and bad:
    import difflib
    rel=bad[int(sys.argv[1])]; f=O+rel
    src=subprocess.run(['git','-C','/home/claude/srp12','show','e96c4bb:'+f],capture_output=True,text=True).stdout
    a=[l.strip() for l in conv_model.conv(src)[0].split('\n') if l.strip() and not l.startswith('import')]
    b=[l.strip() for l in open(P+rel).read().split('\n') if l.strip() and not l.startswith('import')]
    print(rel); print('\n'.join(list(difflib.unified_diff(a,b,lineterm='',n=0))[:14]))
