package com.example.scapeandrunparasites.entity.monster.pure;

import com.example.scapeandrunparasites.entity.ai.EntityAIFlightAttack;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightLimits;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanFly;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPure;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.projectile.EntityBomb;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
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

public class EntityOmboo extends EntityPPure implements EntityCanFly {
   protected static final DataParameter<Byte> VEX_FLAGS = EntityDataManager.defineId(EntityOmboo.class,
         DataSerializers.BYTE);

   public EntityOmboo(EntityType<? extends EntityOmboo> type, World worldIn) {
      super(type, worldIn);
      this.moveControl = new AIMoveControl(this);
      this.setNoGravity(true);
      this.goalSelector.removeGoal(this.folow);
      this.borderOrb = -1;
      if (SRPConfigMobs.ombooMaxY != 256) {
         this.goalSelector.addGoal(3, new EntityAIFlightLimits(this, SRPConfigMobs.ombooMaxY, true));
      }

      this.adaptationCap = 0.95F;
   }

   public EntityOmboo(World worldIn) {
      this(SRPEntities.OMBOO.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 47;
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(3, new EntityAIFlightAttack(this, SRPConfig.pureFollow));
      this.goalSelector.addGoal(4, new AIChargeAttack());
      this.goalSelector.addGoal(6, new AIMoveRandom());
      this.goalSelector.addGoal(5, new AIBomb(this));
      this.goalSelector.addGoal(4, new EntityAIFlightLimits(this, 7, false));
      this.goalSelector.addGoal(4, new EntityAIFlightLimits(this, 20, true));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
            .add(Attributes.MAX_HEALTH, SRPAttributes.OMBOO_HEALTH)
            .add(Attributes.ARMOR, SRPAttributes.OMBOO_ARMOR)
            .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.OMBOO_KD_RESISTANCE)
            .add(Attributes.FOLLOW_RANGE, SRPConfig.pureFollow);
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
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 2.4F;
   }

   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.OMBOO_GROWL.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.OMBOO_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.OMBOO_DEATH.get();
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

   class AIMoveControl extends MovementController {
      public AIMoveControl(EntityOmboo vex) {
         super(vex);
      }

