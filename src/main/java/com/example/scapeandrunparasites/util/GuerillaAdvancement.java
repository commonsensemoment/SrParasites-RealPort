package com.example.scapeandrunparasites.util;

import com.example.scapeandrunparasites.init.SRPPotions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites"
)
public final class GuerillaAdvancement {
   private static final ResourceLocation ADV_ID = new ResourceLocation("srparasites", "guerilla");
   private static final String CRITERION = "kill_fear_splashed";
   private static final String TAG_APPLIER = "srpFearApplier";
   private static final String TAG_UNTIL = "srpFearUntil";

   private GuerillaAdvancement() {
   }

   public static void register(FMLInitializationEvent e) {
      MinecraftForge.EVENT_BUS.register(GuerillaAdvancement.class);
   }

   @SubscribeEvent
   public static void onLivingDeath(LivingDeathEvent event) {
      if (event.getEntityLiving() instanceof ServerPlayerEntity) {
         if (!event.getEntityLiving().level.isClientSide) {
            Entity trueSrc = event.getSource().getEntity();
            if (trueSrc instanceof ServerPlayerEntity) {
               ServerPlayerEntity victim = (ServerPlayerEntity)event.getEntityLiving();
               ServerPlayerEntity killer = (ServerPlayerEntity)trueSrc;
               CompoundNBT tag = victim.getEntityData();
               if (tag.contains("srpFearApplier")) {
                  if (killer.getUUID().toString().equals(tag.getString("srpFearApplier"))) {
                     long until = tag.getLong("srpFearUntil");
                     if (victim.level.getGameTime() <= until) {
                        if (victim.hasEffect(SRPPotions.FEAR_E.get())) {
                           Advancement adv = killer.getServer().getAdvancements().getAdvancement(ADV_ID);
                           if (adv != null) {
                              AdvancementProgress prog = killer.getAdvancements().getOrStartProgress(adv);
                              if (!prog.func_192105_a()) {
                                 prog.func_192109_a("kill_fear_splashed");
                              }

                              tag.remove("srpFearApplier");
                              tag.remove("srpFearUntil");
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
