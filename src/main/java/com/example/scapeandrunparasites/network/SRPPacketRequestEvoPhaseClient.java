package com.example.scapeandrunparasites.network;

import net.minecraftforge.fml.network.PacketDistributor;
import java.util.function.Supplier;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraft.network.PacketBuffer;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.world.SRPWorldData;
import net.minecraft.entity.player.ServerPlayerEntity;

public class SRPPacketRequestEvoPhaseClient {
   public static SRPPacketRequestEvoPhaseClient decode(PacketBuffer buf) {
      SRPPacketRequestEvoPhaseClient msg = new SRPPacketRequestEvoPhaseClient();
      return msg;
   }

   public static void encode(SRPPacketRequestEvoPhaseClient msg, PacketBuffer buf) {
   }

   public static void handle(SRPPacketRequestEvoPhaseClient message, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context ctx = contextSupplier.get();
      ctx.enqueueWork(() -> {
               SRPMain.network.send(PacketDistributor.PLAYER.with(() -> (ServerPlayerEntity)thePlayer), new SRPPacketUpdateEvoPhaseClient(SRPSaveData.get(thePlayer.level).getEvolutionPhase(SRPSaveData.getDimId(thePlayer.level)), SRPWorldData.get(thePlayer.level).nearestInfectionPosition(false, thePlayer.blockPosition()) != null));
      });
      ctx.setPacketHandled(true);
   }
}
