package com.example.scapeandrunparasites.entity.monster.hijacked;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPHijacked;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EntityHiSkeleton extends EntityPHijacked {
   public EntityHiSkeleton(EntityType<? extends EntityHiSkeleton> type, World worldIn) {
      super(type, worldIn);
      this.type = 11;
   }

   public EntityHiSkeleton(World worldIn) {
      this(SRPEntities.HI_SKELETON.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 6;
   }

   @Override
   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.08D));
      this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, 1.5D, 3, 20, 0));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.5D, false, 0.0D));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
      this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 1, 16));
   }

   @Override
   public int canSpawnByIDData() {
      return SRPConfigMobs.infbearCanSpawnAssimilatedNat;
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.INFHUMAN_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.INFHUMAN_ARMOR)
              .add(Attributes.MOVEMENT_SPEED, 0.230000004172325D)
              .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.INFHUMAN_KD_RESISTANCE)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.INFHUMAN_ATTACK_DAMAGE)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.infectedFollow);
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 1.73F;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SRPSounds.MOBSILENCE.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SRPSounds.MOBSILENCE.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.MOBSILENCE.get();
   }

   protected SoundEvent getStepSound() {
      return SoundEvents.ZOMBIE_VILLAGER_STEP;
   }

   @Override
   protected void playStepSound(BlockPos pos, BlockState blockIn) {
      this.playSound(this.getStepSound(), 0.15F, 1.0F);
   }
}
