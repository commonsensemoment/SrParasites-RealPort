import re,os
NEW='/tmp/new1109/com/dhanantry/scapeandrunparasites/'; P='/home/claude/port/src/main/java/com/example/scapeandrunparasites/'
paths={}
for r,_,fs in os.walk(P):
    for f in fs:
        if f.endswith('.java'): paths[f[:-5]]=os.path.join(r,f)
def fq(c): return 'com.example.scapeandrunparasites.'+os.path.relpath(paths[c],P)[:-5].replace('/','.')
def add_imp(t,c):
    imp=f'import {c};'
    return t if imp in t else re.sub(r'(package [^\n]+;\n)',r'\1\n'+imp,t,1)
init=open(NEW+'proxy/CommonProxy.java').read()+''.join(open(os.path.join(r,f)).read() for r,_,fs in os.walk(NEW) for f in fs if f in('SRParasites.java',))
# --- tile entity types
sb=open(P+'init/SRPBlocks.java').read()
regs=re.findall(r'RegistryObject<Block> (\w+) = registerWithItem\("[\w.]+",\s*\(\) -> new (\w+)\(',sb)
allnew=''.join(open(os.path.join(r,f),errors='replace').read() for r,_,fs in os.walk(NEW) for f in fs if f in ('CommonProxy.java','SRPBlocks.java','SRPEntities.java'))
names=dict((c,n.split(':')[-1]) for c,n in re.findall(r'registerTileEntity\((\w+)\.class, (?:new ResourceLocation\("srparasites", |SRPMain\.rl\()?"([\w:]+)"',allnew))
lines=[]; fields={}
for c,n in names.items():
    if c not in paths or f'TileEntityType<{c}>' in sb: continue
    users=[f for f,bc in regs if bc in paths and re.search(r'new '+c+r'\(',open(paths[bc]).read())]
    fld=re.sub(r'^TileEntity','',c); fld=re.sub(r'(?<!^)([A-Z])',r'_\1',fld).upper()+'_TILE'
    fields[c]=fld
    blocks=', '.join(u+'.get()' for u in users)
    lines.append(f'    public static final RegistryObject<TileEntityType<{c}>> {fld} =\n            TILE_ENTITIES.register("{n}", () -> TileEntityType.Builder.of({c}::new{", "+blocks if blocks else ""}).build(null));')
    sb=add_imp(sb,fq(c))
i=sb.rindex('}'); sb=sb[:i]+'\n'+'\n'.join(lines)+'\n'+sb[i:]
open(P+'init/SRPBlocks.java','w').write(sb)
for c,fld in fields.items():
    t=open(paths[c]).read()
    if re.search(r'public '+c+r'\(\) \{',t):
        t=re.sub(r'(public '+c+r'\(\) \{\n)(?![ \t]*super\()',lambda m:m.group(1)+f'      super(SRPBlocks.{fld}.get());\n',t,1)
    else:
        t=re.sub(r'(public class '+c+r'\b[^{]*\{\n)',lambda m:m.group(1)+f'   public {c}() {{\n      super(SRPBlocks.{fld}.get());\n   }}\n\n',t,1)
    t=add_imp(t,'com.example.scapeandrunparasites.init.SRPBlocks'); open(paths[c],'w').write(t)
# --- main mod wiring
main=open(P+'SRPMain.java').read()
handlers=[]; client=[]
for h in re.findall(r'MinecraftForge\.EVENT_BUS\.register\(new (\w+)\(\)\)',init):
    if h in paths and h not in handlers+client:
        (client if re.search(r'^import net\.minecraft\.client\.',open(paths[h]).read(),re.M) else handlers).append(h)
setup=[]
for call,cls in [('SRPNetwork.register()','SRPNetwork'),('ExtremeSnowNetwork.init()','ExtremeSnowNetwork'),('BestiaryNetwork.register()','BestiaryNetwork'),('BestiaryCapability.register()','BestiaryCapability'),
                 ('CelestialObjectRegistry.init()','CelestialObjectRegistry'),('FishingHooksSRP.register()','FishingHooksSRP')]+[(a+'.register()',a) for a in re.findall(r'(\w+Advancement)\.register\(\)',init)]:
    if cls in paths: setup.append(call+';'); main=add_imp(main,fq(cls))
ctor=''.join(f'        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new {h}());\n' for h in handlers)
ctor+=''.join(f'        net.minecraftforge.fml.DistExecutor.safeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new {h}()));\n' for h in client)
for h in handlers+client: main=add_imp(main,fq(h))
main=re.sub(r'(SRPSounds\.SOUND_EVENTS\.register\(modEventBus\);\n)',lambda m:m.group(1)+ctor,main,1)
main=re.sub(r'(SRPBlocks\.init\(\);\n)',lambda m:m.group(1)+''.join(f'            {s}\n' for s in setup),main,1)
open(P+'SRPMain.java','w').write(main)
print('tile types',len(lines),'event handlers',len(handlers),'+',len(client),'client; setup calls',len(setup))
