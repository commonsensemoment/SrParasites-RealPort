package com.example.scapeandrunparasites.entity.ai.misc;

import net.minecraft.entity.LivingEntity;

public interface EntityCanPullMobs {
   boolean hasTargetedEntity();

   void setTargetedEntity(int var1);

   LivingEntity getTargetedEntity();

   boolean checkAttackTarget(LivingEntity var1);

   void setPStatus(int var1);

   void setPullingMobEffects(LivingEntity var1);

   void resetPullSkill();

   int getAcceleration();
}
