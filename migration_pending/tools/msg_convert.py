import os,re
R='/home/claude/port/src/main/java/com/example/scapeandrunparasites/'
def block_at(t,i):
    """return index just past the brace block starting at first '{' at/after i"""
    j=t.index('{',i); d=0
    for k in range(j,len(t)):
        if t[k]=='{': d+=1
        elif t[k]=='}':
            d-=1
            if d==0: return j,k+1
    return j,len(t)
def imports(t,need):
    for imp in need:
        if f'import {imp};' not in t: t=re.sub(r'(package [^\n]+;\n)',r'\1\nimport '+imp+';',t,1)
    return t
def bufcalls(b):
    b=re.sub(r'ByteBufUtils\.writeUTF8String\((\w+), ',r'\1.writeUtf(',b)
    b=re.sub(r'ByteBufUtils\.readUTF8String\((\w+)\)',r'\1.readUtf(32767)',b)
    b=re.sub(r'ByteBufUtils\.writeTag\((\w+), ',r'\1.writeNbt(',b)
    b=re.sub(r'ByteBufUtils\.readTag\((\w+)\)',r'\1.readNbt()',b)
    b=re.sub(r'ByteBufUtils\.writeItemStack\((\w+), ',r'\1.writeItem(',b)
    b=re.sub(r'ByteBufUtils\.readItemStack\((\w+)\)',r'\1.readItem()',b)
    b=re.sub(r'ByteBufUtils\.readVarInt\((\w+), \d+\)',r'\1.readVarInt()',b)
    b=re.sub(r'ByteBufUtils\.writeVarInt\((\w+), ([^;]+), \d+\)',r'\1.writeVarInt(\2)',b)
    return b
def convert_message(t):
    m=re.search(r'public (?:final )?class (\w+) implements IMessage \{',t)
    if not m: return t,False
    name=m.group(1)
    t=t.replace(m.group(0),f'public class {name} {{',1)
    fields=re.findall(r'^   (?=\S)(?:private |public |protected )?(?:final )?(?:[\w<>\[\], ?]+) (\w+)(?: = [^;]+)?;',t,re.M)
    # fromBytes
    f=re.search(r'public void (?:fromBytes|[\w$]+)\(ByteBuf (\w+)\) (?=\{)',t)
    out=t
    mm=re.search(r'([ \t]*)public void fromBytes\(ByteBuf (\w+)\) ',out)
    if mm:
        a,b=block_at(out,mm.end()); body=out[a+1:b-1]; buf=mm.group(2)
        body=body.replace('this.','msg.')
        local=set(re.findall(r'^\s*(?:int|float|boolean|long|double|byte|short|String|CompoundNBT|BlockPos|UUID|ItemStack|ResourceLocation) (\w+)\b',body,re.M))
        for fl in fields:
            if fl not in local: body=re.sub(r'(?<![\w.])'+fl+r'\b(?=\s*(?:=|\.|\[))','msg.'+fl,body)
        new=f'{mm.group(1)}public static {name} decode(PacketBuffer {buf}) {{\n      {name} msg = new {name}();{body}   return msg;\n   }}'
        out=out[:mm.start()]+bufcalls(new)+out[b:]
    mm=re.search(r'([ \t]*)public void toBytes\(ByteBuf (\w+)\) ',out)
    if mm:
        a,b=block_at(out,mm.end()); body=out[a+1:b-1]; buf=mm.group(2)
        body=body.replace('this.','msg.')
        for fl in fields: body=re.sub(r'(?<![\w.])'+fl+r'\b','msg.'+fl,body)
        new=f'{mm.group(1)}public static void encode({name} msg, PacketBuffer {buf}) {{{body}}}'
        out=out[:mm.start()]+bufcalls(new)+out[b:]
    mm=re.search(r'([ \t]*)public static (?:final )?class Handler implements IMessageHandler<[^>]*> ',out)
    if mm:
        a,b=block_at(out,mm.end()); h=out[a+1:b-1]
        om=re.search(r'public \w+ \w+\((?:final )?\w+ (\w+), (?:final )?MessageContext (\w+)\) ',h)
        if om:
            x,y=block_at(h,om.end()); body=h[x+1:y-1]; var,ctx=om.group(1),om.group(2)
            rm=re.search(r'[\w.()]+\.\w+\(new Runnable\(\) \{\s*public void (?:run|[\w$]+)\(\) ',body)
            if rm:
                p,q=block_at(body,rm.end()-1); body=body[p+1:q-1]
            else:
                lm=re.search(r'[\w.()]+\.(?:\w+)\(\(\) -> (?=\{)',body)
                if lm:
                    p,q=block_at(body,lm.end()-1); body=body[p+1:q-1]
            body=re.sub(r'\s*return null;','',body)
            body=re.sub(rf'{ctx}\.getServerHandler\(\)\.(?:player|field_147369_b)',f'{ctx}.getSender()',body)
            new=(f'{mm.group(1)}public static void handle({name} {var}, Supplier<NetworkEvent.Context> contextSupplier) {{\n'
                 f'      NetworkEvent.Context {ctx} = contextSupplier.get();\n      {ctx}.enqueueWork(() -> {{{body.rstrip()}\n      }});\n      {ctx}.setPacketHandled(true);\n   }}')
            out=out[:mm.start()]+new+out[b:]
    out=re.sub(r'import (?:io\.netty\.buffer\.ByteBuf|net\.minecraftforge\.fml\.common\.network[\w.]*);\n','',out)
    out=imports(out,['net.minecraft.network.PacketBuffer','net.minecraftforge.fml.network.NetworkEvent','java.util.function.Supplier'])
    return out,True
