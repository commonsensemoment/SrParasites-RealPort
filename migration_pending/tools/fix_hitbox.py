import re,os
P='/home/claude/port/src/main/java/com/example/scapeandrunparasites/network/'
p=P+'HitboxHit.java'; t=open(p).read()
def cut(t,name):
    m=re.search(r'\n[ \t]*public void '+name+r'\(',t)
    if not m: return t,''
    j=t.index('{',m.end()); d=0
    for k in range(j,len(t)):
        d+= (t[k]=='{') - (t[k]=='}')
        if d==0: return t[:m.start()]+t[k+1:], t[m.start():k+1]
    return t,''
t,_=cut(t,'serverSide')
t=re.sub(r'public void clientSide\(Minecraft \w+, HitboxHit (\w+), PlayerEntity (\w+), MessageContext \w+\)',r'private void apply(HitboxHit \1, PlayerEntity \2)',t)
t=t.replace('extends AbstractPacket<HitboxHit>','implements IMessage')
i=t.rindex('}')
t=t[:i]+'''
   public static void handle(HitboxHit message, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context ctx = contextSupplier.get();
      ctx.enqueueWork(() -> {
         if (ctx.getDirection().getReceptionSide().isServer()) {
            if (ctx.getSender() != null) message.apply(message, ctx.getSender());
         } else {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> message.apply(message, Minecraft.getInstance().player));
         }
      });
      ctx.setPacketHandled(true);
   }
}
'''
for imp in ('net.minecraftforge.fml.DistExecutor','net.minecraftforge.api.distmarker.Dist'):
    if f'import {imp};' not in t: t=re.sub(r'(package [^\n]+;\n)',r'\1\nimport '+imp+';',t,1)
t=t.replace('import net.minecraft.server.MinecraftServer;\n','').replace('import com.example.scapeandrunparasites.network.msg.AbstractPacket;\n','')
open(p,'w').write(t)
a=P+'msg/AbstractPacket.java'
if os.path.exists(a): os.remove(a)
print('HitboxHit rewritten')
