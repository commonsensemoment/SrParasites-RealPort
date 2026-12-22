import sys,re,difflib
f=sys.argv[1]; start=int(sys.argv[2]) if len(sys.argv)>2 else 0; n=int(sys.argv[3]) if len(sys.argv)>3 else 12
L=open(f).read().split('\n'); idx=[i for i,l in enumerate(L) if '<<<<<<< SRP-1.10.9' in l]
print(f'{f.split("scapeandrunparasites/")[-1]}  hunks={len(idx)} (showing {start}..{start+n-1})')
plain=[(i,x.strip()) for i,x in enumerate(L) if not x.startswith('//')]
for h in range(start,min(len(idx),start+n)):
    i=idx[h]; j=i
    while '>>>>>>>' not in L[j]: j+=1
    blk=L[i+1:j]; sep=next(k for k,x in enumerate(blk) if '======= new' in x); old=[x[5:].strip() for x in blk[:sep]]; new=blk[sep+1:]
    ctx=next((L[k].strip() for k in range(i-1,max(i-6,-1),-1) if L[k].strip() and not L[k].startswith('//')),'')
    print(f'#{h} L{i+1} after: {ctx[:90]}')
    for o in old[:5]: print('   - '+o[:120])
    if old:
        cand=difflib.get_close_matches(old[0],[x for _,x in plain if x],1,0.4)
        print('   ~ port: '+(cand[0][:120] if cand else '??'))
    for nl in new[:9]: print('   + '+nl.strip()[:125])
    if len(new)>9: print(f'   + ... ({len(new)} lines)')
