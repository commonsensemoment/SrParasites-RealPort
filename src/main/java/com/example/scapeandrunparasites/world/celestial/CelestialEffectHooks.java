package com.example.scapeandrunparasites.world.celestial;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class CelestialEffectHooks {
   private static boolean isNight(World world) {
      long dayTime = world.getGameTime() % 24000L;
      return dayTime >= 13000L && dayTime <= 23000L;
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent e) {
      World world = e.getWorld();
      if (world != null && !world.isClientSide) {
         if (isNight(world)) {
            Entity ent = e.getEntity();
            if (ent instanceof EntityParasiteBase) {
               EntityParasiteBase parasite = (EntityParasiteBase)ent;

               for(String id : CelestialEffectRegistry.getActiveIds(world)) {
                  ICelestialEventEffect fx = CelestialEffectRegistry.get(id);
                  if (fx != null) {
                     fx.onParasiteSpawn(parasite, (LivingEntity)null);
                  }
               }

            }
         }
      }
   }
}
