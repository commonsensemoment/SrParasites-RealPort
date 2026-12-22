package com.example.scapeandrunparasites.potion;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.derived.EntityHeblu;
import com.example.scapeandrunparasites.init.SRPPotions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites"
)
public final class DistortedEnlightenmentEvents {
   private DistortedEnlightenmentEvents() {
   }

   @SubscribeEvent
   public static void onLivingHurt(LivingHurtEvent event) {
      LivingEntity victim = event.getEntityLiving();
      if (victim != null && !victim.level.isClientSide) {
         Entity trueSource = event.getSource().getEntity();
         if (trueSource instanceof LivingEntity) {
            LivingEntity attacker = (LivingEntity)trueSource;
            boolean victimHasEffect = victim.hasEffect(SRPPotions.DISTORTED_ENLIGHTENMENT_E);
            boolean attackerHasEffect = attacker.hasEffect(SRPPotions.DISTORTED_ENLIGHTENMENT_E);
            float amount = event.getAmount();
            if (victimHasEffect && isSRPParasite(attacker)) {
               amount *= isDraconite(attacker) ? 5.0F : 0.8F;
            }

            if (attackerHasEffect && isSRPParasite(victim)) {
               amount *= 0.8F;
            }

            event.setAmount(amount);
         }
      }
   }

   private static boolean isSRPParasite(Entity entity) {
      return entity == null ? false : entity instanceof EntityParasiteBase;
   }

   private static boolean isDraconite(Entity entity) {
      return entity == null ? false : entity instanceof EntityHeblu;
   }
}
