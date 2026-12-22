package com.example.scapeandrunparasites.potion;

import com.example.scapeandrunparasites.init.SRPPotions;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;

public class PotionContamination extends SRPEffectBase {
   public PotionContamination(String name, boolean isBadEffectIn, int liquidColorIn, int IconIndexX, int IconIndexY) {
      super(name, isBadEffectIn, liquidColorIn, IconIndexX, IconIndexY);
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      if (!entity.level.isClientSide) {
         if (entity.tickCount % 40 == 0) {
            if (entity.getHealth() > 1.0F) {
               entity.hurt(DamageSource.MAGIC, 1.0F);
            }

            int dur = entity.getEffect(SRPPotions.CONTA_E).getDuration();
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(entity.getX(), entity.getY(), entity.getZ(), entity.getX() + (double)1.0F, entity.getY() + (double)1.0F, entity.getZ() + (double)1.0F)).inflate((double)4.0F, (double)3.0F, (double)4.0F);

            for(LivingEntity mob : entity.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
               SRPPotions.applyStackPotion(SRPPotions.CONTA_E, mob, dur, amplifier);
            }
         }

      }
   }
}
