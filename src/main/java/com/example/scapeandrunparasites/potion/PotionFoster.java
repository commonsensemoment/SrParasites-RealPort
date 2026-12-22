package com.example.scapeandrunparasites.potion;

import com.example.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import net.minecraft.entity.LivingEntity;

public class PotionFoster extends SRPEffectBase {
   public PotionFoster(String name, boolean isBadEffectIn, int liquidColorIn, int IconIndexX, int IconIndexY) {
      super(name, isBadEffectIn, liquidColorIn, IconIndexX, IconIndexY);
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      if (!entity.level.isClientSide) {
         if (entity instanceof EntityPMalleable) {
            ((EntityPMalleable)entity).increaseAllResistances();
         }

      }
   }
}
