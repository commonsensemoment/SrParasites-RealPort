package com.example.scapeandrunparasites.entity.monster.primitive;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIEvade;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPrimitive;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityHullAdapted;
import com.example.scapeandrunparasites.entity.monster.crude.EntityLesh;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import javax.annotation.Nonnull;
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
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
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
import net.minecraft.world.server.ServerWorld;

public class EntityHull extends EntityPPrimitive {
   private int timer = 0;
   private static final DataParameter CAM = EntityDataManager.defineId(EntityHull.class, DataSerializers.BOOLEAN);
   private static final DataParameter<Integer> TARGET_ENTITY;
   private LivingEntity targetedEntity;
   private int pulling;
   private boolean canPull;

   public EntityHull(EntityType<? extends EntityHull> type, World worldIn) {
      super(type, worldIn);
      this.attackSpeedT = 6;
   }
   public EntityHull(World worldIn) {
      this(SRPEntities.HULL.get(), worldIn);
   }
   @Override
   public int getParasiteIDRegister() {
      return 7;
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(CAM, false);
      this.entityData.define(TARGET_ENTITY, 0);
   }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.095));
      this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, (double)1.5F, 3, 20, 0));
      this.goalSelector.addGoal(2, new EntityAIEvade(this, 40, 5, (double)8.0F));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.3, false, (double)8.0F));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
   }
   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.HULL_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.HULL_ARMOR)
              .add(Attributes.MOVEMENT_SPEED, 0.35D)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.HULL_ATTACK_DAMAGE)
              .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.HULL_KD_RESISTANCE)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.primitiveFollow);
   }

   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide) {
         if (this.srpTicks == 10) {
            float currentH = this.getHealth() / this.getMaxHealth();
            if (this.getSSS()) {
               this.addEffect(new EffectInstance(Effects.INVISIBILITY, 25, 0, false, false));
               this.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 25, 2, false, false));
               if (this.tickCount % 2 == 0) {
                  this.playSound(SRPSounds.HULL_C.get(), 0.2F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
               }

               if ((double)currentH < SRPConfigMobs.hullNeededHealth) {
                  this.setSSS(false);
               }
            } else if ((double)currentH >= SRPConfigMobs.hullNeededHealth) {
               ++this.timer;
               if ((float)this.timer > SRPConfigMobs.hullNeededTime) {
                  this.setSSS(true);
                  this.particleStatus((byte)6);
                  this.timer = 0;
               }
            }

            if (this.killcount > SRPConfig.adaptedKills && ParasiteEventEntity.canSpawnNext) {
               ParasiteEventEntity.spawnNext(this, new EntityHullAdapted(this.level), true, true);
            }
         }

         if (!this.canPull) {
            --this.pulling;
            if (this.pulling == 0) {
               this.canPull = true;
            }
         }

         if (this.getTarget() != null) {
            if (!this.getTarget().isAlive()) {
               this.setTarget((LivingEntity)null);
               this.setTargetedEntity(0);
            } else if (this.canSee(this.getTarget()) && this.distanceToSqr(this.getTarget()) > (double)0.0F && this.canPull && this.getTargetedEntity() != null) {
               this.getTarget().addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 20, 1, false, false));
               this.getTarget().addEffect(new EffectInstance(Effects.DIG_SLOWDOWN, 20, 1, false, false));
               this.lookAt(this.getTargetedEntity());
               this.attackEntityAsMobMinimum(this.getTarget(), 0.02F);
               this.setParasiteStatus(3);
               ++this.pulling;
               if (this.pulling > 200 || this.distanceToSqr(this.getTarget()) > (double)9.0F) {
                  this.setTargetedEntity(0);
                  this.canPull = false;
               }
            } else {
               this.setTargetedEntity(0);
            }
         } else {
            this.setTargetedEntity(0);
         }
      }

      if (this.getTargetedEntity() != null && this.distanceToSqr(this.getTargetedEntity()) > (double)0.0F) {
         LivingEntity target = this.getTargetedEntity();
         target.stopRiding();
         double str = 0.3;
         double deltaX = this.getX() - target.getX();
         double deltaY = this.getY() - target.getY();
         double deltaZ = this.getZ() - target.getZ();
         str = 0.13;
         double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
         if (distance == (double)0.0F) {
            return;
         }

         deltaX /= distance;
         deltaY /= distance;
         deltaZ /= distance;
         target.xd += deltaX * str;
         target.yd += deltaY * str;
         target.zd += deltaZ * str;
      }

   }

   protected void handleParasiteStatus() {
      int k = this.getParasiteStatus();
      if (this.getAttackCooldownAni() != 0 || k == 1 || k == 2 || k == 3) {
         if (this.getAttackCooldownAni() != 0) {
            int i = this.getAttackCooldownAni() - 1;
            this.setAttackCooldownAni(i);
         }

         if (k == 1 || k == 2 || k == 3) {
            if (this.getTarget() != null) {
               if (!this.getTarget().isAlive()) {
                  this.setTarget((LivingEntity)null);
                  this.setParasiteStatus(0);
               } else if (!this.canPull) {
                  this.setParasiteStatus(Math.min(k, 2));
               }
            } else {
               this.setParasiteStatus(0);
               this.setTarget((LivingEntity)null);
            }
         }
      }

   }

   public void setTargetedEntity(int entityId) {
      if (this.canPull || entityId == 0) {
         this.pulling = 0;
         this.canPull = true;
         this.entityData.set(TARGET_ENTITY, entityId);
      }
   }

   public boolean hasTargetedEntity() {
      if (!this.canPull) {
         return false;
      } else {
         return (Integer)this.entityData.get(TARGET_ENTITY) != 0;
      }
   }

   public LivingEntity getTargetedEntity() {
      if (!this.hasTargetedEntity()) {
         return null;
      } else if (this.level.isClientSide) {
         if (this.targetedEntity != null) {
            return this.targetedEntity;
         } else {
            Entity entity = this.level.getEntity((Integer)this.entityData.get(TARGET_ENTITY));
            if (entity instanceof LivingEntity) {
               this.targetedEntity = (LivingEntity)entity;
               return this.targetedEntity;
            } else {
               return null;
            }
         }
      } else {
         return this.getTarget();
      }
   }

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      this.setSSS(false);
      this.timer = 0;
      return super.hurt(source, amount);
   }
   @Override
   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag) {
         if (this.getSSS()) {
         ModifiableAttributeInstance dmgAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
         float f = (dmgAttr != null ? (float) dmgAttr.getValue() : 1.0F) * SRPConfigMobs.hullStealthDamageMultiplier;
         if (entityIn instanceof LivingEntity) {
            f += EnchantmentHelper.getDamageBonus(this.getMainHandItem(), ((LivingEntity) entityIn).getMobType());
         }
         entityIn.hurt(DamageSource.mobAttack(this), f);
         this.setSSS(false);
         this.timer = 0;
      }
         if (!this.hasTargetedEntity()) {
            this.setTargetedEntity(entityIn.getId());
            ((LivingEntity)entityIn).addEffect(new EffectInstance(Effects.WEAKNESS, 60, 3, false, false));
         }
      }
      return flag;
   }

   public boolean attackEntityAsMobMinimum(LivingEntity entityIn, float damage) {
      boolean flag = super.attackEntityAsMobMinimum(entityIn, damage);
      if (flag && this.getSSS()) {
         this.setSSS(false);
         this.timer = 0;
      }

      return flag;
   }
   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 1.0F;
   }
   @Override
   public void die(DamageSource cause) {
      if (!this.level.isClientSide) {
         if (!SRPConfigWorld.coloniesActivated && !this.canChangeVariant) {
            super.die(cause);
         } else if (1 > ParasiteEventWorld.numberofColonies(this.level) && !this.canChangeVariant) {
            super.die(cause);
         } else {
            ParasiteEventEntity.checkColony(this.level, cause, this);
            ParasiteEventEntity.spawnNext(this, new EntityLesh(this.level), true, false);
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
   public void killed(ServerWorld world, LivingEntity entityLivingIn) {
      super.killed(world, entityLivingIn);
      this.particleStatus((byte) 5);
      if (!this.level.isClientSide && this.killcount > SRPConfig.adaptedKills && ParasiteEventEntity.canSpawnNext) {
         ParasiteEventEntity.spawnNext(this, new EntityHullAdapted(this.level), true, true);
      }
   }
   @Override
   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() == 0 && !this.hasEffect(Effects.INVISIBILITY) ? SRPSounds.HULL_GROWL.get() : SRPSounds.MOBSILENCE.get();
   }
   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.HULL_HURT.get();
   }
   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.HULL_DEATH.get();
   }
   @Override
   public boolean scaryOrbEffect(LivingEntity in, int mobs) {
      boolean flag = super.scaryOrbEffect(in, mobs);
      if (flag) {
         ParasiteEventEntity.orbApplyEffects(in, this, SRPConfigMobs.hullOrbEffects, mobs);
      }
      return flag;
   }
   @Override
   protected void playStepSound(BlockPos pos, BlockState blockIn) {
      this.playSound(SRPSounds.MONSTER_STEP.get(), 0.15F, 1.0F);
   }

   public void onSyncedDataUpdated(DataParameter<?> key) {
      super.onSyncedDataUpdated(key);
      if (TARGET_ENTITY.equals(key)) {
         this.targetedEntity = null;
      }

   }

   public void push(Entity entityIn) {
      if (this.getTargetedEntity() == null || this.getTargetedEntity() != entityIn) {
         super.push(entityIn);
      }
   }
   @Nullable
   @Override
   public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData livingdata, @Nullable CompoundNBT dataTag) {
      ILivingEntityData floo = super.finalizeSpawn(worldIn, difficulty, reason, livingdata, dataTag);
      if (SRPConfig.variantChance > this.random.nextDouble() || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant || this.canChangeVariant) {
         this.setSkin(7);
      }
      return floo;
   }

   static {
      CAM = EntityDataManager.defineId(EntityHull.class, DataSerializers.BOOLEAN);
      TARGET_ENTITY = EntityDataManager.defineId(EntityHull.class, DataSerializers.INT);
   }
}