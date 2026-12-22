package com.example.scapeandrunparasites.entity.monster.hijacked;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeRangeSwitch;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackRangedStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPHijacked;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileSpineball;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import javax.annotation.Nonnull;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;

public class EntityHiSkeleton extends EntityPHijacked implements IRangedAttackMob {
   public EntityHiSkeleton(EntityType<? extends EntityHiSkeleton> type, World worldIn) {
      super(type, worldIn);
      this.type = 11;
   }

   public EntityHiSkeleton(World worldIn) {
      this(SRPEntities.HI_SKELETON.get(), worldIn);
   }

   public int getParasiteIDRegister() {
      return 303;
   }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.08));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
      this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 1, 16));
      this.goalSelector.addGoal(6, new EntityAIAttackMeleeRangeSwitch(this, 0.0F));
      this.goalSelector.addGoal(4, new EntityAIAttackRangedStatus(this, 1.2, 40, (float)SRPConfig.hijackedFollow / 2.0F, true));
   }

   public int canSpawnByIDData() {
      return SRPConfigMobs.higolemCanSpawnAssimilatedNat;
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

   protected void defineSynchedData() {
      super.defineSynchedData();
   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag) {
      }

      return flag;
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

   protected void playStepSound(BlockPos pos, Block blockIn) {
      this.playSound(SoundEvents.field_187868_fj, 0.15F, 1.0F);
   }

   public ILivingEntityData finalizeSpawn(DifficultyInstance difficulty, ILivingEntityData livingdata) {
      ILivingEntityData floo = super.finalizeSpawn(difficulty, livingdata);
      if (this.random.nextDouble() < SRPConfig.variantChance || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant) {
         this.setSkin(1);
      }

      return floo;
   }

   public void performRangedAttack(LivingEntity target, float distanceFactor) {
      Vector3d vec3d = this.getViewVector(1.0F);
      double d2 = target.getX() - (this.getX() + vec3d.x);
      double var10000 = target.getBoundingBox().minY + (double)(target.height / 2.0F) - ((double)0.5F + this.getY() + (double)(this.height / 2.0F));
      double d4 = target.getZ() - (this.getZ() + vec3d.z);
      this.playSound(SRPSounds.EMANA_SHOOTING.get(), 2.0F, 1.0F);
      double d3 = target.getBoundingBox().minY + (double)(target.height / 4.0F) - ((double)0.0F + this.getY() + (double)(this.height / 2.0F));
      EntityProjectileSpineball entitylargefireball = new EntityProjectileSpineball(this.level, this, d2, d3, d4, 3.0F);
      entitylargefireball.getX() = this.getX() + vec3d.x;
      entitylargefireball.getY() = this.getY() + (double)this.getStandingEyeHeight() - 0.2;
      entitylargefireball.getZ() = this.getZ() + vec3d.z;
      this.level.addFreshEntity(entitylargefireball);
   }

   public void addAdditionalSaveData(boolean swingingArms) {
   }
}
