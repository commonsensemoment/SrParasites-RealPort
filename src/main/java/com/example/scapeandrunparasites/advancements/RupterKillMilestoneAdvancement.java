package com.example.scapeandrunparasites.advancements;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class RupterKillMilestoneAdvancement {
   private static final ResourceLocation ADV_ID = new ResourceLocation("srparasites", "cut_roots");
   private static final String CRITERION = "reached_1000_rupter_kills";
   private static final int TARGET = 1000;

   public static void register() {
      MinecraftForge.EVENT_BUS.register(new RupterKillMilestoneAdvancement());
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
                  if ("rupter".equals(id.getPath())) {
                     ServerPlayerEntity killer = (ServerPlayerEntity)src;
                     CompoundNBT entityData = killer.getEntityData();
                     CompoundNBT persisted = entityData.getCompound("PlayerPersisted");
                     int count = persisted.getInt("srpRupterKills");
                     ++count;
                     persisted.putInt("srpRupterKills", count);
                     entityData.put("PlayerPersisted", persisted);
                     if (count >= 1000) {
                        Advancement adv = killer.getServer().getAdvancements().getAdvancement(ADV_ID);
                        if (adv != null) {
                           killer.getAdvancements().award(adv, "reached_1000_rupter_kills");
                        }
                     }

                  }
               }
            }
         }
      }
   }
}
