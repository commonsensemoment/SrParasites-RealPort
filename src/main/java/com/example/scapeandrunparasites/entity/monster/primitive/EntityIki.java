package com.example.scapeandrunparasites.entity.monster.primitive;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.EntityHitbox;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightAttack;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightLimits;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanFly;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanShoot;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPrimitive;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.crude.EntityLesh;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityAta;
import com.example.scapeandrunparasites.entity.projectile.EntityBomb;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileNade;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileSpineball;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.network.SRPPacketParticle;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import java.util.EnumSet;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.projectile.DamagingProjectileEntity;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.network.PacketDistributor;

public class EntityIki extends EntityPPrimitive implements EntityCanShoot, EntityCanFly {
   protected static final DataParameter<Byte> VEX_FLAGS = EntityDataManager.defineId(EntityIki.class, DataSerializers.BYTE);
   private int count;

   public EntityIki(EntityType<? extends EntityIki> type, World worldIn) {
      super(type, worldIn);
      this.moveControl = new AIMoveControl(this);
      this.setNoGravity(true);
      this.goalSelector.removeGoal(this.folow);
      this.borderOrb = -1;
      this.noCulling = true;
      if (SRPConfigMobs.emanaMaxY != 256) {
         this.goalSelector.addGoal(3, new EntityAIFlightLimits(this, SRPConfigMobs.emanaMaxY, true));
      }

      this.back = new EntityHitbox(this, -1.6F, 1.2F, -0.2F, 1.6F, 1.6F, 0.5F);
      this.hitboxes = new EntityHitbox[]{this.back};
   }

