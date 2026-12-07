package com.example.scapeandrunparasites.entity.monster.adapted;

import com.example.scapeandrunparasites.entity.EntityBody;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIBlockResidue;
import com.example.scapeandrunparasites.entity.ai.EntityAIEvade;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPAdapted;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityRanrac;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectilePullball;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.PathNavigateClimberStatus;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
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
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;

public class EntityRanracAdapted extends EntityPAdapted implements EntityBodyParts {
   private static final DataParameter<Integer> TARGET_ENTITY = EntityDataManager.defineId(EntityRanracAdapted.class,
         DataSerializers.INT);
   private LivingEntity targetedEntity;
   private EntityBody head;
   private int pulling;
   private boolean canPull;
   private boolean leapTo;
   private static final DataParameter<Byte> CLIMBING = EntityDataManager.defineId(EntityRanracAdapted.class,
         DataSerializers.BYTE);
   private int border;
   private boolean skillpulling;

   public EntityRanracAdapted(EntityType<? extends EntityRanracAdapted> type, World worldIn) {
      super(type, worldIn);
      this.maxUpStep = 1.0F;
      this.head = new EntityBody(this, 1.8F, 1.7F, 2.0F, 2.0F, 1.7F, 1, 1, false, 0.2F);
      this.noCulling = true;
      this.canPull = true;
   }

