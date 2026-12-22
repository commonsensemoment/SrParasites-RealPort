package com.example.scapeandrunparasites.network;

import java.util.function.Supplier;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraft.network.PacketBuffer;
import com.example.scapeandrunparasites.client.celestial.CelestialPhaseClient;
import net.minecraft.client.Minecraft;

public class MessageSyncCelestialPhase {
   private int dim;
   private int phase;

   public MessageSyncCelestialPhase() {
   }

   public MessageSyncCelestialPhase(int dim, int phase) {
      this.dim = dim;
      this.phase = phase;
   }

   public static void encode(MessageSyncCelestialPhase msg, PacketBuffer buf) {
      buf.writeInt(msg.dim);
      buf.writeInt(msg.phase);
   }

   public static MessageSyncCelestialPhase decode(PacketBuffer buf) {
      MessageSyncCelestialPhase msg = new MessageSyncCelestialPhase();
      msg.dim = buf.readInt();
      msg.phase = buf.readInt();
      return msg;
   }

   public static void handle(MessageSyncCelestialPhase msg, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context ctx = contextSupplier.get();
      ctx.enqueueWork(() -> {
         Minecraft.getInstance().enqueueWork(() -> CelestialPhaseClient.setPhase(msg.dim, msg.phase));
      });
      ctx.setPacketHandled(true);
   }
}
