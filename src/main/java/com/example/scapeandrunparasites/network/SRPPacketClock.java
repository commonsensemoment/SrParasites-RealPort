package com.example.scapeandrunparasites.network;

import java.util.function.Supplier;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraft.network.PacketBuffer;
import com.example.scapeandrunparasites.item.ItemClockDevelopment;
import com.example.scapeandrunparasites.item.ItemClockEvolution;

public class SRPPacketClock {
   private int cooldown;
   private int phase;
   private int development;
   private int type;

   public SRPPacketClock() {
   }

   public SRPPacketClock(int x, int y, int z, int t) {
      this.cooldown = x;
      this.phase = y;
      this.development = z;
      this.type = t;
   }

   public static SRPPacketClock decode(PacketBuffer buf) {
      SRPPacketClock msg = new SRPPacketClock();
      msg.cooldown = buf.readInt();
      msg.phase = buf.readInt();
      msg.development = buf.readInt();
      msg.type = buf.readInt();
      return msg;
   }

   public static void encode(SRPPacketClock msg, PacketBuffer buf) {
      buf.writeInt(msg.cooldown);
      buf.writeInt(msg.phase);
      buf.writeInt(msg.development);
      buf.writeInt(msg.type);
   }

   public static void handle(SRPPacketClock message, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context ctx = contextSupplier.get();
      ctx.enqueueWork(() -> {
         FMLCommonHandler.instance().getWorldThread(ctx.netHandler).enqueueWork(() -> this.handle(message, ctx));
      });
      ctx.setPacketHandled(true);
   }
}
