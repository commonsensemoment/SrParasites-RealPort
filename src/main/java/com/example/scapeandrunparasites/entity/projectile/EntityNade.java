package com.example.scapeandrunparasites.entity.projectile;

import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.network.NetworkHooks;

public class EntityNade extends Entity {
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
   private EntityParasiteBase father;
   private double poosX;
   private double poosZ;
   private float nadeWidth = 0.5F;
   private float nadeHeight = 0.5F;
   private static final DataParameter<Integer> SELFE = EntityDataManager.defineId(EntityNade.class, DataSerializers.INT);
   private static final DataParameter<Integer> FUSE = EntityDataManager.defineId(EntityNade.class, DataSerializers.INT);
   private static final DataParameter<Integer> WAITSTART = EntityDataManager.defineId(EntityNade.class, DataSerializers.INT);

   public EntityNade(EntityType<? extends EntityNade> type, World worldIn) {
      super(type, worldIn);
      this.noCulling = true;
      this.lastActiveTime = 0;
      this.timeSinceIgnited = 0;
      this.setFuseState(3);
      this.setStartState(10);
   }

   public EntityNade(World worldIn) {
      this(SRPEntities.NADE.get(), worldIn);
   }

   public EntityNade(World worldIn, int fuse, int waitStart) {
      this(worldIn);
      this.setFuseState(fuse);
      this.setStartState(waitStart);
   }

   @Override
   protected void defineSynchedData() {
      this.entityData.define(SELFE, -1);
      this.entityData.define(FUSE, -1);
      this.entityData.define(WAITSTART, -1);
   }

   @Override
   public EntitySize getDimensions(Pose poseIn) {
      return EntitySize.scalable(this.nadeWidth, this.nadeHeight);
   }

   @Override
   public void tick() {
      super.tick();
      if (this.tickCount > 3) {
         this.setSelfeState(1);
         this.dyingBurst(true, 1);
         if (this.level.isClientSide) {
            for(int i = 0; i < 5; ++i) {
               this.spawnParticles(ParticleTypes.SMOKE);
            }
            for(int i = 0; i < 2; ++i) {
               this.spawnParticles(ParticleTypes.LARGE_SMOKE);
            }
            return;
         }

         double newY = this.getY() + (this.onGround ? this.random.nextDouble() * 0.01D : 0.0D);
         this.setPos(this.poosX, newY, this.poosZ);
      } else {
         if (this.level.isClientSide) {
            for(int i = 0; i < 5; ++i) {
               this.spawnParticles(ParticleTypes.SMOKE);
            }
            for(int i = 0; i < 2; ++i) {
               this.spawnParticles(ParticleTypes.LARGE_SMOKE);
            }
            return;
         }

         this.poosX = this.getX();
         this.poosZ = this.getZ();
         if (this.tickCount == 2) {
            this.playSound(SRPSounds.NADE_S.get(), 1.0F, 1.0F);
         }
      }
   }

   public int getStartState() {
      return this.entityData.get(WAITSTART);
   }

   public void setStartState(int state) {
      this.entityData.set(WAITSTART, state);
   }

   public int getFuseState() {
      return this.entityData.get(FUSE);
   }

   public void setFuseState(int state) {
      this.entityData.set(FUSE, state);
   }

   public int getSelfeState() {
      return this.entityData.get(SELFE);
   }

   public void setSelfeState(int state) {
      this.entityData.set(SELFE, state);
   }

