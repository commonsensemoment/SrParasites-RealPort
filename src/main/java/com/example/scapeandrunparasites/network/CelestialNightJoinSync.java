package com.example.scapeandrunparasites.network;

import net.minecraftforge.fml.network.PacketDistributor;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.world.celestial.CelestialNightData;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.world.World;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class CelestialNightJoinSync {
   private static long getNightIndex(World world) {
      return world.getGameTime() / 24000L;
   }

   private static void sync(ServerPlayerEntity player) {
      World world = player.level;
      if (world != null && !world.isClientSide) {
         int dim = player.field_71093_bK;
         SRPSaveData save = SRPSaveData.get(world, dim);
         if (save != null) {
            int phase = save.getEvolutionPhase(dim);
            CelestialNightData nightData = CelestialNightData.get(world);
            CelestialNightData.DimState state = nightData.getOrCreate(dim);
            long nightIndex = getNightIndex(world);
            SRPNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> (ServerPlayerEntity)player), new MsgSyncCelestialPhase(dim, phase, nightIndex, state.active, state.forced));
         }
      }
   }

   @SubscribeEvent
   public void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
      if (e.player instanceof ServerPlayerEntity) {
         sync((ServerPlayerEntity)e.player);
      }

   }

   @SubscribeEvent
   public void onDimChange(PlayerEvent.PlayerChangedDimensionEvent e) {
      if (e.player instanceof ServerPlayerEntity) {
         sync((ServerPlayerEntity)e.player);
      }

   }
}
