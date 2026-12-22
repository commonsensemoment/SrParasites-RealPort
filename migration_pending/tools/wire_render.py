import re,json,os
P='/home/claude/port/src/main/java/com/example/scapeandrunparasites/'
NEW='/tmp/new1109/com/dhanantry/scapeandrunparasites/util/handlers/SRPRenderHandler.java'
paths={}
for r,_,fs in os.walk(P):
    for f in fs:
        if f.endswith('.java'): paths[f[:-5]]=os.path.join(r,f)
fq=lambda c:'com.example.scapeandrunparasites.'+os.path.relpath(paths[c],P)[:-5].replace('/','.')
src=open(NEW).read()
pairs=re.findall(r'registerEntityRenderingHandler\((\w+)\.class,.*?return new (\w+)(?:<[^>]*>)?\(',src,re.S)
reg=json.load(open('/home/claude/tools/entity_registry.json'))
reg.update({c:f for c,f in re.findall(r'RegistryObject<EntityType<(\w+)>> (\w+) =',open(P+'init/SRPEntities.java').read())})
t=open(P+'SRPClientInit.java').read()
lines=[];imps=[];noreg=[]
for ent,ren in pairs:
    if ent not in reg or ren not in paths or ent not in paths: noreg.append(ent); continue
    if re.search(r'SRPEntities\.'+reg[ent]+r'\.get\(\)',t): continue
    lines.append(f'        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.{reg[ent]}.get(), {ren}::new);')
    imps.append(f'import {fq(ren)};')
m=re.search(r'\n([ \t]*)(?:net\.minecraftforge\.fml\.client\.registry\.)?RenderingRegistry\.registerEntityRenderingHandler\(',t)
if m and lines:
    t=t[:m.start()]+'\n'+'\n'.join(lines)+t[m.start():]
    for i in sorted(set(imps)):
        if i not in t: t=re.sub(r'(package [^\n]+;\n)',r'\1\n'+i,t,1)
    open(P+'SRPClientInit.java','w').write(t)
print('renderers registered',len(lines) if m else 0,'skipped',len(noreg),noreg[:5],'anchor',bool(m))