   public EntityRanracAdapted(World worldIn) {
      this(SRPEntities.RANRAC_ADAPTED.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 58;
   }

   @Override
   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.11D));
      this.goalSelector.addGoal(2, new EntityAISkill(this, 10, 300, 7, true, 1));
      this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, 1.5D, 3, 20, 0));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.3D, false, 8.0D));
      if (SRPConfig.parasiteGenResidue) {
         this.goalSelector.addGoal(9, new EntityAIBlockResidue(this, 2));
      }

      this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 3, 32));
      this.goalSelector.addGoal(2, new EntityAIEvade(this, 25, 10, 4));
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(TARGET_ENTITY, 0);
      this.entityData.define(CLIMBING, (byte) 0);
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
            .add(Attributes.MAX_HEALTH, SRPAttributes.RANRAC_HEALTH + SRPAttributes.RANRAC_A_HEALTH)
            .add(Attributes.ARMOR, SRPAttributes.RANRAC_ARMOR + SRPAttributes.RANRAC_A_ARMOR)
            .add(Attributes.MOVEMENT_SPEED, 0.33D)
            .add(Attributes.KNOCKBACK_RESISTANCE,
                  SRPAttributes.RANRAC_KD_RESISTANCE + SRPAttributes.RANRAC_A_KD_RESISTANCE)
            .add(Attributes.ATTACK_DAMAGE, SRPAttributes.RANRAC_ATTACK_DAMAGE + SRPAttributes.RANRAC_A_ATTACK_DAMAGE)
            .add(Attributes.FOLLOW_RANGE, SRPConfig.adaptedFollow);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      this.head.tick();
      if (!this.level.isClientSide) {
         if (!this.canPull) {
            --this.pulling;
            if (this.pulling == 0) {
               this.canPull = true;
            }
         }

         if (this.getTarget() != null) {
            if (!this.getTarget().isAlive()) {
               this.setTarget((LivingEntity) null);
               this.setTargetedEntity(0);
               this.setParasiteStatus(0);
            } else if (this.canSee(this.getTarget()) && this.distanceToSqr(this.getTarget()) > 36.0D && this.canPull) {
               ++this.pulling;
               if (this.pulling > 140) {
                  this.setParasiteStatus(2);
                  this.setTargetedEntity(0);
                  this.canPull = false;
               }
            } else {
               if (this.leapTo) {
                  int i = this.getRandom().nextInt(2) == 0 ? 1 : -1;
                  this.xxa = (float) i;
                  double dd0 = this.getTarget().getX() - this.getX();
                  double dd1 = this.getTarget().getZ() - this.getZ();
                  float f = MathHelper.sqrt(dd0 * dd0 + dd1 * dd1);
                  Vector3d motion = this.getDeltaMovement();
                  double mx = motion.x + dd0 / (double) f * 2.77D * 0.8D + motion.x * 0.2D;
                  double mz = motion.z + dd1 / (double) f * 2.77D * 0.8D + motion.z * 0.2D;
                  double my = 0.2D + (double) this.getBbHeight() * 0.1D;
                  this.setDeltaMovement(mx, my, mz);
                  this.getNavigation().stop();
                  this.leapTo = false;
                  this.pulling += 20;
                  this.canPull = false;
               }

               this.setParasiteStatus(2);
               this.setTargetedEntity(0);
            }
         } else {
            this.setParasiteStatus(0);
            this.setTargetedEntity(0);
         }
      }

      if (this.getTargetedEntity() != null && this.distanceToSqr(this.getTargetedEntity()) > 36.0D) {
         LivingEntity target = this.getTargetedEntity();
         target.stopRiding();
         double str = 0.6D;
         Vector3d targetMotion = target.getDeltaMovement();
         double tx = targetMotion.x + (Math.signum(this.getX() - target.getX()) * str - targetMotion.x) * str;
         double tz = targetMotion.z + (Math.signum(this.getZ() - target.getZ()) * str - targetMotion.z) * str;
         double ty = targetMotion.y;
         str = 0.015D;
         if (target.getY() > this.getY() + 1.0D) {
            ty -= (Math.signum(this.getY() - target.getY()) * str - ty) * str;
         } else if (target.getY() < this.getY()) {
            ty += (Math.signum(this.getY() - target.getY()) * str - ty) * str;
         }
         target.setDeltaMovement(tx, ty, tz);
      }

      if (!this.level.isClientSide) {
         this.setBesideClimbableBlock(this.horizontalCollision);
      }
   }

   public boolean isBesideClimbableBlock() {
      return (this.entityData.get(CLIMBING) & 1) != 0;
   }

   public void setBesideClimbableBlock(boolean climbing) {
      byte b0 = this.entityData.get(CLIMBING);
      if (this.getTarget() != null) {
         if (!this.canSee(this.getTarget())) {
            if (this.distanceToSqr(this.getTarget()) < 100.0D) {
               b0 = (byte) (b0 & -2);
               this.entityData.set(CLIMBING, b0);
               return;
            }
         } else if (this.getTarget().getY() + 1.0D < this.getY()) {
            b0 = (byte) (b0 & -2);
            this.entityData.set(CLIMBING, b0);
            return;
         }
      }

      if (climbing) {
         b0 = (byte) (b0 | 1);
      } else {
         b0 = (byte) (b0 & -2);
      }

      this.entityData.set(CLIMBING, b0);
   }

   @Override
   public boolean onClimbable() {
      return this.isBesideClimbableBlock();
   }

   @Override
   protected PathNavigator createNavigation(World worldIn) {
      return new PathNavigateClimberStatus(this, worldIn);
   }

   public void setTargetedEntity(int entityId) {
      if (this.canPull || entityId == 0) {
         if (entityId != 0) {
            this.leapTo = true;
         } else {
            this.leapTo = false;
         }

         this.entityData.set(TARGET_ENTITY, entityId);
      }
   }

   public boolean hasTargetedEntity() {
      if (!this.canPull) {
         return false;
      } else {
         return this.entityData.get(TARGET_ENTITY) != 0;
      }
   }

   @Nullable
   public LivingEntity getTargetedEntity() {
      if (!this.hasTargetedEntity()) {
         return null;
      } else if (this.level.isClientSide) {
         if (this.targetedEntity != null) {
            return this.targetedEntity;
         } else {
            Entity entity = this.level.getEntity(this.entityData.get(TARGET_ENTITY));
            if (entity instanceof LivingEntity) {
               this.targetedEntity = (LivingEntity) entity;
               return this.targetedEntity;
            } else {
               return null;
            }
         }
      } else {
         return this.getTarget();
      }
   }

   @Override
   public void onSyncedDataUpdated(DataParameter<?> key) {
      super.onSyncedDataUpdated(key);
      if (TARGET_ENTITY.equals(key)) {
         this.targetedEntity = null;
      }
   }

   @Override
   public boolean attackEntityBodyFrom(DamageSource source, float amount, int id, boolean notify) {
      if (this.random.nextBoolean()) {
         SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), this, 80, 0);
      }
      return this.hurt(source, amount * 3.0F);
   }

   @Override
   public boolean doHurtTarget(Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag) {
         if (entityIn instanceof LivingEntity) {
            switch (this.getSkin()) {
               case 5:
                  SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), (LivingEntity) entityIn, 100, 0);
                  break;
               case 6:
                  SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), (LivingEntity) entityIn, 100, 0);
                  break;
            }
         }
         this.canPull = false;
         this.pulling = 80;
      }
      return flag;
   }

   @Override
   public void setBodyPartDead(int id) {
   }

   @Override
   protected void doPush(Entity entityIn) {
      super.doPush(entityIn);
      if (!this.level.isClientSide && entityIn instanceof LivingEntity && !(entityIn instanceof EntityParasiteBase)
            && this.getSkin() == 5) {
         SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), (LivingEntity) entityIn, 100, 0);
      }
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 1.5F;
   }

   @Override
   public boolean scaryOrbEffect(LivingEntity in, int mobs) {
      boolean flag = super.scaryOrbEffect(in, mobs);
      if (flag) {
         ParasiteEventEntity.orbApplyEffects(in, this, SRPConfigMobs.arachnidaadaptedOrbEffects, mobs);
      }
      return flag;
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
            ParasiteEventEntity.spawnNext(this, new EntityRanrac(this.level), true, false);
         }
      }
   }

   @Nullable
   @Override
   public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficultyIn, SpawnReason reason,
         @Nullable ILivingEntityData spawnDataIn, @Nullable CompoundNBT dataTag) {
      ILivingEntityData floo = super.finalizeSpawn(worldIn, difficultyIn, reason, spawnDataIn, dataTag);
      if (this.random.nextDouble() < SRPConfig.variantChance
            || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant || this.canChangeVariant) {
         switch (this.random.nextInt(3)) {
            case 0:
               this.setSkin(5);
               break;
            case 1:
               this.setSkin(6);
               break;
            case 2:
               this.setSkin(7);
               break;
         }
      }
      return floo;
   }

   @Override
   public void remove() {
      if (this.head != null) {
         this.head.remove();
      }
      super.remove();
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.ARANRAC_GROWL.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get()
            : SRPSounds.ARANRAC_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.ARANRAC_DEATH.get();
   }

   @Override
   protected void playStepSound(BlockPos pos, BlockState blockIn) {
      this.playSound(this.getStepSound(), this.getSoundVolume(), this.getVoicePitch());
   }

   protected SoundEvent getStepSound() {
      return SRPSounds.ARANRAC_STEP.get();
   }

   @Override
   public boolean getFinished(byte attID) {
      if (attID == 1) {
         return this.skillpulling;
      }
      return super.getFinished(attID);
   }

   @Override
   public void setFinished(byte attID, boolean in) {
      if (attID == 1) {
         this.skillpulling = in;
         return;
      }
      super.setFinished(attID, in);
   }

   @Override
   public void doSpecialSkill(byte id) {
      if (id == 1) {
         this.pullingE();
         return;
      }
      super.doSpecialSkill(id);
   }

   private void pullingE() {
      if (this.onGround && this.canPull) {
         if (this.hasTargetedEntity()) {
            this.skillpulling = true;
            this.border = 0;
         } else {
            this.setParasiteStatus(11);
            this.getNavigation().stop();
            if (this.border == 0) {
            }
            if (this.border <= 2) {
            }
            if (this.tickCount % 20 == 0) {
               ++this.border;
               if (this.getTarget() == null) {
                  this.skillpulling = true;
                  this.setParasiteStatus(0);
                  this.border = 0;
               } else if (!this.canSee(this.getTarget())) {
                  this.skillpulling = true;
                  this.setParasiteStatus(0);
                  this.border = 0;
               } else {
                  LivingEntity entitylivingbase = this.getTarget();
                  Vector3d vec3d = this.getViewVector(1.0F);
                  double d2 = entitylivingbase.getX() - (this.getX() + vec3d.x);
                  double d3 = entitylivingbase.getBoundingBox().maxY + (double) (entitylivingbase.getBbHeight() + 0.8F)
                        - (0.5D + this.getY() + (double) (this.getBbHeight() / 1.0F));
                  double d4 = entitylivingbase.getZ() - (this.getZ() + vec3d.z);
                  EntityProjectilePullball entitylargefireball = new EntityProjectilePullball(this.level, this, d2, d3,
                        d4, (byte) 2);
                  entitylargefireball.setPos(this.getX() + vec3d.x, this.getY() + (double) this.getEyeHeight() - 0.2D,
                        this.getZ() + vec3d.z);
                  this.level.addFreshEntity(entitylargefireball);
                  if (this.border > 6) {
                     this.skillpulling = true;
                     this.setParasiteStatus(0);
                     this.border = 0;
                     this.pulling = 60;
                  }
               }
            }
         }
      } else {
         this.skillpulling = true;
         this.setParasiteStatus(0);
         this.border = 0;
      }
   }

   public void resetPullSkill() {
      this.skillpulling = true;
      this.border = 0;
   }
}