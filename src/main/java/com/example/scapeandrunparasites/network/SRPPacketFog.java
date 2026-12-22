package com.example.scapeandrunparasites.network;

import com.example.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import java.util.function.Supplier;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

public class SRPPacketFog {
    private final float targetId;

    public float getTargetId() {
        return this.targetId;
    }

    public static void encode(SRPPacketFog msg, PacketBuffer buf) {
        buf.writeFloat(msg.targetId);
    }

    public static SRPPacketFog decode(PacketBuffer buf) {
        return new SRPPacketFog(buf.readFloat());
    }

    public static void handle(SRPPacketFog msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SRPClientPackets.handleFog(msg))
        );
        ctx.get().setPacketHandled(true);
    }
   private float rFog;
   private float rFogRed;
   private float rFogGreen;
   private float rFogBlue;

   public SRPPacketFog(float fog, float red, float green, float blue) {
      this.rFog = fog;
      this.rFogRed = red;
      this.rFogGreen = green;
      this.rFogBlue = blue;
   }

   public void fromBytes(ByteBuf buf) {
      this.rFog = buf.readFloat();
      this.rFogRed = buf.readFloat();
      this.rFogGreen = buf.readFloat();
      this.rFogBlue = buf.readFloat();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeFloat(this.rFog);
      buf.writeFloat(this.rFogRed);
      buf.writeFloat(this.rFogGreen);
      buf.writeFloat(this.rFogBlue);
   }

   public static class Handler implements IMessageHandler<SRPPacketFog, IMessage> {
      public IMessage onMessage(SRPPacketFog message, MessageContext ctx) {
         FMLCommonHandler.instance().getWorldThread(ctx.netHandler).enqueueWork(() -> this.handle(message, ctx));
         return null;
      }

      private void handle(SRPPacketFog message, MessageContext ctx) {
         SRPEventHandlerBus.fog = message.rFog;
         SRPEventHandlerBus.fogRed = message.rFogRed;
         SRPEventHandlerBus.fogGreen = message.rFogGreen;
         SRPEventHandlerBus.fogBlue = message.rFogBlue;
      }
   }
}
