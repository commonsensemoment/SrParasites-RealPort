package com.example.scapeandrunparasites.entity.monster.crude;

import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.EntityBody;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightAttack;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightLimits;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanPullMobs;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectilePullball;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

public class EntityLeer extends EntityParasiteBase implements EntityCanPullMobs {
   protected static final DataParameter<Byte> VEX_FLAGS;
   private static final DataParameter<Integer> TARGET_ENTITY;
   private static final DataParameter<Integer> TARGET_ENTITY1;
   private static final DataParameter<Integer> TARGET_ENTITY2;
   private LivingEntity targetedEntity;
   private ArrayList<DataParameter<Integer>> tracking = new ArrayList();
   private int pulling;
   private EntityBody head;
   private int border;
   private boolean skillpulling;

   public EntityLeer(EntityType<? extends EntityLeer> type, World worldIn) {
      super(type, worldIn);
      this.moveControl = new AIMoveControl(this);
      this.setNoGravity(true);
      this.tracking.add(TARGET_ENTITY);
      this.tracking.add(TARGET_ENTITY1);
      this.tracking.add(TARGET_ENTITY2);
      if (SRPConfigMobs.ombooMaxY != 256) {
         this.goalSelector.addGoal(3, new EntityAIFlightLimits(this, SRPConfigMobs.ombooMaxY, true));
      }

      this.head = new EntityBody(this, 2.6F, 2.5F, 1.0F, 0.0F, 7.5F, -1, 1, false, 0.2F);
      this.noCulling = true;
   }
   
   public EntityLeer(World worldIn) {
      this(SRPEntities.LEER.get(), worldIn);
   }

   public int getParasiteIDRegister() {
      return 328;
   }

   protected void registerGoals() {
      super.registerGoals();
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(3, new EntityAIFlightAttack(this, SRPConfig.pureFollow));
      this.goalSelector.addGoal(2, new EntityAISkill(this, 40, 300, 7, true, 1, true));
      this.goalSelector.addGoal(6, new AIMoveRandom());
      this.goalSelector.addGoal(4, new EntityAIFlightLimits(this, 5, false));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes();
   }

