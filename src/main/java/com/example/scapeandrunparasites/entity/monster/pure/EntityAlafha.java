package com.example.scapeandrunparasites.entity.monster.pure;

import com.example.scapeandrunparasites.entity.EntityBody;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeNotGround;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackProjectile;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightAttack;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightLimits;
import com.example.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanFly;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanShoot;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanSummon;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPure;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileAlafhaBall;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.EnumSet;
import java.util.Random;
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

public class EntityAlafha extends EntityPPure implements EntityBodyParts, EntityCutomAttack, EntityCanShoot, EntityCanFly {
   private EntityBody head;
   protected static final DataParameter<Byte> VEX_FLAGS = EntityDataManager.defineId(EntityAlafha.class, DataSerializers.BYTE);

   public EntityAlafha(EntityType<? extends EntityAlafha> type, World worldIn) {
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

      this.head = new EntityBody(this, 1.2F, 1.2F, 1.0F, 3.0F, 0.0F, -1, 1, false, 0.2F);
      this.adaptationCap = 0.95F;
   }

   public EntityAlafha(World worldIn) {
      this(SRPEntities.ALAFHA.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 9;
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(3, new EntityAIFlightAttack(this, SRPConfig.pureFollow));
      this.goalSelector.addGoal(6, new AIMoveRandom());
      this.goalSelector.addGoal(5, new EntityAIAirVomitSummon(this, SRPConfigMobs.alafhaSummoningCooldown, SRPConfigMobs.alafhaLimit, SRPConfigMobs.alafhaMobList));
      this.goalSelector.addGoal(1, new EntityAIAttackProjectile(this, 20, 10, 4));
      this.goalSelector.addGoal(2, new EntityAIAttackMeleeNotGround(this, 4.5D, 16.0D, 0.045D, true));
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
      if (this.onGround && !this.level.isClientSide) {
         this.moveControl.setWantedPosition(this.getX(), this.getY() + 5.0D, this.getZ(), 0.5D);
      }

      if ((this.level.getBlockState(this.blockPosition().below(1)).getBlock() != Blocks.AIR || this.level.getBlockState(this.blockPosition().below(2)).getBlock() != Blocks.AIR) && this.getTarget() != null) {
         Vector3d motion = this.getDeltaMovement();
         this.setDeltaMovement(motion.x, 0.5D, motion.z);
      }

      this.head.tick();
   }

   @Override
   public void tick() {
      super.tick();
      this.setNoGravity(true);
   }

   @Override
   public boolean attackEntityBodyFrom(DamageSource source, float amount, int id, boolean notify) {
      return this.hurt(source, amount * 3.0F);
   }

   @Override
   public void setBodyPartDead(int id) {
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
      return 1.6F;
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
      return SRPSounds.ALAFHA_GROWL.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.ALAFHA_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.ALAFHA_DEATH.get();
   }

   @Override
   protected float getSoundVolume() {
      return 2.0F;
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

   @Override
   public void move(MoverType type, Vector3d pos) {
      super.move(type, pos);
      this.checkInsideBlocks();
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(VEX_FLAGS, (byte)0);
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

      this.entityData.set(VEX_FLAGS, (byte)(i & 255));
   }

   @Override
   public DamagingProjectileEntity getProj(double accelX, double accelY, double accelZ) {
      this.playSound(SRPSounds.ALAFHA_SHOOTING.get(), 2.0F, 1.0F);
      return new EntityProjectileAlafhaBall(this.level, this, accelX, accelY, accelZ);
   }

   @Override
   public void playProjSound() {
      this.playSound(SRPSounds.ALAFHA_SHOOTINGPOST.get(), 2.0F, 1.0F);
   }

   class AIMoveControl extends MovementController {
      public AIMoveControl(EntityAlafha vex) {
         super(vex);
      }

      @Override
      public void tick() {
         if (this.operation == MovementController.Action.MOVE_TO) {
            Vector3d vector3d = new Vector3d(this.wantedX - EntityAlafha.this.getX(), this.wantedY - EntityAlafha.this.getY(), this.wantedZ - EntityAlafha.this.getZ());
            double d0 = vector3d.length();
            if (d0 < EntityAlafha.this.getBoundingBox().getSize()) {
               this.operation = MovementController.Action.WAIT;
               EntityAlafha.this.setDeltaMovement(EntityAlafha.this.getDeltaMovement().scale(0.5D));
            } else {
               EntityAlafha.this.setDeltaMovement(EntityAlafha.this.getDeltaMovement().add(vector3d.scale(this.speedModifier * 0.05D / d0)));
               if (EntityAlafha.this.getTarget() == null) {
                  Vector3d vector3d1 = EntityAlafha.this.getDeltaMovement();
                  EntityAlafha.this.yRot = -((float)MathHelper.atan2(vector3d1.x, vector3d1.z)) * (180F / (float)Math.PI);
                  EntityAlafha.this.yBodyRot = EntityAlafha.this.yRot;
               } else {
                  double d2 = EntityAlafha.this.getTarget().getX() - EntityAlafha.this.getX();
                  double d1 = EntityAlafha.this.getTarget().getZ() - EntityAlafha.this.getZ();
                  EntityAlafha.this.yRot = -((float)MathHelper.atan2(d2, d1)) * (180F / (float)Math.PI);
                  EntityAlafha.this.yBodyRot = EntityAlafha.this.yRot;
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
         MovementController entitymovehelper = EntityAlafha.this.getMoveControl();
         if (!entitymovehelper.hasWanted()) {
            return true;
         } else {
            double d0 = entitymovehelper.getWantedX() - EntityAlafha.this.getX();
            double d1 = entitymovehelper.getWantedY() - EntityAlafha.this.getY();
            double d2 = entitymovehelper.getWantedZ() - EntityAlafha.this.getZ();
            double d3 = d0 * d0 + d1 * d1 + d2 * d2;
            return d3 < 1.0D || d3 > 3600.0D;
         }
      }
      @Override
      public boolean canContinueToUse() {
         return false;
      }
      @Override
      public void tick() {
         if (EntityAlafha.this.getTarget() != null) {
            BlockPos blockpos = EntityAlafha.this.blockPosition();
            byte flag = 1;
            double speed = 0.11D;
            if (EntityAlafha.this.distanceToSqr(EntityAlafha.this.getTarget()) > 400.0D) {
               blockpos = EntityAlafha.this.getTarget().blockPosition();
               flag = 2;
               speed += 0.11D;
            } else if (EntityAlafha.this.distanceToSqr(EntityAlafha.this.getTarget()) < 100.0D) {
               blockpos = EntityAlafha.this.getTarget().blockPosition();
               flag = 3;
               speed += 0.11D;
            }
            for (int i = 0; i < 3; ++i) {
               BlockPos blockpos1 = blockpos.offset(EntityAlafha.this.random.nextInt(15) - 7, EntityAlafha.this.random.nextInt(9) - 5, EntityAlafha.this.random.nextInt(15) - 7);
               if (flag == 2) {
                  blockpos1 = blockpos.offset(EntityAlafha.this.random.nextInt(6) - 2, EntityAlafha.this.random.nextInt(7) - 2, EntityAlafha.this.random.nextInt(6) - 2);
               } else if (flag == 3) {
                  blockpos1 = blockpos.offset(EntityAlafha.this.random.nextInt(4) + 3, EntityAlafha.this.random.nextInt(5) + 4, EntityAlafha.this.random.nextInt(4) + 3);
               }
               if (EntityAlafha.this.level.isEmptyBlock(blockpos1)) {
                  EntityAlafha.this.moveControl.setWantedPosition((double)blockpos1.getX() + 0.5D, (double)blockpos1.getY() + 0.5D, (double)blockpos1.getZ() + 0.5D, speed);
                  if (EntityAlafha.this.getTarget() == null) {
                     EntityAlafha.this.getLookControl().setLookAt((double)blockpos1.getX() + 0.5D, (double)blockpos1.getY() + 0.5D, (double)blockpos1.getZ() + 0.5D, 180.0F, 20.0F);
                  }
                  break;
               }
            }
         } else {
            Random random = EntityAlafha.this.getRandom();
            double d0 = EntityAlafha.this.getX() + (double)((random.nextFloat() * 2.0F - 1.0F) * 16.0F);
            double d1 = EntityAlafha.this.getY() + (double)((random.nextFloat() * 2.0F - 1.0F) * 16.0F);
            double d2 = EntityAlafha.this.getZ() + (double)((random.nextFloat() * 2.0F - 1.0F) * 16.0F);
            EntityAlafha.this.getMoveControl().setWantedPosition(d0, d1, d2, 0.5D);
         }
      }
   }
   static class EntityAIAirVomitSummon extends Goal {
      private final EntityParasiteBase parentEntity;
      private int limit = 0;
      private int sCooldown;
      private int sLimit;
      private String[] sMobs;
      private int attackTimer = 0;
      private int attacking = 0;
      private double targetX;
      private double targetY;
      private double targetZ;
      public EntityAIAirVomitSummon(EntityParasiteBase summoner, int cooldown, int limit, String[] mobList) {
         this.parentEntity = summoner;
         this.sCooldown = cooldown;
         this.sLimit = limit;
         this.sMobs = mobList;
      }
      @Override
      public boolean canUse() {
         if (this.attacking >= 1) {
            return true;
         } else {
            return this.parentEntity.getTarget() != null ? this.parentEntity.getTarget().isOnGround() : false;
         }
      }
      @Override
      public void start() {
      }
      @Override
      public void stop() {
      }
      @Override
      public void tick() {
         if (this.attacking >= 1) {
            ++this.attacking;
            this.parentEntity.setParasiteStatus(10);
            this.parentEntity.getNavigation().stop();
            if (this.attacking == 2) {
            }
            if (this.attacking % 20 == 0 && this.attacking >= 40) {
               EntityCanSummon parent = (EntityCanSummon)this.parentEntity;
               parent.checkID();
               if (parent.getActualParasites() < parent.getTotalParasites() && this.limit < this.sLimit && ParasiteEventEntity.spawnBiomassFromProjectile(this.parentEntity, this.sMobs, this.parentEntity.getTarget())) {
                  ++this.limit;
                  this.parentEntity.particleStatus((byte)8);
               }
            }
            if (this.attacking >= 80 || this.limit >= this.sLimit) {
               this.attacking = 0;
               this.attackTimer = 0;
               this.limit = 0;
               this.parentEntity.setParasiteStatus(2);
            }
         } else if (this.parentEntity.getTarget() == null) {
            if (this.attackTimer > 0) {
               --this.attackTimer;
            }
         } else if (!this.parentEntity.getTarget().isAlive()) {
            if (this.attackTimer > 0) {
               --this.attackTimer;
            }
         } else {
            LivingEntity entitylivingbase = this.parentEntity.getTarget();
            if (this.parentEntity.canSee(entitylivingbase) && this.parentEntity.distanceToSqr(entitylivingbase) < 256.0D && entitylivingbase.isOnGround()) {
               ++this.attackTimer;
               if (this.attackTimer >= this.sCooldown && this.attacking == 0) {
                  ++this.attacking;
                  this.targetX = this.parentEntity.getX();
                  this.targetY = this.parentEntity.getY();
                  this.targetZ = this.parentEntity.getZ();
               }
            } else if (this.attackTimer > 0 && this.attackTimer > 0) {
               --this.attackTimer;
            }
         }
      }
   }
}