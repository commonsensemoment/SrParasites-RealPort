package com.example.scapeandrunparasites.network;

import java.util.function.Supplier;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraft.network.PacketBuffer;
import com.example.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import net.minecraft.client.Minecraft;
import net.minecraft.util.SoundCategory;

public class SRPPacketMusicTrackCancelUpdateClientEvoPhase {
   private int phase;

   public SRPPacketMusicTrackCancelUpdateClientEvoPhase() {
   }

   public SRPPacketMusicTrackCancelUpdateClientEvoPhase(int in) {
      this.phase = in;
   }

   public static SRPPacketMusicTrackCancelUpdateClientEvoPhase decode(PacketBuffer buf) {
      SRPPacketMusicTrackCancelUpdateClientEvoPhase msg = new SRPPacketMusicTrackCancelUpdateClientEvoPhase();
      msg.phase = buf.readInt();
      return msg;
   }

   public static void encode(SRPPacketMusicTrackCancelUpdateClientEvoPhase msg, PacketBuffer buf) {
      buf.writeInt(msg.phase);
   }

   public static void handle(SRPPacketMusicTrackCancelUpdateClientEvoPhase message, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context ctx = contextSupplier.get();
      ctx.enqueueWork(() -> {
         FMLCommonHandler.instance().getWorldThread(ctx.netHandler).enqueueWork(() -> this.handle(message, ctx));
      });
      ctx.setPacketHandled(true);
   }
}
