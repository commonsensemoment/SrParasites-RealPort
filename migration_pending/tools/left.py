import os,re,collections,sys
cnt=collections.Counter(); ctx={}
for r,_,fs in os.walk('/home/claude/port/src/main/java'):
    for f in fs:
        if f.endswith('.java'):
            for l in open(os.path.join(r,f)):
                if l.lstrip().startswith('//'): continue
                for m in re.finditer(r'\b((?:func|field)_\d+_\w+)',l):
                    k=m.group(1); cnt[k]+=1
                    if k not in ctx: i=m.start(); ctx[k]=l[max(0,i-38):i+len(k)+22].strip()
a,b=int(sys.argv[1]),int(sys.argv[2])
for k,v in cnt.most_common()[a:b]: print(v,k,'|',ctx[k])
