package com.example.scapeandrunparasites.entity.monster.hijacked;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackProjectile;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightAttack;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightLimits;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanFly;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanShoot;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPHijacked;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileSpineball;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.projectile.DamagingProjectileEntity;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityHiBlaze extends EntityPHijacked implements EntityCanShoot, EntityCanFly {

   public EntityHiBlaze(EntityType<? extends EntityHiBlaze> type, World worldIn) {
      super(type, worldIn);
      this.moveControl = new AIMoveControl(this);
      this.type = 11;
      this.setNoGravity(true);
      this.goalSelector.removeGoal(this.folow);
      if (SRPConfigMobs.emanaMaxY != 256) {
         this.goalSelector.addGoal(3, new EntityAIFlightLimits(this, SRPConfigMobs.emanaMaxY, true));
      }

   }

   public EntityHiBlaze(World worldIn) {
      this(SRPEntities.HI_BLAZE.get(), worldIn);
   }

   public int getParasiteIDRegister() {
      return 302;
   }

   protected void registerGoals() {
      super.registerGoals();
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(3, new EntityAIFlightAttack(this, SRPConfig.primitiveFollow));
      this.goalSelector.addGoal(6, new AIMoveRandom());
      this.goalSelector.addGoal(1, new EntityAIAttackProjectile(this, 80, 20, 1));
   }

   @Override
   public int canSpawnByIDData() {
      return SRPConfigMobs.infbearCanSpawnAssimilatedNat;
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.INFHUMAN_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.INFHUMAN_ARMOR)
              .add(Attributes.MOVEMENT_SPEED, 0.230000004172325D)
              .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.INFHUMAN_KD_RESISTANCE)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.INFHUMAN_ATTACK_DAMAGE)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.infectedFollow);
   }

   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide && this.srpTicks == 10) {
         if (this.onGround && !this.level.isClientSide) {
            this.moveControl.setWantedPosition(this.getX(), this.getY() + (double)5.0F, this.getZ(), (double)0.5F);
         }

         if ((this.level.getBlockState(this.blockPosition().below(1)).getBlock() != Blocks.AIR || this.level.getBlockState(this.blockPosition().below(2)).getBlock() != Blocks.AIR) && this.getTarget() != null) {
            this.yd = 0.1;
         }

         for(EntityParasiteBase mob : this.level.getEntitiesOfClass(EntityParasiteBase.class, (new AxisAlignedBB(this.blockPosition())).inflate((double)7.0F, (double)3.0F, (double)7.0F))) {
            mob.addEffect(new EffectInstance(Effects.FIRE_RESISTANCE, 60, 0, false, true));
         }
      }

   }

   public void tick() {
      super.tick();
      this.setNoGravity(true);
   }

   public void causeFallDamage(float distance, float damageMultiplier) {
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 0.6F;
   }

   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.HI_BLAZE_GROWL.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SRPSounds.HI_BLAZE_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.HI_BLAZE_DEATH.get();
   }

   public void move(MoverType type, double x, double y, double z) {
      super.move(type, x, y, z);
      this.checkInsideBlocks();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(VEX_FLAGS, (byte)0);
   }

   private boolean getVexFlag(int mask) {
      int i = (Byte)this.entityData.get(VEX_FLAGS);
      return (i & mask) != 0;
   }

   private void setVexFlag(int mask, boolean value) {
      int i = (Byte)this.entityData.get(VEX_FLAGS);
      if (value) {
         i |= mask;
      } else {
         i &= ~mask;
      }

      this.entityData.set(VEX_FLAGS, (byte)(i & 255));
   }

   @OnlyIn(Dist.CLIENT)
   public void handleEntityEvent(byte id) {
      if (id == 100) {
         for(int i = 0; i <= 1; ++i) {
            this.spawnParticles(ParticleTypes.FLAME);
         }
      } else {
         super.handleEntityEvent(id);
      }

   }

   public DamagingProjectileEntity getProj(double accelX, double accelY, double accelZ) {
      float pit = 1.0F;
      if (this.count == 4) {
         pit = 2.0F;
      }

      EntityProjectileSpineball ball = new EntityProjectileSpineball(this.level, this, accelX, accelY, accelZ, SRPAttributes.EMANA_RANGED_DAMAGE);
      ball.setDurationAmplifier(SRPConfigMobs.emanaPoisonDuration, SRPConfigMobs.emanaPoisonAmplifier);
      ball.setGearDamage(SRPConfigMobs.emanaGearD);
      return ball;
   }

   public void playProjSound() {
      ++this.count;
      if (this.count == 4) {
         this.level.broadcastEntityEvent(this, (byte)100);
         float v = (this.random.nextFloat() - this.random.nextFloat()) * 0.4F + 2.0F;
         this.playSound(this.getHurtSound(DamageSource.GENERIC), 4.0F, v);
      } else {
         this.playSound(SRPSounds.HI_BLAZE_FIRE.get(), 2.0F, 1.0F);
      }
   }

   static {
      VEX_FLAGS = EntityDataManager.defineId(EntityHiBlaze.class, DataSerializers.BYTE);
   }

   class AIMoveControl extends MovementController {
      public AIMoveControl(EntityHiBlaze vex) {
         super(vex);
      }

      public void tick() {
         if (this.operation == Action.MOVE_TO) {
            double d0 = this.wantedX - EntityHiBlaze.this.getX();
            double d1 = this.wantedY - EntityHiBlaze.this.getY();
            double d2 = this.wantedZ - EntityHiBlaze.this.getZ();
            double d3 = d0 * d0 + d1 * d1 + d2 * d2;
            d3 = (double)MathHelper.sqrt(d3);
            if (d3 < EntityHiBlaze.this.getBoundingBox().getSize()) {
               this.operation = Action.WAIT;
               EntityHiBlaze var10000 = EntityHiBlaze.this;
               var10000.xd *= (double)0.5F;
               var10000 = EntityHiBlaze.this;
               var10000.yd *= (double)0.5F;
               var10000 = EntityHiBlaze.this;
               var10000.zd *= (double)0.5F;
            } else {
               EntityHiBlaze var16 = EntityHiBlaze.this;
               var16.xd += d0 / d3 * 0.05 * this.speedModifier;
               var16 = EntityHiBlaze.this;
               var16.yd += d1 / d3 * 0.05 * this.speedModifier;
               var16 = EntityHiBlaze.this;
               var16.zd += d2 / d3 * 0.05 * this.speedModifier;
               if (EntityHiBlaze.this.getTarget() == null) {
                  EntityHiBlaze.this.yRot = -((float)MathHelper.atan2(EntityHiBlaze.this.xd, EntityHiBlaze.this.zd)) * (180F / (float)Math.PI);
                  EntityHiBlaze.this.yBodyRot = EntityHiBlaze.this.yRot;
               } else {
                  double d4 = EntityHiBlaze.this.getTarget().getX() - EntityHiBlaze.this.getX();
                  double d5 = EntityHiBlaze.this.getTarget().getZ() - EntityHiBlaze.this.getZ();
                  EntityHiBlaze.this.yRot = -((float)MathHelper.atan2(d4, d5)) * (180F / (float)Math.PI);
                  EntityHiBlaze.this.yBodyRot = EntityHiBlaze.this.yRot;
               }
            }
         }

      }
   }

   class AIMoveRandom extends Goal {
      public AIMoveRandom() {
         this.setFlags(1);
      }

      public boolean canUse() {
         return !EntityHiBlaze.this.getMoveControl().hasWanted() && EntityHiBlaze.this.random.nextInt(7) == 0;
      }

      public boolean canContinueToUse() {
         return false;
      }

      public void tick() {
         BlockPos blockpos = new BlockPos(EntityHiBlaze.this);
         byte flag = 1;
         double speed = 0.2;
         if (EntityHiBlaze.this.getTarget() != null) {
            if (EntityHiBlaze.this.distanceToSqr(EntityHiBlaze.this.getTarget()) > (double)100.0F) {
               blockpos = new BlockPos(EntityHiBlaze.this.getTarget());
               flag = 2;
            } else if (EntityHiBlaze.this.distanceToSqr(EntityHiBlaze.this.getTarget()) < (double)36.0F) {
               blockpos = new BlockPos(EntityHiBlaze.this.getTarget());
               flag = 3;
            }
         }

         for(int i = 0; i < 3; ++i) {
            BlockPos blockpos1 = blockpos.offset(EntityHiBlaze.this.random.nextInt(15) - 7, EntityHiBlaze.this.random.nextInt(11) - 5, EntityHiBlaze.this.random.nextInt(15) - 7);
            if (flag == 2) {
               blockpos1 = blockpos.offset(EntityHiBlaze.this.random.nextInt(6) - 2, EntityHiBlaze.this.random.nextInt(7) - 2, EntityHiBlaze.this.random.nextInt(6) - 2);
            } else if (flag == 3) {
               blockpos1 = blockpos.offset(EntityHiBlaze.this.random.nextInt(4) + 3, EntityHiBlaze.this.random.nextInt(5) + 4, EntityHiBlaze.this.random.nextInt(4) + 3);
            }

            if (EntityHiBlaze.this.level.isEmptyBlock(blockpos1)) {
               EntityHiBlaze.this.moveControl.setWantedPosition((double)blockpos1.getX() + (double)0.5F, (double)blockpos1.getY() + (double)0.5F, (double)blockpos1.getZ() + (double)0.5F, speed);
               if (EntityHiBlaze.this.getTarget() == null) {
                  EntityHiBlaze.this.getLookControl().setLookAt((double)blockpos1.getX() + (double)0.5F, (double)blockpos1.getY() + (double)0.5F, (double)blockpos1.getZ() + (double)0.5F, 180.0F, 20.0F);
               }
               break;
            }
         }

      }
   }

   @Override
   protected void playStepSound(BlockPos pos, BlockState blockIn) {
      this.playSound(this.getStepSound(), 0.15F, 1.0F);
   }
   protected static final DataParameter<Byte> VEX_FLAGS;
   private int count;
}
