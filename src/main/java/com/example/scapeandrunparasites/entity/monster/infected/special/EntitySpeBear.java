package com.example.scapeandrunparasites.entity.monster.infected.special;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeRangeSwitch;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanPullMobs;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPAssimara;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectilePullball;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.network.MsgQlipShake;
import com.example.scapeandrunparasites.network.SRPNetwork;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import javax.annotation.Nonnull;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;

public class EntitySpeBear extends EntityPAssimara implements EntityCanPullMobs {
   private static final DataParameter<Integer> TARGET_ENTITY;
   private LivingEntity targetedEntity;
   private int pulling;
   private boolean canPull;
   private boolean leapTo;
   private int border;
   private boolean skillpulling;

   public EntitySpeBear(EntityType<? extends EntitySpeBear> type, World worldIn) {
      super(type, worldIn);
      this.canModRender = 0;
      this.type = 14;
      this.goalSelector.removeGoal(this.folow);
      this.killcount = (double)-10.0F;
      this.maxUpStep = 1.0F;
      this.noCulling = true;
      this.canPull = true;
   }
   
   public EntitySpeBear(World worldIn) {
      this(SRPEntities.SPEBEAR.get(), worldIn);
   }

   public int getIDSpawn() {
      return 49;
   }

   public int getParasiteIDRegister() {
      return 330;
   }

