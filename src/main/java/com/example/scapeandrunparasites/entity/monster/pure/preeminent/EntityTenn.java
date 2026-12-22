package com.example.scapeandrunparasites.entity.monster.pure.preeminent;

import com.example.scapeandrunparasites.entity.ai.EntityAIFlightAttack;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightLimits;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanFly;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPreeminent;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPure;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityKol;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.SRPWorldData;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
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
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;

public class EntityTenn extends EntityPPreeminent implements EntityCanFly {
   protected static final DataParameter<Byte> VEX_FLAGS = EntityDataManager.defineId(EntityTenn.class,
         DataSerializers.BYTE);

   public EntityTenn(EntityType<? extends EntityTenn> type, World worldIn) {
      super(type, worldIn);
      this.moveControl = new AIMoveControl(this);
      this.setNoGravity(true);
      this.goalSelector.removeGoal(this.folow);
      this.noCulling = true;
      this.borderOrb = -1;
      this.totalP = SRPConfigMobs.alafhaTotalActiveMobs;
      this.mobID = new int[this.totalP + SRPConfigMobs.alafhaLimit];
      this.mobPT = new int[this.totalP + SRPConfigMobs.alafhaLimit];

      for (int i = 0; i < this.mobID.length; ++i) {
         this.mobID[i] = -777;
      }

      if (SRPConfigMobs.alafhaMaxY != 256) {
         this.goalSelector.addGoal(3, new EntityAIFlightLimits(this, SRPConfigMobs.alafhaMaxY, true));
      }

      this.adaptationCap = 0.95F;
   }

   public EntityTenn(World worldIn) {
      this(SRPEntities.TENN.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 90;
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(3, new EntityAIFlightAttack(this, 64.0D));
      this.goalSelector.addGoal(6, new AIMoveRandom());
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
            .add(Attributes.MAX_HEALTH, SRPAttributes.ALAFHA_HEALTH)
            .add(Attributes.ARMOR, SRPAttributes.ALAFHA_ARMOR)
            .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.ALAFHA_KD_RESISTANCE)
            .add(Attributes.FOLLOW_RANGE, SRPConfig.pureFollow)
            .add(Attributes.ATTACK_DAMAGE, SRPAttributes.ALAFHA_MELLE);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide) {
         if (this.onGround) {
            this.moveControl.setWantedPosition(this.getX(), this.getY() + 5.0D, this.getZ(), 0.5D);
         }

         if (this.srpTicks == 10 && this.random.nextInt(10) == 0) {
            if (!SRPConfigWorld.coloniesActivated) {
               return;
            }

            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D,
                  this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(16.0D);
            List<EntityKol> moblist = this.level.getEntitiesOfClass(EntityKol.class, axisalignedbb);
            if (moblist.size() > 3) {
               return;
            }

            SRPWorldData data = SRPWorldData.get(this.level);
            BlockPos origin = data.nearestColonyPosition(this.blockPosition(), false);
            if (origin != null) {
               EntityKol aaa = new EntityKol(this.level);
               aaa.copyPosition(this);
               aaa.setTask(origin, data.getColonyDistanceSpreadByPosition(origin, false));
               this.level.addFreshEntity(aaa);
            }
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
      return 1.6F;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SRPSounds.ALAFHA_GROWL.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get()
            : SRPSounds.ALAFHA_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.ALAFHA_DEATH.get();
   }

   @Override
   protected float getSoundVolume() {
      return 2.0F;
   }

   @Override
   public boolean checkSpawnRules(IWorld worldIn, SpawnReason spawnReasonIn) {
      BlockPos below = this.blockPosition().below();
      BlockState iblockstate = this.level.getBlockState(below);
      return iblockstate.isValidSpawn(worldIn, below, this.getType())
            && this.level.getDifficulty() != Difficulty.PEACEFUL && this.isValidLightLevelTwo()
            && SRPConfig.spawnDays <= (int) this.level.getDayTime();
   }

   @Nullable
   @Override
   public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficultyIn, SpawnReason reason,
         @Nullable ILivingEntityData spawnDataIn, @Nullable CompoundNBT dataTag) {
      return super.finalizeSpawn(worldIn, difficultyIn, reason, spawnDataIn, dataTag);
   }

