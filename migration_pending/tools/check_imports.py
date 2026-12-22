import os,re,collections
ROOT='/home/claude/port/src/main/java/'
exist=set()
for r,_,fs in os.walk(ROOT):
    for f in fs:
        if f.endswith('.java'): exist.add(os.path.relpath(os.path.join(r,f),ROOT)[:-5].replace('/','.'))
miss=collections.defaultdict(list)
for r,_,fs in os.walk(ROOT):
    for f in fs:
        if not f.endswith('.java'): continue
        p=os.path.join(r,f)
        for m in re.finditer(r'^import (com\.example\.[\w.]+);',open(p).read(),re.M):
            if m.group(1) not in exist: miss[m.group(1)].append(os.path.relpath(p,ROOT).split('scapeandrunparasites/')[-1])
print('missing classes:',len(miss))
for k,v in sorted(miss.items(),key=lambda x:-len(x[1]))[:40]: print(len(v),k.split('scapeandrunparasites.')[-1],'<-',v[0])
