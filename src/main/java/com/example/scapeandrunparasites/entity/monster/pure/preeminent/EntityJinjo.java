package com.example.scapeandrunparasites.entity.monster.pure.preeminent;

import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightAttack;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightLimits;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanFly;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPreeminent;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityKol;
import com.example.scapeandrunparasites.entity.projectile.EntityBomb;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.SRPWorldData;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

public class EntityJinjo extends EntityPPreeminent implements EntityCanFly {
   protected static final DataParameter<Byte> VEX_FLAGS = EntityDataManager.defineId(EntityJinjo.class, DataSerializers.BYTE);

   public EntityJinjo(EntityType<? extends EntityJinjo> type, World worldIn) {
      super(type, worldIn);
      this.moveControl = new AIMoveControl(this);
      this.setNoGravity(true);
      if (SRPConfigMobs.ombooMaxY != 256) {
         this.goalSelector.addGoal(3, new EntityAIFlightLimits(this, SRPConfigMobs.ombooMaxY, true));
      }

      this.canTeleportToo = true;
      this.adaptationCap = 0.95F;
      this.noCulling = true;
   }

   public EntityJinjo(World worldIn) {
      this(SRPEntities.JINJO.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 65;
   }

   protected void registerGoals() {
      super.registerGoals();
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(3, new EntityAIFlightAttack(this, SRPConfig.pureFollow));
      this.goalSelector.addGoal(4, new AIChargeAttack());
      this.goalSelector.addGoal(6, new AIMoveRandom());
      this.goalSelector.addGoal(5, new AIBomb(this));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
      this.goalSelector.addGoal(4, new EntityAIFlightLimits(this, 10, false));
   }

   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.JINJO_GROWL.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.JINJO_HURT.get();
   }

