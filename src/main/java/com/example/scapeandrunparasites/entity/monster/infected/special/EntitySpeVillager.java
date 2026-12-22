package com.example.scapeandrunparasites.entity.monster.infected.special;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeRangeSwitch;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackRangedStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPAssimara;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileSpineball;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import javax.annotation.Nonnull;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;

public class EntitySpeVillager extends EntityPAssimara implements IRangedAttackMob {
   private int host;

   public EntitySpeVillager(EntityType<? extends EntitySpeVillager> type, World worldIn) {
      super(type, worldIn);
      this.canModRender = 1;
      this.type = 11;
   }
   
   public EntitySpeVillager(World worldIn) {
      this(SRPEntities.SPEVILLAGER.get(), worldIn);
   }

   public int getIDSpawn() {
      return 27;
   }

   public int getParasiteIDRegister() {
      return 323;
   }

   public int canSpawnByIDData() {
      return SRPConfigMobs.infvillagerCanSpawnAssimilatedNat;
   }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.08));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
      this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 1, 16));
      this.goalSelector.addGoal(6, new EntityAIAttackMeleeRangeSwitch(this, 0.0F));
      this.goalSelector.addGoal(4, new EntityAIAttackRangedStatus(this, 1.2, 40, (float)SRPConfig.assimaraFollow / 2.0F, true));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
   }

   public void aiStep() {
      super.aiStep();
   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag && this.random.nextDouble() < (double)SRPConfig.infectedBleedingChance && entityIn instanceof LivingEntity) {
         SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), (LivingEntity)entityIn, 100, 0);
      }

      return flag;
   }

   public float getStandingEyeHeight() {
      return 1.973F;
   }

   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.INFECTEDHUMAN_GROWL.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SRPSounds.INFECTEDHUMAN_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.INFECTEDHUMAN_DEATH.get();
   }

   protected SoundEvent getStepSound() {
      return SoundEvents.ZOMBIE_VILLAGER_STEP;
   }

   protected void playStepSound(BlockPos pos, Block blockIn) {
      this.playSound(this.getStepSound(), 0.15F, 1.0F);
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
