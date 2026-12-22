import re,os,json,sys
NEW='/tmp/new1109/com/dhanantry/scapeandrunparasites/'
PORT='/home/claude/port/src/main/java/com/example/scapeandrunparasites/'
src=open(NEW+'init/SRPEntities.java').read()
reg=open(PORT+'init/SRPEntities.java').read()
# all entity classes in 1.10.9 tree -> path
cls_path={}
for r,_,fs in os.walk(NEW+'entity'):
    for f in fs:
        if f.endswith('.java'): cls_path[f[:-5]]=os.path.join(r,f)
def size_of(c,depth=0):
    p=cls_path.get(c)
    if not p or depth>8: return None
    t=open(p,errors='replace').read()
    m=re.search(r'func_70105_a\(([-\d.]+)F?, ?([-\d.]+)F?\)',t)
    if m: return float(m.group(1)),float(m.group(2))
    s=re.search(r'class \w+ extends (\w+)',t)
    return size_of(s.group(1),depth+1) if s else None
entries=[]
for m in re.finditer(r'SRPEntities\.(CreateEntity\w+)\("([^"]+)", (\w+)\.class, ([^)]*)\)',src):
    kind,name,cls,args=m.groups(); entries.append((kind,name,cls,[a.strip() for a in args.split(',')]))
have_cls=set(re.findall(r'registerMob\("[^"]+", (\w+)::new',reg))|set(re.findall(r'registerMisc\("[^"]+", (\w+)::new',reg))
have_names=set(re.findall(r'register(?:Mob|Misc)\("([^"]+)"',reg))
fields=set(re.findall(r'RegistryObject<EntityType<\w+>> (\w+) =',reg))
mapping=dict((c,f) for f,c in re.findall(r'RegistryObject<EntityType<(\w+)>> (\w+) =',reg)[::-1] and [(a,b) for b,a in re.findall(r'RegistryObject<EntityType<(\w+)>> (\w+) =',reg)])
mapping={c:f for c,f in re.findall(r'RegistryObject<EntityType<(\w+)>> (\w+) =',reg)}
mapping={f:c for c,f in mapping.items()} if False else {c:f for f,c in [(b,a) for a,b in re.findall(r'RegistryObject<EntityType<(\w+)>> (\w+) =',reg)]}
mapping={a:b for a,b in re.findall(r'RegistryObject<EntityType<(\w+)>> (\w+) =',reg)}   # class -> field
lines=[]; attrs=[]; new=0; skipped=[]
for kind,name,cls,args in entries:
    if cls in have_cls or name in have_names: continue
    if cls not in cls_path: skipped.append(cls); continue
    sz=size_of(cls) or (1.0,1.0); w,h=sz
    f=re.sub(r'^Entity','',cls).upper()
    while f in fields: f+='_2'
    fields.add(f); mapping[cls]=f
    if kind=='CreateEntityMob' or kind=='CreateEntityNoEgg':
        lines.append(f'    public static final RegistryObject<EntityType<{cls}>> {f} = registerMob("{name}", {cls}::new, {w}F, {h}F, 8);')
        attrs.append((f,cls))
    else:
        lines.append(f'    public static final RegistryObject<EntityType<{cls}>> {f} = registerMisc("{name}", {cls}::new, {w}F, {h}F, 8, 10, true);')
    new+=1
# imports
imps=[]
need=sorted({c for _,_,c,_ in entries if c in cls_path and re.search(r'\b'+c+r'\b','\n'.join(lines))})
for c in need:
    rel=os.path.relpath(cls_path[c],NEW)[:-5].replace('/','.')
    imp=f'import com.example.scapeandrunparasites.{rel};'
    if imp not in reg: imps.append(imp)
# insert fields before registerAttributes; attrs inside registerAttributes
anchor=reg.index('    public static void registerAttributes')
# keep field block before first method that is after last field: insert just before "    public static void registerAttributes" is OK (statics after helper methods)
reg=reg[:anchor]+'    // --- Added in SRP 1.10.9 ---\n'+'\n'.join(lines)+'\n\n'+reg[anchor:]
reg=re.sub(r'(public static void registerAttributes\(EntityAttributeCreationEvent event\) \{\n)',lambda m:m.group(1)+''.join(f'        event.put({f}.get(), {c}.createAttributes().build());\n' for f,c in attrs),reg,1)
reg=re.sub(r'(\nimport )',lambda m:'\n'+'\n'.join(imps)+m.group(1),reg,1) if imps else reg
open(PORT+'init/SRPEntities.java','w').write(reg)
json.dump(mapping,open('/home/claude/tools/entity_registry.json','w'))
print('new entity types',new,'skipped(no class)',skipped[:8],'attrs',len(attrs))
