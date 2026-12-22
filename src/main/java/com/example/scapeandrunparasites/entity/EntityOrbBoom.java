package com.example.scapeandrunparasites.entity;

import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPCosmical;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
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

public class EntityOrbBoom extends Entity {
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
   private double str;
   public double offsetOrb;
   private double poosX;
   private double poosY;
   private double poosZ;
   private static final DataParameter<Integer> SELFE;
   private static final DataParameter<Integer> FUSE;
   private static final DataParameter<Integer> WAITSTART;
   public float alpha;

   public EntityOrbBoom(EntityType<? extends EntityOrbBoom> type, World worldIn) {
      super(type, worldIn);
      this.noCulling = true;
      this.noCulling = true;
      this.lastActiveTime = 0;
      this.timeSinceIgnited = 0;
      this.setFuseState(7);
      this.setStartState(40);
      this.setNoGravity(false);
      this.alpha = 1.0F;
      this.str = 0.2;
   }
   
   public EntityOrbBoom(World worldIn) {
      this(SRPEntities.ORBBOOM.get(), worldIn);
   }

   public EntityOrbBoom(World worldIn, EntityPMalleable in, int fuse, int waitStart) {
      this(worldIn);
      if (in != null) {
         this.father = in;
         this.prevRenderYawOffset = in.yBodyRotO;
         this.renderYawOffset = in.yBodyRot;
         this.prevRotationYawHead = in.yHeadRotO;
         this.rotationYawHead = in.yHeadRot;
         this.prevLimbSwingAmount = in.animationSpeedOld;
         this.limbSwingAmount = in.animationSpeed;
         this.limbSwing = in.animationPosition;
      }

      this.setFuseState(fuse);
      this.setStartState(waitStart);
   }

   public EntityOrbBoom(World worldIn, EntityPMalleable in, int fuse, int waitStart, boolean stayPY) {
      this(worldIn, in, fuse, waitStart);
   }

   protected void defineSynchedData() {
      this.entityData.define(SELFE, -1);
      this.entityData.define(FUSE, -1);
      this.entityData.define(WAITSTART, -1);
   }

   public void tick() {
      super.tick();
      if (this.tickCount > this.getStartState()) {
         this.orbDoing();
         this.setSelfeState(1);
         this.dyingBurst(true, 1);
         if (this.level.isClientSide) {
            if (this.father != null) {
               this.prevRenderYawOffset = this.father.yBodyRotO;
               this.renderYawOffset = this.father.yBodyRot;
               this.prevRotationYawHead = this.father.yHeadRotO;
               this.rotationYawHead = this.father.yHeadRot;
            }

            this.spawnOrbEffects(4);
            return;
         }

         this.getX() = this.poosX;
         this.getY() = this.poosY - this.random.nextDouble() * 0.1;
         this.getZ() = this.poosZ;
      } else {
         if (this.level.isClientSide) {
            this.spawnOrbEffects(4);
            return;
         }

         this.poosX = this.getX();
         this.poosY = this.getY();
         this.poosZ = this.getZ();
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
         this.refreshDimensions(this.orbHeight + 1.0F, this.height + 0.4F);
      }

   }

   protected void selfExplode() {
      this.setSelfeState(2);
      if (this.getSelfeState() == 2) {
         ++this.timerDDD;
         if (this.timerDDD > 1) {
            this.alpha = Math.max(this.alpha - 0.2F, 0.0F);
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
               double offsetX = (this.level.random.nextDouble() - (double)0.5F) * (double)this.orbHeight;
               double offsetY = (this.level.random.nextDouble() - (double)0.5F) * (double)this.height;
               double offsetZ = (this.level.random.nextDouble() - (double)0.5F) * (double)this.orbHeight;
               double particleX = this.getX() + offsetX;
               double particleY = this.getY() + offsetY;
               double particleZ = this.getZ() + offsetZ;
               double particleVX = -this.xd + this.level.random.nextGaussian() * 0.05;
               double particleVY = -this.yd + this.level.random.nextGaussian() * 0.05;
               double particleVZ = -this.zd + this.level.random.nextGaussian() * 0.05;
               this.level.addParticle(ParticleTypes.EXPLOSION_HUGE, particleX, particleY, particleZ, particleVX, particleVY, particleVZ, new int[0]);
            }

            this.playSound(SRPSounds.ORB_E.get(), 1.0F, 1.0F);
            if (this.timerDDD > 5) {
               this.remove();
            }
         }
      }

   }

   private void orbDoing() {
      if (!this.level.isClientSide) {
         if (this.tickCount % 10 == 0) {
            float f = this.orbHeight / 2.0F;
            float f1 = this.height;
            AxisAlignedBB axisalignedbb = new AxisAlignedBB(this.getX() - (double)f, this.getY() - (double)f1, this.getZ() - (double)f, this.getX() + (double)f, this.getY() + (double)f1, this.getZ() + (double)f);
            List<LivingEntity> moblist = this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb);
            if (this.father != null) {
               for(LivingEntity mob : moblist) {
                  if (!(mob instanceof EntityPCosmical)) {
                     this.father.doHurtTarget(mob);
                  }
               }

            } else {
               for(LivingEntity mob : moblist) {
                  mob.hurt(DamageSource.MAGIC, 10.0F);
               }

            }
         }
      }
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
         }
      }

   }

   @OnlyIn(Dist.CLIENT)
   public boolean shouldRenderAtSqrDistance(double distance) {
      return distance < (double)65536.0F;
   }

   @OnlyIn(Dist.CLIENT)
   public float getSelfeFlashIntensity(float p_70831_1_) {
      return ((float)this.lastActiveTime + (float)(this.timeSinceIgnited - this.lastActiveTime) * p_70831_1_ * 5.0F) / (float)(this.getFuseState() - 2);
   }

   static {
      SELFE = EntityDataManager.defineId(EntityOrbBoom.class, DataSerializers.INT);
      FUSE = EntityDataManager.defineId(EntityOrbBoom.class, DataSerializers.INT);
      WAITSTART = EntityDataManager.defineId(EntityOrbBoom.class, DataSerializers.INT);
   }
}
