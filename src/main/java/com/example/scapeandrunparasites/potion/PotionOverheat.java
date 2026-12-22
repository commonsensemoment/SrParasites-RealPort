package com.example.scapeandrunparasites.potion;

import net.minecraft.entity.LivingEntity;

public class PotionOverheat extends SRPEffectBase {
   public PotionOverheat(String name, boolean isBadEffectIn, int liquidColorIn, int IconIndexX, int IconIndexY) {
      super(name, isBadEffectIn, liquidColorIn, IconIndexX, IconIndexY);
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      if (!entity.level.isClientSide) {
         if (entity.tickCount % 20 == 0) {
            entity.setSecondsOnFire(2);
         }

      }
   }
}