      @Override
      public void tick() {
         if (this.operation == MovementController.Action.MOVE_TO) {
            Vector3d vector3d = new Vector3d(this.wantedX - EntityOmboo.this.getX(),
                  this.wantedY - EntityOmboo.this.getY(), this.wantedZ - EntityOmboo.this.getZ());
            double d0 = vector3d.length();
            if (d0 < EntityOmboo.this.getBoundingBox().getSize()) {
               this.operation = MovementController.Action.WAIT;
               EntityOmboo.this.setDeltaMovement(EntityOmboo.this.getDeltaMovement().scale(0.5D));
            } else {
               EntityOmboo.this.setDeltaMovement(
                     EntityOmboo.this.getDeltaMovement().add(vector3d.scale(this.speedModifier * 0.05D / d0)));
               if (EntityOmboo.this.getTarget() == null) {
                  Vector3d vector3d1 = EntityOmboo.this.getDeltaMovement();
                  EntityOmboo.this.yRot = -((float) MathHelper.atan2(vector3d1.x, vector3d1.z))
                        * (180F / (float) Math.PI);
                  EntityOmboo.this.yBodyRot = EntityOmboo.this.yRot;
               } else {
                  double d2 = EntityOmboo.this.getTarget().getX() - EntityOmboo.this.getX();
                  double d1 = EntityOmboo.this.getTarget().getZ() - EntityOmboo.this.getZ();
                  EntityOmboo.this.yRot = -((float) MathHelper.atan2(d2, d1)) * (180F / (float) Math.PI);
                  EntityOmboo.this.yBodyRot = EntityOmboo.this.yRot;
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
         return !EntityOmboo.this.getMoveControl().hasWanted() && EntityOmboo.this.random.nextInt(7) == 0;
      }

      @Override
      public boolean canContinueToUse() {
         return false;
      }

      @Override
      public void tick() {
         BlockPos blockpos = EntityOmboo.this.blockPosition();
         byte flag = 1;
         double speed = 0.2D;
         if (EntityOmboo.this.getTarget() != null) {
            if (EntityOmboo.this.distanceToSqr(EntityOmboo.this.getTarget()) > 100.0D) {
               blockpos = EntityOmboo.this.getTarget().blockPosition();
               flag = 2;
               speed += 0.1D;
            } else if (EntityOmboo.this.distanceToSqr(EntityOmboo.this.getTarget()) < 36.0D) {
               blockpos = EntityOmboo.this.getTarget().blockPosition();
               flag = 3;
               speed += 0.1D;
            }
         }

         for (int i = 0; i < 3; ++i) {
            BlockPos blockpos1 = blockpos.offset(EntityOmboo.this.random.nextInt(15) - 7,
                  EntityOmboo.this.random.nextInt(11) - 5, EntityOmboo.this.random.nextInt(15) - 7);
            if (flag == 2) {
               blockpos1 = blockpos.offset(EntityOmboo.this.random.nextInt(6) - 2,
                     EntityOmboo.this.random.nextInt(7) - 2, EntityOmboo.this.random.nextInt(6) - 2);
            } else if (flag == 3) {
               blockpos1 = blockpos.offset(EntityOmboo.this.random.nextInt(4) + 3,
                     EntityOmboo.this.random.nextInt(5) + 4, EntityOmboo.this.random.nextInt(4) + 3);
            }

            if (EntityOmboo.this.level.isEmptyBlock(blockpos1)) {
               EntityOmboo.this.moveControl.setWantedPosition((double) blockpos1.getX() + 0.5D,
                     (double) blockpos1.getY() + 1.0D, (double) blockpos1.getZ() + 0.5D, speed);
               if (EntityOmboo.this.getTarget() == null) {
                  EntityOmboo.this.getLookControl().setLookAt((double) blockpos1.getX() + 0.5D,
                        (double) blockpos1.getY() + 1.0D, (double) blockpos1.getZ() + 0.5D, 180.0F, 20.0F);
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
         if (EntityOmboo.this.getTarget() != null && EntityOmboo.this.random.nextInt(7) == 0) {
            return EntityOmboo.this.distanceToSqr(EntityOmboo.this.getTarget()) > 3.0D;
         } else {
            return false;
         }
      }

      @Override
      public boolean canContinueToUse() {
         return EntityOmboo.this.getMoveControl().hasWanted() && EntityOmboo.this.isCharging()
               && EntityOmboo.this.getTarget() != null && EntityOmboo.this.getTarget().isAlive();
      }

      @Override
      public void start() {
         LivingEntity entitylivingbase = EntityOmboo.this.getTarget();
         if (entitylivingbase != null) {
            Vector3d vec3d = entitylivingbase.getEyePosition(1.0F);
            EntityOmboo.this.moveControl.setWantedPosition(vec3d.x, vec3d.y + 10.0D, vec3d.z, 1.0D);
         }
         EntityOmboo.this.setCharging(true);
      }

      @Override
      public void stop() {
         EntityOmboo.this.setCharging(false);
      }

      @Override
      public void tick() {
         LivingEntity entitylivingbase = EntityOmboo.this.getTarget();
         if (entitylivingbase != null && entitylivingbase.isAlive()) {
            if (EntityOmboo.this.getBoundingBox().intersects(entitylivingbase.getBoundingBox())) {
               EntityOmboo.this.doHurtTarget(entitylivingbase);
               EntityOmboo.this.setCharging(false);
            } else {
               double d0 = EntityOmboo.this.distanceToSqr(entitylivingbase);
               if (d0 < 9.0D) {
                  Vector3d vec3d = entitylivingbase.getEyePosition(1.0F);
                  EntityOmboo.this.moveControl.setWantedPosition(vec3d.x, vec3d.y + 10.0D, vec3d.z, 1.0D);
               }
            }
         }
      }
   }

   class AIBomb extends Goal {
      private final EntityParasiteBase parent;
      private int ccc;

      public AIBomb(EntityParasiteBase parentIn) {
         this.parent = parentIn;
         this.ccc = 0;
      }

      @Override
      public boolean canUse() {
         ++this.ccc;
         if (this.ccc >= 15) {
            this.ccc = 0;
            if (this.parent.getTarget() != null) {
               LivingEntity target = this.parent.getTarget();
               if (!target.isOnGround()) {
                  this.ccc = 7;
                  return false;
               }
               if (target.distanceToSqr(this.parent.getX(), target.getY(), this.parent.getZ()) < 25.0D) {
                  return true;
               }
            }
         }
         return false;
      }

      @Override
      public void tick() {
         EntityBomb out = new EntityBomb(this.parent.level, this.parent, SRPConfigMobs.ombooGriefing);
         out.copyPosition(this.parent);
         out.setFuse(80);
         out.setStren(1.0F);
         out.setDamage((float) SRPAttributes.OMBOO_BOMBDAMAGE, 4);
         this.parent.level.addFreshEntity(out);
         out.updateSTR();
      }
   }
}