n=c=0
for r,_,fs in os.walk(R):
    for f in fs:
        if not f.endswith('.java'): continue
        p=os.path.join(r,f); t=open(p).read(); o=t
        t,done=convert_message(t); c+=done
        # registration + channel construction + sends
        t=re.sub(r'(\w+)\.registerMessage\((\w+)(?:\.Handler)?\.class, \2\.class, ([^,]+), (?:Dist|Side)\.\w+\)',r'\1.registerMessage(\3, \2.class, \2::encode, \2::decode, \2::handle)',t)
        if f=='SRPNetwork.java':
            seen=set(); out=[]
            for l in t.split('\n'):
                mm=re.search(r'registerMessage\(id\+\+, (\w+)\.class',l)
                if mm:
                    if mm.group(1) in seen: continue
                    seen.add(mm.group(1))
                out.append(l)
            t='\n'.join(out)
        if 'SimpleNetworkWrapper' in t:
            t=re.sub(r'NetworkRegistry\.INSTANCE\.newSimpleChannel\(([^)]*)\)',r'NetworkRegistry.newSimpleChannel(new ResourceLocation("srparasites", (\1).toLowerCase()), () -> "1", "1"::equals, "1"::equals)',t)
            t=re.sub(r'new SimpleNetworkWrapper\(([^)]*)\)',r'NetworkRegistry.newSimpleChannel(new ResourceLocation("srparasites", (\1).toLowerCase()), () -> "1", "1"::equals, "1"::equals)',t)
            t=t.replace('SimpleNetworkWrapper','SimpleChannel')
            t=re.sub(r'import [\w.]*SimpleChannel;\n','',t)
            t=imports(t,['net.minecraftforge.fml.network.simple.SimpleChannel','net.minecraftforge.fml.network.NetworkRegistry','net.minecraft.util.ResourceLocation'])
        s=t
        t=re.sub(r'((?:\w+\.)*(?:CHANNEL|NETWORK|network|INSTANCE|[A-Z_]*CHANNEL))\.sendToAll\(',r'\1.send(PacketDistributor.ALL.noArg(), ',t)
        def sendto(m):
            ch,msg,pl=m.group(1),m.group(2),m.group(3)
            return f'{ch}.send(PacketDistributor.PLAYER.with(() -> (ServerPlayerEntity){pl}), {msg});'
        t=re.sub(r'((?:\w+\.)*(?:CHANNEL|NETWORK|network|INSTANCE))\.sendTo\((.+), (\w+)\);',sendto,t)
        if t!=s: t=imports(t,['net.minecraftforge.fml.network.PacketDistributor']+(['net.minecraft.entity.player.ServerPlayerEntity'] if 'ServerPlayerEntity)' in t else []))
        if t!=o: open(p,'w').write(t); n+=1
print('message classes converted',c,'files touched',n)
