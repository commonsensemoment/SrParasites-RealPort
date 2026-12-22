package com.example.scapeandrunparasites.entity.monster.pure.preeminent;

import com.example.scapeandrunparasites.entity.EntityDamage;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackProjectile;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightAttack;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightLimits;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanColony;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanFly;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanShoot;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPreeminent;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileElviaBall;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileNade;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import java.util.EnumSet;
import javax.annotation.Nonnull;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.projectile.DamagingProjectileEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

public class EntityElvia extends EntityPPreeminent implements EntityCanShoot, EntityCanColony, EntityCanFly {
   protected static final DataParameter<Byte> VEX_FLAGS = EntityDataManager.defineId(EntityElvia.class, DataSerializers.BYTE);
   private int timer = 0;
   private boolean camu;
   private int count;

   public EntityElvia(EntityType<? extends EntityElvia> type, World worldIn) {
      super(type, worldIn);
      this.moveControl = new AIMoveControl(this);
      this.setNoGravity(true);
      this.goalSelector.removeGoal(this.aiWander);
      this.adaptationCap = 0.95F;
      this.noCulling = true;
   }

   public EntityElvia(World worldIn) {
      this(SRPEntities.ELVIA.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 85;
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(3, new EntityAIFlightAttack(this, SRPConfig.preeminentFollow, true, 3));
      this.goalSelector.addGoal(5, new EntityAIAttackProjectile(this, 20, 10, 4, true));
      this.goalSelector.addGoal(4, new AIChargeAttack());
      this.goalSelector.addGoal(6, new AIMoveRandom());
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
      this.goalSelector.addGoal(4, new EntityAIFlightLimits(this, 10, false));
      this.goalSelector.addGoal(4, new EntityAIFlightLimits(this, 30, true));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.ELVIA_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.ELVIA_ARMOR)
              .add(Attributes.KNOCKBACK_RESISTANCE, 2.0D)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.preeminentFollow);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide) {
         if (this.onGround) {
            this.moveControl.setWantedPosition(this.getX(), this.getY() + 5.0D, this.getZ(), 0.5D);
         }

         if (this.srpTicks == 10) {
            if (this.getTarget() != null) {
               for (LivingEntity entitylivingbase : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(3.0D, 3.0D, 3.0D))) {
                  if (entitylivingbase != this && !(entitylivingbase instanceof EntityParasiteBase)) {
                     float f = (float) MathHelper.atan2(entitylivingbase.getZ() - this.getZ(), entitylivingbase.getX() - this.getX());
                     EntityDamage damage = new EntityDamage(this.level, entitylivingbase.getX(), entitylivingbase.getY(), entitylivingbase.getZ(), f, this, 1.0F, false, 2.5F);
                     this.level.addFreshEntity(damage);
                  }
               }
            }

            if ((this.level.getBlockState(this.blockPosition().below(1)).getBlock() != Blocks.AIR || this.level.getBlockState(this.blockPosition().below(2)).getBlock() != Blocks.AIR) && this.getTarget() != null) {
               Vector3d motion = this.getDeltaMovement();
               this.setDeltaMovement(motion.x, 0.5D, motion.z);
            }

            float currentH = this.getHealth() / this.getMaxHealth();
            if (this.getSSS()) {
               this.addEffect(new EffectInstance(Effects.INVISIBILITY, 25, 1, false, false));
               if ((double) currentH < SRPConfigMobs.elvianeededhealth) {
                  this.setSSS(false);
               }
            } else if ((double) currentH >= SRPConfigMobs.elvianeededhealth) {
               ++this.timer;
               if (this.timer > 2) {
                  this.setSSS(true);
                  this.particleStatus((byte) 6);
                  this.timer = 0;
               }
            }
         }
      }
   }

   public boolean getSSS() {
      return this.camu;
   }

   public void setSSS(boolean in) {
      this.camu = in;
   }

   @Override
   protected boolean summonFlam(LivingEntity in) {
      boolean flag = super.summonFlam(in);
      return flag;
   }

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      this.setSSS(false);
      this.timer = 0;
      return super.hurt(source, amount);
   }

   @Override
   public void tick() {
      super.tick();
      this.setNoGravity(true);
   }

   @Override
   protected void customServerAiStep() {
      super.customServerAiStep();
   }

   @Override
   public void startSeenByPlayer(ServerPlayerEntity player) {
   }

   @Override
   public int getMaxSpawnClusterSize() {
      return 3;
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 2.1F;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.ELVIA_GROWL.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.ELVIA_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.ELVIA_DEATH.get();
   }

   @Override
   public boolean scaryOrbEffect(LivingEntity in, int mobs) {
      boolean flag = super.scaryOrbEffect(in, mobs);
      if (flag) {
         ParasiteEventEntity.orbApplyEffects(in, this, SRPConfigMobs.elviaOrbEffects, mobs);
      }

      return flag;
   }

   @Override
   protected float getSoundVolume() {
      return 5.0F;
   }

   @Override
   public void addAdditionalSaveData(CompoundNBT compound) {
      super.addAdditionalSaveData(compound);
   }

   @Override
   public void readAdditionalSaveData(CompoundNBT compound) {
      super.readAdditionalSaveData(compound);
   }

   @Override
   public boolean causeFallDamage(float distance, float damageMultiplier) {
      return false;
   }

   @Override
   public boolean onClimbable() {
      return false;
   }

   public boolean onlySpawnInside() {
      return false;
   }

   @Override
   public void move(MoverType type, Vector3d pos) {
      super.move(type, pos);
      this.checkInsideBlocks();
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(VEX_FLAGS, (byte) 0);
   }

   private boolean getVexFlag(int mask) {
      int i = this.entityData.get(VEX_FLAGS);
      return (i & mask) != 0;
   }

   private void setVexFlag(int mask, boolean value) {
      int i = this.entityData.get(VEX_FLAGS);
      if (value) {
         i |= mask;
      } else {
         i &= ~mask;
      }

      this.entityData.set(VEX_FLAGS, (byte) (i & 255));
   }

   public boolean isCharging() {
      return this.getVexFlag(1);
   }

   public void setCharging(boolean charging) {
      this.setVexFlag(1, charging);
   }

   @Override
   public DamagingProjectileEntity getProj(double accelX, double accelY, double accelZ) {
      this.setSSS(false);
      this.timer = 0;
      if (this.count >= 1) {
         this.count = 0;
         return new EntityProjectileNade(this.level, this, accelX, accelY, accelZ, 4, 60);
      } else {
         return new EntityProjectileElviaBall(this.level, this, accelX, accelY, accelZ);
      }
   }

   @Override
   public void playProjSound() {
      ++this.count;
      this.setSSS(false);
      this.timer = 0;
   }

   class AIMoveControl extends MovementController {
      public AIMoveControl(EntityElvia vex) {
         super(vex);
      }

      @Override
      public void tick() {
         if (this.operation == MovementController.Action.MOVE_TO) {
            Vector3d vector3d = new Vector3d(this.wantedX - EntityElvia.this.getX(), this.wantedY - EntityElvia.this.getY(), this.wantedZ - EntityElvia.this.getZ());
            double d0 = vector3d.length();
            if (d0 < EntityElvia.this.getBoundingBox().getSize()) {
               this.operation = MovementController.Action.WAIT;
               EntityElvia.this.setDeltaMovement(EntityElvia.this.getDeltaMovement().scale(0.5D));
            } else {
               EntityElvia.this.setDeltaMovement(EntityElvia.this.getDeltaMovement().add(vector3d.scale(this.speedModifier * 0.05D / d0)));
               if (EntityElvia.this.getTarget() == null) {
                  Vector3d vector3d1 = EntityElvia.this.getDeltaMovement();
                  EntityElvia.this.yRot = -((float) MathHelper.atan2(vector3d1.x, vector3d1.z)) * (180F / (float) Math.PI);
                  EntityElvia.this.yBodyRot = EntityElvia.this.yRot;
               } else {
                  double d2 = EntityElvia.this.getTarget().getX() - EntityElvia.this.getX();
                  double d1 = EntityElvia.this.getTarget().getZ() - EntityElvia.this.getZ();
                  EntityElvia.this.yRot = -((float) MathHelper.atan2(d2, d1)) * (180F / (float) Math.PI);
                  EntityElvia.this.yBodyRot = EntityElvia.this.yRot;
               }
            }
         }
      }
   }
   class AIMoveRandom extends Goal {
      public AIMoveRandom() {
         this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      }
      @Override
      public boolean canUse() {
         return !EntityElvia.this.getMoveControl().hasWanted() && EntityElvia.this.random.nextInt(7) == 0;
      }
      @Override
      public boolean canContinueToUse() {
         return false;
      }
      @Override
      public void tick() {
         BlockPos blockpos = EntityElvia.this.blockPosition();
         byte flag = 1;
         double speed = 0.6D;
         if (EntityElvia.this.getTarget() != null) {
            if (EntityElvia.this.distanceToSqr(EntityElvia.this.getTarget()) > 100.0D) {
               blockpos = EntityElvia.this.getTarget().blockPosition();
               flag = 2;
               speed += 0.1D;
            } else if (36.0D > EntityElvia.this.distanceToSqr(EntityElvia.this.getTarget())) {
               blockpos = EntityElvia.this.getTarget().blockPosition();
               flag = 3;
               speed += 0.15D;
            }
         }
         for (int i = 0; 3 > i; ++i) {
            BlockPos blockpos1 = blockpos.offset(EntityElvia.this.random.nextInt(15) - 7, EntityElvia.this.random.nextInt(11) - 5, EntityElvia.this.random.nextInt(15) - 7);
            if (flag == 2) {
               blockpos1 = blockpos.offset(EntityElvia.this.random.nextInt(6) - 2, EntityElvia.this.random.nextInt(7) - 2, EntityElvia.this.random.nextInt(6) - 2);
            } else if (flag == 3) {
               blockpos1 = blockpos.offset(EntityElvia.this.random.nextInt(4) + 3, EntityElvia.this.random.nextInt(5) + 4, EntityElvia.this.random.nextInt(4) + 3);
            }
            if (EntityElvia.this.level.isEmptyBlock(blockpos1)) {
               EntityElvia.this.moveControl.setWantedPosition((double) blockpos1.getX() + 0.5D, (double) blockpos1.getY() + 1.0D, (double) blockpos1.getZ() + 0.5D, speed);
               if (EntityElvia.this.getTarget() == null) {
                  EntityElvia.this.getLookControl().setLookAt((double) blockpos1.getX() + 0.5D, (double) blockpos1.getY() + 1.0D, (double) blockpos1.getZ() + 0.5D, 180.0F, 20.0F);
               }
               break;
            }
         }
      }
   }
   class AIChargeAttack extends Goal {
      public AIChargeAttack() {
         this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      }
      @Override
      public boolean canUse() {
         if (EntityElvia.this.getTarget() != null && EntityElvia.this.random.nextInt(5) == 0) {
            return EntityElvia.this.distanceToSqr(EntityElvia.this.getTarget()) > 4.0D;
         } else {
            return false;
         }
      }
      @Override
      public boolean canContinueToUse() {
         return EntityElvia.this.getMoveControl().hasWanted() && EntityElvia.this.isCharging() && EntityElvia.this.getTarget() != null && EntityElvia.this.getTarget().isAlive();
      }
      @Override
      public void start() {
         LivingEntity entitylivingbase = EntityElvia.this.getTarget();
         if (entitylivingbase != null) {
            Vector3d vec3d = entitylivingbase.getEyePosition(1.0F);
            EntityElvia.this.moveControl.setWantedPosition(vec3d.x, entitylivingbase.getY() + 20.0D, vec3d.z, 0.7D);
         }
         EntityElvia.this.setCharging(true);
      }
      @Override
      public void stop() {
         EntityElvia.this.setCharging(false);
      }
      @Override
      public void tick() {
         LivingEntity entitylivingbase = EntityElvia.this.getTarget();
         if (entitylivingbase != null && entitylivingbase.isAlive()) {
            if (EntityElvia.this.getBoundingBox().intersects(entitylivingbase.getBoundingBox())) {
               EntityElvia.this.doHurtTarget(entitylivingbase);
               EntityElvia.this.setCharging(false);
            } else {
               double d0 = EntityElvia.this.distanceToSqr(entitylivingbase);
               if (9.0D > d0) {
                  if (EntityElvia.this.canSee(entitylivingbase)) {
                     Vector3d vec3d = entitylivingbase.getEyePosition(1.0F);
                     EntityElvia.this.moveControl.setWantedPosition(vec3d.x, vec3d.y + 20.0D, vec3d.z, 0.7D);
                  } else {
                     Vector3d vec3d = entitylivingbase.getEyePosition(1.0F);
                     EntityElvia.this.moveControl.setWantedPosition(vec3d.x, vec3d.y, vec3d.z, 1.1D);
                  }
               } else {
                  Vector3d vec3d = entitylivingbase.getEyePosition(1.0F);
                  EntityElvia.this.moveControl.setWantedPosition(vec3d.x, entitylivingbase.getY() + 20.0D, vec3d.z, 1.1D);
               }
            }
         }
      }
   }
   class AIBomb extends Goal {
      private final MobEntity parent;
      private int ccc;
      public AIBomb(MobEntity parentIn) {
         this.parent = parentIn;
         this.ccc = 0;
      }
      @Override
      public boolean canUse() {
         ++this.ccc;
         if (this.ccc >= 100) {
            this.ccc = 0;
            if (this.parent.getTarget() != null) {
               LivingEntity target = this.parent.getTarget();
               if (256.0D > target.distanceToSqr(this.parent.getX(), target.getY(), this.parent.getZ())) {
                  return true;
               }
            }
         }
         return false;
      }
      @Override
      public void tick() {
      }
   }
}