   protected float getSoundVolume() {
      return 6.0F;
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.JINJO_DEATH.get();
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.JINJO_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.JINJO_ARMOR)
              .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.JINJO_KD_RESISTANCE)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.JINJO_ATTACK_DAMAGE)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.preeminentFollow);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide) {
         if (this.onGround) {
            this.moveControl.setWantedPosition(this.getX(), this.getY() + 5.0D, this.getZ(), 0.5D);
         }

         if (this.srpTicks == 10 && (this.level.getBlockState(this.blockPosition().below(1)).getBlock() != Blocks.AIR || this.level.getBlockState(this.blockPosition().below(2)).getBlock() != Blocks.AIR) && this.getTarget() != null) {
            Vector3d motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x, 0.5D, motion.z);
         }
         if (this.srpTicks == 10 && this.random.nextInt(7) == 0) {
            if (!SRPConfigWorld.coloniesActivated) {
               return;
            }

            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + (double)1.0F, this.getY() + (double)1.0F, this.getZ() + (double)1.0F)).inflate((double)16.0F);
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
      } else if (this.random.nextInt(30) == 0) {
         for (int i = 0; 20 >= i; ++i) {
            if (i % 5 == 0) {
               this.spawnParticlesGoreMouth(SRPEnumParticle.GSPLASH, 0, -1, -1, 0.2D, 0.0D);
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
   public boolean scaryOrbEffect(LivingEntity in, int mobs) {
      boolean flag = super.scaryOrbEffect(in, mobs);
      if (flag) {
         ParasiteEventEntity.orbApplyEffects(in, this, SRPConfigMobs.jinjoOrbEffects, mobs);
      }

      return flag;
   }

   @Override
   public boolean causeFallDamage(float distance, float damageMultiplier) {
      return false;
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 2.4F;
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
      public AIMoveControl(EntityJinjo vex) {
         super(vex);
      }

      @Override
      public void tick() {
         if (this.operation == MovementController.Action.MOVE_TO) {
            Vector3d vector3d = new Vector3d(this.wantedX - EntityJinjo.this.getX(), this.wantedY - EntityJinjo.this.getY(), this.wantedZ - EntityJinjo.this.getZ());
            double d0 = vector3d.length();
            if (d0 < EntityJinjo.this.getBoundingBox().getSize()) {
               this.operation = MovementController.Action.WAIT;
               EntityJinjo.this.setDeltaMovement(EntityJinjo.this.getDeltaMovement().scale(0.5D));
            } else {
               EntityJinjo.this.setDeltaMovement(EntityJinjo.this.getDeltaMovement().add(vector3d.scale(this.speedModifier * 0.05D / d0)));
               if (EntityJinjo.this.getTarget() == null) {
                  Vector3d vector3d1 = EntityJinjo.this.getDeltaMovement();
                  EntityJinjo.this.yRot = -((float) MathHelper.atan2(vector3d1.x, vector3d1.z)) * (180F / (float) Math.PI);
                  EntityJinjo.this.yBodyRot = EntityJinjo.this.yRot;
               } else {
                  double d2 = EntityJinjo.this.getTarget().getX() - EntityJinjo.this.getX();
                  double d1 = EntityJinjo.this.getTarget().getZ() - EntityJinjo.this.getZ();
                  EntityJinjo.this.yRot = -((float) MathHelper.atan2(d2, d1)) * (180F / (float) Math.PI);
                  EntityJinjo.this.yBodyRot = EntityJinjo.this.yRot;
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
         return !EntityJinjo.this.getMoveControl().hasWanted() && EntityJinjo.this.random.nextInt(7) == 0;
      }

      @Override
      public boolean canContinueToUse() {
         return false;
      }

      @Override
      public void tick() {
         BlockPos blockpos = EntityJinjo.this.blockPosition();
         byte flag = 1;
         double speed = 0.1D;
         if (EntityJinjo.this.getTarget() != null) {
            if (EntityJinjo.this.distanceToSqr(EntityJinjo.this.getTarget()) > 100.0D) {
               blockpos = EntityJinjo.this.getTarget().blockPosition();
               flag = 2;
               speed += 0.05D;
            } else if (36.0D > EntityJinjo.this.distanceToSqr(EntityJinjo.this.getTarget())) {
               blockpos = EntityJinjo.this.getTarget().blockPosition();
               flag = 3;
               speed += 0.05D;
            }
         }

         for (int i = 0; 3 > i; ++i) {
            BlockPos blockpos1 = blockpos.offset(EntityJinjo.this.random.nextInt(15) - 7, EntityJinjo.this.random.nextInt(11) - 5, EntityJinjo.this.random.nextInt(15) - 7);
            if (flag == 2) {
               blockpos1 = blockpos.offset(EntityJinjo.this.random.nextInt(6) - 2, EntityJinjo.this.random.nextInt(7) - 2, EntityJinjo.this.random.nextInt(6) - 2);
            } else if (flag == 3) {
               blockpos1 = blockpos.offset(EntityJinjo.this.random.nextInt(4) + 3, EntityJinjo.this.random.nextInt(5) + 4, EntityJinjo.this.random.nextInt(4) + 3);
            }

            if (EntityJinjo.this.level.isEmptyBlock(blockpos1)) {
               EntityJinjo.this.moveControl.setWantedPosition((double) blockpos1.getX() + 0.5D, (double) blockpos1.getY() + 1.0D, (double) blockpos1.getZ() + 0.5D, speed);
               if (EntityJinjo.this.getTarget() == null) {
                  EntityJinjo.this.getLookControl().setLookAt((double) blockpos1.getX() + 0.5D, (double) blockpos1.getY() + 1.0D, (double) blockpos1.getZ() + 0.5D, 180.0F, 20.0F);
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
         if (EntityJinjo.this.getTarget() != null && EntityJinjo.this.random.nextInt(5) == 0) {
            return EntityJinjo.this.distanceToSqr(EntityJinjo.this.getTarget()) > 4.0D;
         } else {
            return false;
         }
      }
      @Override
      public boolean canContinueToUse() {
         return EntityJinjo.this.getMoveControl().hasWanted() && EntityJinjo.this.isCharging() && EntityJinjo.this.getTarget() != null && EntityJinjo.this.getTarget().isAlive();
      }
      @Override
      public void start() {
         LivingEntity entitylivingbase = EntityJinjo.this.getTarget();
         if (entitylivingbase != null) {
            Vector3d vec3d = entitylivingbase.getEyePosition(1.0F);
            EntityJinjo.this.moveControl.setWantedPosition(vec3d.x, entitylivingbase.getY() + 20.0D, vec3d.z, 0.2D);
         }
         EntityJinjo.this.setCharging(true);
      }
      @Override
      public void stop() {
         EntityJinjo.this.setCharging(false);
      }
      @Override
      public void tick() {
         LivingEntity entitylivingbase = EntityJinjo.this.getTarget();
         if (entitylivingbase != null && entitylivingbase.isAlive()) {
            if (EntityJinjo.this.getBoundingBox().intersects(entitylivingbase.getBoundingBox())) {
               EntityJinjo.this.doHurtTarget(entitylivingbase);
               EntityJinjo.this.setCharging(false);
            } else {
               double d0 = EntityJinjo.this.distanceToSqr(entitylivingbase);
               if (9.0D > d0) {
                  Vector3d vec3d = entitylivingbase.getEyePosition(1.0F);
                  EntityJinjo.this.moveControl.setWantedPosition(vec3d.x, entitylivingbase.getY() + 20.0D, vec3d.z, 1.0D);
               } else {
                  Vector3d vec3d = entitylivingbase.getEyePosition(1.0F);
                  EntityJinjo.this.moveControl.setWantedPosition(vec3d.x, entitylivingbase.getY() + 20.0D, vec3d.z, 1.1D);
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
         if (this.ccc >= 100) {
            this.ccc = 0;
            if (this.parent.getTarget() != null) {
               LivingEntity target = this.parent.getTarget();
               if (!target.isOnGround()) {
                  this.ccc = 70;
                  return false;
               }
               if (256.0D > target.distanceToSqr(this.parent.getX(), target.getY(), this.parent.getZ())) {
                  return true;
               }
            }
         }
         return false;
      }
      @Override
      public void tick() {
         EntityBomb out = new EntityBomb(this.parent.level, this.parent, SRPConfigMobs.jinjoGriefing);
         if (this.parent.getTarget() != null) {
            boolean flag = this.parent.canSee(this.parent.getTarget()) || this.parent.level.random.nextInt(3) == 0;
            out.copyPosition(this.parent);
            out.setFuse(80);
            out.setStren(flag ? 4.0F : 8.0F);
            out.setSkin(flag ? 2 : 3);
            out.setDamage((float) this.parent.getAttributeValue(Attributes.ATTACK_DAMAGE) * SRPConfigMobs.jinjoExplotionMult, 7);
            this.parent.level.addFreshEntity(out);
            out.updateSTR();
         }
      }
   }
}