   protected void dyingBurst(boolean fromDeath, int value) {
      int i = this.getSelfeState();
      this.timeSinceIgnited += i * value;
      if (0 > this.timeSinceIgnited) {
         this.timeSinceIgnited = 0;
      }

      if (this.timeSinceIgnited >= this.getFuseState()) {
         this.timeSinceIgnited = this.getFuseState();
         this.selfExplode();
         this.xo = this.getX();
         if (this.onGround) {
            this.yo = this.getY();
         }
         this.zo = this.getZ();
         if (!this.isNoGravity()) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.04D, 0.0D));
         }

         this.move(MoverType.SELF, this.getDeltaMovement());
         this.setDeltaMovement(this.getDeltaMovement().scale(0.98D));
         if (this.onGround) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.7D, -0.5D, 0.7D));
         }
      } else {
         this.nadeWidth += 0.8F;
         this.nadeHeight += 0.32F;
         this.refreshDimensions();
      }
   }

   protected void selfExplode() {
      this.setSelfeState(2);
      if (this.getSelfeState() == 2) {
         ++this.timerDDD;
         if (!this.level.isClientSide) {
            if (this.father != null && this.father.isAlive()) {
               float f = this.getBbWidth() / 2.0F;
               float f1 = this.getBbHeight();
               AxisAlignedBB axisalignedbb = new AxisAlignedBB(this.getX() - (double) f, this.getY(), this.getZ() - (double) f, this.getX() + (double) f, this.getY() + (double) f1, this.getZ() + (double) f);
               ModifiableAttributeInstance dmgAttr = this.father.getAttribute(Attributes.ATTACK_DAMAGE);
               float dmg = dmgAttr != null ? (float) dmgAttr.getValue() : 1.0F;

               for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
                  if (!(mob instanceof EntityParasiteBase)) {
                     mob.hurt(DamageSource.GENERIC, dmg);
                     this.father.attackEntityAsMobMinimum(mob, this.father.getMiniDamage());
                  }
               }
            }
         }

         if (this.timerDDD > this.getStartState()) {
            this.remove();
         }
      }
   }

   @Override
   public void push(Entity entityIn) {
   }

   @Override
   public AxisAlignedBB getBoundingBoxForCulling() {
      return new AxisAlignedBB(0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D);
   }

   public void setFatherS(EntityParasiteBase in) {
      this.father = in;
   }

   @Override
   protected void readAdditionalSaveData(CompoundNBT compound) {
   }

   @Override
   protected void addAdditionalSaveData(CompoundNBT compound) {
   }

   @OnlyIn(Dist.CLIENT)
   public void spawnParticles(IParticleData particleType) {
      double d0 = this.random.nextGaussian() * 0.02D;
      double d1 = this.random.nextGaussian() * 0.02D;
      double d2 = this.random.nextGaussian() * 0.02D;
      this.level.addParticle(particleType, this.getX() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth(), this.getY() + 0.5D + (double) (this.random.nextFloat() * this.getBbHeight()), this.getZ() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth(), d0, d1, d2);
   }

   @OnlyIn(Dist.CLIENT)
   public void spawnParticles(SRPEnumParticle particleType, int r, int g, int b) {
      double d0 = this.random.nextGaussian() * 0.02D;
      double d1 = this.random.nextGaussian() * 0.02D;
      double d2 = this.random.nextGaussian() * 0.02D;
      ParticleSpawner.spawnParticle(particleType, this.getX() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth(), this.getY() + 0.5D + (double) (this.random.nextFloat() * this.getBbHeight()), this.getZ() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth(), d0, d1, d2, r, g, b);
   }

   @OnlyIn(Dist.CLIENT)
   public void spawnOrbEffects(int cap1) {
      for (int i = -cap1; cap1 >= i; ++i) {
         for (int j = -cap1; cap1 >= j; ++j) {
            if (i > -2 && 2 > i && j == -1) {
               j = 2;
            }
            if (this.random.nextInt(16) == 0) {
               for (int k = 0; 5 >= k; ++k) {
                  ParticleSpawner.spawnParticle(SRPEnumParticle.EEN, this.getX() + (this.random.nextDouble() - 0.5D) * (double) this.getBbWidth() * 2.0D, this.getY() + this.random.nextDouble() * 2.0D * (double) this.getBbHeight(), this.getZ() + (this.random.nextDouble() - 0.5D) * (double) this.getBbWidth() * 2.0D, (double) ((float) i + this.random.nextFloat()) - 0.5D, (double) ((float) k - this.random.nextFloat() - 1.0F), (double) ((float) j + this.random.nextFloat()) - 0.5D, 0, 0, 0);
               }
            }
         }
      }
   }
   @OnlyIn(Dist.CLIENT)
   public float getSelfeFlashIntensity(float p_70831_1_) {
      return ((float) this.lastActiveTime + (float) (this.timeSinceIgnited - this.lastActiveTime) * p_70831_1_ * 5.0F) / (float) (this.getFuseState() - 2);
   }
   @Override
   public IPacket<?> getAddEntityPacket() {
      return NetworkHooks.getEntitySpawningPacket(this);
   }
   @Override
   public boolean fireImmune() {
      return true;
   }
}