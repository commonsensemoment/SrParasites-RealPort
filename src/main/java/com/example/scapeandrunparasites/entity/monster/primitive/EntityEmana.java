package com.example.scapeandrunparasites.entity.monster.primitive;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackProjectile;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightAttack;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightLimits;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanFly;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanShoot;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPrimitive;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityEmanaAdapted;
import com.example.scapeandrunparasites.entity.monster.crude.EntityLesh;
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
import net.minecraft.entity.projectile.DamagingProjectileEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityEmana extends EntityPPrimitive implements EntityCanShoot, EntityCanFly {
   protected static final DataParameter<Byte> VEX_FLAGS = EntityDataManager.defineId(EntityEmana.class, DataSerializers.BYTE);
   private int count;

   public EntityEmana(EntityType<? extends EntityEmana> type, World worldIn) {
      super(type, worldIn);
      this.moveControl = new AIMoveControl(this);
      this.setNoGravity(true);
      this.goalSelector.removeGoal(this.folow);
      this.borderOrb = -1;
      if (SRPConfigMobs.emanaMaxY != 256) {
         this.goalSelector.addGoal(3, new EntityAIFlightLimits(this, SRPConfigMobs.emanaMaxY, true));
      }
   }

   public EntityEmana(World worldIn) {
      this(SRPEntities.EMANA.get(), worldIn);
   }

   protected boolean canRandomBlock() {
      return false;
   }

   @Override
   public int getParasiteIDRegister() {
      return 4;
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(3, new EntityAIFlightAttack(this, SRPConfig.primitiveFollow));
      this.goalSelector.addGoal(6, new AIMoveRandom());
      this.goalSelector.addGoal(1, new EntityAIAttackProjectile(this, 80, 20, 1));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.EMANA_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.EMANA_ARMOR)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.EMANA_ARMOR)
              .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.EMANA_KD_RESISTANCE)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.primitiveFollow);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide && this.srpTicks == 10) {
         if (this.onGround) {
            this.moveControl.setWantedPosition(this.getX(), this.getY() + 5.0D, this.getZ(), 0.5D);
         }

         if ((this.level.getBlockState(this.blockPosition().below(1)).getBlock() != Blocks.AIR || this.level.getBlockState(this.blockPosition().below(2)).getBlock() != Blocks.AIR) && this.getTarget() != null) {
            this.setDeltaMovement(this.getDeltaMovement().x, 0.5D, this.getDeltaMovement().z);
         }

         if (this.killcount > SRPConfig.adaptedKills && ParasiteEventEntity.canSpawnNext) {
            ParasiteEventEntity.spawnNext(this, new EntityEmanaAdapted(this.level), true, true);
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
      return 0.7F;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SRPSounds.EMANA_GROWL.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.EMANA_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.EMANA_DEATH.get();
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

   @Nullable
   @Override
   public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData livingdata, @Nullable CompoundNBT dataTag) {
      ILivingEntityData floo = super.finalizeSpawn(worldIn, difficulty, reason, livingdata, dataTag);
      if (SRPConfig.variantChance > this.random.nextDouble() || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant || this.canChangeVariant) {
         this.setSkin(7);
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

   @OnlyIn(Dist.CLIENT)
   @Override
   public void handleEntityEvent(byte id) {
      if (id == 100) {
         for (int i = 0; 1 >= i; ++i) {
            this.spawnParticles(ParticleTypes.FLAME);
         }
      } else {
         super.handleEntityEvent(id);
      }
   }

   @Override
   public DamagingProjectileEntity getProj(double accelX, double accelY, double accelZ) {
      float pit = 1.0F;
      if (this.count == 4) {
         pit = 2.0F;
      }

      this.playSound(SRPSounds.EMANA_SHOOTING.get(), 2.0F, pit);
      if (this.count >= 4) {
         this.count = 0;
         return new EntityProjectileNade(this.level, this, accelX, accelY, accelZ, 3, 60);
      } else {
         EntityProjectileSpineball ball = new EntityProjectileSpineball(this.level, this, accelX, accelY, accelZ, SRPAttributes.EMANA_RANGED_DAMAGE);
         ball.setDurationAmplifier(SRPConfigMobs.emanaPoisonDuration, SRPConfigMobs.emanaPoisonAmplifier);
         ball.setGearDamage(SRPConfigMobs.emanaGearD);
         return ball;
      }
   }

   @Override
   public void playProjSound() {
      ++this.count;
      if (this.count == 4) {
         this.level.broadcastEntityEvent(this, (byte) 100);
         float v = (this.random.nextFloat() - this.random.nextFloat()) * 0.4F + 2.0F;
         this.playSound(this.getHurtSound(DamageSource.GENERIC), 4.0F, v);
      } else {
         this.playSound(SRPSounds.EMANA_SHOOTINGPOST.get(), 2.0F, 1.0F);
      }
   }

   class AIMoveControl extends MovementController {
      public AIMoveControl(EntityEmana vex) {
         super(vex);
      }

      @Override
      public void tick() {
         if (this.operation == MovementController.Action.MOVE_TO) {
            double d0 = this.wantedX - EntityEmana.this.getX();
            double d1 = this.wantedY - EntityEmana.this.getY();
            double d2 = this.wantedZ - EntityEmana.this.getZ();
            double d3 = d0 * d0 + d1 * d1 + d2 * d2;
            d3 = (double) MathHelper.sqrt(d3);
            if (EntityEmana.this.getBoundingBox().getSize() > d3) {
               this.operation = MovementController.Action.WAIT;
               EntityEmana.this.setDeltaMovement(EntityEmana.this.getDeltaMovement().scale(0.5D));
            } else {
               EntityEmana.this.setDeltaMovement(EntityEmana.this.getDeltaMovement().add(d0 / d3 * 0.05D * this.speedModifier, d1 / d3 * 0.05D * this.speedModifier, d2 / d3 * 0.05D * this.speedModifier));
               if (EntityEmana.this.getTarget() == null) {
                  EntityEmana.this.yRot = -((float) MathHelper.atan2(EntityEmana.this.getDeltaMovement().x, EntityEmana.this.getDeltaMovement().z)) * (180.0F / (float) Math.PI);
                  EntityEmana.this.yBodyRot = EntityEmana.this.yRot;
               } else {
                  double d4 = EntityEmana.this.getTarget().getX() - EntityEmana.this.getX();
                  double d5 = EntityEmana.this.getTarget().getZ() - EntityEmana.this.getZ();
                  EntityEmana.this.yRot = -((float) MathHelper.atan2(d4, d5)) * (180.0F / (float) Math.PI);
                  EntityEmana.this.yBodyRot = EntityEmana.this.yRot;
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
         return !EntityEmana.this.getMoveControl().hasWanted() && EntityEmana.this.random.nextInt(7) == 0;
      }
      @Override
      public boolean canContinueToUse() {
         return false;
      }
      @Override
      public void tick() {
         BlockPos blockpos = EntityEmana.this.blockPosition();
         byte flag = 1;
         double speed = 0.5D;
         if (EntityEmana.this.getTarget() != null) {
            if (EntityEmana.this.distanceToSqr(EntityEmana.this.getTarget()) > 100.0D) {
               blockpos = EntityEmana.this.getTarget().blockPosition();
               flag = 2;
               speed += 0.25D;
            } else if (36.0D > EntityEmana.this.distanceToSqr(EntityEmana.this.getTarget())) {
               blockpos = EntityEmana.this.getTarget().blockPosition();
               flag = 3;
               speed += 0.25D;
            }
         }
         for (int i = 0; 3 > i; ++i) {
            BlockPos blockpos1 = blockpos.offset(EntityEmana.this.random.nextInt(15) - 7, EntityEmana.this.random.nextInt(11) - 5, EntityEmana.this.random.nextInt(15) - 7);
            if (flag == 2) {
               blockpos1 = blockpos.offset(EntityEmana.this.random.nextInt(6) - 2, EntityEmana.this.random.nextInt(7) - 2, EntityEmana.this.random.nextInt(6) - 2);
            } else if (flag == 3) {
               blockpos1 = blockpos.offset(EntityEmana.this.random.nextInt(4) + 3, EntityEmana.this.random.nextInt(5) + 4, EntityEmana.this.random.nextInt(4) + 3);
            }
            if (EntityEmana.this.level.isEmptyBlock(blockpos1)) {
               EntityEmana.this.moveControl.setWantedPosition((double) blockpos1.getX() + 0.5D, (double) blockpos1.getY() + 0.5D, (double) blockpos1.getZ() + 0.5D, speed);
               if (EntityEmana.this.getTarget() == null) {
                  EntityEmana.this.getLookControl().setLookAt((double) blockpos1.getX() + 0.5D, (double) blockpos1.getY() + 0.5D, (double) blockpos1.getZ() + 0.5D, 180.0F, 20.0F);
               }
               break;
            }
         }
      }
   }
}