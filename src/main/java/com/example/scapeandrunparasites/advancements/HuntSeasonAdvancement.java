package com.example.scapeandrunparasites.advancements;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class HuntSeasonAdvancement {
   private static final ResourceLocation ADV_ID = new ResourceLocation("srparasites", "hunt_season");
   private static final String CRITERION = "fifty_in_day";
   private static final int TARGET = 50;
   private static final long WINDOW_TICKS = 24000L;

   public static void register() {
      MinecraftForge.EVENT_BUS.register(new HuntSeasonAdvancement());
   }

   @SubscribeEvent
   public void onLivingDeath(LivingDeathEvent e) {
      if (!e.getEntityLiving().level.isClientSide) {
         Entity src = e.getSource().getEntity();
         if (src instanceof ServerPlayerEntity) {
            LivingEntity victim = e.getEntityLiving();
            ResourceLocation id = EntityList.getType(victim);
            if (id != null) {
               if ("srparasites".equals(id.getNamespace())) {
                  ServerPlayerEntity killer = (ServerPlayerEntity)src;
                  long now = victim.level.getGameTime();
                  CompoundNBT entityData = killer.getEntityData();
                  CompoundNBT persisted = entityData.getCompound("PlayerPersisted");
                  long start = persisted.getLong("srpHuntStart");
                  int count = persisted.getInt("srpHuntCount");
                  if (start != 0L && now - start <= 24000L) {
                     ++count;
                  } else {
                     start = now;
                     count = 1;
                  }

                  persisted.putLong("srpHuntStart", start);
                  persisted.putInt("srpHuntCount", count);
                  entityData.put("PlayerPersisted", persisted);
                  if (count >= 50) {
                     Advancement adv = killer.getServer().getAdvancements().getAdvancement(ADV_ID);
                     if (adv != null) {
                        killer.getAdvancements().award(adv, "fifty_in_day");
                     }
                  }

               }
            }
         }
      }
   }
}
