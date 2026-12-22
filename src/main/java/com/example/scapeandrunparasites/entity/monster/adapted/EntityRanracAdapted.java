package com.example.scapeandrunparasites.entity.monster.adapted;

import com.example.scapeandrunparasites.entity.EntityBody;
import com.example.scapeandrunparasites.entity.EntityHitbox;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeRangeSwitch;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIBlockResidue;
import com.example.scapeandrunparasites.entity.ai.EntityAIEvade;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanPullMobs;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPAdapted;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityRanrac;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectilePullball;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.network.MsgQlipShake;
import com.example.scapeandrunparasites.network.SRPNetwork;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.PathNavigateClimberStatus;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import javax.annotation.Nonnull;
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
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;

public class EntityRanracAdapted extends EntityPAdapted implements EntityCanPullMobs {
   private static final DataParameter<Integer> TARGET_ENTITY = EntityDataManager.defineId(EntityRanracAdapted.class,
         DataSerializers.INT);
   private LivingEntity targetedEntity;
   private EntityHitbox abdomen;
   private EntityHitbox head;
   private int pulling;
   private boolean canPull;
   private static final DataParameter<Byte> CLIMBING = EntityDataManager.defineId(EntityRanracAdapted.class,
         DataSerializers.BYTE);
   private int border;
   private boolean skillpulling;

   public EntityRanracAdapted(EntityType<? extends EntityRanracAdapted> type, World worldIn) {
      super(type, worldIn);
      this.maxUpStep = 1.0F;
      this.abdomen = new EntityHitbox(this, -1.6F, 1.5F, 1.7F, 1.9F, 2.0F, 0.75F);
      this.head = new EntityHitbox(this, 1.6F, 1.3F, 1.5F, 0.9F, 0.9F, 1.25F);
      this.noCulling = true;
      this.canPull = true;
      this.hitboxes = new EntityHitbox[]{this.abdomen, this.head};
   }

   public EntityRanracAdapted(World worldIn) {
      this(SRPEntities.RANRAC_ADAPTED.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 58;
   }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.11));
      this.goalSelector.addGoal(2, new EntityAISkill(this, 20, 300, 5, true, 1));
      this.goalSelector.addGoal(6, new EntityAIAttackMeleeRangeSwitch(this, 5.0F, true));
      this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, (double)1.5F, 3, 20, 0));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.3, false, (double)8.0F));
      if (SRPConfig.parasiteGenResidue) {
         this.goalSelector.addGoal(9, new EntityAIBlockResidue(this, 2));
      }

      this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 3, 32));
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

   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide) {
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
               this.getTarget().addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 20, 5, false, false));
               this.getTarget().addEffect(new EffectInstance(Effects.DIG_SLOWDOWN, 20, 5, false, false));
               this.getLookControl().setLookAt(this.getTargetedEntity(), 30.0F, 30.0F);
               if (this.srpTicks == 5 || this.srpTicks == 15) {
                  this.lookAt(this.getTargetedEntity());
               }

               this.setParasiteStatus(3);
               if (this.srpTicks == 10 && this.getTarget() instanceof ServerPlayerEntity) {
                  SRPNetwork.CHANNEL.sendTo(new MsgQlipShake(250, 0, true, false, 4.0F), (ServerPlayerEntity)this.getTarget());
               }

               ++this.pulling;
               if (this.pulling > 400) {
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
         double str = 0.6;
         double deltaX = this.getX() - target.getX();
         double deltaY = this.getY() - target.getY();
         double deltaZ = this.getZ() - target.getZ();
         str = 0.2;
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

      if (!this.level.isClientSide) {
         this.setBesideClimbableBlock(this.horizontalCollision);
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
         this.pulling = 0;
         this.canPull = true;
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

   public void setPStatus(int in) {
      this.setParasiteStatus(in);
   }

   public void setPullingMobEffects(LivingEntity mob) {
      mob.addEffect(new EffectInstance(Effects.WEAKNESS, 100, 5, false, false));
   }

   public int getAcceleration() {
      return 4;
   }

   public boolean checkAttackTarget(LivingEntity check) {
      return this.getTarget() == check;
   }

   public void push(Entity entityIn) {
      if (this.getTargetedEntity() != entityIn) {
         super.push(entityIn);
      }
   }

   @Override
   public void onSyncedDataUpdated(DataParameter<?> key) {
      super.onSyncedDataUpdated(key);
      if (TARGET_ENTITY.equals(key)) {
         this.targetedEntity = null;
      }
   }

   public boolean func_70965_a(MultiPartEntityPart part, DamageSource source, float damage) {
      if (this.random.nextBoolean()) {
         SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), this, 80, 0);
      }

      return super.hurt(source, damage);
   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag && entityIn instanceof LivingEntity) {
         switch (this.getSkin()) {
            case 5:
               SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), (LivingEntity)entityIn, 100, 0);
               break;
            case 6:
               SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), (LivingEntity)entityIn, 100, 0);
         }
      }

      return flag;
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
      return SRPSounds.HEAVY_STEPS_MULTIPLE.get();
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
            if (this.border == 2) {
               float v = this.random.nextFloat() * 0.4F + 1.0F;
               this.playSound(SRPSounds.ATTACKRANRAC.get(), 4.0F, v);
               ++this.border;
            } else {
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
                     this.lookAt(this.getTarget());
                     LivingEntity entitylivingbase = this.getTarget();
                     Vector3d vec3d = this.getViewVector(1.0F);
                     double d2 = entitylivingbase.getX() - (this.getX() + vec3d.x);
                     double d3 = entitylivingbase.getBoundingBox().maxY + (double)(entitylivingbase.height + 0.8F) - ((double)0.5F + this.getY() + (double)(this.height / 1.0F));
                     double d4 = entitylivingbase.getZ() - (this.getZ() + vec3d.z);
                     EntityProjectilePullball entitylargefireball = new EntityProjectilePullball(this.level, this, d2, d3, d4);
                     entitylargefireball.getX() = this.getX() + vec3d.x;
                     entitylargefireball.getY() = this.getY() + (double)this.getStandingEyeHeight() - 0.2;
                     entitylargefireball.getZ() = this.getZ() + vec3d.z;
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