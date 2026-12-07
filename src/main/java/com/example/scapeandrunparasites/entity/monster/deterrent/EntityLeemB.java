package com.example.scapeandrunparasites.entity.monster.deterrent;

import com.example.scapeandrunparasites.entity.ai.misc.EntityPStationary;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.world.World;

public class EntityLeemB extends EntityPStationary {
   public EntityLeemB(EntityType<? extends EntityLeemB> type, World worldIn) {
      super(type, worldIn);
      this.xpReward = 0;
      this.type = 40;
      this.MiniDamage = SRPConfig.turretMinDamage;
      this.valueEvDeath = 0;
   }

   public EntityLeemB(World worldIn) {
      this(SRPEntities.LEEMB.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 314;
   }

   @Override
   protected void registerGoals() {
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, 20.0D)
              .add(Attributes.ARMOR, 10.0D)
              .add(Attributes.MOVEMENT_SPEED, 0.0D)
              .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
              .add(Attributes.FOLLOW_RANGE, 16.0D);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide) {
         if (this.srpTicks == 5) {
            this.removeEffect(SRPPotions.PIVOT_E.get());
         }
      }
   }

   @Override
   public int hasResistance(String damage, byte type) {
      return 0;
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 1.8F;
   }
}
