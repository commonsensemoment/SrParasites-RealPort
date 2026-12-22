import os,re
R='/home/claude/port/src/main/java'
REN={'EntityPRooster':'EntityPRooter','ItemNodeColonyCompass':'ItemCompass','BiomeInfestedPlain':'BiomeParasiteBoils','ModelScaryOrb':'ModelOrbScary',
     'EntityScaryOrb':'EntityOrbScary','EntityCrux':'EntityCruxA','RenderCrux':'RenderCruxA'}
n=0
for r,_,fs in os.walk(R):
    for f in fs:
        if not f.endswith('.java'): continue
        p=os.path.join(r,f); t=open(p).read(); o=t
        for a,b in REN.items(): t=re.sub(r'\b'+a+r'\b',b,t)
        if f=='SRPItems.java': t=re.sub(r'\n[^\n]*RegistryObject<Item>[^\n]*new ItemEPClock[^\n]*','',t); t=t.replace('import com.example.scapeandrunparasites.item.ItemEPClock;\n','')
        # drop duplicate import lines
        seen=set(); out=[]
        for l in t.split('\n'):
            if l.startswith('import '):
                if l in seen: continue
                seen.add(l)
            out.append(l)
        t='\n'.join(out)
        t=t.replace('com.example.scapeandrunparasites.init.SRPSpawning;','com.example.scapeandrunparasites.item.SRPSpawning;')
        t=t.replace('import com.example.scapeandrunparasites.block.BlockSlabBase;\n','import com.example.scapeandrunparasites.block.slabs.BlockSlabBase;\n' if 'block/slabs' not in p else '')
        t=t.replace('entity.monster.inborn.EntityLesh;','entity.monster.crude.EntityLesh;')
        t=t.replace('MusicTicker.MusicType','BackgroundMusicSelector')
        if 'BackgroundMusicSelector' in t and 'import net.minecraft.client.audio.BackgroundMusicSelector;' not in t and f!='SRPMusic.java':
            t=re.sub(r'(package [^\n]+;\n)',r'\1\nimport net.minecraft.client.audio.BackgroundMusicSelector;',t,1)
        t=t.replace('((AccessorShaderGroup)shaderGroup).srp$getShaders()','ShaderGroupAccess.getShaders(shaderGroup)').replace('import com.example.scapeandrunparasites.mixins.accessor.AccessorShaderGroup;\n','')
        if t!=o: open(p,'w').write(t); n+=1
print('renamed refs in',n,'files')
