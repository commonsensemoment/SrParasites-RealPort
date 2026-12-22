import javalang,os,sys,collections
R='/home/claude/port/src/main/java'
bad=[]
for r,_,fs in os.walk(R):
    for f in fs:
        if not f.endswith('.java'): continue
        p=os.path.join(r,f); src=open(p).read()
        try: javalang.parse.parse(src)
        except javalang.parser.JavaSyntaxError as e:
            at=e.at; line=at.position.line if at is not None and at.position else 0
            bad.append((p.split('scapeandrunparasites/')[-1],line,e.description))
        except Exception as e: bad.append((p.split('scapeandrunparasites/')[-1],0,type(e).__name__+str(e)[:40]))
print('files with parse errors:',len(bad))
for b in bad[:int(sys.argv[1]) if len(sys.argv)>1 else 20]:
    l=open(R+'/com/example/scapeandrunparasites/'+b[0]).read().split('\n') if os.path.exists(R+'/com/example/scapeandrunparasites/'+b[0]) else []
    print(b[0],b[1],b[2][:30],'|',(l[b[1]-1].strip()[:90] if 0<b[1]<=len(l) else ''))
