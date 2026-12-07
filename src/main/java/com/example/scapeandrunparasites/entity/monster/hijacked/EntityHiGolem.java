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

public class EntityHiGolem extends EntityPHijacked {
   public EntityHiGolem(EntityType<? extends EntityHiGolem> type, World worldIn) {
      super(type, worldIn);
      this.type = 11;
   }

   public EntityHiGolem(World worldIn) {
      this(SRPEntities.HI_GOLEM.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 301;
   }

   @Override
   public int canSpawnByIDData() {
      return SRPConfigMobs.higolemCanSpawnAssimilatedNat;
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

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.HIGOLEM_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.HIGOLEM_ARMOR)
              .add(Attributes.MOVEMENT_SPEED, 0.2725D)
              .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.HIGOLEM_KD_RESISTANCE)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.HIGOLEM_ATTACK_DAMAGE)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.infectedFollow);
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 1.73F;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.HIGOLEM_GROWL.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SRPSounds.HIGOLEM_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.HIGOLEM_DEATH.get();
   }

   protected SoundEvent getStepSound() {
      return SoundEvents.IRON_GOLEM_STEP;
   }

   @Override
   protected void playStepSound(BlockPos pos, BlockState blockIn) {
      this.playSound(this.getStepSound(), 0.15F, 1.0F);
   }
}
