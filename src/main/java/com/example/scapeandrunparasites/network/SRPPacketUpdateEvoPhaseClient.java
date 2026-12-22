package com.example.scapeandrunparasites.network;

import java.util.function.Supplier;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraft.network.PacketBuffer;
import com.example.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import net.minecraft.client.Minecraft;
import net.minecraft.util.SoundCategory;

public class SRPPacketUpdateEvoPhaseClient {
   private int phase;
   private boolean vector;

   public SRPPacketUpdateEvoPhaseClient() {
   }

   public SRPPacketUpdateEvoPhaseClient(int in, boolean v) {
      this.phase = in;
      this.vector = v;
   }

   public static SRPPacketUpdateEvoPhaseClient decode(PacketBuffer buf) {
      SRPPacketUpdateEvoPhaseClient msg = new SRPPacketUpdateEvoPhaseClient();
      msg.phase = buf.readInt();
      msg.vector = buf.readBoolean();
      return msg;
   }

   public static void encode(SRPPacketUpdateEvoPhaseClient msg, PacketBuffer buf) {
      buf.writeInt(msg.phase);
      buf.writeBoolean(msg.vector);
   }

   public static void handle(SRPPacketUpdateEvoPhaseClient message, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context ctx = contextSupplier.get();
      ctx.enqueueWork(() -> {
         FMLCommonHandler.instance().getWorldThread(ctx.netHandler).enqueueWork(() -> this.handle(message, ctx));
      });
      ctx.setPacketHandled(true);
   }
}