   public EntityIki(World worldIn) {
      this(SRPEntities.IKI.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 92;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.IKI_GROWL.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.IKI_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.IKI_DEATH.get();
   }

   protected void registerGoals() {
      super.registerGoals();
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(3, new EntityAIFlightAttack(this, SRPConfig.primitiveFollow));
      this.goalSelector.addGoal(4, new AIChargeAttack());
      this.goalSelector.addGoal(5, new AIBomb(this));
      this.goalSelector.addGoal(7, new AIMoveRandom());
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.IKI_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.IKI_A_ARMOR)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.IKI_A_ATTACK_DAMAGE)
              .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.IKI_A_KD_RESISTANCE)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.primitiveFollow);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide) {
         if (this.srpTicks == 10) {
            if (this.onGround) {
               this.moveControl.setWantedPosition(this.getX(), this.getY() + 5.0D, this.getZ(), 0.5D);
            }

            if ((this.level.getBlockState(this.blockPosition().below(1)).getBlock() != Blocks.AIR || this.level.getBlockState(this.blockPosition().below(2)).getBlock() != Blocks.AIR) && this.getTarget() != null) {
               this.setDeltaMovement(this.getDeltaMovement().x, 0.5D, this.getDeltaMovement().z);
            }
         }
      } else if (this.random.nextInt(25) == 0) {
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
   public boolean causeFallDamage(float distance, float damageMultiplier) {
      return false;
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 0.7F;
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

   public boolean isCharging() {
      return this.getVexFlag(1);
   }

   public void setCharging(boolean charging) {
      this.setVexFlag(1, charging);
   }

   class AIMoveControl extends MovementController {
      public AIMoveControl(EntityIki vex) {
         super(vex);
      }

      @Override
      public void tick() {
         if (this.operation == MovementController.Action.MOVE_TO) {
            double d0 = this.wantedX - EntityIki.this.getX();
            double d1 = this.wantedY - EntityIki.this.getY();
            double d2 = this.wantedZ - EntityIki.this.getZ();
            double d3 = d0 * d0 + d1 * d1 + d2 * d2;
            d3 = (double) MathHelper.sqrt(d3);
            if (EntityIki.this.getBoundingBox().getSize() > d3) {
               this.operation = MovementController.Action.WAIT;
               EntityIki.this.setDeltaMovement(EntityIki.this.getDeltaMovement().scale(0.5D));
            } else {
               EntityIki.this.setDeltaMovement(EntityIki.this.getDeltaMovement().add(d0 / d3 * 0.05D * this.speedModifier, d1 / d3 * 0.05D * this.speedModifier, d2 / d3 * 0.05D * this.speedModifier));
               if (EntityIki.this.getTarget() == null) {
                  EntityIki.this.yRot = -((float) MathHelper.atan2(EntityIki.this.getDeltaMovement().x, EntityIki.this.getDeltaMovement().z)) * (180.0F / (float) Math.PI);
                  EntityIki.this.yBodyRot = EntityIki.this.yRot;
               } else {
                  double d4 = EntityIki.this.getTarget().getX() - EntityIki.this.getX();
                  double d5 = EntityIki.this.getTarget().getZ() - EntityIki.this.getZ();
                  EntityIki.this.yRot = -((float) MathHelper.atan2(d4, d5)) * (180.0F / (float) Math.PI);
                  EntityIki.this.yBodyRot = EntityIki.this.yRot;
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
         return !EntityIki.this.getMoveControl().hasWanted() && EntityIki.this.random.nextInt(7) == 0;
      }
      @Override
      public boolean canContinueToUse() {
         return false;
      }
      @Override
      public void tick() {
         BlockPos blockpos = EntityIki.this.blockPosition();
         byte flag = 1;
         double speed = 0.5D;
         if (EntityIki.this.getTarget() != null) {
            if (EntityIki.this.distanceToSqr(EntityIki.this.getTarget()) > 100.0D) {
               blockpos = EntityIki.this.getTarget().blockPosition();
               flag = 2;
               speed += 0.25D;
            } else if (36.0D > EntityIki.this.distanceToSqr(EntityIki.this.getTarget())) {
               blockpos = EntityIki.this.getTarget().blockPosition();
               flag = 3;
               speed += 0.25D;
            }
         }
         for (int i = 0; 3 > i; ++i) {
            BlockPos blockpos1 = blockpos.offset(EntityIki.this.random.nextInt(15) - 7, EntityIki.this.random.nextInt(11) - 5, EntityIki.this.random.nextInt(15) - 7);
            if (flag == 2) {
               blockpos1 = blockpos.offset(EntityIki.this.random.nextInt(6) - 2, EntityIki.this.random.nextInt(7) - 2, EntityIki.this.random.nextInt(6) - 2);
            } else if (flag == 3) {
               blockpos1 = blockpos.offset(EntityIki.this.random.nextInt(4) + 3, EntityIki.this.random.nextInt(5) + 4, EntityIki.this.random.nextInt(4) + 3);
            }
            if (EntityIki.this.level.isEmptyBlock(blockpos1)) {
               EntityIki.this.moveControl.setWantedPosition((double) blockpos1.getX() + 0.5D, (double) blockpos1.getY() + 0.5D, (double) blockpos1.getZ() + 0.5D, speed);
               if (EntityIki.this.getTarget() == null) {
                  EntityIki.this.getLookControl().setLookAt((double) blockpos1.getX() + 0.5D, (double) blockpos1.getY() + 0.5D, (double) blockpos1.getZ() + 0.5D, 180.0F, 20.0F);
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
         if (EntityIki.this.getTarget() != null && EntityIki.this.random.nextInt(5) == 0) {
            return EntityIki.this.distanceToSqr(EntityIki.this.getTarget()) > 4.0D;
         }
         return false;
      }
      @Override
      public boolean canContinueToUse() {
         return EntityIki.this.getMoveControl().hasWanted() && EntityIki.this.isCharging() && EntityIki.this.getTarget() != null && EntityIki.this.getTarget().isAlive();
      }
      @Override
      public void start() {
         LivingEntity entitylivingbase = EntityIki.this.getTarget();
         if (entitylivingbase != null) {
            Vector3d vec3d = entitylivingbase.getEyePosition(1.0F);
            EntityIki.this.moveControl.setWantedPosition(vec3d.x, entitylivingbase.getY() + 7.0D, vec3d.z, 0.2D);
            EntityIki.this.setCharging(true);
         }
      }
      @Override
      public void stop() {
         EntityIki.this.setCharging(false);
      }
      @Override
      public void tick() {
         LivingEntity entitylivingbase = EntityIki.this.getTarget();
         if (entitylivingbase != null && entitylivingbase.isAlive()) {
            if (EntityIki.this.getBoundingBox().intersects(entitylivingbase.getBoundingBox())) {
               EntityIki.this.doHurtTarget(entitylivingbase);
               EntityIki.this.setCharging(false);
            } else {
               double d0 = EntityIki.this.distanceToSqr(entitylivingbase);
               Vector3d vec3d = entitylivingbase.getEyePosition(1.0F);
               EntityIki.this.moveControl.setWantedPosition(vec3d.x, entitylivingbase.getY() + 7.0D, vec3d.z, 9.0D > d0 ? 1.0D : 1.1D);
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
         if (this.ccc >= 20) {
            this.ccc = 0;
            LivingEntity target = this.parent.getTarget();
            if (target != null) {
               if (!target.isOnGround()) {
                  this.ccc = 10;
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
         int count = this.parent.level.getEntitiesOfClass(EntityAta.class, this.parent.getBoundingBox().inflate(128.0D)).size();
         LivingEntity target = this.parent.getTarget();
         if (target == null) {
            return;
         }
         if (SRPConfig.worldGnatCap > count) {
            EntityAta out = new EntityAta(this.parent.level);
            out.copyPosition(this.parent);
            this.parent.level.addFreshEntity(out);
            SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.parent.getX(), this.parent.getY(), this.parent.getZ(), 0.5F, 0.5F, (byte) 10));
         } else {
            if (target.getY() > this.parent.getY()) {
               return;
            }
            EntityBomb bomb = new EntityBomb(this.parent.level, this.parent, false);
            bomb.copyPosition(this.parent);
            bomb.setFuse(60);
            bomb.setStren(0.0F);
            bomb.setSkin(1);
            ModifiableAttributeInstance dmgAttr = this.parent.getAttribute(Attributes.ATTACK_DAMAGE);
            bomb.setDamage(dmgAttr != null ? (float) dmgAttr.getBaseValue() : 1.0F, 2);
            bomb.xRot -= -20.0F;
            this.parent.level.addFreshEntity(bomb);
            bomb.updateSTR();
            SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.parent.getX(), this.parent.getY(), this.parent.getZ(), 0.5F, 0.5F, (byte) 10));
         }
      }
   }
   private EntityHitbox back;
}