package com.example.scapeandrunparasites.entity.monster.deterrent.nexus;

import com.example.scapeandrunparasites.entity.ai.EntityAIBlockInfest;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.world.World;

public class EntityVenkrolSV extends EntityPStationaryArchitect {
   private EntityAIBlockInfest infestation = new EntityAIBlockInfest(this, 2);

   public EntityVenkrolSV(EntityType<? extends EntityVenkrolSV> type, World worldIn) {
      super(type, worldIn);
      this.noCulling = true;
      this.totalP = SRPConfigMobs.venkrolTotalActiveMobs;
      this.mobID = new int[this.totalP + SRPConfigMobs.venkrollimit];
      this.mobPT = new int[this.totalP + SRPConfigMobs.venkrollimit];
      this.stage = 3;
      this.xpReward = SRPAttributes.XP_ADAPTED * 2;
      if (SRPAttributes.rsBlockI) {
         this.goalSelector.addGoal(3, this.infestation);
      }

      for (int i = 0; i < this.mobID.length; ++i) {
         this.mobID[i] = -777;
      }

      this.setBODY(1.0F);
   }

   public EntityVenkrolSV(World worldIn) {
      this(SRPEntities.VENKROLSV.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 42;
   }

   @Override
   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
            .add(Attributes.MAX_HEALTH, SRPAttributes.VENKROLSII_HEALTH)
            .add(Attributes.ARMOR, SRPAttributes.VENKROLSII_ARMOR)
            .add(Attributes.MOVEMENT_SPEED, 0.0D)
            .add(Attributes.ATTACK_DAMAGE, SRPAttributes.VENKROLSII_ATTACK_DAMAGE)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
            .add(Attributes.FOLLOW_RANGE, 24.0D);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      this.freeDead();
      if (this.getParasiteStatus() == 0) {
         this.setBODY(0.04F);
      } else {
         this.setBODY(-0.04F);
      }
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 8.5F;
   }

   public void setBODY(float in) {
      in += this.getBODY();
      if (in > 0.5F) {
         in = 0.5F;
      }

      if (in < 0.0F) {
         in = 0.0F;
      }

      this.body = in;
   }

   @Override
   public float getBombDamage() {
      return (float) SRPAttributes.VENKROLSIV_ATTACK_DAMAGE;
   }
}