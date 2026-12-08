package com.example.scapeandrunparasites.entity.monster.adapted;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIBlockResidue;
import com.example.scapeandrunparasites.entity.ai.EntityAIEvade;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPAdapted;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityHull;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;

public class EntityHullAdapted extends EntityPAdapted {
   private int timer = 0;
   private static final DataParameter<Boolean> CAM = EntityDataManager.defineId(EntityHullAdapted.class, DataSerializers.BOOLEAN);

   public EntityHullAdapted(EntityType<? extends EntityHullAdapted> type, World worldIn) {
      super(type, worldIn);
      this.maxUpStep = 1.0F;
      this.adaptationCap = 0.95F;
   }

   public EntityHullAdapted(World worldIn) {
      this(SRPEntities.HULL_ADAPTED.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 52;
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(CAM, false);
   }

   @Override
   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.11));
      this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, 1.5D, 3, 20, 0));
      this.goalSelector.addGoal(2, new EntityAIEvade(this, 25, 10, 4));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.3, false, 8.0D, 6));
      this.goalSelector.addGoal(7, new WaterAvoidingRandomWalkingGoal(this, 1.0D));
      if (SRPConfig.parasiteGenResidue) {
         this.goalSelector.addGoal(9, new EntityAIBlockResidue(this, 2));
      }
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
            .add(Attributes.MAX_HEALTH, SRPAttributes.HULL_HEALTH + SRPAttributes.HULL_A_HEALTH)
            .add(Attributes.ARMOR, SRPAttributes.HULL_ARMOR + SRPAttributes.HULL_A_ARMOR)
            .add(Attributes.MOVEMENT_SPEED, 0.35)
            .add(Attributes.ATTACK_DAMAGE, SRPAttributes.HULL_ATTACK_DAMAGE + SRPAttributes.HULL_A_ATTACK_DAMAGE)
            .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.HULL_KD_RESISTANCE + SRPAttributes.HULL_A_KD_RESISTANCE)
            .add(Attributes.FOLLOW_RANGE, SRPConfig.adaptedFollow);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.srpTicks == 10 && !this.level.isClientSide) {
         float currentH = this.getHealth() / this.getMaxHealth();
         if (this.getSSS()) {
            this.addEffect(new EffectInstance(Effects.INVISIBILITY, 25, 1, false, false));
            this.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 25, 2, false, false));
            if (this.tickCount % 2 == 0) {
               this.playSound(SRPSounds.HULL_C.get(), 0.2F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            }

            if ((double)currentH < SRPConfigMobs.hulladaptedneededhealth) {
               this.setSSS(false);
            }
         } else if ((double)currentH >= SRPConfigMobs.hulladaptedneededhealth) {
            ++this.timer;
            if ((float)this.timer > SRPConfigMobs.hulladaptedneededtime) {
               this.setSSS(true);
               this.particleStatus((byte)6);
               this.timer = 0;
            }
         }
      }
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      this.setSSS(false);
      this.timer = 0;
      return super.hurt(source, amount);
   }

   @Override
   public boolean doHurtTarget(Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag && this.getSSS()) {
         float f = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE) * SRPConfigMobs.hulladaptedstealthdamage;
         if (entityIn instanceof LivingEntity) {
            f += EnchantmentHelper.getDamageBonus(this.getMainHandItem(), ((LivingEntity)entityIn).getMobType());
         }

         entityIn.hurt(DamageSource.mobAttack(this), f);
         this.setSSS(false);
         this.timer = 0;
      }

      return flag;
   }

   @Override
   public boolean attackEntityAsMobMinimum(LivingEntity entityIn) {
      boolean flag = super.attackEntityAsMobMinimum(entityIn);
      if (flag && this.getSSS()) {
         this.setSSS(false);
         this.timer = 0;
      }

      return flag;
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 2.0F;
   }

   @Override
   public void die(DamageSource cause) {
      if (!this.level.isClientSide) {
         if (!SRPConfigWorld.coloniesActivated && !this.canChangeVariant) {
            super.die(cause);
         } else if (ParasiteEventWorld.numberofColonies(this.level) < 1 && !this.canChangeVariant) {
            super.die(cause);
         } else {
            ParasiteEventEntity.checkColony(this.level, cause, this);
            ParasiteEventEntity.spawnNext(this, new EntityHull(this.level), true, false);
         }
      }
   }

   public boolean getSSS() {
      return (Boolean) this.entityData.get(CAM);
   }

   public void setSSS(boolean in) {
      this.entityData.set(CAM, in);
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() == 0 && !this.hasEffect(Effects.INVISIBILITY) ? SRPSounds.AHULL_GROWL.get() : SRPSounds.MOBSILENCE.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.AHULL_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.AHULL_DEATH.get();
   }

   @Override
   public boolean scaryOrbEffect(LivingEntity in, int mobs) {
      boolean flag = super.scaryOrbEffect(in, mobs);
      if (flag) {
         ParasiteEventEntity.orbApplyEffects(in, this, SRPConfigMobs.hulladaptedOrbEffects, mobs);
      }

      return flag;
   }

   @Override
   protected void playStepSound(BlockPos pos, BlockState blockIn) {
      this.playSound(SRPSounds.MONSTER_STEP.get(), 0.15F, 1.0F);
   }

   @Nullable
   @Override
   public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficultyIn, SpawnReason reason, @Nullable ILivingEntityData spawnDataIn, @Nullable CompoundNBT dataTag) {
      ILivingEntityData floo = super.finalizeSpawn(worldIn, difficultyIn, reason, spawnDataIn, dataTag);
      if (this.random.nextDouble() < SRPConfig.variantChance || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant || this.canChangeVariant) {
         switch (this.random.nextInt(1)) {
            case 0:
               this.setSkin(7);
               break;
         }
      }

      return floo;
   }
}