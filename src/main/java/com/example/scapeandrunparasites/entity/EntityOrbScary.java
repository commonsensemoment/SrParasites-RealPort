package com.example.scapeandrunparasites.entity;

import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.CooldownTracker;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.network.NetworkHooks;

public class EntityOrbScary extends Entity {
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
    private double poosX;
    private double poosY;
    private double poosZ;
    private float orbWidth = 0.5F;
    private float orbHeight = 0.5F;
    private static final DataParameter<Integer> SELFE = EntityDataManager.defineId(EntityOrbScary.class, DataSerializers.INT);
    private static final DataParameter<Integer> FUSE = EntityDataManager.defineId(EntityOrbScary.class, DataSerializers.INT);
    private static final DataParameter<Integer> WAITSTART = EntityDataManager.defineId(EntityOrbScary.class, DataSerializers.INT);

   public EntityOrbScary(EntityType<? extends EntityOrbScary> type, World worldIn) {
      super(type, worldIn);
      this.noCulling = true;
      this.noCulling = true;
      this.lastActiveTime = 0;
      this.timeSinceIgnited = 0;
      this.followF = false;
      this.setFuseState(7);
      this.setStartState(40);
      this.setNoGravity(false);
   }
   
   public EntityOrbScary(World worldIn) {
      this(SRPEntities.ORBSCARY.get(), worldIn);
   }

   public EntityOrbScary(World worldIn, EntityPMalleable in, int fuse, int waitStart) {
      this(worldIn);
      this.father = in;
      this.followF = true;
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

   public EntityOrbScary(World worldIn, EntityPMalleable in, int fuse, int waitStart, boolean stayPY) {
      this(worldIn, in, fuse, waitStart);
      this.followF = stayPY;
   }

    public EntityOrbScary(EntityType<? extends EntityOrbScary> type, World worldIn) {
        super(type, worldIn);
        this.noCulling = true;
        this.lastActiveTime = 0;
        this.timeSinceIgnited = 0;
        this.followF = true;
        this.setFuseState(7);
        this.setStartState(40);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(SELFE, -1);
        this.entityData.define(FUSE, -1);
        this.entityData.define(WAITSTART, -1);
    }

    @Override
    public EntitySize getDimensions(Pose poseIn) {
        return EntitySize.scalable(this.orbWidth, this.orbHeight);
    }

    @Override
    public void tick() {
        super.tick();
      if (!this.level.isClientSide && this.tickCount == 1) {
         this.playSound(SRPSounds.ORB_SUMMON.get(), 1.0F, 1.0F);
         this.playSound(SRPSounds.ORB_IDLE.get(), 1.0F, 1.0F);
      }
        if (this.tickCount > this.getStartState()) {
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

            if (this.father != null) {
                if (this.father.isAlive() && this.followF) {
                    this.setPos(this.father.getX(), this.father.getY() - this.random.nextDouble() * 0.1D, this.father.getZ());
                } else {
                    this.setPos(this.poosX, this.poosY - this.random.nextDouble() * 0.1D, this.poosZ);
                    if (this.followF) {
                        this.remove();
                    }
                }
            } else {
                this.setPos(this.poosX, this.poosY - this.random.nextDouble() * 0.1D, this.poosZ);
            }
        } else {
            if (this.level.isClientSide) {
                this.spawnOrbEffects(4);
                return;
            }

            if (this.father != null) {
                if (this.father.isAlive() && this.followF) {
                    this.poosX = this.father.getX();
                    this.poosY = this.father.getY();
                    this.poosZ = this.father.getZ();
                    this.setPos(this.father.getX(), this.father.getY() - this.random.nextDouble() * 0.1D, this.father.getZ());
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
      this.orbDoing();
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
      if (this.timeSinceIgnited < 0) {
         this.timeSinceIgnited = 0;
      }

      if (this.timeSinceIgnited >= this.getFuseState()) {
         this.timeSinceIgnited = this.getFuseState();
         this.selfExplode();
      } else {
         this.refreshDimensions(this.orbHeight + 0.8F, this.height + 0.482F);
      }

   }

   protected void selfExplode() {
      this.setSelfeState(2);
      if (this.getSelfeState() == 2) {
         ++this.timerDDD;
         if (this.timerDDD > 35) {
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
               this.spawnParticles(ParticleTypes.EXPLOSION_LARGE);
            }

            this.playSound(SRPSounds.ORB_E.get(), 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            if (this.timerDDD > 45) {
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
            if (this.father == null) {
               for(PlayerEntity player : this.level.getEntitiesOfClass(PlayerEntity.class, axisalignedbb)) {
                  if (!player.abilities.instabuild) {
                     int ccc = 100;
                     CooldownTracker track = player.getCooldowns();

                     for(int i = 0; i < player.inventory.items.size(); ++i) {
                        if (track.getCooldownPercent(((ItemStack)player.inventory.items.get(i)).getItem(), 1.0F) == 0.0F) {
                           track.addCooldown(((ItemStack)player.inventory.items.get(i)).getItem(), ccc);
                        }
                     }

                     if (track.getCooldownPercent(player.getItemBySlot(EquipmentSlotType.OFFHAND).getItem(), 1.0F) == 0.0F) {
                        track.addCooldown(player.getItemBySlot(EquipmentSlotType.OFFHAND).getItem(), ccc);
                     }
                  }
               }

            } else {
               List<LivingEntity> moblist = this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb);

               for(LivingEntity mob : moblist) {
                  this.father.scaryOrbEffect(mob, moblist.size());
               }

            }
         }
      }
   }

   public void push(Entity entityIn) {
   }
    @Override
    public AxisAlignedBB getBoundingBoxForCulling() {
        return new AxisAlignedBB(0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D);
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
      for(int i = -cap1; i <= cap1; ++i) {
         for(int j = -cap1; j <= cap1; ++j) {
            if (i > -2 && i < 2 && j == -1) {
               j = 2;
            }

            if (this.random.nextInt(16) == 0) {
               for(int k = 0; k <= 5; ++k) {
                  ParticleSpawner.spawnParticle(SRPEnumParticle.EEN, this.getX() + (this.random.nextDouble() - (double)0.5F) * (double)this.orbHeight * (double)2.0F, this.getY() + this.random.nextDouble() * (double)2.0F * (double)this.height, this.getZ() + (this.random.nextDouble() - (double)0.5F) * (double)this.orbHeight * (double)2.0F, (double)((float)i + this.random.nextFloat()) - (double)0.5F, (double)((float)k - this.random.nextFloat() - 1.0F), (double)((float)j + this.random.nextFloat()) - (double)0.5F, 255, 0, 0);
               }
            }
         }
      }

   }
    @OnlyIn(Dist.CLIENT)
    public float getSelfeFlashIntensity(float p_70831_1_) {
        return ((float) this.lastActiveTime + (float) (this.timeSinceIgnited - this.lastActiveTime) * p_70831_1_ * 5.0F) / (float) (this.getFuseState() - 2);
    }

   static {
      SELFE = EntityDataManager.defineId(EntityOrbScary.class, DataSerializers.INT);
      FUSE = EntityDataManager.defineId(EntityOrbScary.class, DataSerializers.INT);
      WAITSTART = EntityDataManager.defineId(EntityOrbScary.class, DataSerializers.INT);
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