   public int canSpawnByIDData() {
      return SRPConfigMobs.infbearCanSpawnAssimilatedNat;
   }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.08));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.2, false, (double)0.0F));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
      this.goalSelector.addGoal(2, new EntityAISkill(this, 40, 300, 5, true, 1, true));
      this.goalSelector.addGoal(6, new EntityAIAttackMeleeRangeSwitch(this, 5.0F, true));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(TARGET_ENTITY, 0);
   }

   public void onSyncedDataUpdated(DataParameter<?> key) {
      super.onSyncedDataUpdated(key);
      if (TARGET_ENTITY.equals(key)) {
         this.targetedEntity = null;
      }

   }

   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide) {
         if (!this.canPull) {
            --this.pulling;
            if (this.pulling == 0) {
               this.canPull = true;
            }
         }

         if (this.getTarget() != null) {
            if (!this.getTarget().isAlive()) {
               this.setTarget((LivingEntity)null);
               this.setTargetedEntity(0);
            } else if (this.canSee(this.getTarget()) && this.distanceToSqr(this.getTarget()) > (double)0.0F && this.canPull && this.getTargetedEntity() != null) {
               this.getTarget().addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 20, 1, false, false));
               this.getTarget().addEffect(new EffectInstance(Effects.DIG_SLOWDOWN, 20, 1, false, false));
               this.getLookControl().setLookAt(this.getTargetedEntity(), 30.0F, 30.0F);
               if (this.srpTicks == 5 || this.srpTicks == 15) {
                  this.lookAt(this.getTargetedEntity());
               }

               this.attackEntityAsMobMinimum(this.getTarget(), 0.01F);
               this.setParasiteStatus(3);
               if (this.srpTicks == 10 && this.getTarget() instanceof ServerPlayerEntity) {
                  SRPNetwork.CHANNEL.sendTo(new MsgQlipShake(250, 0, true, false, 4.0F), (ServerPlayerEntity)this.getTarget());
               }

               ++this.pulling;
               if (this.pulling > 200) {
                  this.setTargetedEntity(0);
                  this.canPull = false;
               }
            } else {
               this.setTargetedEntity(0);
            }
         } else {
            this.setTargetedEntity(0);
         }
      }

      this.jumping = false;
      if (this.getTargetedEntity() != null && this.distanceToSqr(this.getTargetedEntity()) > (double)0.0F) {
         LivingEntity target = this.getTargetedEntity();
         target.stopRiding();
         double str = 0.3;
         double deltaX = this.getX() - target.getX();
         double deltaY = this.getY() - target.getY();
         double deltaZ = this.getZ() - target.getZ();
         str = 0.1;
         double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
         if (distance == (double)0.0F) {
            return;
         }

         deltaX /= distance;
         deltaY /= distance;
         deltaZ /= distance;
         target.xd += deltaX * str;
         target.yd += deltaY * str;
         target.zd += deltaZ * str;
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
               } else if (!this.canPull) {
                  this.setParasiteStatus(Math.min(k, 2));
               }
            } else {
               this.setParasiteStatus(0);
               this.setTarget((LivingEntity)null);
            }
         }
      }

   }

   public void setTargetedEntity(int entityId) {
      if (this.canPull || entityId == 0) {
         this.pulling = 0;
         this.canPull = true;
         this.entityData.set(TARGET_ENTITY, entityId);
      }
   }

   public boolean hasTargetedEntity() {
      if (!this.canPull) {
         return false;
      } else {
         return (Integer)this.entityData.get(TARGET_ENTITY) != 0;
      }
   }

   public LivingEntity getTargetedEntity() {
      if (!this.hasTargetedEntity()) {
         return null;
      } else if (this.level.isClientSide) {
         if (this.targetedEntity != null) {
            return this.targetedEntity;
         } else {
            Entity entity = this.level.getEntity((Integer)this.entityData.get(TARGET_ENTITY));
            if (entity instanceof LivingEntity) {
               this.targetedEntity = (LivingEntity)entity;
               return this.targetedEntity;
            } else {
               return null;
            }
         }
      } else {
         return this.getTarget();
      }
   }

   public void setPStatus(int in) {
      this.setParasiteStatus(in);
   }

   public void setPullingMobEffects(LivingEntity mob) {
      mob.addEffect(new EffectInstance(Effects.WEAKNESS, 60, 1, false, false));
   }

   public int getAcceleration() {
      return 1;
   }

   public boolean checkAttackTarget(LivingEntity check) {
      return this.getTarget() == check;
   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag && this.random.nextDouble() < (double)SRPConfig.infectedBleedingChance && entityIn instanceof LivingEntity) {
         SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), (LivingEntity)entityIn, 100, 0);
      }

      return flag;
   }

   public float getStandingEyeHeight() {
      return 1.3F;
   }

   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.INFECTEDBEAR_GROWL.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SRPSounds.INFECTEDBEAR_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.INFECTEDBEAR_DEATH.get();
   }

   protected SoundEvent getStepSound() {
      return SoundEvents.ZOMBIE_VILLAGER_STEP;
   }

   protected void playStepSound(BlockPos pos, Block blockIn) {
      this.playSound(this.getStepSound(), 0.15F, 1.0F);
   }

   public ILivingEntityData finalizeSpawn(DifficultyInstance difficulty, ILivingEntityData livingdata) {
      ILivingEntityData floo = super.finalizeSpawn(difficulty, livingdata);
      return floo;
   }

   public boolean getFinished(byte attID) {
      switch (attID) {
         case 1:
            return this.skillpulling;
         default:
            return super.getFinished(attID);
      }
   }

   public void setFinished(byte attID, boolean in) {
      switch (attID) {
         case 1:
            this.skillpulling = in;
            return;
         default:
            super.setFinished(attID, in);
      }
   }

   public void doSpecialSkill(byte id) {
      switch (id) {
         case 1:
            this.pullingE();
            return;
         default:
            super.doSpecialSkill(id);
      }
   }

   private void pullingE() {
      if (this.onGround && this.canPull) {
         if (this.hasTargetedEntity()) {
            this.skillpulling = true;
            this.border = 0;
         } else {
            this.setParasiteStatus(11);
            this.getNavigation().stop();
            if (this.border == 0) {
            }

            if (this.border <= 2) {
            }

            if (this.tickCount % 20 == 0) {
               ++this.border;
               if (this.getTarget() == null) {
                  this.skillpulling = true;
                  this.setParasiteStatus(0);
                  this.border = 0;
               } else if (!this.canSee(this.getTarget())) {
                  this.skillpulling = true;
                  this.setParasiteStatus(0);
                  this.border = 0;
               } else {
                  this.lookAt(this.getTarget());
                  LivingEntity entitylivingbase = this.getTarget();
                  Vector3d vec3d = this.getViewVector(1.0F);
                  double d2 = entitylivingbase.getX() - (this.getX() + vec3d.x);
                  double d4 = entitylivingbase.getZ() - (this.getZ() + vec3d.z);
                  double d3 = this.getTarget().getBoundingBox().minY + (double)(this.getTarget().height / 4.0F) - ((double)0.0F + this.getY() + (double)(this.height / 2.0F));
                  EntityProjectilePullball entitylargefireball = new EntityProjectilePullball(this.level, this, d2, d3, d4);
                  entitylargefireball.getX() = this.getX() + vec3d.x;
                  entitylargefireball.getY() = this.getY() + (double)this.getStandingEyeHeight() - 0.2;
                  entitylargefireball.getZ() = this.getZ() + vec3d.z;
                  this.level.addFreshEntity(entitylargefireball);
                  if (this.border > 6) {
                     this.skillpulling = true;
                     this.setParasiteStatus(0);
                     this.border = 0;
                     this.pulling = 60;
                  }

               }
            }
         }
      } else {
         this.skillpulling = true;
         this.setParasiteStatus(0);
         this.border = 0;
      }
   }

   public void resetPullSkill() {
      this.skillpulling = true;
      this.border = 0;
   }

   static {
      TARGET_ENTITY = EntityDataManager.defineId(EntitySpeBear.class, DataSerializers.INT);
   }
}
