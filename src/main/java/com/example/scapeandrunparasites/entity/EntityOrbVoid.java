package com.example.scapeandrunparasites.entity;

import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPCosmical;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPreeminent;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPStationary;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import java.util.ArrayList;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityOrbVoid extends Entity {
   public float prevRenderYawOffset;
   public float renderYawOffset;
   public float prevRotationYawHead;
   public float rotationYawHead;
   public float prevLimbSwingAmount;
   public float limbSwingAmount;
   public float limbSwing;
   public int hurtTime;
   public int deathTime;
   protected int lastActiveTime;
   protected int timeSinceIgnited;
   protected int timerDDD;
   EntityPMalleable father;
   private boolean followF;
   private int rad;
   private double str;
   public double offsetOrb;
   private double poosX;
   private double poosY;
   private double poosZ;
   private static final DataParameter<Integer> SELFE;
   private static final DataParameter<Integer> FUSE;
   private static final DataParameter<Integer> WAITSTART;
   private ArrayList<DataParameter<Integer>> tracking;
   private static final DataParameter<Integer> TARGET_ENTITY1;
   private static final DataParameter<Integer> TARGET_ENTITY2;
   private static final DataParameter<Integer> TARGET_ENTITY3;
   private static final DataParameter<Integer> TARGET_ENTITY4;
   private static final DataParameter<Integer> TARGET_ENTITY5;
   private static final DataParameter<Integer> TARGET_ENTITY6;
   private static final DataParameter<Integer> TARGET_ENTITY7;
   private static final DataParameter<Integer> TARGET_ENTITY8;
   private static final DataParameter<Integer> TARGET_ENTITY9;

   public EntityOrbVoid(EntityType<? extends EntityOrbVoid> type, World worldIn) {
      super(type, worldIn);
      this.tracking = new ArrayList();
      this.noCulling = true;
      this.noCulling = true;
      this.lastActiveTime = 0;
      this.timeSinceIgnited = 0;
      this.followF = false;
      this.setFuseState(7);
      this.setStartState(40);
      this.tracking.add(TARGET_ENTITY1);
      this.tracking.add(TARGET_ENTITY2);
      this.tracking.add(TARGET_ENTITY3);
      this.tracking.add(TARGET_ENTITY4);
      this.tracking.add(TARGET_ENTITY5);
      this.tracking.add(TARGET_ENTITY6);
      this.tracking.add(TARGET_ENTITY7);
      this.tracking.add(TARGET_ENTITY8);
      this.tracking.add(TARGET_ENTITY9);
      this.setNoGravity(false);
      this.rad = 40;
      this.str = 0.2;
   }
   
   public EntityOrbVoid(World worldIn) {
      this(SRPEntities.ORBVOID.get(), worldIn);
   }

   public EntityOrbVoid(World worldIn, EntityPMalleable in, int fuse, int waitStart) {
      this(worldIn);
      this.father = in;
      this.prevRenderYawOffset = in.yBodyRotO;
      this.renderYawOffset = in.yBodyRot;
      this.prevRotationYawHead = in.yHeadRotO;
      this.rotationYawHead = in.yHeadRot;
      this.prevLimbSwingAmount = in.animationSpeedOld;
      this.limbSwingAmount = in.animationSpeed;
      this.limbSwing = in.animationPosition;
      this.setFuseState(fuse);
      this.setStartState(waitStart);
   }

   public EntityOrbVoid(World worldIn, EntityPMalleable in, int fuse, int waitStart, boolean stayPY) {
      this(worldIn, in, fuse, waitStart);
      this.followF = stayPY;
   }

   protected void defineSynchedData() {
      this.entityData.define(SELFE, -1);
      this.entityData.define(FUSE, -1);
      this.entityData.define(WAITSTART, -1);
      this.entityData.define(TARGET_ENTITY1, 0);
      this.entityData.define(TARGET_ENTITY2, 0);
      this.entityData.define(TARGET_ENTITY3, 0);
      this.entityData.define(TARGET_ENTITY4, 0);
      this.entityData.define(TARGET_ENTITY5, 0);
      this.entityData.define(TARGET_ENTITY6, 0);
      this.entityData.define(TARGET_ENTITY7, 0);
      this.entityData.define(TARGET_ENTITY8, 0);
      this.entityData.define(TARGET_ENTITY9, 0);
   }

   public void tick() {
      super.tick();
      if (this.tickCount > this.getStartState()) {
         this.orbDoing();
         this.setSelfeState(1);
         this.dyingBurst(true, 1);
         if (this.level.isClientSide) {
            for(int i = 0; i < 4; ++i) {
               this.level.addParticle(ParticleTypes.PORTAL, this.getX() + (this.random.nextDouble() - (double)0.5F) * (double)this.orbHeight * (double)3.0F, this.getY() + this.random.nextDouble() * (double)this.height - (double)0.25F, this.getZ() + (this.random.nextDouble() - (double)0.5F) * (double)this.orbHeight * (double)3.0F, (this.random.nextDouble() - (double)0.5F) * (double)2.0F, -this.random.nextDouble(), (this.random.nextDouble() - (double)0.5F) * (double)2.0F, new int[0]);
            }

            if (this.father != null) {
               this.prevRenderYawOffset = this.father.yBodyRotO;
               this.renderYawOffset = this.father.yBodyRot;
               this.prevRotationYawHead = this.father.yHeadRotO;
               this.rotationYawHead = this.father.yHeadRot;
            }

            this.spawnOrbEffects(4);
            return;
         }

         if (this.father != null) {
            if (this.father.isAlive() && this.followF) {
               this.getX() = this.father.getX();
               this.getY() = this.father.getY() - this.random.nextDouble() * 0.1 + (double)this.father.height + this.offsetOrb;
               this.getZ() = this.father.getZ();
            } else {
               this.getX() = this.poosX;
               this.getY() = this.poosY - this.random.nextDouble() * 0.1;
               this.getZ() = this.poosZ;
               if (this.followF) {
                  this.remove();
               }
            }
         } else {
            this.getX() = this.poosX;
            this.getY() = this.poosY - this.random.nextDouble() * 0.1;
            this.getZ() = this.poosZ;
         }
      } else {
         if (this.level.isClientSide) {
            this.spawnOrbEffects(4);
            return;
         }

         if (this.father != null) {
            if (this.father.isAlive() && this.followF) {
               this.poosX = this.father.getX();
               this.poosY = this.father.getY() + (double)this.father.height + this.offsetOrb;
               this.poosZ = this.father.getZ();
               this.getX() = this.father.getX();
               this.getY() = this.father.getY() - this.random.nextDouble() * 0.1 + (double)this.father.height + this.offsetOrb;
               this.getZ() = this.father.getZ();
            } else {
               if (this.followF) {
                  this.remove();
               }

               this.poosX = this.getX();
               this.poosY = this.getY();
               this.poosZ = this.getZ();
            }
         } else {
            this.poosX = this.getX();
            this.poosY = this.getY();
            this.poosZ = this.getZ();
         }
      }

   }

   public int getStartState() {
      return (Integer)this.entityData.get(WAITSTART);
   }

   public void setStartState(int state) {
      this.entityData.set(WAITSTART, state);
   }

   public int getFuseState() {
      return (Integer)this.entityData.get(FUSE);
   }

   public void setFuseState(int state) {
      this.entityData.set(FUSE, state);
   }

   public int getSelfeState() {
      return (Integer)this.entityData.get(SELFE);
   }

   public void setSelfeState(int state) {
      this.entityData.set(SELFE, state);
   }

   protected void dyingBurst(boolean fromDeath, int value) {
      int i = this.getSelfeState();
      this.timeSinceIgnited += i * value;
      if (this.timeSinceIgnited < 0) {
         this.timeSinceIgnited = 0;
      }

      if (this.timeSinceIgnited >= this.getFuseState()) {
         this.timeSinceIgnited = this.getFuseState();
         this.selfExplode();
      } else {
         this.refreshDimensions(this.orbHeight + 0.8F, this.height + 0.32F);
      }

   }

   protected void selfExplode() {
      this.setSelfeState(2);
      if (this.getSelfeState() == 2) {
         ++this.timerDDD;
         if (this.timerDDD > 80) {
            this.refreshDimensions(Math.max(0.1F, this.orbHeight - 0.8F), Math.max(0.1F, this.height - 0.32F));
            if (!this.level.isClientSide) {
               if (this.father != null) {
                  float f = this.orbHeight / 2.0F;
                  float f1 = this.height;
                  AxisAlignedBB axisalignedbb = new AxisAlignedBB(this.getX() - (double)f, this.getY() - (double)f1, this.getZ() - (double)f, this.getX() + (double)f, this.getY() + (double)f1, this.getZ() + (double)f);

                  for(LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
                     if (!(mob instanceof EntityParasiteBase)) {
                        this.father.attackEntityAsMobMinimum(mob, this.father.getMiniDamage() * 5.0F);
                     }
                  }
               }
            } else {
               int par = this.getFuseState();
               par += par / 2;

               for(int i = 0; i <= par; ++i) {
                  this.level.addParticle(ParticleTypes.PORTAL, this.getX() + (this.random.nextDouble() - (double)0.5F) * (double)this.orbHeight * (double)2.0F, this.getY() + this.random.nextDouble() * (double)2.0F * (double)this.height, this.getZ() + (this.random.nextDouble() - (double)0.5F) * (double)this.orbHeight * (double)2.0F, this.random.nextGaussian(), (double)0.0F, this.random.nextGaussian(), new int[]{0, 0, 0});
               }
            }

            this.playSound(SRPSounds.ORB_E.get(), 1.0F, 1.0F);
            if (this.timerDDD > 90) {
               this.remove();
            }
         }
      }

   }

   private void orbDoing() {
      for(LivingEntity target : this.getTargetedEntityVictims()) {
         this.pullEntity(target);
      }

      if (!this.level.isClientSide) {
         float f = this.orbHeight / 2.0F;
         float f1 = this.height;
         if (!this.level.isClientSide) {
            this.resetTargetedEntity();
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX() - (double)f, this.getY() - (double)f1, this.getZ() - (double)f, this.getX() + (double)f, this.getY() + (double)f1, this.getZ() + (double)f)).inflate((double)this.rad);

            for(LivingEntity target : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
               if ((this.father == null || this.father != target) && !(target instanceof EntityPCosmical) && !(target instanceof EntityPStationary) && !(target instanceof EntityPPreeminent)) {
                  if (target instanceof PlayerEntity) {
                     PlayerEntity pla = (PlayerEntity)target;
                     if (!((PlayerEntity)target).abilities.invulnerable) {
                        this.setTargetedEntity(target.getId());
                     }
                  } else {
                     this.pullEntity(target);
                  }
               }
            }
         }

      }
   }

   public void pullEntity(LivingEntity target) {
      double ti = target.distanceToSqr(this);
      target.stopRiding();
      if (ti < (double)4.0F) {
         target.getX() = this.getX();
         target.getY() = this.getY();
         target.getZ() = this.getZ();
         target.xd = (double)0.0F;
         target.yd = (double)0.0F;
         target.zd = (double)0.0F;
      } else {
         double deltaX = this.getX() - target.getX();
         double deltaY = this.getY() - target.getY();
         double deltaZ = this.getZ() - target.getZ();
         double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
         if (distance == (double)0.0F) {
            return;
         }

         deltaX /= distance;
         deltaY /= distance;
         deltaZ /= distance;
         target.xd += deltaX * this.str;
         target.yd += deltaY * this.str;
         target.zd += deltaZ * this.str;
      }

      if (ti < (double)25.0F && this.father != null) {
         this.father.attackEntityAsMobMinimum(target, this.father.getMiniDamage() / 10.0F);
         target.hurt(DamageSource.MAGIC, 10.0F);
      }

   }

   public void resetTargetedEntity() {
      for(DataParameter<Integer> mob : this.tracking) {
         this.entityData.set(mob, 0);
      }

   }

   public void setTargetedEntity(int entityId) {
      for(DataParameter<Integer> mob : this.tracking) {
         if ((Integer)this.entityData.get(mob) == 0) {
            this.entityData.set(mob, entityId);
            return;
         }
      }

   }

   public ArrayList<LivingEntity> getTargetedEntityVictims() {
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

   public void push(Entity entityIn) {
   }

   public AxisAlignedBB getBoundingBoxForCulling() {
      return new AxisAlignedBB((double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F);
   }

   protected void readAdditionalSaveData(CompoundNBT compound) {
   }

   protected void addAdditionalSaveData(CompoundNBT compound) {
   }

   @OnlyIn(Dist.CLIENT)
   public boolean shouldRenderAtSqrDistance(double distance) {
      return distance < (double)65536.0F;
   }

   @OnlyIn(Dist.CLIENT)
   public void spawnParticles(ParticleTypes particleType) {
      double d0 = this.random.nextGaussian() * 0.02;
      double d1 = this.random.nextGaussian() * 0.02;
      double d2 = this.random.nextGaussian() * 0.02;
      this.level.addParticle(particleType, this.getX() + (double)(this.random.nextFloat() * this.orbHeight * 2.0F) - (double)this.orbHeight, this.getY() + (double)0.5F + (double)(this.random.nextFloat() * this.height), this.getZ() + (double)(this.random.nextFloat() * this.orbHeight * 2.0F) - (double)this.orbHeight, d0, d1, d2, new int[0]);
   }

   @OnlyIn(Dist.CLIENT)
   public void spawnParticles(SRPEnumParticle particleType, int r, int g, int b) {
      double d0 = this.random.nextGaussian() * 0.02;
      double d1 = this.random.nextGaussian() * 0.02;
      double d2 = this.random.nextGaussian() * 0.02;
      ParticleSpawner.spawnParticle(particleType, this.getX() + (double)(this.random.nextFloat() * this.orbHeight * 2.0F) - (double)this.orbHeight, this.getY() + (double)0.5F + (double)(this.random.nextFloat() * this.height), this.getZ() + (double)(this.random.nextFloat() * this.orbHeight * 2.0F) - (double)this.orbHeight, d0, d1, d2, r, g, b);
   }

   @OnlyIn(Dist.CLIENT)
   public void spawnOrbEffects(int cap1) {
      for(int i = -cap1; i <= cap1; ++i) {
         for(int j = -cap1; j <= cap1; ++j) {
            if (i > -2 && i < 2 && j == -1) {
               j = 2;
            }

            if (this.random.nextInt(16) == 0) {
               for(int k = 0; k <= 5; ++k) {
                  this.level.addParticle(ParticleTypes.PORTAL, this.getX() + (this.random.nextDouble() - (double)0.5F) * (double)this.orbHeight * (double)2.0F, this.getY() + this.random.nextDouble() * (double)2.0F * (double)this.height, this.getZ() + (this.random.nextDouble() - (double)0.5F) * (double)this.orbHeight * (double)2.0F, (double)((float)i + this.random.nextFloat()) - (double)0.5F, (double)((float)k - this.random.nextFloat() - 1.0F), (double)((float)j + this.random.nextFloat()) - (double)0.5F, new int[]{0, 0, 0});
               }
            }
         }
      }

   }

   @OnlyIn(Dist.CLIENT)
   public float getSelfeFlashIntensity(float p_70831_1_) {
      return ((float)this.lastActiveTime + (float)(this.timeSinceIgnited - this.lastActiveTime) * p_70831_1_ * 5.0F) / (float)(this.getFuseState() - 2);
   }

   static {
      SELFE = EntityDataManager.defineId(EntityOrbVoid.class, DataSerializers.INT);
      FUSE = EntityDataManager.defineId(EntityOrbVoid.class, DataSerializers.INT);
      WAITSTART = EntityDataManager.defineId(EntityOrbVoid.class, DataSerializers.INT);
      TARGET_ENTITY1 = EntityDataManager.defineId(EntityOrbVoid.class, DataSerializers.INT);
      TARGET_ENTITY2 = EntityDataManager.defineId(EntityOrbVoid.class, DataSerializers.INT);
      TARGET_ENTITY3 = EntityDataManager.defineId(EntityOrbVoid.class, DataSerializers.INT);
      TARGET_ENTITY4 = EntityDataManager.defineId(EntityOrbVoid.class, DataSerializers.INT);
      TARGET_ENTITY5 = EntityDataManager.defineId(EntityOrbVoid.class, DataSerializers.INT);
      TARGET_ENTITY6 = EntityDataManager.defineId(EntityOrbVoid.class, DataSerializers.INT);
      TARGET_ENTITY7 = EntityDataManager.defineId(EntityOrbVoid.class, DataSerializers.INT);
      TARGET_ENTITY8 = EntityDataManager.defineId(EntityOrbVoid.class, DataSerializers.INT);
      TARGET_ENTITY9 = EntityDataManager.defineId(EntityOrbVoid.class, DataSerializers.INT);
   }
}
