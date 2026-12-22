package com.example.scapeandrunparasites.world.star;

import net.minecraftforge.fml.network.PacketDistributor;
import com.example.scapeandrunparasites.network.MsgSyncStarType;
import com.example.scapeandrunparasites.network.SRPNetwork;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites"
)
public final class SRPStarTypeSyncHandler {
   private SRPStarTypeSyncHandler() {
   }

   @SubscribeEvent
   public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
      send(event.player);
   }

   @SubscribeEvent
   public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
      send(event.player);
   }

   @SubscribeEvent
   public static void onDimensionChanged(PlayerEvent.PlayerChangedDimensionEvent event) {
      send(event.player);
   }

   private static void send(PlayerEntity player) {
      if (player instanceof ServerPlayerEntity) {
         ServerPlayerEntity serverPlayer = (ServerPlayerEntity)player;
         if (serverPlayer.getServer() != null) {
            ServerWorld overworld = serverPlayer.getServer().func_71218_a(0);
            if (overworld != null) {
               int starType = SRPStarWorldData.get(overworld).getStarType();
               SRPNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> (ServerPlayerEntity)serverPlayer), new MsgSyncStarType(starType));
            }
         }
      }
   }
}
