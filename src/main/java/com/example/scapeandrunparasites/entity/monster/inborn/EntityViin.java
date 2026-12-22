package com.example.scapeandrunparasites.entity.monster.inborn;

import net.minecraftforge.fml.network.PacketDistributor;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightAttack;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanFly;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.network.SRPPacketParticle;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.function.Predicate;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

public class EntityViin extends EntityParasiteBase implements EntityCanFly {
   private int lifespan = 0;
   protected static final DataParameter<Byte> VEX_FLAGS;

   public EntityViin(EntityType<? extends EntityViin> type, World worldIn) {
      super(type, worldIn);
      this.moveControl = new AIMoveControl(this);
      this.type = 5;
      this.lifespan = 0;
      this.goalSelector.removeGoal(this.folow);
      this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, true, false, (Predicate)null, SRPConfig.pureSneakPen, SRPConfig.pureInviPen));
      if (SRPConfig.mobattacking) {
         this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, true, false, new Predicate<MobEntity>() {
            public boolean apply(@Nullable MobEntity entity) {
               return !(entity instanceof WaterMobEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
            }
         }, SRPConfig.pureSneakPen, SRPConfig.pureInviPen));
      }

      this.attackSpeedT = 6;
   }
   
   public EntityViin(World worldIn) {
      this(SRPEntities.VIIN.get(), worldIn);
   }

   public int getParasiteIDRegister() {
      return 334;
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(4, new AIChargeAttack());
      this.goalSelector.addGoal(6, new AIMoveRandom());
      this.goalSelector.addGoal(3, new EntityAIFlightAttack(this, SRPConfig.adaptedFollow));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, false, new Class[0]));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
   }

   public void aiStep() {
      super.aiStep();
      ++this.lifespan;
      if (this.lifespan > 1200) {
         SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.getX(), this.getY(), this.getZ(), 0.5F, 0.5F, (byte)11));
         this.remove();
      }

   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes();
   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      return false;
   }

   protected void doPush(Entity entityIn) {
      super.doPush(entityIn);
      if (entityIn == this.getTarget()) {
         LivingEntity target = (LivingEntity)entityIn;
         if (target.getHealth() <= target.getMaxHealth() * SRPConfigSystems.hijackHealth) {
            if (!ParasiteEventEntity.convertEntityFeral((LivingEntity)entityIn, entityIn.getEntityData(), true, SRPConfigSystems.COTHVictimParasite) && !ParasiteEventEntity.hijackEntity((LivingEntity)entityIn, SRPConfigSystems.HIJACKVictimParasite)) {
               entityIn.hurt(DamageSource.mobAttack(this), (float)this.getAttribute(Attributes.ATTACK_DAMAGE).getValue());
               SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.getX(), this.getY(), this.getZ(), 0.5F, 0.5F, (byte)10));
            } else {
               SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.getX(), this.getY(), this.getZ(), 0.5F, 0.5F, (byte)11));
               SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.getX(), this.getY(), this.getZ(), 0.5F, 0.5F, (byte)11));
            }
         } else {
            entityIn.hurt(DamageSource.mobAttack(this), (float)this.getAttribute(Attributes.ATTACK_DAMAGE).getValue());
            SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.getX(), this.getY(), this.getZ(), 0.5F, 0.5F, (byte)10));
         }

         SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.getX(), this.getY(), this.getZ(), 0.5F, 0.5F, (byte)10));
         SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.getX(), this.getY(), this.getZ(), 0.5F, 0.5F, (byte)10));
         SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.getX(), this.getY(), this.getZ(), 0.5F, 0.5F, (byte)10));
         SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), (LivingEntity)entityIn, 120, 2);
         this.playSound(SRPSounds.BUTHOL_BOOM.get(), 0.4F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
         this.remove();
      }

   }

   protected void tickDeath() {
      SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.getX(), this.getY(), this.getZ(), 0.5F, 0.5F, (byte)10));
      this.remove();
   }

   public void killed(LivingEntity entityLivingIn) {
   }

   public void causeFallDamage(float distance, float damageMultiplier) {
   }

   public double getPassengersRidingOffset() {
      return (double)(this.height * 0.5F);
   }

   public float getStandingEyeHeight() {
      return 0.8F;
   }

   protected boolean onDeathDislo(DamageSource cause) {
      return false;
   }

   public void tick() {
      super.tick();
      this.setNoGravity(true);
   }

   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.MOBSILENCE.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SRPSounds.MOBSILENCE.get();
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.MOBSILENCE.get();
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

   public boolean isCharging() {
      return this.getVexFlag(1);
   }

   public void setCharging(boolean charging) {
      this.setVexFlag(1, charging);
   }

   static {
      VEX_FLAGS = EntityDataManager.defineId(EntityViin.class, DataSerializers.BYTE);
   }

   class AIMoveControl extends MovementController {
      public AIMoveControl(EntityViin vex) {
         super(vex);
      }

      public void tick() {
         if (this.operation == Action.MOVE_TO) {
            double d0 = this.wantedX - EntityViin.this.getX();
            double d1 = this.wantedY - EntityViin.this.getY();
            double d2 = this.wantedZ - EntityViin.this.getZ();
            double d3 = d0 * d0 + d1 * d1 + d2 * d2;
            d3 = (double)MathHelper.sqrt(d3);
            if (d3 < EntityViin.this.getBoundingBox().getSize()) {
               this.operation = Action.WAIT;
               EntityViin var10000 = EntityViin.this;
               var10000.xd *= (double)0.5F;
               var10000 = EntityViin.this;
               var10000.yd *= (double)0.5F;
               var10000 = EntityViin.this;
               var10000.zd *= (double)0.5F;
            } else {
               EntityViin var16 = EntityViin.this;
               var16.xd += d0 / d3 * 0.05 * this.speedModifier;
               var16 = EntityViin.this;
               var16.yd += d1 / d3 * 0.05 * this.speedModifier;
               var16 = EntityViin.this;
               var16.zd += d2 / d3 * 0.05 * this.speedModifier;
               if (EntityViin.this.getTarget() == null) {
                  EntityViin.this.yRot = -((float)MathHelper.atan2(EntityViin.this.xd, EntityViin.this.zd)) * (180F / (float)Math.PI);
                  EntityViin.this.yBodyRot = EntityViin.this.yRot;
               } else {
                  double d4 = EntityViin.this.getTarget().getX() - EntityViin.this.getX();
                  double d5 = EntityViin.this.getTarget().getZ() - EntityViin.this.getZ();
                  EntityViin.this.yRot = -((float)MathHelper.atan2(d4, d5)) * (180F / (float)Math.PI);
                  EntityViin.this.yBodyRot = EntityViin.this.yRot;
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
         return !EntityViin.this.getMoveControl().hasWanted() && EntityViin.this.random.nextInt(7) == 0;
      }

      public boolean canContinueToUse() {
         return false;
      }

      public void tick() {
         BlockPos blockpos = new BlockPos(EntityViin.this);

         for(int i = 0; i < 3; ++i) {
            BlockPos blockpos1 = blockpos.offset(EntityViin.this.random.nextInt(15) - 7, EntityViin.this.random.nextInt(11) - 5, EntityViin.this.random.nextInt(15) - 7);
            if (EntityViin.this.level.isEmptyBlock(blockpos1)) {
               EntityViin.this.moveControl.setWantedPosition((double)blockpos1.getX() + (double)0.5F, (double)blockpos1.getY() + (double)0.5F, (double)blockpos1.getZ() + (double)0.5F, (double)0.25F);
               if (EntityViin.this.getTarget() == null) {
                  EntityViin.this.getLookControl().setLookAt((double)blockpos1.getX() + (double)0.5F, (double)blockpos1.getY() + (double)0.5F, (double)blockpos1.getZ() + (double)0.5F, 180.0F, 20.0F);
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
         if (EntityViin.this.getTarget() != null && !EntityViin.this.getMoveControl().hasWanted() && EntityViin.this.random.nextInt(7) == 0) {
            return EntityViin.this.distanceToSqr(EntityViin.this.getTarget()) > (double)1.0F;
         } else {
            return false;
         }
      }

      public boolean canContinueToUse() {
         return EntityViin.this.getMoveControl().hasWanted() && EntityViin.this.isCharging() && EntityViin.this.getTarget() != null && EntityViin.this.getTarget().isAlive();
      }

      public void start() {
         LivingEntity entitylivingbase = EntityViin.this.getTarget();
         Vector3d vec3d = entitylivingbase.getEyePosition(1.0F);
         EntityViin.this.moveControl.setWantedPosition(vec3d.x, vec3d.y, vec3d.z, (double)2.0F);
         EntityViin.this.setCharging(true);
      }

      public void stop() {
         EntityViin.this.setCharging(false);
      }

      public void tick() {
         LivingEntity entitylivingbase = EntityViin.this.getTarget();
         if (entitylivingbase != null && entitylivingbase.isAlive()) {
            if (EntityViin.this.getBoundingBox().intersects(entitylivingbase.getBoundingBox())) {
               EntityViin.this.doHurtTarget(entitylivingbase);
               EntityViin.this.setCharging(false);
            } else {
               double d0 = EntityViin.this.distanceToSqr(entitylivingbase);
               if (d0 < (double)9.0F) {
                  Vector3d vec3d = entitylivingbase.getEyePosition(1.0F);
                  EntityViin.this.moveControl.setWantedPosition(vec3d.x, vec3d.y, vec3d.z, (double)2.0F);
               }
            }
         }

      }
   }
}
