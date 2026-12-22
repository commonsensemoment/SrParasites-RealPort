package com.example.scapeandrunparasites.network;

import com.example.scapeandrunparasites.item.CompassColony;
import com.example.scapeandrunparasites.item.CompassNode;
import com.example.scapeandrunparasites.item.CompassOrigin;
import java.util.function.Supplier;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

public class SRPPacketCompass {
    private final int posX;
    private final int posY;
    private final int posZ;

    public SRPPacketCompass(int x, int y, int z) {
        this.posX = x;
        this.posY = y;
        this.posZ = z;
    }

    public int getPosX() {
        return this.posX;
    }

    public int getPosY() {
        return this.posY;
    }

    public int getPosZ() {
        return this.posZ;
    }

    public static void encode(SRPPacketCompass msg, PacketBuffer buf) {
        buf.writeInt(msg.posX);
        buf.writeInt(msg.posY);
        buf.writeInt(msg.posZ);
    }

    public static SRPPacketCompass decode(PacketBuffer buf) {
        return new SRPPacketCompass(buf.readInt(), buf.readInt(), buf.readInt());
    }

    public static void handle(SRPPacketCompass msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SRPClientPackets.handleCompass(msg))
        );
        ctx.get().setPacketHandled(true);
    }
   private int type;

   public SRPPacketCompass(int x, int y, int z, int t) {
      this.pos_X = x;
      this.pos_Y = y;
      this.pos_Z = z;
      this.type = t;
   }

   public void fromBytes(ByteBuf buf) {
      this.pos_X = buf.readInt();
      this.pos_Y = buf.readInt();
      this.pos_Z = buf.readInt();
      this.type = buf.readInt();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.pos_X);
      buf.writeInt(this.pos_Y);
      buf.writeInt(this.pos_Z);
      buf.writeInt(this.type);
   }

   public static class Handler implements IMessageHandler<SRPPacketCompass, IMessage> {
      public IMessage onMessage(SRPPacketCompass message, MessageContext ctx) {
         FMLCommonHandler.instance().getWorldThread(ctx.netHandler).enqueueWork(() -> this.handle(message, ctx));
         return null;
      }

      private void handle(SRPPacketCompass message, MessageContext ctx) {
         switch (message.type) {
            case 1:
               CompassNode.orig = new BlockPos(message.pos_X, message.pos_Y, message.pos_Z);
               break;
            case 2:
               CompassColony.orig = new BlockPos(message.pos_X, message.pos_Y, message.pos_Z);
               break;
            case 3:
               CompassOrigin.orig = new BlockPos(message.pos_X, message.pos_Y, message.pos_Z);
         }

      }
   }
}
