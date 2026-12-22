package com.example.scapeandrunparasites.entity.monster.adapted;

import com.example.scapeandrunparasites.entity.EntityHitbox;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeNotGround;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackProjectile;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightAttack;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightLimits;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanFly;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanShoot;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPAdapted;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityEmana;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileNade;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileSpineball;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.projectile.DamagingProjectileEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;

public class EntityEmanaAdapted extends EntityPAdapted implements EntityCutomAttack, EntityCanShoot, EntityCanFly {
   protected static final DataParameter<Byte> VEX_FLAGS = EntityDataManager.defineId(EntityEmanaAdapted.class,
         DataSerializers.BYTE);
   private int count;

   public EntityEmanaAdapted(EntityType<? extends EntityEmanaAdapted> type, World worldIn) {
      super(type, worldIn);
      this.moveControl = new AIMoveControl(this);
      this.setNoGravity(true);
      this.goalSelector.removeGoal(this.folow);
      this.borderOrb = -1;
      if (SRPConfigMobs.emanaMaxY != 256) {
         this.goalSelector.addGoal(3, new EntityAIFlightLimits(this, SRPConfigMobs.emanaMaxY, true));
      }

      this.adaptationCap = 0.95F;
      this.tendril_1 = new EntityHitbox(this, 0.2F, 1.1F, 0.1F, 0.9F, 2.6F, 1.25F);
      this.tendril_2 = new EntityHitbox(this, 3.0F, 1.1F, 0.1F, 0.9F, 2.6F, 1.25F);
      this.hitboxes = new EntityHitbox[]{this.tendril_1, this.tendril_2};
   }

