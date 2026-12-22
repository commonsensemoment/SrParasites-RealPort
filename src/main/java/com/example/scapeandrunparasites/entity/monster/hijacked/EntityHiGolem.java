package com.example.scapeandrunparasites.entity.monster.hijacked;

import com.example.scapeandrunparasites.entity.EntityBody;
import com.example.scapeandrunparasites.entity.EntityDamage;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPHijacked;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.network.MsgQlipShake;
import com.example.scapeandrunparasites.network.SRPNetwork;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import javax.annotation.Nonnull;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityHiGolem extends EntityPHijacked implements EntityBodyParts {

   public EntityHiGolem(EntityType<? extends EntityHiGolem> type, World worldIn) {
      super(type, worldIn);
      this.type = 11;
      this.maxUpStep = 1.0F;
      this.chargeFlag = false;
      this.leftTendril = new EntityBody(this, 0.1F, 0.1F, 1.0F, 0.0F, 0.0F, 1, 1, true);
   }

   public EntityHiGolem(World worldIn) {
      this(SRPEntities.HI_GOLEM.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 301;
   }

   @Override
   public int canSpawnByIDData() {
      return SRPConfigMobs.higolemCanSpawnAssimilatedNat;
   }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.08));
      this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, (double)1.5F, 3, 20, 0));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, (double)1.5F, false, (double)0.0F));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
      this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 1, 16));
      this.goalSelector.addGoal(2, new EntityAISkill(this, 100, 32, 3, true, 1, true));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.HIGOLEM_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.HIGOLEM_ARMOR)
              .add(Attributes.MOVEMENT_SPEED, 0.2725D)
              .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.HIGOLEM_KD_RESISTANCE)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.HIGOLEM_ATTACK_DAMAGE)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.infectedFollow);
   }

   public void aiStep() {
      super.aiStep();
      this.leftTendril.tick();
      if (this.srpTicks == 10 && !this.level.isClientSide && this.func_184188_bt().size() == 0 && this.chargeFlag && this.positi == null) {
         this.leftTendril.setBodySize(0.1F, 0.1F);
         this.chargeFlag = false;
         this.level.broadcastEntityEvent(this, (byte)22);
      }

   }

   protected void handleParasiteStatus() {
      int k = this.getParasiteStatus();
      if (this.getAttackCooldownAni() != 0 || k == 1 || k == 2 || k == 3) {
         if (this.getAttackCooldownAni() != 0) {
            int i = this.getAttackCooldownAni() - 1;
            this.setAttackCooldownAni(i);
         }

         if (k == 1 || k == 2 || k == 3) {
            if (this.getTarget() != null) {
               if (!this.getTarget().isAlive()) {
                  this.setTarget((LivingEntity)null);
                  this.setParasiteStatus(0);
               } else if (this.positi == null) {
                  this.setParasiteStatus(Math.min(k, 1));
               }
            } else {
               this.setParasiteStatus(0);
               this.setTarget((LivingEntity)null);
            }
         }
      }

   }

   public void func_184232_k(Entity passenger) {
      if (this.func_184196_w(passenger)) {
         this.yHeadRot = this.lockedHeadYaw;
         if (this.chargeFlag) {
            this.leftTendril.setBodySize(1.2F, 2.8F);
         }

         if (!this.level.isClientSide) {
            this.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 20, 200, false, false));
            if (this.srpTicks == 10 && this.positi == null) {
               if (passenger instanceof PlayerEntity) {
                  PlayerEntity player = (PlayerEntity)passenger;
                  SRPNetwork.CHANNEL.sendTo(new MsgQlipShake(250, 0, true, false, 4.0F), (ServerPlayerEntity)player);
                  if (player.abilities.invulnerable) {
                     return;
                  }
               }

               this.doHurtTarget(passenger);
               this.attackEntityAsMobMinimum((LivingEntity)passenger, this.getMiniDamage() * 5.0F);
            }
         }

         Vector3d vec3d = this.func_174806_f(this.xRot, this.yHeadRot);
         passenger.xd = (double)0.0F;
         passenger.zd = (double)0.0F;
         passenger.setPos(this.getX() + vec3d.x * (double)1.5F, this.getY() + (double)this.getStandingEyeHeight(), this.getZ() + vec3d.z * (double)1.5F);
      }

   }

   public boolean attackEntityBodyFrom(DamageSource source, float amount, int id, boolean notify) {
      return this.hurt(source, amount);
   }

   public void setBodyPartDead(int id) {
      if (this.leftTendril.getId() == id) {
         this.level.remove(this.leftTendril);
      }

   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag) {
      }

      return flag;
   }

   public void remove() {
      if (this.leftTendril != null) {
         this.level.remove(this.leftTendril);
      }

      super.remove();
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 1.73F;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.HIGOLEM_GROWL.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SRPSounds.HIGOLEM_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.HIGOLEM_DEATH.get();
   }

   protected void playStepSound(BlockPos pos, Block blockIn) {
      this.playSound(SoundEvents.IRON_GOLEM_STEP, 0.15F, 1.0F);
   }

   @OnlyIn(Dist.CLIENT)
   public void handleEntityEvent(byte id) {
      if (id == 11) {
         this.chargeFlag = true;
      } else if (id == 22) {
         this.chargeFlag = false;
         this.leftTendril.setBodySize(0.1F, 0.1F);
      } else if (id == 100) {
         for(int i = 0; i <= 1; ++i) {
            this.spawnParticles(ParticleTypes.FLAME);
         }
      } else {
         super.handleEntityEvent(id);
      }

   }

   public boolean getFinished(byte attID) {
      switch (attID) {
         case 1:
            return this.skillCharge;
         default:
            return super.getFinished(attID);
      }
   }

   public void setFinished(byte attID, boolean in) {
      switch (attID) {
         case 1:
            this.skillCharge = in;
            return;
         default:
            super.setFinished(attID, in);
      }
   }

   public void doSpecialSkill(byte id) {
      switch (id) {
         case 1:
            this.charge();
            return;
         default:
            super.doSpecialSkill(id);
      }
   }

   private void charge() {
      ++this.attacking;
      this.miniCapA = true;
      if (this.positi != null) {
         this.chargeMoving();

         for(LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)2.0F, (double)0.0F, (double)2.0F))) {
            if (mob != this && !(mob instanceof EntityParasiteBase) && mob != this.getTarget()) {
               float f = (float)MathHelper.atan2(mob.getZ() - this.getZ(), mob.getX() - this.getX());
               EntityDamage damage = new EntityDamage(this.level, mob.getX(), mob.getY(), mob.getZ(), f, this, 1.0F, false, 0.5F);
               this.level.addFreshEntity(damage);
            }
         }

         this.skillBreakBlocks();
         if (!this.onGround) {
            this.xd *= 0.7;
            this.zd *= 0.7;
         }
      } else {
         if (this.attacking < 20) {
            this.level.broadcastEntityEvent(this, (byte)100);
            if (this.attacking == 2) {
               float v = (this.random.nextFloat() - this.random.nextFloat()) * 0.4F + 2.0F;
               this.playSound(this.getHurtSound(DamageSource.GENERIC), 4.0F, v);
            }

            LivingEntity entitylivingbase = this.getTarget();
            if (entitylivingbase == null || !this.onGround || this.isInWater() || entitylivingbase.getY() > this.getY() + (double)3.0F) {
               this.skillCharge = true;
               this.attacking = 0;
               this.miniCapA = false;
               this.setParasiteStatus(0);
               return;
            }

            if (!entitylivingbase.isAlive() || !this.func_184188_bt().isEmpty()) {
               this.skillCharge = true;
               this.attacking = 0;
               this.miniCapA = false;
               this.setParasiteStatus(0);
               return;
            }

            if (this.attacking <= 19) {
               double dis = (double)this.distanceTo(entitylivingbase);
               this.setParasiteStatus(3);
               this.getNavigation().stop();
            }
         }

         if (this.attacking == 20) {
            this.positi = this.getChargeDestination(this.getTarget(), (double)0.5F);
            this.chargeFlag = true;
            this.level.broadcastEntityEvent(this, (byte)11);
         }

         if (this.attacking >= 60 && this.getX() == this.xo && this.getZ() == this.zo) {
            this.attacking = 0;
            this.miniCapA = false;
            this.skillCharge = true;
            this.setParasiteStatus(1);
         }
      }

   }

   private BlockPos getChargeDestination(Entity target, double distance) {
      double d0 = this.distanceToSqr(target);
      if (target != this) {
         this.timeGrab = (int)this.distanceTo(target);
      }

      if ((!(d0 < (double)9.0F) && !(d0 >= (double)256.0F) || target == this) && (this.canSee(target) || target == this)) {
         if (target.getY() > this.getY() + (double)2.0F) {
            return null;
         } else {
            Vector3d lookVec = target.getViewVector(1.0F);
            double startX = target.getX();
            double startY = target.getY() + (double)target.getStandingEyeHeight();
            double startZ = target.getZ();
            Vector3d startVec = new Vector3d(startX, startY, startZ);
            Vector3d destVec = startVec.add(lookVec.scale(distance));
            int bon = 1;
            this.lockedHeadYaw = this.yHeadRot;
            return new BlockPos(destVec.x * (double)bon, destVec.y, destVec.z * (double)bon);
         }
      } else {
         return null;
      }
   }

   private void chargeMoving() {
      this.yHeadRot = this.lockedHeadYaw;
      this.setParasiteStatus(3);
      ++this.positicool;
      double str = 0.35;
      double deltaX = (double)this.positi.getX() - this.getX();
      double deltaY = (double)this.positi.getY() - this.getY();
      double deltaZ = (double)this.positi.getZ() - this.getZ();
      double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
      if (distance != (double)0.0F) {
         deltaX /= distance;
         double var10000 = deltaY / distance;
         deltaZ /= distance;
         this.xd += deltaX * str;
         this.zd += deltaZ * str;
         this.lookAt((double)this.positi.getX(), (double)this.positi.getY(), (double)this.positi.getZ());
         if (this.getTarget() != null && this.distanceToSqr(this.getTarget()) <= (double)9.0F && this.func_184188_bt().isEmpty()) {
            this.getTarget().func_184205_a(this, true);
            if (this.getTarget() instanceof ServerPlayerEntity) {
               PlayerEntity player = (PlayerEntity)this.getTarget();
               SRPNetwork.CHANNEL.sendTo(new MsgQlipShake(2500, 0, true, false, 4.0F), (ServerPlayerEntity)player);
            }
         }

         if (this.positicool == 2) {
            this.positi = this.getChargeDestination(this, (double)1000.0F);
         }

         if (this.positicool > this.timeGrab + 50) {
            this.positi = null;
            this.positicool = 0;
         }

      }
   }
   private EntityBody leftTendril;
   private int attacking;
   private float lockedHeadYaw = 0.0F;
   private boolean skillCharge;
   private BlockPos positi;
   private int positicool;
   public boolean chargeFlag;
   private int timeGrab;
}
