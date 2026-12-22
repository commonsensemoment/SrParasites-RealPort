package com.example.scapeandrunparasites.network;

import net.minecraftforge.fml.network.PacketDistributor;
import java.util.function.Supplier;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraft.network.PacketBuffer;
import net.minecraft.entity.player.ServerPlayerEntity;

public class MsgRequestProgressSnapshot {
   public static MsgRequestProgressSnapshot decode(PacketBuffer buf) {
      MsgRequestProgressSnapshot msg = new MsgRequestProgressSnapshot();
      return msg;
   }

   public static void encode(MsgRequestProgressSnapshot msg, PacketBuffer buf) {
   }

   public static void handle(MsgRequestProgressSnapshot message, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context ctx = contextSupplier.get();
      ctx.enqueueWork(() -> {
               SRPProgressSnapshot snapshot = SRPProgressSnapshot.collect(player.level, player);
               SRPNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> (ServerPlayerEntity)player), new MsgSyncProgressSnapshot(snapshot));
      });
      ctx.setPacketHandled(true);
   }
}