   public EntityEmanaAdapted(World worldIn) {
      this(SRPEntities.EMANA_ADAPTED.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 55;
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(3, new EntityAIFlightAttack(this, SRPConfig.adaptedFollow));
      this.goalSelector.addGoal(4, new AIChargeAttack());
      this.goalSelector.addGoal(6, new AIMoveRandom());
      this.goalSelector.addGoal(1, new EntityAIAttackProjectile(this, 60, 20, 2, true));
      this.goalSelector.addGoal(2, new EntityAIAttackMeleeNotGround(this, 2.5D, 16.0D, 0.04, true));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
            .add(Attributes.MAX_HEALTH, SRPAttributes.EMANA_HEALTH + SRPAttributes.EMANA_A_HEALTH)
            .add(Attributes.ARMOR, SRPAttributes.EMANA_ARMOR + SRPAttributes.EMANA_A_ARMOR)
            .add(Attributes.KNOCKBACK_RESISTANCE,
                  SRPAttributes.EMANA_KD_RESISTANCE + SRPAttributes.EMANA_A_KD_RESISTANCE)
            .add(Attributes.FOLLOW_RANGE, SRPConfig.adaptedFollow)
            .add(Attributes.ATTACK_DAMAGE, SRPAttributes.EMANA_A_MELLE);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide && this.srpTicks == 10) {
         if (this.onGround) {
            this.moveControl.setWantedPosition(this.getX(), this.getY() + 5.0D, this.getZ(), 0.5D);
         }

         if ((this.level.getBlockState(this.blockPosition().below(1)).getBlock() != Blocks.AIR
               || this.level.getBlockState(this.blockPosition().below(2)).getBlock() != Blocks.AIR)
               && this.getTarget() != null) {
            Vector3d motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x, 0.5D, motion.z);
            return;
         }
      }
   }

   @Override
   public void tick() {
      super.tick();
      this.setNoGravity(true);
   }

   @Override
   public boolean causeFallDamage(float distance, float damageMultiplier) {
      return false;
   }

   @Override
   public boolean attackEntityAsMobAOE(Entity entityIn) {
      return this.doHurtTarget(entityIn);
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 2.1F;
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
            ParasiteEventEntity.spawnNext(this, new EntityEmana(this.level), true, false);
         }
      }
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SRPSounds.AEMANA_GROWL.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get()
            : SRPSounds.AEMANA_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.AEMANA_DEATH.get();
   }

   @Nullable
   @Override
   public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficultyIn, SpawnReason reason,
         @Nullable ILivingEntityData spawnDataIn, @Nullable CompoundNBT dataTag) {
      ILivingEntityData floo = super.finalizeSpawn(worldIn, difficultyIn, reason, spawnDataIn, dataTag);
      if (this.random.nextDouble() < SRPConfig.variantChance
            || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant || this.canChangeVariant) {
         switch (this.random.nextInt(1)) {
            case 0:
               this.setSkin(7);
               break;
         }
      }

      return floo;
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

   public DamagingProjectileEntity getProj(double accelX, double accelY, double accelZ) {
      float pit = 1.0F;
      if (this.count == 3) {
         pit = 1.5F;
      }

      this.playSound(SRPSounds.EMANA_SHOOTING.get(), 2.0F, pit);
      if (this.count >= 3) {
         this.count = 0;
         return new EntityProjectileNade(this.level, this, accelX, accelY, accelZ, 4, 100);
      } else {
         EntityProjectileSpineball ball = new EntityProjectileSpineball(this.level, this, accelX, accelY, accelZ, SRPAttributes.EMANA_A_RANGED_DAMAGE);
         ball.setDurationAmplifier(SRPConfigMobs.emanaPoisonDuration * 2, SRPConfigMobs.emanaPoisonAmplifier + 1);
         ball.setGearDamage(SRPConfigMobs.emanaadaptedgeard);
         return ball;
      }
   }

   public void playProjSound() {
      ++this.count;
      if (this.count == 3) {
         this.level.broadcastEntityEvent(this, (byte)100);
         float v = this.random.nextFloat() * 0.4F + 1.0F;
         this.playSound(SRPSounds.ATTACKEMANA.get(), 4.0F, v);
      } else {
         this.playSound(SRPSounds.AEMANA_SHOOTINGPOST.get(), 2.0F, 1.0F);
      }
   }

   class AIMoveControl extends MovementController {
      public AIMoveControl(EntityEmanaAdapted vex) {
         super(vex);
      }

      @Override
      public void tick() {
         if (this.operation == MovementController.Action.MOVE_TO) {
            Vector3d vector3d = new Vector3d(this.wantedX - EntityEmanaAdapted.this.getX(),
                  this.wantedY - EntityEmanaAdapted.this.getY(), this.wantedZ - EntityEmanaAdapted.this.getZ());
            double d0 = vector3d.length();
            if (d0 < EntityEmanaAdapted.this.getBoundingBox().getSize()) {
               this.operation = MovementController.Action.WAIT;
               EntityEmanaAdapted.this.setDeltaMovement(EntityEmanaAdapted.this.getDeltaMovement().scale(0.5D));
            } else {
               EntityEmanaAdapted.this.setDeltaMovement(
                     EntityEmanaAdapted.this.getDeltaMovement().add(vector3d.scale(this.speedModifier * 0.05D / d0)));
               if (EntityEmanaAdapted.this.getTarget() == null) {
                  Vector3d vector3d1 = EntityEmanaAdapted.this.getDeltaMovement();
                  EntityEmanaAdapted.this.yRot = -((float) MathHelper.atan2(vector3d1.x, vector3d1.z))
                        * (180F / (float) Math.PI);
                  EntityEmanaAdapted.this.yBodyRot = EntityEmanaAdapted.this.yRot;
               } else {
                  double d2 = EntityEmanaAdapted.this.getTarget().getX() - EntityEmanaAdapted.this.getX();
                  double d1 = EntityEmanaAdapted.this.getTarget().getZ() - EntityEmanaAdapted.this.getZ();
                  EntityEmanaAdapted.this.yRot = -((float) MathHelper.atan2(d2, d1)) * (180F / (float) Math.PI);
                  EntityEmanaAdapted.this.yBodyRot = EntityEmanaAdapted.this.yRot;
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
         return !EntityEmanaAdapted.this.getMoveControl().hasWanted() && EntityEmanaAdapted.this.random.nextInt(7) == 0;
      }

      @Override
      public boolean canContinueToUse() {
         return false;
      }

      @Override
      public void tick() {
         BlockPos blockpos = EntityEmanaAdapted.this.blockPosition();
         for (int i = 0; i < 3; ++i) {
            BlockPos blockpos1 = blockpos.offset(EntityEmanaAdapted.this.random.nextInt(15) - 7,
                  EntityEmanaAdapted.this.random.nextInt(11) - 5, EntityEmanaAdapted.this.random.nextInt(15) - 7);
            if (EntityEmanaAdapted.this.level.isEmptyBlock(blockpos1)) {
               EntityEmanaAdapted.this.moveControl.setWantedPosition((double) blockpos1.getX() + 0.5D,
                     (double) blockpos1.getY() + 0.5D, (double) blockpos1.getZ() + 0.5D, 0.25D);
               if (EntityEmanaAdapted.this.getTarget() == null) {
                  EntityEmanaAdapted.this.getLookControl().setLookAt((double) blockpos1.getX() + 0.5D,
                        (double) blockpos1.getY() + 0.5D, (double) blockpos1.getZ() + 0.5D, 180.0F, 20.0F);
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
         if (EntityEmanaAdapted.this.getTarget() != null && !EntityEmanaAdapted.this.getMoveControl().hasWanted()
               && EntityEmanaAdapted.this.random.nextInt(7) == 0) {
            return EntityEmanaAdapted.this.distanceToSqr(EntityEmanaAdapted.this.getTarget()) > 4.0D;
         } else {
            return false;
         }
      }

      @Override
      public boolean canContinueToUse() {
         return EntityEmanaAdapted.this.getMoveControl().hasWanted() && EntityEmanaAdapted.this.isCharging()
               && EntityEmanaAdapted.this.getTarget() != null && EntityEmanaAdapted.this.getTarget().isAlive();
      }

      @Override
      public void start() {
         LivingEntity entitylivingbase = EntityEmanaAdapted.this.getTarget();
         if (entitylivingbase != null) {
            Vector3d vec3d = entitylivingbase.getEyePosition(1.0F);
            EntityEmanaAdapted.this.moveControl.setWantedPosition(vec3d.x, vec3d.y, vec3d.z, 1.5D);
         }
         EntityEmanaAdapted.this.setCharging(true);
      }

      @Override
      public void stop() {
         EntityEmanaAdapted.this.setCharging(false);
      }

      @Override
      public void tick() {
         LivingEntity entitylivingbase = EntityEmanaAdapted.this.getTarget();
         if (entitylivingbase != null && entitylivingbase.isAlive()) {
            if (EntityEmanaAdapted.this.getBoundingBox().intersects(entitylivingbase.getBoundingBox())) {
               EntityEmanaAdapted.this.doHurtTarget(entitylivingbase);
               EntityEmanaAdapted.this.setCharging(false);
            } else {
               double d0 = EntityEmanaAdapted.this.distanceToSqr(entitylivingbase);
               if (d0 < 9.0D) {
                  Vector3d vec3d = entitylivingbase.getEyePosition(1.0F);
                  EntityEmanaAdapted.this.moveControl.setWantedPosition(vec3d.x, vec3d.y, vec3d.z, 1.5D);
               }
            }
         }
      }
   }
   private final EntityHitbox tendril_1;
   private final EntityHitbox tendril_2;
}