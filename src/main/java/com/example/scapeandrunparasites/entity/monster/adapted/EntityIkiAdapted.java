package com.example.scapeandrunparasites.entity.monster.adapted;

import net.minecraftforge.fml.network.PacketDistributor;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightAttack;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightLimits;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanFly;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanShoot;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPAdapted;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.crude.EntityLesh;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityViin;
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
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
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

public class EntityIkiAdapted extends EntityPAdapted implements EntityCanShoot, EntityCanFly {
   protected static final DataParameter<Byte> VEX_FLAGS;
   private int count;

   public EntityIkiAdapted(EntityType<? extends EntityIkiAdapted> type, World worldIn) {
      super(type, worldIn);
      this.moveControl = new AIMoveControl(this);
      this.setNoGravity(true);
      this.goalSelector.removeGoal(this.folow);
      this.borderOrb = -1;
      this.noCulling = true;
      if (SRPConfigMobs.emanaMaxY != 256) {
         this.goalSelector.addGoal(3, new EntityAIFlightLimits(this, SRPConfigMobs.emanaMaxY, true));
      }

   }
   
   public EntityIkiAdapted(World worldIn) {
      this(SRPEntities.IKIADAPTED.get(), worldIn);
   }

   public int getParasiteIDRegister() {
      return 92;
   }

   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.AIKI_GROWL.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.AIKI_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.AIKI_DEATH.get();
   }

   protected void registerGoals() {
      super.registerGoals();
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(3, new EntityAIFlightAttack(this, SRPConfig.adaptedFollow));
      this.goalSelector.addGoal(5, new AIBomb(this));
      this.goalSelector.addGoal(7, new AIMoveRandom());
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes();
   }

   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide) {
         if (this.srpTicks == 10) {
            if (this.onGround && !this.level.isClientSide) {
               this.moveControl.setWantedPosition(this.getX(), this.getY() + (double)5.0F, this.getZ(), (double)0.5F);
            }

            if ((this.level.getBlockState(this.blockPosition().below(1)).getBlock() != Blocks.AIR || this.level.getBlockState(this.blockPosition().below(2)).getBlock() != Blocks.AIR) && this.getTarget() != null) {
               this.yd = (double)0.5F;
            }
         }
      } else if (this.random.nextInt(25) == 0) {
         for(int i = 0; i <= 20; ++i) {
            if (i % 5 == 0) {
               this.spawnParticlesGoreMouth(SRPEnumParticle.GSPLASH, 0, -1, -1, 0.2, (double)0.0F);
            }
         }
      }

   }

   public void tick() {
      super.tick();
      this.setNoGravity(true);
   }

   public void causeFallDamage(float distance, float damageMultiplier) {
   }

   public float getStandingEyeHeight() {
      return 0.7F;
   }

   public void die(DamageSource cause) {
      if (!this.level.isClientSide) {
         if (!SRPConfigWorld.coloniesActivated && !this.canChangeVariant) {
            super.die(cause);
         } else if (ParasiteEventWorld.numberofColonies(this.level) < 1 && !this.canChangeVariant) {
            super.die(cause);
         } else {
            ParasiteEventEntity.checkColony(this.level, cause, this);
            ParasiteEventEntity.spawnNext(this, new EntityLesh(this.level), true, false);
         }
      }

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
         pit = 1.5F;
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

   public void playProjSound() {
      ++this.count;
      if (this.count == 4) {
         this.level.broadcastEntityEvent(this, (byte)100);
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

   static {
      VEX_FLAGS = EntityDataManager.defineId(EntityIkiAdapted.class, DataSerializers.BYTE);
   }

   class AIMoveControl extends MovementController {
      public AIMoveControl(EntityIkiAdapted vex) {
         super(vex);
      }

      public void tick() {
         if (this.operation == Action.MOVE_TO) {
            double d0 = this.wantedX - EntityIkiAdapted.this.getX();
            double d1 = this.wantedY - EntityIkiAdapted.this.getY();
            double d2 = this.wantedZ - EntityIkiAdapted.this.getZ();
            double d3 = d0 * d0 + d1 * d1 + d2 * d2;
            d3 = (double)MathHelper.sqrt(d3);
            if (d3 < EntityIkiAdapted.this.getBoundingBox().getSize()) {
               this.operation = Action.WAIT;
               EntityIkiAdapted var10000 = EntityIkiAdapted.this;
               var10000.xd *= (double)0.5F;
               var10000 = EntityIkiAdapted.this;
               var10000.yd *= (double)0.5F;
               var10000 = EntityIkiAdapted.this;
               var10000.zd *= (double)0.5F;
            } else {
               EntityIkiAdapted var16 = EntityIkiAdapted.this;
               var16.xd += d0 / d3 * 0.05 * this.speedModifier;
               var16 = EntityIkiAdapted.this;
               var16.yd += d1 / d3 * 0.05 * this.speedModifier;
               var16 = EntityIkiAdapted.this;
               var16.zd += d2 / d3 * 0.05 * this.speedModifier;
               if (EntityIkiAdapted.this.getTarget() == null) {
                  EntityIkiAdapted.this.yRot = -((float)MathHelper.atan2(EntityIkiAdapted.this.xd, EntityIkiAdapted.this.zd)) * (180F / (float)Math.PI);
                  EntityIkiAdapted.this.yBodyRot = EntityIkiAdapted.this.yRot;
               } else {
                  double d4 = EntityIkiAdapted.this.getTarget().getX() - EntityIkiAdapted.this.getX();
                  double d5 = EntityIkiAdapted.this.getTarget().getZ() - EntityIkiAdapted.this.getZ();
                  EntityIkiAdapted.this.yRot = -((float)MathHelper.atan2(d4, d5)) * (180F / (float)Math.PI);
                  EntityIkiAdapted.this.yBodyRot = EntityIkiAdapted.this.yRot;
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
         return !EntityIkiAdapted.this.getMoveControl().hasWanted() && EntityIkiAdapted.this.random.nextInt(7) == 0;
      }

      public boolean canContinueToUse() {
         return false;
      }

      public void tick() {
         BlockPos blockpos = new BlockPos(EntityIkiAdapted.this);
         byte flag = 1;
         double speed = (double)0.5F;
         if (EntityIkiAdapted.this.getTarget() != null) {
            if (EntityIkiAdapted.this.distanceToSqr(EntityIkiAdapted.this.getTarget()) > (double)225.0F) {
               blockpos = new BlockPos(EntityIkiAdapted.this.getTarget());
               flag = 2;
               speed += (double)0.25F;
            } else if (EntityIkiAdapted.this.distanceToSqr(EntityIkiAdapted.this.getTarget()) < (double)36.0F) {
               blockpos = new BlockPos(EntityIkiAdapted.this.getTarget());
               flag = 3;
               speed += (double)0.25F;
            }
         }

         for(int i = 0; i < 3; ++i) {
            BlockPos blockpos1 = blockpos.offset(EntityIkiAdapted.this.random.nextInt(15) - 7, EntityIkiAdapted.this.random.nextInt(11) - 5, EntityIkiAdapted.this.random.nextInt(15) - 7);
            if (EntityIkiAdapted.this.level.isEmptyBlock(blockpos1)) {
               EntityIkiAdapted.this.moveControl.setWantedPosition((double)blockpos1.getX() + (double)0.5F, (double)blockpos1.getY() + (double)0.5F, (double)blockpos1.getZ() + (double)0.5F, speed);
               if (EntityIkiAdapted.this.getTarget() == null) {
                  EntityIkiAdapted.this.getLookControl().setLookAt((double)blockpos1.getX() + (double)0.5F, (double)blockpos1.getY() + (double)0.5F, (double)blockpos1.getZ() + (double)0.5F, 180.0F, 20.0F);
               }
               break;
            }
         }

      }
   }

   class AIChargeAttack extends Goal {
      public AIChargeAttack() {
         this.setFlags(1);
      }

      public boolean canUse() {
         if (EntityIkiAdapted.this.getTarget() != null && EntityIkiAdapted.this.random.nextInt(5) == 0) {
            return EntityIkiAdapted.this.distanceToSqr(EntityIkiAdapted.this.getTarget()) > (double)4.0F;
         } else {
            return false;
         }
      }

      public boolean canContinueToUse() {
         return EntityIkiAdapted.this.getMoveControl().hasWanted() && EntityIkiAdapted.this.isCharging() && EntityIkiAdapted.this.getTarget() != null && EntityIkiAdapted.this.getTarget().isAlive();
      }

      public void start() {
         LivingEntity entitylivingbase = EntityIkiAdapted.this.getTarget();
         Vector3d vec3d = entitylivingbase.getEyePosition(1.0F);
         EntityIkiAdapted.this.moveControl.setWantedPosition(vec3d.x, entitylivingbase.getY() + (double)7.0F, vec3d.z, 0.2);
         EntityIkiAdapted.this.setCharging(true);
      }

      public void stop() {
         EntityIkiAdapted.this.setCharging(false);
      }

      public void tick() {
         LivingEntity entitylivingbase = EntityIkiAdapted.this.getTarget();
         if (entitylivingbase != null && entitylivingbase.isAlive()) {
            if (EntityIkiAdapted.this.getBoundingBox().intersects(entitylivingbase.getBoundingBox())) {
               EntityIkiAdapted.this.doHurtTarget(entitylivingbase);
               EntityIkiAdapted.this.setCharging(false);
            } else {
               double d0 = EntityIkiAdapted.this.distanceToSqr(entitylivingbase);
               if (d0 < (double)9.0F) {
                  Vector3d vec3d = entitylivingbase.getEyePosition(1.0F);
                  EntityIkiAdapted.this.moveControl.setWantedPosition(vec3d.x, entitylivingbase.getY() + (double)7.0F, vec3d.z, (double)1.0F);
               } else {
                  Vector3d vec3d = entitylivingbase.getEyePosition(1.0F);
                  EntityIkiAdapted.this.moveControl.setWantedPosition(vec3d.x, entitylivingbase.getY() + (double)7.0F, vec3d.z, 1.1);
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

      public boolean canUse() {
         ++this.ccc;
         if (this.ccc >= 20) {
            this.ccc = 0;
            if (this.parent.getTarget() != null) {
               LivingEntity target = this.parent.getTarget();
               if (target.distanceToSqr(this.parent.getX(), target.getY(), this.parent.getZ()) < (double)256.0F) {
                  return true;
               }
            }
         }

         return false;
      }

      public void tick() {
         List<Entity> serverList = this.parent.level.field_72996_f;
         int count = 0;

         for(int x = 0; x < serverList.size(); ++x) {
            if (serverList.get(x) instanceof EntityViin) {
               ++count;
            }
         }

         if (count < SRPConfig.worldGnatCap) {
            EntityViin out = new EntityViin(this.parent.level);
            if (this.parent.getTarget() != null) {
               out.copyPosition(this.parent);
               this.parent.level.addFreshEntity(out);
               SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.parent.getX(), this.parent.getY(), this.parent.getZ(), 0.5F, 0.5F, (byte)10));
            }
         } else {
            EntityBomb bomb = new EntityBomb(this.parent.level, this.parent, false);
            if (this.parent.getTarget() != null) {
               if (this.parent.getTarget().getY() > this.parent.getY()) {
                  return;
               }

               bomb.copyPosition(this.parent);
               bomb.setFuse(60);
               bomb.setStren(0.0F);
               bomb.setSkin(1);
               bomb.setDamage((float)this.parent.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue(), 2);
               bomb.xRot -= -20.0F;
               this.parent.level.addFreshEntity(bomb);
               bomb.updateSTR();
               SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.parent.getX(), this.parent.getY(), this.parent.getZ(), 0.5F, 0.5F, (byte)10));
            }
         }

      }
   }
}