   public boolean onlySpawnInside() {
      return true;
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

   class AIMoveControl extends MovementController {
      public AIMoveControl(EntityTenn vex) {
         super(vex);
      }

      @Override
      public void tick() {
         if (this.operation == MovementController.Action.MOVE_TO) {
            Vector3d vector3d = new Vector3d(this.wantedX - EntityTenn.this.getX(),
                  this.wantedY - EntityTenn.this.getY(), this.wantedZ - EntityTenn.this.getZ());
            double d0 = vector3d.length();
            if (d0 < EntityTenn.this.getBoundingBox().getSize()) {
               this.operation = MovementController.Action.WAIT;
               EntityTenn.this.setDeltaMovement(EntityTenn.this.getDeltaMovement().scale(0.5D));
            } else {
               EntityTenn.this.setDeltaMovement(
                     EntityTenn.this.getDeltaMovement().add(vector3d.scale(this.speedModifier * 0.05D / d0)));
               if (EntityTenn.this.getTarget() == null) {
                  Vector3d vector3d1 = EntityTenn.this.getDeltaMovement();
                  EntityTenn.this.yRot = -((float) MathHelper.atan2(vector3d1.x, vector3d1.z))
                        * (180F / (float) Math.PI);
                  EntityTenn.this.yBodyRot = EntityTenn.this.yRot;
               } else {
                  double d2 = EntityTenn.this.getTarget().getX() - EntityTenn.this.getX();
                  double d1 = EntityTenn.this.getTarget().getZ() - EntityTenn.this.getZ();
                  EntityTenn.this.yRot = -((float) MathHelper.atan2(d2, d1)) * (180F / (float) Math.PI);
                  EntityTenn.this.yBodyRot = EntityTenn.this.yRot;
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
         MovementController entitymovehelper = EntityTenn.this.getMoveControl();
         if (!entitymovehelper.hasWanted()) {
            return true;
         } else {
            double d0 = entitymovehelper.getWantedX() - EntityTenn.this.getX();
            double d1 = entitymovehelper.getWantedY() - EntityTenn.this.getY();
            double d2 = entitymovehelper.getWantedZ() - EntityTenn.this.getZ();
            double d3 = d0 * d0 + d1 * d1 + d2 * d2;
            return 1.0D > d3 || d3 > 3600.0D;
         }
      }

      @Override
      public boolean canContinueToUse() {
         return false;
      }

      @Override
      public void tick() {
         if (EntityTenn.this.getTarget() != null) {
            BlockPos blockpos = EntityTenn.this.blockPosition();
            byte flag = 1;
            double speed = 0.11D;
            if (EntityTenn.this.distanceToSqr(EntityTenn.this.getTarget()) > 400.0D) {
               blockpos = EntityTenn.this.getTarget().blockPosition();
               flag = 2;
               speed += 0.11D;
            } else if (100.0D > EntityTenn.this.distanceToSqr(EntityTenn.this.getTarget())) {
               blockpos = EntityTenn.this.getTarget().blockPosition();
               flag = 3;
               speed += 0.11D;
            }
            for (int i = 0; 3 > i; ++i) {
               BlockPos blockpos1 = blockpos.offset(EntityTenn.this.random.nextInt(15) - 7,
                     EntityTenn.this.random.nextInt(9) - 5, EntityTenn.this.random.nextInt(15) - 7);
               if (flag == 2) {
                  blockpos1 = blockpos.offset(EntityTenn.this.random.nextInt(6) - 2,
                        EntityTenn.this.random.nextInt(7) - 2, EntityTenn.this.random.nextInt(6) - 2);
               } else if (flag == 3) {
                  blockpos1 = blockpos.offset(EntityTenn.this.random.nextInt(4) + 3,
                        EntityTenn.this.random.nextInt(5) + 4, EntityTenn.this.random.nextInt(4) + 3);
               }
               if (EntityTenn.this.level.isEmptyBlock(blockpos1)) {
                  EntityTenn.this.moveControl.setWantedPosition((double) blockpos1.getX() + 0.5D,
                        (double) blockpos1.getY() + 0.5D, (double) blockpos1.getZ() + 0.5D, speed);
                  if (EntityTenn.this.getTarget() == null) {
                     EntityTenn.this.getLookControl().setLookAt((double) blockpos1.getX() + 0.5D,
                           (double) blockpos1.getY() + 0.5D, (double) blockpos1.getZ() + 0.5D, 180.0F, 20.0F);
                  }
                  break;
               }
            }
         } else {
            Random random = EntityTenn.this.getRandom();
            double d0 = EntityTenn.this.getX() + (double) ((random.nextFloat() * 2.0F - 1.0F) * 16.0F);
            double d1 = EntityTenn.this.getY() + (double) ((random.nextFloat() * 2.0F - 1.0F) * 16.0F);
            double d2 = EntityTenn.this.getZ() + (double) ((random.nextFloat() * 2.0F - 1.0F) * 16.0F);
            EntityTenn.this.getMoveControl().setWantedPosition(d0, d1, d2, 0.5D);
         }
      }
   }
}