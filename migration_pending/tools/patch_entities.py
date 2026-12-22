import re,json,os
P='/home/claude/port/src/main/java/com/example/scapeandrunparasites/'
p=P+'init/SRPEntities.java'; t=open(p).read()
t=t.replace('entity.monster.crude.EntityCrux;','entity.monster.crude.EntityCruxA;').replace('EntityType<EntityCrux>> CRUXA = registerMob("crux", EntityCrux::new','EntityType<EntityCruxA>> CRUXA = registerMob("crux", EntityCruxA::new').replace('EntityCrux.createAttributes','EntityCruxA.createAttributes')
t=t.replace('entity.monster.pure.preeminent.EntitySoo;','entity.monster.pure.EntitySoo;')
t=re.sub(r'    public static final RegistryObject<EntityType<EntityScaryOrb>> ORB = [^\n]*\n','',t); t=t.replace('import com.example.scapeandrunparasites.entity.EntityScaryOrb;\n','')
add='''    public static final RegistryObject<EntityType<EntityRond>> ROND = registerMob("rond", EntityRond::new, 1.0F, 1.0F, 8);
    public static final RegistryObject<EntityType<EntityBanoFocused>> BANOFOCUSED = registerMob("bano_focused", EntityBanoFocused::new, 1.0F, 1.0F, 8);
'''
t=t.replace('    // --- Added in SRP 1.10.9 ---\n','    // --- Added in SRP 1.10.9 ---\n'+add,1)
t=t.replace('import com.example.scapeandrunparasites.entity.EntityOrbBoom;','import com.example.scapeandrunparasites.entity.EntityOrbBoom;\nimport com.example.scapeandrunparasites.entity.monster.pure.EntityRond;\nimport com.example.scapeandrunparasites.entity.monster.focused.EntityBanoFocused;',1)
t=re.sub(r'(public static void registerAttributes\(EntityAttributeCreationEvent event\) \{\n)',r'\1        event.put(ROND.get(), EntityRond.createAttributes().build());\n        event.put(BANOFOCUSED.get(), EntityBanoFocused.createAttributes().build());\n',t,1)
open(p,'w').write(t)
m=json.load(open('/home/claude/tools/entity_registry.json')); m.update({'EntityCruxA':'CRUXA','EntityRond':'ROND','EntityBanoFocused':'BANOFOCUSED'}); json.dump(m,open('/home/claude/tools/entity_registry.json','w'))
n=0
for r,_,fs in os.walk(P):
    for f in fs:
        if f.endswith('.java'):
            q=os.path.join(r,f); s=open(q).read()
            s2=re.sub(r'SRPEntities\.TODO_(\w+)\.get\(\)',lambda x:f'SRPEntities.{m[x.group(1)]}.get()' if x.group(1) in m else x.group(0),s).replace('SRPEntities.ORB.get()','SRPEntities.ORBSCARY.get()')
            if 'SRPEntities' in s2 and 'init.SRPEntities;' not in s2 and 'package com.example.scapeandrunparasites.init;' not in s2:
                s2=re.sub(r'(package [^\n]+;\n)',r'\1\nimport com.example.scapeandrunparasites.init.SRPEntities;',s2,1)
            if s2!=s: open(q,'w').write(s2); n+=1
print('entity patch files',n)
