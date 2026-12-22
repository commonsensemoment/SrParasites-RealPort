package com.example.scapeandrunparasites.network;

import com.example.scapeandrunparasites.SRPMain;
import java.util.function.Supplier;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

public class SRPPacketBiomeChange {
    private final BlockPos blockPos;
    private final boolean convertToParasite;
   private int type;

   public SRPPacketBiomeChange(BlockPos pos, boolean convert, int typeP) {
      this.blockPos = pos;
      this.convertToParasite = convert;
      this.type = typeP;
   }

   public void fromBytes(ByteBuf ByteBuf) {
      this.blockPos = new BlockPos(ByteBuf.readInt(), ByteBuf.readInt(), ByteBuf.readInt());
      this.convertToParasite = ByteBuf.readBoolean();
      this.type = ByteBuf.readInt();
   }

   public void toBytes(ByteBuf ByteBuf) {
      ByteBuf.writeInt(this.blockPos.getX());
      ByteBuf.writeInt(this.blockPos.getY());
      ByteBuf.writeInt(this.blockPos.getZ());
      ByteBuf.writeBoolean(this.convertToParasite);
      ByteBuf.writeInt(this.type);
   }

   public static class Handler implements IMessageHandler<SRPPacketBiomeChange, IMessage> {
      public IMessage onMessage(SRPPacketBiomeChange message, MessageContext ctx) {
         FMLCommonHandler.instance().getWorldThread(ctx.netHandler).enqueueWork(() -> this.handle(message, ctx));
         return null;
      }

      private void handle(SRPPacketBiomeChange message, MessageContext ctx) {
         SRPMain.proxy.spreadBiome(message.blockPos, message.convertToParasite, message.type);
      }
   }

    public BlockPos getBlockPos() {
        return this.blockPos;
    }

    public boolean isConvertToParasite() {
        return this.convertToParasite;
    }

    public static void encode(SRPPacketBiomeChange msg, PacketBuffer buf) {
        buf.writeInt(msg.blockPos.getX());
        buf.writeInt(msg.blockPos.getY());
        buf.writeInt(msg.blockPos.getZ());
        buf.writeBoolean(msg.convertToParasite);
    }

    public static SRPPacketBiomeChange decode(PacketBuffer buf) {
        return new SRPPacketBiomeChange(
                new BlockPos(buf.readInt(), buf.readInt(), buf.readInt()),
                buf.readBoolean()
        );
    }

    public static void handle(SRPPacketBiomeChange msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SRPClientPackets.handleBiomeChange(msg))
        );
        ctx.get().setPacketHandled(true);
    }
}
