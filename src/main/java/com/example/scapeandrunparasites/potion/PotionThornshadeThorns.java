package com.example.scapeandrunparasites.potion;

import net.minecraft.entity.LivingEntity;

public class PotionThornshadeThorns extends SRPEffectBase {
   public PotionThornshadeThorns(String name, boolean isBadEffectIn, int liquidColorIn, int iconIndexX, int iconIndexY) {
      super(name, isBadEffectIn, liquidColorIn, iconIndexX, iconIndexY);
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return false;
   }
}
