package com.example.scapeandrunparasites.potion;

import com.example.scapeandrunparasites.init.SRPPotions;
import net.minecraft.entity.LivingEntity;

public class PotionDistortedEnlightenment extends SRPEffectBase {
   public PotionDistortedEnlightenment(String name, boolean isBadEffectIn, int liquidColorIn, int iconIndexX, int iconIndexY) {
      super(name, isBadEffectIn, liquidColorIn, iconIndexX, iconIndexY);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      super.applyEffectTick(entity, amplifier);
      if (!entity.level.isClientSide) {
         entity.func_184195_f(true);
      }

   }

   public void func_111187_a(LivingEntity entity, AbstractAttributeMap attributeMapIn, int amplifier) {
      super.func_111187_a(entity, attributeMapIn, amplifier);
      if (!entity.level.isClientSide && !entity.hasEffect(SRPPotions.DISTORTED_ENLIGHTENMENT_E)) {
         entity.func_184195_f(false);
      }

   }
}