   public void aiStep() {
      super.aiStep();
      this.head.tick();
      if (!this.level.isClientSide) {
         if (this.onGround) {
            this.moveControl.setWantedPosition(this.getX(), this.getY() + (double)5.0F, this.getZ(), (double)0.5F);
         }

         if (this.srpTicks == 10 && (this.level.getBlockState(this.blockPosition().below(1)).getBlock() != Blocks.AIR || this.level.getBlockState(this.blockPosition().below(2)).getBlock() != Blocks.AIR) && this.getTarget() != null) {
            this.yd = (double)0.5F;
         }

         if (this.hasTargetedEntity()) {
            this.yd = -0.01;
            this.noActionTime = 0;

            for(LivingEntity entitylivingbase : this.getTargetedEntityVictims()) {
               double dis = this.distanceToSqr(entitylivingbase);
               if (this.canSee(entitylivingbase) && dis > (double)0.0F) {
                  entitylivingbase.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 20, 3, false, false));
                  entitylivingbase.addEffect(new EffectInstance(Effects.DIG_SLOWDOWN, 20, 3, false, false));
                  this.setParasiteStatus(3);
                  ++this.pulling;
                  if (this.pulling > 600) {
                     this.setParasiteStatus(2);
                     this.setTargetedEntity(0, entitylivingbase);
                  }

                  if (dis < (double)4.0F) {
                     this.doHurtTarget(entitylivingbase);
                  }
               } else {
                  this.setParasiteStatus(2);
                  this.setTargetedEntity(0, entitylivingbase);
               }
            }
         } else {
            this.setParasiteStatus(0);
         }
      } else if (this.random.nextInt(30) == 0) {
         for(int i = 0; i <= 20; ++i) {
            if (i % 5 == 0) {
               this.spawnParticlesGoreMouth(SRPEnumParticle.GSPLASH, 0, -1, -1, 0.2, (double)0.0F);
            }
         }
      }

      for(LivingEntity entitylivingbase : this.getTargetedEntityVictims()) {
         if (this.distanceToSqr(entitylivingbase) > (double)0.0F) {
            entitylivingbase.stopRiding();
            double str = 0.4;
            double deltaX = this.getX() - entitylivingbase.getX();
            double deltaY = this.getY() - entitylivingbase.getY();
            double deltaZ = this.getZ() - entitylivingbase.getZ();
            str = 0.1;
            double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
            if (distance == (double)0.0F) {
               return;
            }

            deltaX /= distance;
            deltaY /= distance;
            deltaZ /= distance;
            entitylivingbase.xd += deltaX * str;
            entitylivingbase.yd += deltaY * str;
            entitylivingbase.zd += deltaZ * str;
         }
      }

   }

   public void tick() {
      super.tick();
      this.setNoGravity(true);
   }

   public void setTargetedEntity(int entityId) {
      this.pulling = 0;

      for(DataParameter<Integer> mob : this.tracking) {
         if ((Integer)this.entityData.get(mob) == entityId) {
            return;
         }
      }

      for(DataParameter<Integer> mob : this.tracking) {
         if ((Integer)this.entityData.get(mob) == 0) {
            this.entityData.set(mob, entityId);
            return;
         }
      }

   }

   public void setTargetedEntity(int entityId, LivingEntity sameEntity) {
      this.pulling = 0;

      for(DataParameter<Integer> mob : this.tracking) {
         if ((Integer)this.entityData.get(mob) == sameEntity.getId()) {
            this.entityData.set(mob, entityId);
         }
      }

   }

   public void updateTargets() {
      for(DataParameter<Integer> mob : this.tracking) {
         if ((Integer)this.entityData.get(mob) != 0) {
            Entity entity = this.level.getEntity((Integer)this.entityData.get(mob));
            if (entity == null) {
               this.entityData.set(mob, 0);
            } else if (!((LivingEntity)entity).isAlive()) {
               this.entityData.set(mob, 0);
            }
         }
      }

   }

   public boolean hasTargetedEntity() {
      this.updateTargets();

      for(DataParameter<Integer> mob : this.tracking) {
         if ((Integer)this.entityData.get(mob) != 0) {
            return true;
         }
      }

      return false;
   }

   public void killed(LivingEntity entityLivingIn) {
      if (!this.level.isClientSide) {
         if (this.killcount >= (double)0.0F) {
            if (this.getSkin() != 120) {
               ++this.killcount;
            } else if (this.random.nextInt(3) == 0) {
               ++this.killcount;
            }
         }

         if (SRPConfigSystems.useEvolution) {
            if (this.hasEffect(SRPPotions.PIVOT_E.get())) {
               int amp = this.getEffect(SRPPotions.PIVOT_E.get()).getAmplifier();
               SRPSaveData.get(this.level).setTotalKills(SRPSaveData.getDimId(this.level), SRPConfigSystems.valueKill * SRPConfigSystems.pivotPointMultiplier * (amp + 1), true, this.level, true, 38);
            } else {
               SRPSaveData.get(this.level).setTotalKills(SRPSaveData.getDimId(this.level), SRPConfigSystems.valueKill, true, this.level, true, 39);
            }
         }

         if (SRPConfigWorld.originActivated) {
            ParasiteEventWorld.setOriginInHealth(this.level, this.blockPosition(), (int)((double)entityLivingIn.getMaxHealth() * SRPConfigWorld.originKillMultiplier), true);
            if (SRPConfigWorld.originTriggerKill > this.level.random.nextDouble()) {
               ParasiteEventWorld.placeOriginInWorld(this.level, new BlockPos(this.getX(), this.getY(), this.getZ()), SRPConfigWorld.originHealth, SRPConfigWorld.originRadius);
            }
         }

         if (this.hasEffect(SRPPotions.PARATE_E)) {
            int bonuss = this.getEffect(SRPPotions.PARATE_E).getAmplifier() + 1;
            if (entityLivingIn.getAttribute(Attributes.MAX_HEALTH) != null) {
               this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(this.getAttribute(Attributes.MAX_HEALTH).getBaseValue() + entityLivingIn.getAttribute(Attributes.MAX_HEALTH).getBaseValue() * SRPConfigSystems.parateMuch * (double)bonuss);
            }

            if (entityLivingIn.getAttribute(Attributes.ARMOR) != null) {
               this.getAttribute(Attributes.ARMOR).setBaseValue(this.getAttribute(Attributes.ARMOR).getBaseValue() + entityLivingIn.getAttribute(Attributes.ARMOR).getBaseValue() * SRPConfigSystems.parateMuch * (double)bonuss);
            }

            if (entityLivingIn.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
               this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(this.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() + entityLivingIn.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() * SRPConfigSystems.parateMuch * (double)bonuss);
            }
         }

         this.heal(entityLivingIn.getHealth() * this.geneMobHealing);
         this.setWait(10);
         List<Entity> serverList = this.level.field_72996_f;
         int parasiteCount = 0;

         for(Entity value : serverList) {
            if (value instanceof EntityParasiteBase) {
               ++parasiteCount;
            }
         }

         if (parasiteCount < SRPConfig.worldMobCap) {
            entityLivingIn.remove();
            EntityParasiteBase mob = new EntityInhooM(this.level);
            if (this.random.nextBoolean()) {
               mob = new EntityInhooS(this.level);
            }

            mob.moveTo(this.getX(), this.getY(), this.getZ(), this.yRot, this.xRot);
            mob.finalizeSpawn(this.level.finalizeSpawn(new BlockPos(mob)), (ILivingEntityData)null);
            mob.addEffect(new EffectInstance(Effects.ABSORPTION, 60, 5));
            this.level.addFreshEntity(mob);
            mob.particleStatus((byte)7);
         }
      }
   }

   public ArrayList<LivingEntity> getTargetedEntityVictims() {
      if (!this.hasTargetedEntity()) {
         return new ArrayList();
      } else {
         ArrayList<LivingEntity> mobs = new ArrayList();

         for(DataParameter<Integer> mob : this.tracking) {
            if ((Integer)this.entityData.get(mob) != 0) {
               Entity entity = this.level.getEntity((Integer)this.entityData.get(mob));
               if (entity != null) {
                  mobs.add((LivingEntity)entity);
               }
            }
         }

         return mobs;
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
      mob.addEffect(new EffectInstance(Effects.WEAKNESS, 60, 3, false, false));
   }

   public int getAcceleration() {
      return 2;
   }

   public boolean checkAttackTarget(LivingEntity check) {
      if (check instanceof EntityParasiteBase) {
         return false;
      } else {
         return !(check instanceof PlayerEntity) || !((PlayerEntity)check).isCreative();
      }
   }

   public void push(Entity entityIn) {
      for(LivingEntity entitylivingbase : this.getTargetedEntityVictims()) {
         if (entitylivingbase == entityIn) {
            return;
         }
      }

      super.push(entityIn);
   }

   public void onSyncedDataUpdated(DataParameter<?> key) {
      super.onSyncedDataUpdated(key);
      if (TARGET_ENTITY.equals(key)) {
         this.targetedEntity = null;
      }

   }

   public void remove() {
      if (this.head != null) {
         this.level.remove(this.head);
      }

      super.remove();
   }

   public void causeFallDamage(float distance, float damageMultiplier) {
   }

   public float getStandingEyeHeight() {
      return 0.5F;
   }

   public void move(MoverType type, double x, double y, double z) {
      super.move(type, x, y, z);
      this.checkInsideBlocks();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(VEX_FLAGS, (byte)0);
      this.entityData.define(TARGET_ENTITY, 0);
      this.entityData.define(TARGET_ENTITY1, 0);
      this.entityData.define(TARGET_ENTITY2, 0);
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
               this.shootEntityRed(this.getTarget());
               int count = 2;
               AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getTarget().blockPosition().below(2))).inflate((double)18.0F, (double)8.0F, (double)18.0F);

               for(LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
                  if (count >= 0 && mob != this && mob.isAlive() && !(mob instanceof EntityParasiteBase)) {
                     this.shootEntityRed(mob);
                     --count;
                  }
               }

               if (this.border > 5) {
                  this.skillpulling = true;
                  this.setParasiteStatus(0);
                  this.border = 0;
               }

            }
         }
      }
   }

   public void shootEntityRed(LivingEntity entitylivingbase) {
      Vector3d vec3d = this.getViewVector(1.0F);
      double d2 = entitylivingbase.getX() - (this.getX() + vec3d.x);
      double d3 = entitylivingbase.getBoundingBox().maxY + (double)(entitylivingbase.height + 0.8F) - ((double)0.5F + this.getY() + (double)(this.height / 1.0F));
      double d4 = entitylivingbase.getZ() - (this.getZ() + vec3d.z);
      EntityProjectilePullball entitylargefireball = new EntityProjectilePullball(this.level, this, d2, d3, d4);
      entitylargefireball.getX() = this.getX() + vec3d.x;
      entitylargefireball.getY() = this.getY() + (double)this.getStandingEyeHeight() - 0.2;
      entitylargefireball.getZ() = this.getZ() + vec3d.z;
      this.level.addFreshEntity(entitylargefireball);
   }

   public void resetPullSkill() {
      this.skillpulling = true;
      this.border = 0;
   }

   static {
      VEX_FLAGS = EntityDataManager.defineId(EntityLeer.class, DataSerializers.BYTE);
      TARGET_ENTITY = EntityDataManager.defineId(EntityLeer.class, DataSerializers.INT);
      TARGET_ENTITY1 = EntityDataManager.defineId(EntityLeer.class, DataSerializers.INT);
      TARGET_ENTITY2 = EntityDataManager.defineId(EntityLeer.class, DataSerializers.INT);
   }

   class AIMoveControl extends MovementController {
      public AIMoveControl(EntityLeer vex) {
         super(vex);
      }

      public void tick() {
         if (this.operation == Action.MOVE_TO) {
            double d0 = this.wantedX - EntityLeer.this.getX();
            double d1 = this.wantedY - EntityLeer.this.getY();
            double d2 = this.wantedZ - EntityLeer.this.getZ();
            double d3 = d0 * d0 + d1 * d1 + d2 * d2;
            d3 = (double)MathHelper.sqrt(d3);
            if (d3 < EntityLeer.this.getBoundingBox().getSize()) {
               this.operation = Action.WAIT;
               EntityLeer var10000 = EntityLeer.this;
               var10000.xd *= (double)0.5F;
               var10000 = EntityLeer.this;
               var10000.yd *= (double)0.5F;
               var10000 = EntityLeer.this;
               var10000.zd *= (double)0.5F;
            } else {
               EntityLeer var16 = EntityLeer.this;
               var16.xd += d0 / d3 * 0.05 * this.speedModifier;
               var16 = EntityLeer.this;
               var16.yd += d1 / d3 * 0.05 * this.speedModifier;
               var16 = EntityLeer.this;
               var16.zd += d2 / d3 * 0.05 * this.speedModifier;
               if (EntityLeer.this.getTarget() == null) {
                  EntityLeer.this.yRot = -((float)MathHelper.atan2(EntityLeer.this.xd, EntityLeer.this.zd)) * (180F / (float)Math.PI);
                  EntityLeer.this.yBodyRot = EntityLeer.this.yRot;
               } else {
                  double d4 = EntityLeer.this.getTarget().getX() - EntityLeer.this.getX();
                  double d5 = EntityLeer.this.getTarget().getZ() - EntityLeer.this.getZ();
                  EntityLeer.this.yRot = -((float)MathHelper.atan2(d4, d5)) * (180F / (float)Math.PI);
                  EntityLeer.this.yBodyRot = EntityLeer.this.yRot;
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
         return !EntityLeer.this.getMoveControl().hasWanted() && EntityLeer.this.random.nextInt(7) == 0;
      }

      public boolean canContinueToUse() {
         return false;
      }

      public void tick() {
         BlockPos blockpos = new BlockPos(EntityLeer.this);
         byte flag = 1;
         double speed = 0.1;
         if (EntityLeer.this.getTarget() != null) {
            if (EntityLeer.this.distanceToSqr(EntityLeer.this.getTarget()) > (double)100.0F) {
               blockpos = new BlockPos(EntityLeer.this.getTarget());
               flag = 2;
               speed += 0.05;
            } else if (EntityLeer.this.distanceToSqr(EntityLeer.this.getTarget()) < (double)36.0F) {
               blockpos = new BlockPos(EntityLeer.this.getTarget());
               flag = 3;
               speed += 0.05;
            }
         }

         for(int i = 0; i < 3; ++i) {
            BlockPos blockpos1 = blockpos.offset(EntityLeer.this.random.nextInt(15) - 7, EntityLeer.this.random.nextInt(11) - 5, EntityLeer.this.random.nextInt(15) - 7);
            if (flag == 2) {
               blockpos1 = blockpos.offset(EntityLeer.this.random.nextInt(6) - 2, EntityLeer.this.random.nextInt(7) - 2, EntityLeer.this.random.nextInt(6) - 2);
            } else if (flag == 3) {
               blockpos1 = blockpos.offset(EntityLeer.this.random.nextInt(4) + 3, EntityLeer.this.random.nextInt(5) + 4, EntityLeer.this.random.nextInt(4) + 3);
            }

            if (EntityLeer.this.level.isEmptyBlock(blockpos1)) {
               EntityLeer.this.moveControl.setWantedPosition((double)blockpos1.getX() + (double)0.5F, (double)blockpos1.getY() + (double)1.0F, (double)blockpos1.getZ() + (double)0.5F, speed);
               if (EntityLeer.this.getTarget() == null) {
                  EntityLeer.this.getLookControl().setLookAt((double)blockpos1.getX() + (double)0.5F, (double)blockpos1.getY() + (double)1.0F, (double)blockpos1.getZ() + (double)0.5F, 180.0F, 20.0F);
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
         if (EntityLeer.this.getTarget() != null && EntityLeer.this.random.nextInt(5) == 0) {
            return EntityLeer.this.distanceToSqr(EntityLeer.this.getTarget()) > (double)4.0F;
         } else {
            return false;
         }
      }

      public boolean canContinueToUse() {
         return EntityLeer.this.getMoveControl().hasWanted() && EntityLeer.this.isCharging() && EntityLeer.this.getTarget() != null && EntityLeer.this.getTarget().isAlive();
      }

      public void start() {
         LivingEntity entitylivingbase = EntityLeer.this.getTarget();
         Vector3d vec3d = entitylivingbase.getEyePosition(1.0F);
         EntityLeer.this.moveControl.setWantedPosition(vec3d.x, entitylivingbase.getY() + (double)20.0F, vec3d.z, 0.2);
         EntityLeer.this.setCharging(true);
      }

      public void stop() {
         EntityLeer.this.setCharging(false);
      }

      public void tick() {
         LivingEntity entitylivingbase = EntityLeer.this.getTarget();
         if (entitylivingbase != null && entitylivingbase.isAlive()) {
            if (EntityLeer.this.getBoundingBox().intersects(entitylivingbase.getBoundingBox())) {
               EntityLeer.this.doHurtTarget(entitylivingbase);
               EntityLeer.this.setCharging(false);
            } else {
               double d0 = EntityLeer.this.distanceToSqr(entitylivingbase);
               if (d0 < (double)9.0F) {
                  Vector3d vec3d = entitylivingbase.getEyePosition(1.0F);
                  EntityLeer.this.moveControl.setWantedPosition(vec3d.x, entitylivingbase.getY() + (double)20.0F, vec3d.z, (double)1.0F);
               } else {
                  Vector3d vec3d = entitylivingbase.getEyePosition(1.0F);
                  EntityLeer.this.moveControl.setWantedPosition(vec3d.x, entitylivingbase.getY() + (double)20.0F, vec3d.z, 1.1);
               }
            }
         }

      }
   }
}
